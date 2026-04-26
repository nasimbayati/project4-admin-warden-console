package edu.acc.neonark.project4restart.domain;

// ============================================================
// Model    : WardenRecord.java
// Description: Represents one Warden row loaded from the
//              read-only CSV snapshot for display, filtering,
//              duplicate checks, and simulated update flows.
// Author   : Nasim Bayati
// Date     : 2026-04-21
// ============================================================

public class WardenRecord {
    private final long wardenId;
    private final String firstName;
    private final String lastName;
    private final int identifierTypeId;
    private final String identifierValue;
    private final String email;
    private final int roleId;
    private final int employmentStatusId;
    private final int clearanceLevelId;
    private final String startDate;
    private final String endDate;
    private final String createdAt;
    private final String updatedAt;

    // --------------------------------------------------------
    // Constructor: Store one Warden snapshot row
    // --------------------------------------------------------
    public WardenRecord(long wardenId,
                        String firstName,
                        String lastName,
                        int identifierTypeId,
                        String identifierValue,
                        String email,
                        int roleId,
                        int employmentStatusId,
                        int clearanceLevelId,
                        String startDate,
                        String endDate,
                        String createdAt,
                        String updatedAt) {
        this.wardenId = wardenId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.identifierTypeId = identifierTypeId;
        this.identifierValue = identifierValue;
        this.email = email;
        this.roleId = roleId;
        this.employmentStatusId = employmentStatusId;
        this.clearanceLevelId = clearanceLevelId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public long getWardenId() {
        return wardenId;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public int getIdentifierTypeId() {
        return identifierTypeId;
    }

    public String getIdentifierValue() {
        return identifierValue;
    }

    public String getEmail() {
        return email;
    }

    public int getRoleId() {
        return roleId;
    }

    public int getEmploymentStatusId() {
        return employmentStatusId;
    }

    public int getClearanceLevelId() {
        return clearanceLevelId;
    }

    public String getStartDate() {
        return startDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    // --------------------------------------------------------
    // TABLE OUTPUT: Convert the record into printable columns
    // --------------------------------------------------------
    public String[] toTableRow() {
        return new String[]{
                String.valueOf(wardenId),
                firstName,
                safe(lastName),
                String.valueOf(identifierTypeId),
                identifierValue,
                email,
                String.valueOf(roleId),
                String.valueOf(employmentStatusId),
                String.valueOf(clearanceLevelId),
                startDate,
                safe(endDate),
                createdAt,
                updatedAt
        };
    }

    public String[] toIdentityAccessRow() {
        return new String[]{
                String.valueOf(wardenId),
                firstName,
                safe(lastName),
                String.valueOf(identifierTypeId),
                identifierValue,
                email
        };
    }

    public String[] toAssignmentHistoryRow() {
        return new String[]{
                String.valueOf(wardenId),
                String.valueOf(roleId),
                String.valueOf(employmentStatusId),
                String.valueOf(clearanceLevelId),
                startDate,
                safe(endDate),
                createdAt,
                updatedAt
        };
    }

    // --------------------------------------------------------
    // TABLE OUTPUT: Return headers matching the CSV/database
    // --------------------------------------------------------
    public static String[] headers() {
        return new String[]{
                "warden_id",
                "first_name",
                "last_name",
                "identifier_type_id",
                "identifier_value",
                "email",
                "role_id",
                "employment_status_id",
                "clearance_level_id",
                "start_date",
                "end_date",
                "created_at",
                "updated_at"
        };
    }

    public static String[] identityAccessHeaders() {
        return new String[]{
                "warden_id",
                "first_name",
                "last_name",
                "identifier_type_id",
                "identifier_value",
                "email"
        };
    }

    public static String[] assignmentHistoryHeaders() {
        return new String[]{
                "warden_id",
                "role_id",
                "employment_status_id",
                "clearance_level_id",
                "start_date",
                "end_date",
                "created_at",
                "updated_at"
        };
    }

    // --------------------------------------------------------
    // DISPLAY: Return a human-readable Warden name
    // --------------------------------------------------------
    public String getDisplayName() {
        if (lastName == null || lastName.trim().isEmpty()) {
            return firstName;
        }
        return firstName + " " + lastName;
    }

    // --------------------------------------------------------
    // PRIVATE HELPER: Avoid printing null string values
    // --------------------------------------------------------
    private String safe(String value) {
        return value == null ? "" : value;
    }
}
