package edu.acc.neonark.project4restart.domain;

// ============================================================
// Enum     : Role.java
// Description: Defines allowed Warden role lookup values reused
//              by prompts, CSV display, and simulated request
//              payloads in the Project 4 client.
// Author   : Nasim Bayati
// Date     : 2026-04-21
// ============================================================

public enum Role {
    ADMIN(1, "Admin"),
    FIELD(2, "Field"),
    RIFT(3, "Rift"),
    TRAINER(4, "Trainer"),
    ASTRAL(5, "Astral");

    private final int dbId;
    private final String displayName;

    Role(int dbId, String displayName) {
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
    // LOOKUP: Resolve a role from the database id
    // --------------------------------------------------------
    public static Role fromDbId(int dbId) {
        for (Role value : values()) {
            if (value.dbId == dbId) {
                return value;
            }
        }
        return null;
    }

    // --------------------------------------------------------
    // LOOKUP: Resolve a role from menu input or aliases
    // --------------------------------------------------------
    public static Role fromInput(String raw) {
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
        for (Role value : values()) {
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
        Role[] values = values();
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
