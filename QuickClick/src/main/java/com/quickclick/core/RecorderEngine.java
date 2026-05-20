package com.quickclick.core;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.quickclick.commons.ElementAnalyzer;
import com.quickclick.commons.ElementInfo;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;

import java.util.Map;

/**
 * 录制引擎 —— 注入 JS 到页面，拦截 click/input 事件，
 * 捕获元素信息并通过回调返回 Java 端。
 */
public class RecorderEngine {

    private final WebDriver driver;
    private final ObjectMapper mapper = new ObjectMapper();
    private volatile boolean recording = false;

    @FunctionalInterface
    public interface CaptureCallback {
        void onCapture(ElementInfo info);
    }

    public RecorderEngine(WebDriver driver) { this.driver = driver; }

    public void startRecording(CaptureCallback callback) {
        recording = true;
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript(buildInjectionScript());

        // 验证注入
        try {
            Object ok = js.executeScript("return window.__quickClickRecording");
            Object ql = js.executeScript("return window.__quickClickQueue?window.__quickClickQueue.length:'undefined'");
            System.out.println("[QuickClick] JS注入验证: recording=" + ok + " queue=" + ql);
        } catch (Exception e) {
            System.err.println("[QuickClick] JS注入验证失败: " + e.getMessage());
        }

        Thread pollThread = new Thread(() -> {
            int pollCount = 0;
            int captureCount = 0;
            while (recording) {
                try {
                    Object result = js.executeScript(
                        "var q = window.__quickClickQueue;" +
                        "return (q && q.length > 0) ? q.shift() : null;"
                    );
                    pollCount++;
                    if (result instanceof String json && !json.isEmpty()) {
                        captureCount++;
                        System.err.println("[QuickClick] 捕获! #" + captureCount + " raw=" + json.substring(0, Math.min(80, json.length())));
                        ElementInfo info = parseCaptureResult(json);
                        if (info != null && callback != null) {
                            callback.onCapture(info);
                            System.err.println("[QuickClick] 回调完成: " + info.toShortString());
                        } else {
                            System.err.println("[QuickClick] parseCaptureResult返回null或callback为null");
                        }
                    }
                    if (pollCount % 10 == 0) {
                        System.err.println("[QuickClick] 轮询#" + pollCount + " 已捕获:" + captureCount);
                    }
                } catch (Exception e) {
                    System.err.println("[QuickClick] 轮询异常: " + e.getClass().getSimpleName() + " - " + e.getMessage());
                }
                try { Thread.sleep(100); } catch (InterruptedException e) { break; }
            }
            System.err.println("[QuickClick] 轮询线程结束, 共轮询" + pollCount + "次, 捕获" + captureCount + "个元素");
        }, "quickclick-poll");
        pollThread.setDaemon(true);
        pollThread.start();
        System.out.println("[QuickClick] 录制已启动 — 点击页面任意元素即可捕获");
    }

    public void stopRecording() {
        recording = false;
        try {
            ((JavascriptExecutor) driver).executeScript(
                "if(window.__quickClickCleanup)window.__quickClickCleanup();" +
                "window.__quickClickRecording=false;"
            );
        } catch (Exception ignored) {}
        System.out.println("[QuickClick] 录制已停止");
    }

    public boolean isRecording() { return recording; }

    // ── JS 注入 ──

    private String buildInjectionScript() {
        return """
        (function(){
            if(window.__quickClickRecording)return;
            window.__quickClickRecording=true;
            window.__quickClickQueue=[];

            function nthPath(e){
                if(!e||e===document.body)return'body';
                var p=[],c=e;
                while(c&&c!==document.body&&c.nodeType===1){
                    var t=c.tagName.toLowerCase(),pa=c.parentElement;
                    if(pa){var i=1,s=pa.firstElementChild;
                        while(s&&s!==c){if(s.tagName===c.tagName)i++;s=s.nextElementSibling;}
                        t+=':nth-child('+i+')';}
                    p.unshift(t);c=c.parentElement;
                }
                return'body > '+p.join(' > ');
            }

            function captureElement(el,extra){
                var a={};
                if(el&&el.attributes)for(var i=0;i<el.attributes.length;i++)a[el.attributes[i].name]=el.attributes[i].value;
                var info={
                    tag:(el&&el.tagName)?el.tagName.toLowerCase():'',
                    id:(el&&el.id)||'',
                    className:(el&&typeof el.className==='string')?el.className:'',
                    text:((el&&el.textContent)||'').trim().substring(0,200),
                    attributes:a,
                    nthPath:el?nthPath(el):'',
                    pageUrl:window.location.href,
                    timestamp:Date.now()
                };
                if(extra)Object.assign(info,extra);
                window.__quickClickQueue.push(JSON.stringify(info));
            }

            // 点击：只捕获不拦截，让按钮/链接正常跳转
            document.addEventListener('click',function(e){
                if(!window.__quickClickRecording)return;
                captureElement(e.target);
            },true);

            // 输入框失焦：捕获输入值（延迟 300ms 确保值已更新）
            document.addEventListener('blur',function(e){
                if(!window.__quickClickRecording)return;
                var t=e.target;
                if(!t||(t.tagName!=='INPUT'&&t.tagName!=='TEXTAREA'&&t.tagName!=='SELECT'))return;
                setTimeout(function(){captureElement(t,{inputValue:t.value,inputName:t.name||''});},300);
            },true);

            // 页面卸载前：把队列备份到 sessionStorage 防跳转丢失
            window.addEventListener('beforeunload',function(){
                try{
                    sessionStorage.setItem('__qqBacklog', JSON.stringify(window.__quickClickQueue));
                }catch(e){}
            });

            // 恢复上次跳转前未取走的捕获
            try{
                var bl=sessionStorage.getItem('__qqBacklog');
                if(bl){
                    var items=JSON.parse(bl);
                    if(Array.isArray(items)) window.__quickClickQueue = items.concat(window.__quickClickQueue);
                    sessionStorage.removeItem('__qqBacklog');
                }
            }catch(e){}

            window.__quickClickCleanup=function(){};
        })();
        """;
    }

    // ── 解析 ──

    @SuppressWarnings("unchecked")
    private ElementInfo parseCaptureResult(String json) {
        try {
            var raw = mapper.readValue(json, Map.class);
            ElementInfo info = new ElementInfo();
            info.setTagName((String) raw.get("tag"));
            info.setElementId((String) raw.get("id"));
            info.setClassName((String) raw.get("className"));
            info.setText((String) raw.get("text"));
            info.setPageUrl((String) raw.get("pageUrl"));
            info.setTimestamp(((Number) raw.getOrDefault("timestamp", System.currentTimeMillis())).longValue());
            info.setAttributes((Map<String, String>) raw.get("attributes"));

            String np = (String) raw.get("nthPath");
            info.setCssSelector(ElementAnalyzer.buildCssSelector(
                info.getTagName(), info.getElementId(), info.getClassName(), info.getAttributes(), np));
            info.setXpath(ElementAnalyzer.buildXPath(
                info.getTagName(), info.getElementId(), info.getClassName(), info.getText(), null, np));
            return info;
        } catch (Exception e) {
            System.err.println("[QuickClick] 解析失败: " + e.getMessage());
            return null;
        }
    }
}
