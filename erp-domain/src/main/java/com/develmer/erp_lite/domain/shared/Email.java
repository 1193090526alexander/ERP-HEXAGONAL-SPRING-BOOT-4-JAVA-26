package com.develmer.erp_lite.domain.shared;

import java.util.regex.Pattern;

/**
 * Email address used for notifications.
 */
public record Email(String value) {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    public Email {
        if (value == null) {
            throw new IllegalArgumentException("Email must not be null");
        }
        value = value.strip();
        if (!EMAIL_PATTERN.matcher(value).matches()) {
            throw new IllegalArgumentException("Invalid email address: " + value);
        }
    }

    public static Email of(String value) {
        return new Email(value);
    }
}
