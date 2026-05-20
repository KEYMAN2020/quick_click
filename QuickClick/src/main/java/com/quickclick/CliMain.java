package com.quickclick;

import com.quickclick.core.BrowserSession;
import com.quickclick.core.RecorderEngine;
import com.quickclick.ui.MainWindow;
import javax.swing.*;

/**
 * QuickClick 主入口 —— 启动浏览器和图形界面。
 *
 * 用法：java -jar QuickClick.jar
 * 打包成 .exe 后直接双击运行。
 */
public class CliMain {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        UIManager.put("OptionPane.messageFont",
            new java.awt.Font("Microsoft YaHei", java.awt.Font.PLAIN, 13));
        UIManager.put("OptionPane.buttonFont",
            new java.awt.Font("Microsoft YaHei", java.awt.Font.PLAIN, 13));

        System.out.println("============================================");
        System.out.println("  QuickClick - Web 元素录制器 v1.0");
        System.out.println("============================================");

        // 启动 Chrome
        System.setProperty("webdriver.http.factory", "jdk-http-client");
        BrowserSession browser = new BrowserSession();
        browser.start();
        System.out.println("[OK] Chrome 浏览器已启动，请导航到目标页面后点击「开始录制」");

        // 导航到空白页
        browser.getDriver().get("about:blank");

        // 创建录制引擎
        RecorderEngine engine = new RecorderEngine(browser.getDriver());

        // 打开 GUI
        SwingUtilities.invokeLater(() -> {
            MainWindow window = new MainWindow(browser, engine);
            window.setVisible(true);
        });
    }
}
