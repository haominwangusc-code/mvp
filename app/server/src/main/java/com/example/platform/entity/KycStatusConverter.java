package com.example.platform.entity;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class KycStatusConverter implements AttributeConverter<User.KycStatus, String> {

    @Override
    public String convertToDatabaseColumn(User.KycStatus kycStatus) {
        if (kycStatus == null) {
            return null;
        }
        return kycStatus.getValue();
    }

    @Override
    public User.KycStatus convertToEntityAttribute(String dbData) {
        if (dbData == null) {
            return null;
        }
        return User.KycStatus.fromValue(dbData);
    }
}