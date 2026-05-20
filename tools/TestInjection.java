import org.openqa.selenium.*;
import org.openqa.selenium.chrome.*;
import java.nio.file.*;
import java.time.Duration;

public class TestInjection {
    public static void main(String[] args) throws Exception {
        // chromedriver
        Path cd = Paths.get("tools/chromedriver/chromedriver.exe").toAbsolutePath();
        if (!Files.exists(cd)) cd = Paths.get("../tools/chromedriver/chromedriver.exe").toAbsolutePath();
        if (!Files.exists(cd)) cd = Paths.get("chromedriver.exe").toAbsolutePath();
        System.setProperty("webdriver.chrome.driver", cd.toString());
        System.setProperty("webdriver.http.factory", "jdk-http-client");
        System.out.println("chromedriver: " + cd);

        ChromeOptions opts = new ChromeOptions();
        opts.addArguments("--disable-blink-features=AutomationControlled", "--no-sandbox", "--remote-allow-origins=*");
        ChromeDriver driver = new ChromeDriver(opts);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));

        // Load test page
        String url = Paths.get("tools/test-recorder.html").toAbsolutePath().toUri().toString();
        driver.get(url);
        System.out.println("Page: " + url);
        Thread.sleep(1000);

        // Inject recording script
        JavascriptExecutor js = driver;
        js.executeScript("""
            (function(){
                if(window.__quickClickRecording)return;
                window.__quickClickRecording=true;
                window.__quickClickQueue=[];
                function captureElement(el,extra){
                    var a={};
                    if(el&&el.attributes)for(var i=0;i<el.attributes.length;i++)a[el.attributes[i].name]=el.attributes[i].value;
                    var info={
                        tag:(el&&el.tagName)?el.tagName.toLowerCase():'',
                        id:(el&&el.id)||'',
                        className:(el&&typeof el.className==='string')?el.className:'',
                        attributes:a,
                        pageUrl:window.location.href,
                        timestamp:Date.now()
                    };
                    if(extra)Object.assign(info,extra);
                    window.__quickClickQueue.push(JSON.stringify(info));
                    console.log('[QuickClick] captured:', info.tag, info.id);
                }
                document.addEventListener('click',function(e){
                    if(!window.__quickClickRecording)return;
                    console.log('[QuickClick] click captured:', e.target.tagName, e.target.id);
                    captureElement(e.target);
                    // 不拦截：按钮/链接可以正常跳转
                },true);
            })();
        """);
        System.out.println("[1] JS injected");

        // Check initial state
        Object q1 = js.executeScript("return JSON.stringify(window.__quickClickQueue)");
        System.out.println("[2] Initial queue: " + q1);
        System.out.println("[2] recording flag: " + js.executeScript("return window.__quickClickRecording"));

        // Click button via Selenium
        WebElement btn = driver.findElement(By.id("btn1"));
        btn.click();
        Thread.sleep(500);

        // Check queue
        Object q2 = js.executeScript(
            "var q=window.__quickClickQueue; return (q&&q.length>0)?JSON.stringify(q):'EMPTY'");
        System.out.println("[3] Queue after click: " + q2);
        System.out.println("[3] Queue length: " + js.executeScript("return window.__quickClickQueue?window.__quickClickQueue.length:-1"));

        // Poll like RecorderEngine does
        Object poll = js.executeScript(
            "var q=window.__quickClickQueue; return (q&&q.length>0)?q.shift():null;");
        System.out.println("[4] Poll result type: " + (poll==null?"null":poll.getClass().getName()));
        System.out.println("[4] Poll result: " + poll);

        driver.quit();
        System.out.println("TEST DONE");
    }
}
