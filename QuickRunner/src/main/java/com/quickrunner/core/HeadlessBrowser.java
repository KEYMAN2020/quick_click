package com.quickrunner.core;

import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

/**
 * 无头 Chrome 浏览器管理 —— 后台静默执行。
 */
public class HeadlessBrowser implements AutoCloseable {

    private final ChromeDriver driver;
    private final boolean headless;

    static {
        // 与 QuickClick 保持一致，使用 JDK HttpClient 避免网络兼容问题
        System.setProperty("webdriver.http.factory", "jdk-http-client");

        // 自动查找 chromedriver：优先用环境变量，其次找多个可能位置
        String envPath = System.getenv("CHROMEDRIVER_PATH");
        if (envPath != null && !envPath.isEmpty()) {
            System.setProperty("webdriver.chrome.driver", envPath);
        } else {
            Path driverPath = findChromedriver();
            if (driverPath != null) {
                System.setProperty("webdriver.chrome.driver", driverPath.toString());
            }
        }
    }

    private static Path findChromedriver() {
        String exeName = System.getProperty("os.name","").toLowerCase().contains("win")
            ? "chromedriver.exe" : "chromedriver";

        Path[] candidates = {
            jarDir().resolve(exeName),
            Path.of("").toAbsolutePath().resolve("tools/chromedriver/" + exeName),
            Path.of("").toAbsolutePath().getParent().resolve("tools/chromedriver/" + exeName),
            Path.of(exeName),
        };

        for (Path p : candidates) {
            if (Files.exists(p)) return p.toAbsolutePath();
        }
        return null;
    }

    private static Path jarDir() {
        try {
            URL url = HeadlessBrowser.class.getProtectionDomain().getCodeSource().getLocation();
            if (url != null) {
                return Path.of(url.toURI()).getParent();
            }
        } catch (Exception ignored) {}
        return Path.of("").toAbsolutePath();
    }

    public HeadlessBrowser(boolean headless) {
        this.headless = headless;
        ChromeOptions options = new ChromeOptions();

        if (headless) {
            options.addArguments("--headless=new");
            options.addArguments("--window-size=1920,1080");
        }

        options.addArguments(
            "--disable-blink-features=AutomationControlled",
            "--disable-dev-shm-usage",
            "--no-sandbox",
            "--remote-allow-origins=*",
            "--disable-gpu"
        );
        options.setExperimentalOption("excludeSwitches", new String[]{"enable-automation"});
        options.setExperimentalOption("useAutomationExtension", false);

        Map<String, Object> prefs = new HashMap<>();
        prefs.put("credentials_enable_service", false);
        prefs.put("profile.password_manager_enabled", false);
        options.setExperimentalOption("prefs", prefs);

        driver = new ChromeDriver(options);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(60));
        driver.manage().timeouts().scriptTimeout(Duration.ofSeconds(30));
    }

    public ChromeDriver getDriver() { return driver; }
    public boolean isHeadless() { return headless; }

    @Override
    public void close() {
        try { driver.quit(); } catch (Exception ignored) {}
    }
}
