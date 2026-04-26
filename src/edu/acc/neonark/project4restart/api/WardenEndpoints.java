package edu.acc.neonark.project4restart.api;

// ============================================================
// Utility  : WardenEndpoints.java
// Description: Stores the simulated REST endpoint paths used by
//              the Project 4 client. Keeps endpoint composition
//              in one place so request builders stay cohesive.
// Author   : Nasim Bayati
// Date     : 2026-04-21
// ============================================================

public final class WardenEndpoints {
    public static final String WARDENS = "/api/wardens";
    public static final String CERTIFICATIONS = "/api/certifications";

    private WardenEndpoints() {
    }

    // --------------------------------------------------------
    // PATH HELPERS: Build endpoint strings for Warden actions
    // --------------------------------------------------------
    public static String wardenById(long wardenId) {
        return WARDENS + "/" + wardenId;
    }

    public static String wardenRole(long wardenId) {
        return wardenById(wardenId) + "/role";
    }

    public static String wardenStatus(long wardenId) {
        return wardenById(wardenId) + "/status";
    }

    public static String wardenClearanceLevel(long wardenId) {
        return wardenById(wardenId) + "/clearance-level";
    }

    public static String wardenStartDate(long wardenId) {
        return wardenById(wardenId) + "/start-date";
    }

    public static String wardenEndDate(long wardenId) {
        return wardenById(wardenId) + "/end-date";
    }

    public static String wardenEmail(long wardenId) {
        return wardenById(wardenId) + "/email";
    }

    public static String wardenCertifications(long wardenId) {
        return wardenById(wardenId) + "/certifications";
    }

    public static String certificationStatus(long certificationId) {
        return CERTIFICATIONS + "/" + certificationId + "/status";
    }

    public static String certificationById(long certificationId) {
        return CERTIFICATIONS + "/" + certificationId;
    }

    public static String wardenTermination(long wardenId) {
        return wardenById(wardenId) + "/termination";
    }
}
