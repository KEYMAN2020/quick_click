package com.quickclick.commons;

import java.util.ArrayList;
import java.util.List;

/**
 * 元素定位算法 —— 从 JS 端传来的元素信息生成最优 CSS 选择器和 XPath。
 *
 * 优先级策略：
 *   1. #id         → 最高优先级，ID 在页面上应唯一
 *   2. [data-xxx]  → data-testid / data-id 等自定义属性
 *   3. .class 组合  → 拼接多个 class 作为选择器
 *   4. 层级路径    → tag:nth-child 方式作为兜底
 */
public class ElementAnalyzer {

    /**
     * 生成最优 CSS 选择器。
     *
     * @param tagName   标签名（如 "button"）
     * @param elementId HTML id（可为空）
     * @param className HTML class（可为空）
     * @param attributes 全部属性 map（可从 JS 端传入）
     * @return 最优 CSS 选择器字符串
     */
    public static String buildCssSelector(String tagName, String elementId,
                                          String className,
                                          java.util.Map<String, String> attributes,
                                          String nthPath) {
        // 1. ID 选择器（最优先）
        if (elementId != null && !elementId.isBlank()) {
            return "#" + escapeCss(elementId);
        }

        // 2. data-* 属性选择器
        if (attributes != null) {
            for (var entry : attributes.entrySet()) {
                String key = entry.getKey();
                if (key.startsWith("data-") && !key.equals("data-")) {
                    String val = entry.getValue();
                    if (val != null && !val.isBlank() && val.length() < 80) {
                        return "[" + key + "=\"" + val.replace("\"", "\\\"") + "\"]";
                    }
                }
            }
        }

        // 3. class 组合选择器
        if (className != null && !className.isBlank()) {
            String[] classes = className.trim().split("\\s+");
            if (classes.length > 0 && !classes[0].isEmpty()) {
                // 取前 3 个 class
                StringBuilder sb = new StringBuilder(tagName != null ? tagName : "");
                for (int i = 0; i < Math.min(classes.length, 3); i++) {
                    if (!classes[i].isEmpty()) {
                        sb.append(".").append(escapeCss(classes[i]));
                    }
                }
                return sb.toString();
            }
        }

        // 4. 标签名选择器
        if (tagName != null && !tagName.isBlank()) {
            return tagName.toLowerCase();
        }

        // 5. nth-child 路径兜底
        if (nthPath != null && !nthPath.isEmpty()) {
            return nthPath;
        }

        return "*";
    }

    /**
     * 生成 XPath。
     *
     * @param tagName   标签名
     * @param elementId HTML id
     * @param className HTML class
     * @param text      元素文本内容（用于 text() 匹配）
     * @param nthPath   nth-child 路径
     * @return XPath 字符串
     */
    public static String buildXPath(String tagName, String elementId,
                                    String className, String text,
                                    String attributes, String nthPath) {
        // 1. ID 定位
        if (elementId != null && !elementId.isBlank()) {
            return "//*[@id='" + elementId + "']";
        }

        // 2. 文本定位（短文本且不含特殊字符）
        if (text != null && !text.isBlank() && text.length() < 60
                && !text.contains("'") && !text.contains("\"")) {
            String tag = (tagName != null && !tagName.isBlank()) ? tagName : "*";
            return "//" + tag + "[text()='" + text.trim() + "']";
        }

        // 3. class 定位
        if (className != null && !className.isBlank()) {
            String firstClass = className.trim().split("\\s+")[0];
            String tag = (tagName != null && !tagName.isBlank()) ? tagName : "*";
            return "//" + tag + "[contains(@class,'" + firstClass + "')]";
        }

        // 4. 层级路径兜底
        if (nthPath != null && !nthPath.isEmpty()) {
            return nthPath;
        }

        String tag = (tagName != null && !tagName.isBlank()) ? tagName : "*";
        return "//" + tag;
    }

    /**
     * 生成多个备选 CSS 选择器列表（从优先级高到低）。
     * QuickRunner 按顺序尝试，第一个匹配到的即使用。
     */
    public static List<String> buildCssSelectorCandidates(String tagName, String elementId,
                                                          String className,
                                                          java.util.Map<String, String> attributes,
                                                          String nthPath) {
        List<String> candidates = new ArrayList<>();

        // ID
        if (elementId != null && !elementId.isBlank()) {
            candidates.add("#" + escapeCss(elementId));
        }

        // data-testid
        if (attributes != null && attributes.containsKey("data-testid")) {
            candidates.add("[data-testid=\"" + attributes.get("data-testid") + "\"]");
        }

        // data-id
        if (attributes != null && attributes.containsKey("data-id")) {
            candidates.add("[data-id=\"" + attributes.get("data-id") + "\"]");
        }

        // tag + class
        if (className != null && !className.isBlank()) {
            String[] classes = className.trim().split("\\s+");
            if (classes.length > 0) {
                StringBuilder sb = new StringBuilder(tagName != null ? tagName : "");
                for (int i = 0; i < Math.min(classes.length, 2); i++) {
                    if (!classes[i].isEmpty()) {
                        sb.append(".").append(escapeCss(classes[i]));
                    }
                }
                candidates.add(sb.toString());
            }
        }

        // nth-child
        if (nthPath != null && !nthPath.isEmpty()) {
            candidates.add(nthPath);
        }

        return candidates;
    }

    /** 转义 CSS 选择器中的特殊字符。 */
    private static String escapeCss(String raw) {
        return raw.replace("\\", "\\\\")
                  .replace(":", "\\:")
                  .replace(".", "\\.")
                  .replace("#", "\\#")
                  .replace("[", "\\[")
                  .replace("]", "\\]");
    }
}
