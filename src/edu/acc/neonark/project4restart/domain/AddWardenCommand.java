package edu.acc.neonark.project4restart.domain;

// ============================================================
// Model    : AddWardenCommand.java
// Description: Captures the validated Add New Warden form data
//              before it is converted into a simulated request
//              payload for the backend boundary.
// Author   : Nasim Bayati
// Date     : 2026-04-21
// ============================================================

import java.util.LinkedHashMap;

public class AddWardenCommand {
    private final String firstName;
    private final String lastName;
    private final IdentifierType identifierType;
    private final String identifierValue;
    private final String email;
    private final Role role;
    private final EmploymentStatus employmentStatus;
    private final ClearanceLevel clearanceLevel;
    private final String startDate;
    private final String endDate;

    // --------------------------------------------------------
    // Constructor: Capture the add flow input values
    // --------------------------------------------------------
    public AddWardenCommand(String firstName,
                            String lastName,
                            IdentifierType identifierType,
                            String identifierValue,
                            String email,
                            Role role,
                            EmploymentStatus employmentStatus,
                            ClearanceLevel clearanceLevel,
                            String startDate,
                            String endDate) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.identifierType = identifierType;
        this.identifierValue = identifierValue;
        this.email = email;
        this.role = role;
        this.employmentStatus = employmentStatus;
        this.clearanceLevel = clearanceLevel;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public IdentifierType getIdentifierType() {
        return identifierType;
    }

    public String getIdentifierValue() {
        return identifierValue;
    }

    public String getEmail() {
        return email;
    }

    public Role getRole() {
        return role;
    }

    public EmploymentStatus getEmploymentStatus() {
        return employmentStatus;
    }

    public ClearanceLevel getClearanceLevel() {
        return clearanceLevel;
    }

    public String getStartDate() {
        return startDate;
    }

    public String getEndDate() {
        return endDate;
    }

    // --------------------------------------------------------
    // PAYLOAD: Convert the command into JSON-ready field values
    // --------------------------------------------------------
    public LinkedHashMap<String, Object> toPayload() {
        LinkedHashMap<String, Object> payload = new LinkedHashMap<String, Object>();
        payload.put("first_name", firstName);
        payload.put("last_name", emptyToNull(lastName));
        payload.put("identifier_type_id", identifierType.getDbId());
        payload.put("identifier_value", identifierValue);
        payload.put("email", email);
        payload.put("role_id", role.getDbId());
        payload.put("employment_status_id", employmentStatus.getDbId());
        payload.put("clearance_level_id", clearanceLevel.getDbId());
        payload.put("start_date", startDate);
        payload.put("end_date", emptyToNull(endDate));
        return payload;
    }

    // --------------------------------------------------------
    // PRIVATE HELPER: Convert blank optional values into null
    // --------------------------------------------------------
    private Object emptyToNull(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return value;
    }
}
