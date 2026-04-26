package edu.acc.neonark.project4restart.domain;

// ============================================================
// Enum     : EmploymentStatus.java
// Description: Defines allowed Warden employment-status lookup
//              values reused by prompts, CSV display, and
//              simulated request payloads.
// Author   : Nasim Bayati
// Date     : 2026-04-21
// ============================================================

public enum EmploymentStatus {
    ACTIVE(1, "Active"),
    ON_LEAVE(2, "OnLeave"),
    TERMINATED(3, "Terminated");

    private final int dbId;
    private final String displayName;

    EmploymentStatus(int dbId, String displayName) {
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
    // LOOKUP: Resolve a status from the database id
    // --------------------------------------------------------
    public static EmploymentStatus fromDbId(int dbId) {
        for (EmploymentStatus value : values()) {
            if (value.dbId == dbId) {
                return value;
            }
        }
        return null;
    }

    // --------------------------------------------------------
    // LOOKUP: Resolve a status from menu input or aliases
    // --------------------------------------------------------
    public static EmploymentStatus fromInput(String raw) {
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
        for (EmploymentStatus value : values()) {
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
        EmploymentStatus[] values = values();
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
