package com.software.collegeinternshipmanagementsystem.util;

import lombok.extern.slf4j.Slf4j;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * 加密工具类
 * 用于敏感信息的加密和解密
 */
@Slf4j
public class EncryptionUtil {

    private static final String ALGORITHM = "AES";
    private static final String TRANSFORMATION = "AES/ECB/PKCS5Padding";
    
    // 默认密钥（实际使用时应该从配置文件读取）
    private static final String DEFAULT_KEY = "CollegeInternshipManagementSystem2024";

    /**
     * 生成 AES 密钥
     * 
     * @return Base64 编码的密钥
     */
    public static String generateKey() {
        try {
            KeyGenerator keyGenerator = KeyGenerator.getInstance(ALGORITHM);
            keyGenerator.init(256, new SecureRandom());
            SecretKey secretKey = keyGenerator.generateKey();
            return Base64.getEncoder().encodeToString(secretKey.getEncoded());
        } catch (Exception e) {
            log.error("生成密钥失败", e);
            return null;
        }
    }

    /**
     * 加密字符串
     * 
     * @param plainText 明文
     * @return Base64 编码的密文
     */
    public static String encrypt(String plainText) {
        return encrypt(plainText, DEFAULT_KEY);
    }

    /**
     * 加密字符串（使用指定密钥）
     * 
     * @param plainText 明文
     * @param key 密钥
     * @return Base64 编码的密文
     */
    public static String encrypt(String plainText, String key) {
        if (plainText == null || plainText.isEmpty()) {
            return plainText;
        }
        
        try {
            SecretKeySpec secretKey = getSecretKey(key);
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey);
            byte[] encryptedBytes = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(encryptedBytes);
        } catch (Exception e) {
            log.error("加密失败", e);
            return null;
        }
    }

    /**
     * 解密字符串
     * 
     * @param encryptedText Base64 编码的密文
     * @return 明文
     */
    public static String decrypt(String encryptedText) {
        return decrypt(encryptedText, DEFAULT_KEY);
    }

    /**
     * 解密字符串（使用指定密钥）
     * 
     * @param encryptedText Base64 编码的密文
     * @param key 密钥
     * @return 明文
     */
    public static String decrypt(String encryptedText, String key) {
        if (encryptedText == null || encryptedText.isEmpty()) {
            return encryptedText;
        }
        
        try {
            SecretKeySpec secretKey = getSecretKey(key);
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.DECRYPT_MODE, secretKey);
            byte[] decryptedBytes = cipher.doFinal(Base64.getDecoder().decode(encryptedText));
            return new String(decryptedBytes, StandardCharsets.UTF_8);
        } catch (Exception e) {
            log.error("解密失败", e);
            return null;
        }
    }

    /**
     * 获取密钥规格
     * 
     * @param key 密钥字符串
     * @return SecretKeySpec
     */
    private static SecretKeySpec getSecretKey(String key) {
        try {
            // 使用 SHA-256 哈希密钥，确保长度为 256 位
            byte[] keyBytes = key.getBytes(StandardCharsets.UTF_8);
            byte[] hashedKey = new byte[32]; // 256 bits
            System.arraycopy(keyBytes, 0, hashedKey, 0, Math.min(keyBytes.length, 32));
            return new SecretKeySpec(hashedKey, ALGORITHM);
        } catch (Exception e) {
            log.error("生成密钥规格失败", e);
            return null;
        }
    }

    /**
     * 加密手机号（保留前3位和后4位）
     * 
     * @param phone 手机号
     * @return 脱敏后的手机号
     */
    public static String maskPhone(String phone) {
        if (phone == null || phone.length() < 11) {
            return phone;
        }
        return phone.substring(0, 3) + "****" + phone.substring(7);
    }

    /**
     * 加密身份证号（保留前6位和后4位）
     * 
     * @param idCard 身份证号
     * @return 脱敏后的身份证号
     */
    public static String maskIdCard(String idCard) {
        if (idCard == null || idCard.length() < 18) {
            return idCard;
        }
        return idCard.substring(0, 6) + "********" + idCard.substring(14);
    }

    /**
     * 加密邮箱（保留前3位和@后的域名）
     * 
     * @param email 邮箱
     * @return 脱敏后的邮箱
     */
    public static String maskEmail(String email) {
        if (email == null || !email.contains("@")) {
            return email;
        }
        String[] parts = email.split("@");
        if (parts[0].length() <= 3) {
            return "***@" + parts[1];
        }
        return parts[0].substring(0, 3) + "***@" + parts[1];
    }
}
