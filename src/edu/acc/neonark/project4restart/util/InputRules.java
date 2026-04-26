package edu.acc.neonark.project4restart.util;

// ============================================================
// Utility  : InputRules.java
// Description: Centralizes reusable validation rules for menu
//              input so formatting, positivity, email checks,
//              and date-order rules stay consistent across flows.
// Author   : Nasim Bayati
// Date     : 2026-04-21
// ============================================================

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public final class InputRules {
    private InputRules() {
    }

    // --------------------------------------------------------
    // VALIDATION: Parse and require a positive id value
    // --------------------------------------------------------
    public static long requirePositiveId(String raw, String fieldName) {
        try {
            long id = Long.parseLong(raw.trim());
            if (id <= 0) {
                throw new IllegalArgumentException(fieldName + " must be positive.");
            }
            return id;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(fieldName + " must be a whole number.");
        }
    }

    // --------------------------------------------------------
    // VALIDATION: Require non-blank text input
    // --------------------------------------------------------
    public static void requireText(String fieldName, String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " is required.");
        }
    }

    // --------------------------------------------------------
    // VALIDATION: Require a date with optional blank support
    // --------------------------------------------------------
    public static void requireDate(String fieldName, String value, boolean required) {
        if (value == null || value.trim().isEmpty()) {
            if (required) {
                throw new IllegalArgumentException(fieldName + " is required and must match YYYY-MM-DD.");
            }
            return;
        }
        try {
            LocalDate.parse(value.trim());
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException(fieldName + " must match YYYY-MM-DD.");
        }
    }

    // --------------------------------------------------------
    // VALIDATION: Enforce chronological start/end dates
    // --------------------------------------------------------
    public static void requireDateOrder(String startFieldName, String startDate, String endFieldName, String endDate) {
        if (endDate == null || endDate.trim().isEmpty()) {
            return;
        }
        LocalDate start = LocalDate.parse(startDate.trim());
        LocalDate end = LocalDate.parse(endDate.trim());
        if (end.isBefore(start)) {
            throw new IllegalArgumentException(endFieldName + " cannot be earlier than " + startFieldName + ".");
        }
    }

    // --------------------------------------------------------
    // VALIDATION: Apply lightweight email structure rules
    // --------------------------------------------------------
    public static void requireEmail(String email) {
        requireText("email", email);
        String trimmed = email.trim();
        int atIndex = trimmed.indexOf('@');
        int dotIndex = trimmed.lastIndexOf('.');
        if (atIndex <= 0 || dotIndex <= atIndex + 1 || dotIndex >= trimmed.length() - 1) {
            throw new IllegalArgumentException("email must include an address, an @ symbol, and a domain.");
        }
    }
}
