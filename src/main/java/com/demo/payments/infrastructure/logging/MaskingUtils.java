package com.demo.payments.infrastructure.logging;

public final class MaskingUtils {

    private MaskingUtils() {}

    public static String mask(String input) {
        if (input == null) return null;
        // Replace sequences of 12+ digits (possible PAN) with masked
        String masked = input.replaceAll("\\b(\\d{4})\\d+(\\d{4})\\b", "$1****$2");
        // Replace any leftover credit-card-like numbers
        masked = masked.replaceAll("(?<!\\d)\\d{6,}(?!\\d)", "****");
        return masked;
    }
}
