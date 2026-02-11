package com.itk.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class CardUtil {

    private static final String MASK = "**** **** **** ";

    /**
     * Возвращает последние 4 цифры номера карты.
     */
    public static String getLast4(String pan) {
        if (pan == null || pan.length() < 4) {
            return "0000";
        }
        return pan.substring(pan.length() - 4);
    }

    /**
     * Маскирует номер карты для безопасного отображения клиенту.
     */
    public static String maskCardNumber(String pan) {
        if (pan == null || pan.length() < 4) {
            return "**** **** **** ****";
        }
        return MASK + getLast4(pan);
    }

    /**
     * Возвращает SHA-256 хэш номера карты для проверки уникальности.
     */
    public static String hashPan(String pan) {
        if (pan == null) {
            throw new IllegalArgumentException("PAN не может быть null");
        }
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(pan.getBytes(StandardCharsets.UTF_8));

            StringBuilder hex = new StringBuilder();
            for (byte b : hashBytes) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 алгоритм не найден", e);
        }
    }
}
