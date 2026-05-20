package com.quickrunner.util;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * 截图工具 —— 对失败步骤自动截图保存。
 */
public class ScreenshotUtil {

    /** 截取页面保存到指定路径（兼容旧 API）。 */
    public static void capture(WebDriver driver, Path path) throws IOException {
        Files.createDirectories(path.getParent());
        if (driver instanceof TakesScreenshot ts) {
            byte[] bytes = ts.getScreenshotAs(OutputType.BYTES);
            Files.write(path, bytes);
        }
    }

    /** 截取页面到 outputDir/name.png。 */
    public static Path capture(WebDriver driver, Path outputDir, String name) throws IOException {
        Files.createDirectories(outputDir);
        Path file = outputDir.resolve(name + ".png");
        if (driver instanceof TakesScreenshot ts) {
            byte[] bytes = ts.getScreenshotAs(OutputType.BYTES);
            Files.write(file, bytes);
        }
        return file;
    }
}
