package com.quickrunner.core;

import com.quickclick.commons.SkillPackage;
import com.quickclick.commons.Step;
import com.quickrunner.model.ExecutionReport;
import com.quickrunner.util.ScreenshotUtil;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.Select;

import java.nio.file.Path;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * 步骤执行引擎 —— 按技能包步骤顺序回放操作。
 */
public class PlayerEngine {

    private final boolean headless;
    private final long timeoutMs;
    private final int retryCount;
    private final Path outputDir;

    public PlayerEngine(boolean headless, long timeoutMs, int retryCount, Path outputDir) {
        this.headless = headless;
        this.timeoutMs = timeoutMs;
        this.retryCount = retryCount;
        this.outputDir = outputDir;
    }

    public ExecutionReport execute(SkillPackage pkg, String targetUrl,
                                    Map<String, String> params) throws Exception {
        ExecutionReport report = new ExecutionReport();
        report.setSkillName(pkg.getName());
        report.setStartUrl(targetUrl);
        report.setTotalSteps(pkg.getSteps().size());

        try (HeadlessBrowser hb = new HeadlessBrowser(headless)) {
            WebDriver driver = hb.getDriver();
            ElementFinder finder = new ElementFinder(driver, timeoutMs);

            System.out.println("导航到: " + targetUrl);
            driver.get(targetUrl);

            long t0 = System.currentTimeMillis();
            for (Step step : pkg.getSteps()) {
                ExecutionReport.StepResult sr = executeStep(driver, finder, step, params);
                report.addStepResult(sr);
                System.out.printf("  [%d/%d] %s %s%n",
                    step.getIndex(), pkg.getSteps().size(),
                    sr.isSuccess() ? "OK" : "FAIL",
                    sr.getDescription() != null ? sr.getDescription() : "");
            }
            report.markCompleted();
            report.setTotalDurationMs(System.currentTimeMillis() - t0);

            // 汇总
            int ok = 0, fail = 0;
            for (ExecutionReport.StepResult sr : report.getStepResults()) {
                if (sr.isSuccess()) ok++; else fail++;
            }
            report.setSuccessSteps(ok);
            report.setFailedSteps(fail);
            report.setStatus(fail == 0 ? "success" : "failed");
            report.setOutputDir(outputDir.toString());
        }
        return report;
    }

    private ExecutionReport.StepResult executeStep(WebDriver driver, ElementFinder finder,
                                                    Step step, Map<String, String> params) {
        ExecutionReport.StepResult sr = new ExecutionReport.StepResult();
        sr.setIndex(step.getIndex());
        sr.setType(step.getType() != null ? step.getType().name() : "unknown");
        sr.setDescription(step.getDescription());
        if (step.getSelector() != null) sr.setSelector(step.getSelector());
        if (step.getXpath() != null) sr.setXpath(step.getXpath());

        long start = System.currentTimeMillis();

        for (int attempt = 1; attempt <= retryCount + 1; attempt++) {
            try {
                switch (step.getType()) {
                    case navigate -> {
                        driver.get(resolveValue(step.getValue(), params));
                        sr.setStatus("success");
                    }
                    case click -> {
                        WebElement el = finder.waitClickable(step.getSelector(), step.getXpath());
                        el.click();
                        sr.setStatus("success");
                    }
                    case input -> {
                        WebElement el = finder.find(step.getSelector(), step.getXpath());
                        el.clear();
                        el.sendKeys(resolveValue(step.getValue(), params));
                        sr.setStatus("success");
                    }
                    case select -> {
                        WebElement el = finder.find(step.getSelector(), step.getXpath());
                        new Select(el).selectByVisibleText(resolveValue(step.getValue(), params));
                        sr.setStatus("success");
                    }
                    case wait -> {
                        Thread.sleep(step.getDuration() > 0 ? step.getDuration() : 1000);
                        sr.setStatus("success");
                    }
                    case scroll -> {
                        WebElement el = finder.find(step.getSelector(), step.getXpath());
                        ((JavascriptExecutor) driver).executeScript(
                            "arguments[0].scrollIntoView({behavior:'smooth',block:'center'});", el);
                        sr.setStatus("success");
                    }
                }
                break;
            } catch (Exception e) {
                sr.setError(e.getMessage());
                if (attempt <= retryCount) {
                    System.out.printf("    重试 %d/%d: %s%n", attempt, retryCount, e.getMessage());
                    try { Thread.sleep(1000); } catch (InterruptedException ignored) {}
                }
            }
        }

        sr.setDurationMs(System.currentTimeMillis() - start);

        // 失败截图
        if (!sr.isSuccess()) {
            try {
                String filename = String.format("step_%03d_fail.png", step.getIndex());
                Path screenPath = outputDir.resolve(filename);
                ScreenshotUtil.capture(driver, screenPath);
                sr.setScreenshotPath(screenPath.toString());
            } catch (Exception ignored) {}
        }
        return sr;
    }

    private String resolveValue(String value, Map<String, String> params) {
        if (value == null) return "";
        return Pattern.compile("\\{\\{(\\w+)\\}\\}")
            .matcher(value)
            .replaceAll(mr -> params.getOrDefault(mr.group(1), mr.group(0)));
    }
}
