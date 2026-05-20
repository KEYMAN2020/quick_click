package com.quickclick.commons;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 技能包数据模型 —— QuickClick 录制完成后导出的 JSON 文件格式。
 * 同时供 QuickRunner 加载并回放。
 */
public class SkillPackage {

    @JsonProperty("name")
    private String name;                     // 技能包名称

    @JsonProperty("description")
    private String description;              // 描述

    @JsonProperty("version")
    private String version = "1.0";          // 版本号

    @JsonProperty("startUrl")
    private String startUrl;                 // 起始页面 URL

    @JsonProperty("createdAt")
    private String createdAt;                // 创建时间（ISO 8601）

    @JsonProperty("steps")
    private List<Step> steps = new ArrayList<>();

    @JsonProperty("parameters")
    private Map<String, ParamDef> parameters = new LinkedHashMap<>();

    /**
     * 参数定义 —— 技能包声明的外部参数，执行时由 QuickRunner 注入。
     */
    public static class ParamDef {
        @JsonProperty("type")
        private String type = "string";       // string | number | boolean

        @JsonProperty("default")
        private String defaultValue;

        @JsonProperty("description")
        private String description;

        public ParamDef() {}
        public ParamDef(String type, String defaultValue, String description) {
            this.type = type;
            this.defaultValue = defaultValue;
            this.description = description;
        }

        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
        public String getDefaultValue() { return defaultValue; }
        public void setDefaultValue(String defaultValue) { this.defaultValue = defaultValue; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
    }

    private static final ObjectMapper MAPPER = new ObjectMapper()
            .enable(SerializationFeature.INDENT_OUTPUT);

    // ── Getters / Setters ──

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getVersion() { return version; }
    public void setVersion(String version) { this.version = version; }

    public String getStartUrl() { return startUrl; }
    public void setStartUrl(String startUrl) { this.startUrl = startUrl; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public List<Step> getSteps() { return steps; }
    public void setSteps(List<Step> steps) { this.steps = steps; }

    public Map<String, ParamDef> getParameters() { return parameters; }
    public void setParameters(Map<String, ParamDef> parameters) { this.parameters = parameters; }

    // ── 序列化 ──

    /** 将技能包序列化为 JSON 字符串。 */
    public String toJson() {
        try {
            return MAPPER.writeValueAsString(this);
        } catch (IOException e) {
            throw new RuntimeException("技能包序列化失败", e);
        }
    }

    /** 将技能包保存到文件。 */
    public void saveToFile(Path file) throws IOException {
        MAPPER.writeValue(file.toFile(), this);
    }

    /** 从文件加载技能包。 */
    public static SkillPackage loadFromFile(Path file) throws IOException {
        String json = Files.readString(file);
        return MAPPER.readValue(json, SkillPackage.class);
    }

    /** 从 JSON 字符串加载。 */
    public static SkillPackage fromJson(String json) throws IOException {
        return MAPPER.readValue(json, SkillPackage.class);
    }
}
