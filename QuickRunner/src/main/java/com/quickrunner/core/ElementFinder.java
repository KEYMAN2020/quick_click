package com.quickrunner.core;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * 元素查找器 —— 基于 CSS/XPath 的显式等待定位。
 */
public class ElementFinder {

    private final WebDriver driver;
    private final long timeoutMs;

    public ElementFinder(WebDriver driver, long timeoutMs) {
        this.driver = driver;
        this.timeoutMs = timeoutMs;
    }

    /** 定位单个元素，优先 CSS 选择器，失败则尝试 XPath。 */
    public WebElement find(String cssSelector, String xpath) throws NoSuchElementException {
        Duration timeout = Duration.ofMillis(timeoutMs);
        WebDriverWait wait = new WebDriverWait(driver, timeout);

        if (cssSelector != null && !cssSelector.isBlank()) {
            try {
                return wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.cssSelector(cssSelector)));
            } catch (TimeoutException e) { /* fallback to xpath */ }
        }
        if (xpath != null && !xpath.isBlank()) {
            try {
                return wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.xpath(xpath)));
            } catch (TimeoutException e) {
                throw new NoSuchElementException(
                    "找不到元素: css=" + cssSelector + ", xpath=" + xpath);
            }
        }
        throw new NoSuchElementException("无有效的选择器");
    }

    /** 等待元素可点击。 */
    public WebElement waitClickable(String cssSelector, String xpath) throws NoSuchElementException {
        Duration timeout = Duration.ofMillis(timeoutMs);
        WebDriverWait wait = new WebDriverWait(driver, timeout);

        if (cssSelector != null && !cssSelector.isBlank()) {
            try {
                return wait.until(ExpectedConditions.elementToBeClickable(
                    By.cssSelector(cssSelector)));
            } catch (TimeoutException ignored) {}
        }
        if (xpath != null && !xpath.isBlank()) {
            return wait.until(ExpectedConditions.elementToBeClickable(By.xpath(xpath)));
        }
        throw new NoSuchElementException("无有效的选择器");
    }

    /** 等待页面加载完成。 */
    public void waitPageLoad() {
        try {
            new WebDriverWait(driver, Duration.ofMillis(timeoutMs))
                .until(d -> ((JavascriptExecutor) d)
                    .executeScript("return document.readyState").equals("complete"));
        } catch (TimeoutException ignored) {}
    }
}
