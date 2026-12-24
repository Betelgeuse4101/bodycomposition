package com.example.bodycomposition.utils;

import java.util.regex.Pattern;

public final class MeasurementInput {
    private static final Pattern WHOLE_NUMBER = Pattern.compile("\\p{Nd}+");
    private static final Pattern DECIMAL_NUMBER = Pattern.compile("(?:[0-9]+(?:[.,][0-9]*)?|[.,][0-9]+)");

    private MeasurementInput() {
    }

    public static String name(CharSequence input) {
        String text = trimmed(input);
        if (text.isEmpty()) {
            throw new IllegalArgumentException("Name is required");
        }
        return text;
    }

    public static int age(CharSequence input) {
        String text = trimmed(input);
        if (!WHOLE_NUMBER.matcher(text).matches()) {
            throw new IllegalArgumentException("Age must be a positive whole number");
        }
        int value = Integer.parseInt(text);
        if (value <= 0) {
            throw new IllegalArgumentException("Age must be greater than zero");
        }
        return value;
    }

    public static double measurement(CharSequence input) {
        String text = trimmed(input);
        if (!DECIMAL_NUMBER.matcher(text).matches()) {
            throw new IllegalArgumentException("Measurement must be a positive decimal number");
        }
        double value = Double.parseDouble(text.replace(',', '.'));
        if (!Double.isFinite(value) || value <= 0) {
            throw new IllegalArgumentException("Measurement must be finite and greater than zero");
        }
        return value;
    }

    private static String trimmed(CharSequence input) {
        return input == null ? "" : input.toString().trim();
    }
}
