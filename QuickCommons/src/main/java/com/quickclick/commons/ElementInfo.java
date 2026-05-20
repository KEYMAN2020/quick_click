package com.quickclick.commons;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 元素信息数据模型 —— 记录页面元素的完整定位信息。
 * 由录制器（QuickClick）点击时捕获，供执行器（QuickRunner）回放时使用。
 */
public class ElementInfo {

    @JsonProperty("tag")
    private String tagName;            // 标签名：button, input, a, div …

    @JsonProperty("id")
    private String elementId;          // HTML id 属性

    @JsonProperty("className")
    private String className;          // HTML class 属性（原始字符串）

    @JsonProperty("cssSelector")
    private String cssSelector;        // 最优 CSS 选择器

    @JsonProperty("xpath")
    private String xpath;              // 唯一 XPath

    @JsonProperty("text")
    private String text;               // 元素可见文本（截断 200 字）

    @JsonProperty("attributes")
    private Map<String, String> attributes;  // 所有 HTML 属性（data-*, href, onclick …）

    @JsonProperty("pageUrl")
    private String pageUrl;            // 捕获时所在页面 URL

    @JsonProperty("timestamp")
    private long timestamp;            // 捕获时间戳（毫秒）

    public ElementInfo() {
    }

    // ── Getters / Setters ──

    public String getTagName() { return tagName; }
    public void setTagName(String tagName) { this.tagName = tagName; }

    public String getElementId() { return elementId; }
    public void setElementId(String elementId) { this.elementId = elementId; }

    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }

    public String getCssSelector() { return cssSelector; }
    public void setCssSelector(String cssSelector) { this.cssSelector = cssSelector; }

    public String getXpath() { return xpath; }
    public void setXpath(String xpath) { this.xpath = xpath; }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public Map<String, String> getAttributes() { return attributes; }
    public void setAttributes(Map<String, String> attributes) { this.attributes = attributes; }

    public String getPageUrl() { return pageUrl; }
    public void setPageUrl(String pageUrl) { this.pageUrl = pageUrl; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    /**
     * 用于日志/UI 展示的简短描述。
     */
    public String toShortString() {
        StringBuilder sb = new StringBuilder();
        sb.append("<").append(tagName);
        if (elementId != null && !elementId.isEmpty()) sb.append(" #").append(elementId);
        if (className != null && !className.isEmpty()) sb.append(" .").append(className);
        sb.append(">");
        if (text != null && !text.isEmpty()) {
            String shortText = text.length() > 30 ? text.substring(0, 30) + "…" : text;
            sb.append(" ").append(shortText);
        }
        return sb.toString();
    }
}
