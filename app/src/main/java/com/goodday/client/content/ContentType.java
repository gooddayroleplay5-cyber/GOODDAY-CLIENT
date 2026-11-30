package com.goodday.client.content;

public enum ContentType {
    SKIN,
    CLOTHING,
    VEHICLE,
    MAP,
    OTHER;

    public static ContentType fromString(String value) {
        if (value == null) return OTHER;

        try {
            return ContentType.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException exception) {
            return OTHER;
        }
    }
}
