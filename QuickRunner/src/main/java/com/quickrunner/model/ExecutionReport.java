package com.quickrunner.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * 执行报告 —— QuickRunner 执行结果的结构化 JSON 输出。
 */
public class ExecutionReport {

    private String skillName;
    private String startUrl;
    private int totalSteps;
    private String status;
    private String outputDir;
    private String errorSummary;
    private long totalDurationMs;
    private int successSteps;
    private int failedSteps;
    private String completedAt;
    private List<StepResult> stepResults = new ArrayList<>();

    public static class StepResult {
        private int index;
        private String type;
        private String description;
        private String selector;
        private String xpath;
        private String status;
        private long durationMs;
        private String error;
        private String screenshotPath;

        public void setIndex(int index) { this.index = index; }
        public int getIndex() { return index; }
        public int getStepIndex() { return index; }
        public void setStepIndex(int i) { this.index = i; }

        public void setType(String type) { this.type = type; }
        public String getType() { return type; }
        public String getStepType() { return type; }
        public void setStepType(String t) { this.type = t; }

        public void setDescription(String description) { this.description = description; }
        public String getDescription() { return description; }

        public void setSelector(String selector) { this.selector = selector; }
        public String getSelector() { return selector; }

        public void setXpath(String xpath) { this.xpath = xpath; }
        public String getXpath() { return xpath; }

        public void setStatus(String status) { this.status = status; }
        public String getStatus() { return status; }
        @JsonIgnore public boolean isSuccess() { return "success".equals(status); }
        public void setSuccess(boolean ok) { this.status = ok ? "success" : "failed"; }

        public void setDurationMs(long durationMs) { this.durationMs = durationMs; }
        public long getDurationMs() { return durationMs; }

        public void setError(String error) { this.error = error; }
        public String getError() { return error; }

        public void setScreenshotPath(String screenshotPath) { this.screenshotPath = screenshotPath; }
        public String getScreenshotPath() { return screenshotPath; }
        public void setScreenshot(String s) { this.screenshotPath = s; }
    }

    public String getSkillName() { return skillName; }
    public void setSkillName(String n) { this.skillName = n; }

    public String getStartUrl() { return startUrl; }
    public void setStartUrl(String u) { this.startUrl = u; }

    public int getTotalSteps() { return totalSteps; }
    public void setTotalSteps(int n) { this.totalSteps = n; }

    public String getStatus() { return status; }
    public void setStatus(String s) { this.status = s; }

    public String getOutputDir() { return outputDir; }
    public void setOutputDir(String d) { this.outputDir = d; }

    public String getErrorSummary() { return errorSummary; }
    public void setErrorSummary(String e) { this.errorSummary = e; }

    public long getTotalDurationMs() { return totalDurationMs; }
    public void setTotalDurationMs(long ms) { this.totalDurationMs = ms; }

    public int getSuccessSteps() { return successSteps; }
    public void setSuccessSteps(int n) { this.successSteps = n; }

    public int getFailedSteps() { return failedSteps; }
    public void setFailedSteps(int n) { this.failedSteps = n; }

    public String getCompletedAt() { return completedAt; }
    public void setCompletedAt(String t) { this.completedAt = t; }

    public List<StepResult> getStepResults() { return stepResults; }
    public void setStepResults(List<StepResult> l) { this.stepResults = l; }
    public void addStepResult(StepResult sr) { stepResults.add(sr); }

    @JsonIgnore public boolean isSuccess() { return "success".equals(status); }

    public void markCompleted() {
        this.completedAt = Instant.now().toString();
    }

    private static final ObjectMapper MAPPER = new ObjectMapper()
            .enable(SerializationFeature.INDENT_OUTPUT);

    public String toJson() {
        try { return MAPPER.writeValueAsString(this); }
        catch (Exception e) { return "{}"; }
    }
}
