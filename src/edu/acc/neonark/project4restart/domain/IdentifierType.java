package edu.acc.neonark.project4restart.domain;

// ============================================================
// Enum     : IdentifierType.java
// Description: Defines allowed identifier-type lookup values
//              reused by prompts, CSV display, duplicate checks,
//              and simulated request payloads.
// Author   : Nasim Bayati
// Date     : 2026-04-21
// ============================================================

public enum IdentifierType {
    BADGE(1, "Badge"),
    PASSPORT(2, "Passport"),
    VISA(3, "Visa");

    private final int dbId;
    private final String displayName;

    IdentifierType(int dbId, String displayName) {
        this.dbId = dbId;
        this.displayName = displayName;
    }

    public int getDbId() {
        return dbId;
    }

    public String getDisplayName() {
        return displayName;
    }

    // --------------------------------------------------------
    // LOOKUP: Resolve an identifier type from the database id
    // --------------------------------------------------------
    public static IdentifierType fromDbId(int dbId) {
        for (IdentifierType value : values()) {
            if (value.dbId == dbId) {
                return value;
            }
        }
        return null;
    }

    // --------------------------------------------------------
    // LOOKUP: Resolve an identifier type from input or aliases
    // --------------------------------------------------------
    public static IdentifierType fromInput(String raw) {
        if (raw == null) {
            return null;
        }
        String normalized = normalize(raw);
        if (normalized.isEmpty()) {
            return null;
        }
        try {
            return fromDbId(Integer.parseInt(normalized));
        } catch (NumberFormatException ignored) {
            // Fall through to name matching.
        }
        for (IdentifierType value : values()) {
            if (normalize(value.displayName).equals(normalized)
                    || normalize(value.name()).equals(normalized)) {
                return value;
            }
        }
        return null;
    }

    // --------------------------------------------------------
    // LOOKUP: Return the menu-friendly options legend
    // --------------------------------------------------------
    public static String optionsText() {
        StringBuilder builder = new StringBuilder();
        IdentifierType[] values = values();
        for (int i = 0; i < values.length; i++) {
            if (i > 0) {
                builder.append(", ");
            }
            builder.append(values[i].dbId).append("=").append(values[i].displayName);
        }
        return builder.toString();
    }

    @Override
    public String toString() {
        return displayName;
    }

    // --------------------------------------------------------
    // PRIVATE HELPER: Normalize text for tolerant matching
    // --------------------------------------------------------
    private static String normalize(String raw) {
        return raw.trim().replace("_", "").replace("-", "").replace(" ", "").toLowerCase();
    }
}
