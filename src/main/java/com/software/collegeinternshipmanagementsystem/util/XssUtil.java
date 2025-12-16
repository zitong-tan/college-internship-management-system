package com.software.collegeinternshipmanagementsystem.util;

import org.springframework.web.util.HtmlUtils;

/**
 * XSS 防护工具类
 * 用于过滤和转义用户输入，防止跨站脚本攻击
 */
public class XssUtil {

    /**
     * 转义 HTML 特殊字符
     * 将 <, >, &, ", ' 等字符转义为 HTML 实体
     * 
     * @param input 原始输入
     * @return 转义后的字符串
     */
    public static String escapeHtml(String input) {
        if (input == null || input.isEmpty()) {
            return input;
        }
        return HtmlUtils.htmlEscape(input);
    }

    /**
     * 清理 HTML 标签
     * 移除所有 HTML 标签，只保留纯文本
     * 
     * @param input 原始输入
     * @return 清理后的字符串
     */
    public static String stripHtml(String input) {
        if (input == null || input.isEmpty()) {
            return input;
        }
        // 移除所有 HTML 标签
        return input.replaceAll("<[^>]*>", "");
    }

    /**
     * 清理 SQL 特殊字符
     * 防止 SQL 注入（注意：主要防护还是依赖 MyBatis 的参数化查询）
     * 
     * @param input 原始输入
     * @return 清理后的字符串
     */
    public static String cleanSqlInput(String input) {
        if (input == null || input.isEmpty()) {
            return input;
        }
        // 移除常见的 SQL 注入字符
        return input.replaceAll("['\"\\\\;]", "");
    }

    /**
     * 清理脚本标签
     * 移除 <script> 标签及其内容
     * 
     * @param input 原始输入
     * @return 清理后的字符串
     */
    public static String stripScript(String input) {
        if (input == null || input.isEmpty()) {
            return input;
        }
        // 移除 script 标签（不区分大小写）
        return input.replaceAll("(?i)<script[^>]*>.*?</script>", "");
    }

    /**
     * 综合清理
     * 同时进行 HTML 转义和脚本清理
     * 
     * @param input 原始输入
     * @return 清理后的字符串
     */
    public static String clean(String input) {
        if (input == null || input.isEmpty()) {
            return input;
        }
        // 先移除脚本标签
        String cleaned = stripScript(input);
        // 再转义 HTML 特殊字符
        return escapeHtml(cleaned);
    }

    /**
     * 验证输入是否包含危险字符
     * 
     * @param input 原始输入
     * @return true 如果包含危险字符
     */
    public static boolean containsDangerousChars(String input) {
        if (input == null || input.isEmpty()) {
            return false;
        }
        // 检查是否包含常见的 XSS 攻击模式
        String[] dangerousPatterns = {
            "<script", "javascript:", "onerror=", "onload=", 
            "onclick=", "onmouseover=", "<iframe", "eval\\("
        };
        
        String lowerInput = input.toLowerCase();
        for (String pattern : dangerousPatterns) {
            if (lowerInput.contains(pattern)) {
                return true;
            }
        }
        return false;
    }
}
