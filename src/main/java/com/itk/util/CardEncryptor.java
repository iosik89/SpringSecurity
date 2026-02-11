package com.itk.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.security.SecureRandom;
import java.util.Base64;

@Component
public class CardEncryptor {

    private static final String ALGORITHM = "AES/CBC/PKCS5Padding";
    private static final int IV_SIZE = 16;

    @Value("${encryption.key}")
    private String secretKey;

    public String encrypt(String plainText) {
        try {
            if (plainText == null) return null;

            SecretKeySpec keySpec = new SecretKeySpec(secretKey.getBytes(), "AES");

            byte[] iv = new byte[IV_SIZE];
            new SecureRandom().nextBytes(iv);
            IvParameterSpec ivSpec = new IvParameterSpec(iv);

            Cipher cipher = Cipher.getInstance(ALGORITHM);

            cipher.init(Cipher.ENCRYPT_MODE, keySpec, ivSpec);

            byte[] encryptedBytes = cipher.doFinal(plainText.getBytes());

            byte[] combined = ByteBuffer.allocate(iv.length + encryptedBytes.length)
                    .put(iv)
                    .put(encryptedBytes)
                    .array();

            return Base64.getEncoder().encodeToString(combined);
        } catch (Exception e) {
            throw new RuntimeException("Ошибка шифрования", e);
        }
    }

    public String decrypt(String combinedText) {
        try {
            if (combinedText == null) return null;

            SecretKeySpec keySpec = new SecretKeySpec(secretKey.getBytes(), "AES");
            byte[] combined = Base64.getDecoder().decode(combinedText);

            ByteBuffer bb = ByteBuffer.wrap(combined);
            byte[] iv = new byte[IV_SIZE];
            bb.get(iv);

            byte[] encryptedBytes = new byte[bb.remaining()];
            bb.get(encryptedBytes);

            Cipher cipher = Cipher.getInstance(ALGORITHM);

            cipher.init(Cipher.DECRYPT_MODE, keySpec, new IvParameterSpec(iv));

            return new String(cipher.doFinal(encryptedBytes));
        } catch (Exception e) {
            throw new RuntimeException("Ошибка расшифровки", e);
        }
    }
}
