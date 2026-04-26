package edu.acc.neonark.project4restart.domain;

// ============================================================
// Model    : CertificationRecord.java
// Description: Represents one certification row loaded from the
//              read-only CSV snapshot for Warden lookups and
//              table output in the console client.
// Author   : Nasim Bayati
// Date     : 2026-04-21
// ============================================================

public class CertificationRecord {
    private final long certificationId;
    private final long wardenId;
    private final String certificationName;
    private final String issueDate;
    private final String expirationDate;
    private final String certificationStatus;
    private final String notes;
    private final String createdAt;
    private final String updatedAt;

    // --------------------------------------------------------
    // Constructor: Store one certification snapshot row
    // --------------------------------------------------------
    public CertificationRecord(long certificationId,
                               long wardenId,
                               String certificationName,
                               String issueDate,
                               String expirationDate,
                               String certificationStatus,
                               String notes,
                               String createdAt,
                               String updatedAt) {
        this.certificationId = certificationId;
        this.wardenId = wardenId;
        this.certificationName = certificationName;
        this.issueDate = issueDate;
        this.expirationDate = expirationDate;
        this.certificationStatus = certificationStatus;
        this.notes = notes;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public long getCertificationId() {
        return certificationId;
    }

    public long getWardenId() {
        return wardenId;
    }

    // --------------------------------------------------------
    // TABLE OUTPUT: Convert the record into printable columns
    // --------------------------------------------------------
    public String[] toTableRow() {
        return new String[]{
                String.valueOf(certificationId),
                String.valueOf(wardenId),
                certificationName,
                safe(issueDate),
                safe(expirationDate),
                certificationStatus,
                safe(notes),
                createdAt,
                updatedAt
        };
    }

    // --------------------------------------------------------
    // TABLE OUTPUT: Return headers matching the CSV/database
    // --------------------------------------------------------
    public static String[] headers() {
        return new String[]{
                "certification_id",
                "warden_id",
                "certification_name",
                "issue_date",
                "expiration_date",
                "certification_status",
                "notes",
                "created_at",
                "updated_at"
        };
    }

    // --------------------------------------------------------
    // PRIVATE HELPER: Avoid printing null string values
    // --------------------------------------------------------
    private String safe(String value) {
        return value == null ? "" : value;
    }
}
