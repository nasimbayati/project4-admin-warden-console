package edu.acc.neonark.project4restart.domain;

// ============================================================
// Enum     : CertificationStatus.java
// Description: Defines allowed certification status lookup
//              values for prompts, CSV output, and simulated
//              certification request payloads.
// Author   : Nasim Bayati
// Date     : 2026-04-21
// ============================================================

public enum CertificationStatus {
    ACTIVE("Active"),
    EXPIRED("Expired"),
    REVOKED("Revoked");

    private final String displayName;

    CertificationStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    // --------------------------------------------------------
    // LOOKUP: Resolve a status from a CSV display name
    // --------------------------------------------------------
    public static CertificationStatus fromDisplayName(String value) {
        for (CertificationStatus status : values()) {
            if (status.displayName.equalsIgnoreCase(value)) {
                return status;
            }
        }
        return null;
    }

    // --------------------------------------------------------
    // LOOKUP: Resolve a status from menu input or aliases
    // --------------------------------------------------------
    public static CertificationStatus fromInput(String raw) {
        if (raw == null) {
            return null;
        }
        String normalized = normalize(raw);
        if (normalized.isEmpty()) {
            return null;
        }
        CertificationStatus[] values = values();
        for (int i = 0; i < values.length; i++) {
            if (String.valueOf(i + 1).equals(normalized)
                    || normalize(values[i].displayName).equals(normalized)
                    || normalize(values[i].name()).equals(normalized)) {
                return values[i];
            }
        }
        return null;
    }

    // --------------------------------------------------------
    // LOOKUP: Return the menu-friendly options legend
    // --------------------------------------------------------
    public static String optionsText() {
        StringBuilder builder = new StringBuilder();
        CertificationStatus[] values = values();
        for (int i = 0; i < values.length; i++) {
            if (i > 0) {
                builder.append(", ");
            }
            builder.append(i + 1).append("=").append(values[i].displayName);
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
