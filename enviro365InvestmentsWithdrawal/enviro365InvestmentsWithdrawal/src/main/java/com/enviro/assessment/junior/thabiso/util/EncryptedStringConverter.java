package com.enviro.assessment.junior.thabiso.util;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * JPA AttributeConverter that automatically encrypts data
 * before saving to DB and decrypts after reading from DB.
 *
 * autoApply = false means we manually choose which fields
 * to encrypt using the @Convert annotation.
 */
@Converter
public class EncryptedStringConverter implements AttributeConverter<String, String> {

    // Spring injects this for us
    @Autowired
    private EncryptionUtil encryptionUtil;

    /**
     * Runs BEFORE saving to database — encrypts the value
     */
    @Override
    public String convertToDatabaseColumn(String attribute) {
        return encryptionUtil.encrypt(attribute);
    }

    /**
     * Runs AFTER reading from database — decrypts the value
     */
    @Override
    public String convertToEntityAttribute(String dbData) {
        return encryptionUtil.decrypt(dbData);
    }
}