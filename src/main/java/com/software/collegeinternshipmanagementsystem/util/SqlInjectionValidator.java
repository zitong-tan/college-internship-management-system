package com.software.collegeinternshipmanagementsystem.util;

import lombok.extern.slf4j.Slf4j;

import java.util.regex.Pattern;

/**
 * SQL 注入验证工具类
 * 用于检测和防止 SQL 注入攻击
 * 
 * 注意：主要防护依赖 MyBatis 的参数化查询（PreparedStatement）
 * 此工具类作为额外的防护层
 */
@Slf4j
public class SqlInjectionValidator {

    // SQL 注入关键字模式（不区分大小写）
    private static final Pattern SQL_INJECTION_PATTERN = Pattern.compile(
        "(?i)(\\b(SELECT|INSERT|UPDATE|DELETE|DROP|CREATE|ALTER|EXEC|EXECUTE|UNION|DECLARE|CAST|SCRIPT)\\b)" +
        "|(--)|(/\\*)|" +
        "(;\\s*(SELECT|INSERT|UPDATE|DELETE|DROP|CREATE|ALTER))" +
        "|(\\bOR\\b.*=.*)" +
        "|(\\bAND\\b.*=.*)" +
        "|(\\b1\\s*=\\s*1\\b)" +
        "|(\\b1\\s*=\\s*'1'\\b)" +
        "|(\\bOR\\b.*\\bLIKE\\b)" +
        "|(\\bEXEC\\s*\\()" +
        "|(\\bEXECUTE\\s*\\()"
    );

    // 危险字符模式
    private static final Pattern DANGEROUS_CHARS_PATTERN = Pattern.compile(
        "[';\"\\\\]"
    );

    /**
     * 验证字符串是否包含 SQL 注入风险
     * 
     * @param input 输入字符串
     * @return true 如果包含 SQL 注入风险
     */
    public static boolean containsSqlInjection(String input) {
        if (input == null || input.isEmpty()) {
            return false;
        }

        // 检查 SQL 关键字模式
        if (SQL_INJECTION_PATTERN.matcher(input).find()) {
            log.warn("检测到潜在的 SQL 注入攻击: {}", input);
            return true;
        }

        return false;
    }

    /**
     * 验证字符串是否包含危险字符
     * 
     * @param input 输入字符串
     * @return true 如果包含危险字符
     */
    public static boolean containsDangerousChars(String input) {
        if (input == null || input.isEmpty()) {
            return false;
        }

        return DANGEROUS_CHARS_PATTERN.matcher(input).find();
    }

    /**
     * 清理 SQL 注入风险字符
     * 注意：这只是辅助防护，不应该替代参数化查询
     * 
     * @param input 输入字符串
     * @return 清理后的字符串
     */
    public static String cleanSqlInjection(String input) {
        if (input == null || input.isEmpty()) {
            return input;
        }

        // 移除单引号、双引号、反斜杠、分号
        String cleaned = input.replaceAll("[';\"\\\\]", "");
        
        // 移除 SQL 注释符号
        cleaned = cleaned.replaceAll("--", "");
        cleaned = cleaned.replaceAll("/\\*", "");
        cleaned = cleaned.replaceAll("\\*/", "");

        return cleaned;
    }

    /**
     * 验证排序字段是否安全
     * 只允许字母、数字、下划线和点号
     * 
     * @param orderBy 排序字段
     * @return true 如果安全
     */
    public static boolean isValidOrderBy(String orderBy) {
        if (orderBy == null || orderBy.isEmpty()) {
            return true;
        }

        // 只允许字母、数字、下划线、点号、逗号和空格
        return orderBy.matches("^[a-zA-Z0-9_., ]+$");
    }

    /**
     * 验证表名或字段名是否安全
     * 只允许字母、数字和下划线
     * 
     * @param name 表名或字段名
     * @return true 如果安全
     */
    public static boolean isValidIdentifier(String name) {
        if (name == null || name.isEmpty()) {
            return false;
        }

        // 只允许字母、数字和下划线，且不能以数字开头
        return name.matches("^[a-zA-Z_][a-zA-Z0-9_]*$");
    }

    /**
     * 转义 LIKE 查询中的特殊字符
     * 
     * @param input 输入字符串
     * @return 转义后的字符串
     */
    public static String escapeLike(String input) {
        if (input == null || input.isEmpty()) {
            return input;
        }

        // 转义 % 和 _ 字符
        return input.replace("\\", "\\\\")
                   .replace("%", "\\%")
                   .replace("_", "\\_");
    }
}
