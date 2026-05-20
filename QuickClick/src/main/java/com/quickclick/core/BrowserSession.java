package com.quickclick.core;

import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

/**
 * Chrome 浏览器生命周期管理 —— 启动有头 Chrome，注入反检测参数。
 */
public class BrowserSession implements AutoCloseable {

    private ChromeDriver driver;

    static {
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

        // 候选位置（按优先级）
        Path[] candidates = {
            jarDir().resolve(exeName),                                           // 1. exe/jar 同目录
            Path.of("").toAbsolutePath().resolve("tools/chromedriver/" + exeName), // 2. 项目根 tools/
            Path.of("").toAbsolutePath().getParent().resolve("tools/chromedriver/" + exeName), // 3. 上级
            Path.of(exeName),                                                    // 4. PATH
        };

        for (Path p : candidates) {
            if (Files.exists(p)) return p.toAbsolutePath();
        }
        return null;
    }

    private static Path jarDir() {
        try {
            URL url = BrowserSession.class.getProtectionDomain().getCodeSource().getLocation();
            if (url != null) {
                return Path.of(url.toURI()).getParent();
            }
        } catch (Exception ignored) {}
        return Path.of("").toAbsolutePath();
    }

    public ChromeDriver start() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments(
            "--disable-blink-features=AutomationControlled",
            "--disable-dev-shm-usage",
            "--no-sandbox",
            "--remote-allow-origins=*"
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
        return driver;
    }

    public ChromeDriver getDriver() { return driver; }
    public boolean isRunning() { return driver != null; }

    @Override
    public void close() {
        if (driver != null) {
            try { driver.quit(); } catch (Exception ignored) {}
            driver = null;
        }
    }
}
