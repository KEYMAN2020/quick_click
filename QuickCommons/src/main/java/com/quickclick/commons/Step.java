package com.quickclick.commons;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.UUID;

/**
 * 操作步骤数据模型 —— 录制器产出的单步操作记录。
 * 每个 Step 对应一次用户操作（click / input / select / wait / scroll）。
 */
public class Step {

    @JsonProperty("id")
    private String id;                 // 唯一标识

    @JsonProperty("index")
    private int index;                 // 步骤序号（1-based）

    @JsonProperty("type")
    private StepType type;             // 操作类型

    @JsonProperty("selector")
    private String selector;           // 推荐用 CSS 选择器定位

    @JsonProperty("xpath")
    private String xpath;              // 备用 XPath

    @JsonProperty("value")
    private String value;              // 操作值（input 文本 / select 选项）

    @JsonProperty("variable")
    private boolean variable;          // 是否标记为外部变量（如 {{keyword}}）

    @JsonProperty("variableName")
    private String variableName;       // 变量名

    @JsonProperty("duration")
    private long duration;             // 等待时长（毫秒，仅 wait 类型）

    @JsonProperty("description")
    private String description;        // 人类可读描述

    @JsonProperty("element")
    private ElementInfo element;       // 捕获时的元素快照

    public enum StepType {
        click,
        input,
        select,
        wait,
        scroll,
        navigate   // 页面跳转（非录制产生，手动添加）
    }

    public Step() {
        this.id = UUID.randomUUID().toString().substring(0, 8);
    }

    // ── Getters / Setters ──

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public int getIndex() { return index; }
    public void setIndex(int index) { this.index = index; }

    public StepType getType() { return type; }
    public void setType(StepType type) { this.type = type; }

    public String getSelector() { return selector; }
    public void setSelector(String selector) { this.selector = selector; }

    public String getXpath() { return xpath; }
    public void setXpath(String xpath) { this.xpath = xpath; }

    public String getValue() { return value; }
    public void setValue(String value) { this.value = value; }

    public boolean isVariable() { return variable; }
    public void setVariable(boolean variable) { this.variable = variable; }

    public String getVariableName() { return variableName; }
    public void setVariableName(String variableName) { this.variableName = variableName; }

    public long getDuration() { return duration; }
    public void setDuration(long duration) { this.duration = duration; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public ElementInfo getElement() { return element; }
    public void setElement(ElementInfo element) { this.element = element; }

    public String toShortString() {
        StringBuilder sb = new StringBuilder();
        sb.append("[").append(index).append("] ").append(type);
        if (description != null && !description.isEmpty()) sb.append(" ").append(description);
        return sb.toString();
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("[").append(index).append("] ").append(type);
        if (variable) sb.append(" {{").append(variableName).append("}}");
        if (value != null && !value.isEmpty()) sb.append(" \"").append(value).append("\"");
        if (selector != null) sb.append(" → ").append(selector);
        return sb.toString();
    }
}
