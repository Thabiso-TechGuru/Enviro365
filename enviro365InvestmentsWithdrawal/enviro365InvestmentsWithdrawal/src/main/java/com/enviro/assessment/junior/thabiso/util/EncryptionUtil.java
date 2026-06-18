package com.enviro.assessment.junior.thabiso.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

/**
 * Utility class for AES-256 encryption and decryption.
 * Used by JPA AttributeConverters to automatically encrypt
 * sensitive fields before saving and decrypt after retrieving.
 */
@Component
public class EncryptionUtil {

    private static final String ALGORITHM = "AES";

    // Injected from application.properties - must be exactly 32 chars
    @Value("${app.encryption.secret}")
    private String secretKey;

    /**
     * Encrypts plain text using AES-256.
     * Called automatically before data is saved to DB.
     */
    public String encrypt(String plainText) {
        if (plainText == null) return null;
        try {
            SecretKeySpec keySpec = new SecretKeySpec(secretKey.getBytes(), ALGORITHM);
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, keySpec);
            byte[] encrypted = cipher.doFinal(plainText.getBytes());
            return Base64.getEncoder().encodeToString(encrypted);
        } catch (Exception e) {
            throw new RuntimeException("Error encrypting data", e);
        }
    }

    /**
     * Decrypts encrypted text using AES-256.
     * Called automatically after data is retrieved from DB.
     */
    public String decrypt(String encryptedText) {
        if (encryptedText == null) return null;
        try {
            SecretKeySpec keySpec = new SecretKeySpec(secretKey.getBytes(), ALGORITHM);
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.DECRYPT_MODE, keySpec);
            byte[] decoded = Base64.getDecoder().decode(encryptedText);
            return new String(cipher.doFinal(decoded));
        } catch (Exception e) {
            throw new RuntimeException("Error decrypting data", e);
        }
    }
}