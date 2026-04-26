package edu.acc.neonark.project4restart.api;

// ============================================================
// Client   : SimulatedWardenApiClient.java
// Description: Builds the simulated client requests used by the
//              Project 4 CLI. Converts validated input into
//              endpoints, payloads, and result messages.
// Author   : Nasim Bayati
// Date     : 2026-04-21
// ============================================================

import edu.acc.neonark.project4restart.domain.AddWardenCommand;
import edu.acc.neonark.project4restart.domain.CertificationStatus;
import edu.acc.neonark.project4restart.domain.ClearanceLevel;
import edu.acc.neonark.project4restart.domain.EmploymentStatus;
import edu.acc.neonark.project4restart.domain.Role;
import edu.acc.neonark.project4restart.util.JsonFormatter;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

public class SimulatedWardenApiClient implements WardenRequestClient {
    // --------------------------------------------------------
    // CREATE: Simulate a POST request for a new Warden record
    // --------------------------------------------------------
    @Override
    public SimulatedRequest createWarden(AddWardenCommand command, long simulatedWardenId) {
        return new SimulatedRequest(
                "Add New Warden",
                list(
                        "first_name",
                        "last_name (optional)",
                        "identifier_type_id",
                        "identifier_value",
                        "email",
                        "role_id",
                        "employment_status_id",
                        "clearance_level_id",
                        "start_date",
                        "end_date (optional)"
                ),
                list(
                        "Required fields cannot be blank.",
                        "Dates must match YYYY-MM-DD.",
                        "email must remain unique.",
                        "identifier_type_id + identifier_value must remain unique.",
                        "end_date cannot be earlier than start_date."
                ),
                "POST",
                WardenEndpoints.WARDENS,
                "Create a new Warden record using the validated menu input.",
                JsonFormatter.pretty(command.toPayload()),
                "SUCCESS - Backend would create Warden " + simulatedWardenId + ". The CSV snapshot stays unchanged."
        );
    }

    // --------------------------------------------------------
    // UPDATE: Simulate a role update request
    // --------------------------------------------------------
    @Override
    public SimulatedRequest updateRole(long wardenId, Role newRole) {
        LinkedHashMap<String, Object> payload = new LinkedHashMap<String, Object>();
        payload.put("role_id", newRole.getDbId());
        return new SimulatedRequest(
                "Update Role",
                list("warden_id", "role_id"),
                list("warden_id must exist.", "role_id must match an allowed lookup value."),
                "PUT",
                WardenEndpoints.wardenRole(wardenId),
                "Update the Warden role using the selected lookup value.",
                JsonFormatter.pretty(payload),
                "SUCCESS (simulated) - Backend would update role_id for Warden " + wardenId + "."
        );
    }

    // --------------------------------------------------------
    // UPDATE: Simulate a clearance-level update request
    // --------------------------------------------------------
    @Override
    public SimulatedRequest updateClearanceLevel(long wardenId, ClearanceLevel level) {
        LinkedHashMap<String, Object> payload = new LinkedHashMap<String, Object>();
        payload.put("clearance_level_id", level.getDbId());
        return new SimulatedRequest(
                "Update Clearance Level",
                list("warden_id", "clearance_level_id"),
                list("warden_id must exist.", "clearance_level_id must match an allowed lookup value."),
                "PUT",
                WardenEndpoints.wardenClearanceLevel(wardenId),
                "Update the Warden clearance level only.",
                JsonFormatter.pretty(payload),
                "SUCCESS (simulated) - Backend would update clearance_level_id for Warden " + wardenId + "."
        );
    }

    // --------------------------------------------------------
    // UPDATE: Simulate an employment-status update request
    // --------------------------------------------------------
    @Override
    public SimulatedRequest updateEmploymentStatus(long wardenId, EmploymentStatus status) {
        LinkedHashMap<String, Object> payload = new LinkedHashMap<String, Object>();
        payload.put("employment_status_id", status.getDbId());
        return new SimulatedRequest(
                "Update Employment Status",
                list("warden_id", "employment_status_id"),
                list("warden_id must exist.", "employment_status_id must match an allowed lookup value."),
                "PUT",
                WardenEndpoints.wardenStatus(wardenId),
                "Update the Warden employment status.",
                JsonFormatter.pretty(payload),
                "SUCCESS (simulated) - Backend would update employment_status_id for Warden " + wardenId + "."
        );
    }

    // --------------------------------------------------------
    // UPDATE: Simulate a start-date update request
    // --------------------------------------------------------
    @Override
    public SimulatedRequest updateStartDate(long wardenId, String startDate) {
        LinkedHashMap<String, Object> payload = new LinkedHashMap<String, Object>();
        payload.put("start_date", startDate);
        return new SimulatedRequest(
                "Update Start Date",
                list("warden_id", "start_date"),
                list("warden_id must exist.", "start_date must match YYYY-MM-DD."),
                "PUT",
                WardenEndpoints.wardenStartDate(wardenId),
                "Update the Warden start_date.",
                JsonFormatter.pretty(payload),
                "SUCCESS (simulated) - Backend would update start_date for Warden " + wardenId + "."
        );
    }

    // --------------------------------------------------------
    // UPDATE: Simulate an end-date update request
    // --------------------------------------------------------
    @Override
    public SimulatedRequest updateEndDate(long wardenId, String endDate) {
        LinkedHashMap<String, Object> payload = new LinkedHashMap<String, Object>();
        payload.put("end_date", endDate);
        return new SimulatedRequest(
                "Update End Date",
                list("warden_id", "end_date"),
                list("warden_id must exist.", "end_date must match YYYY-MM-DD.", "end_date cannot be earlier than start_date."),
                "PUT",
                WardenEndpoints.wardenEndDate(wardenId),
                "Update the Warden end_date.",
                JsonFormatter.pretty(payload),
                "SUCCESS (simulated) - Backend would update end_date for Warden " + wardenId + "."
        );
    }

    // --------------------------------------------------------
    // UPDATE: Simulate an email update request
    // --------------------------------------------------------
    @Override
    public SimulatedRequest updateEmail(long wardenId, String email) {
        LinkedHashMap<String, Object> payload = new LinkedHashMap<String, Object>();
        payload.put("email", email);
        return new SimulatedRequest(
                "Update Email",
                list("warden_id", "email"),
                list("warden_id must exist.", "email must be syntactically valid.", "email must remain unique."),
                "PUT",
                WardenEndpoints.wardenEmail(wardenId),
                "Update the Warden email address.",
                JsonFormatter.pretty(payload),
                "SUCCESS (simulated) - Backend would update email for Warden " + wardenId + "."
        );
    }

    // --------------------------------------------------------
    // CREATE: Simulate adding a certification to a Warden
    // --------------------------------------------------------
    @Override
    public SimulatedRequest addCertification(long wardenId,
                                             String certificationName,
                                             String issueDate,
                                             String expirationDate,
                                             CertificationStatus status,
                                             String notes) {
        LinkedHashMap<String, Object> payload = new LinkedHashMap<String, Object>();
        payload.put("certification_name", certificationName);
        payload.put("issue_date", emptyToNull(issueDate));
        payload.put("expiration_date", emptyToNull(expirationDate));
        payload.put("certification_status", status.getDisplayName());
        payload.put("notes", emptyToNull(notes));
        return new SimulatedRequest(
                "Add Certification",
                list("warden_id", "certification_name", "issue_date (optional)", "expiration_date (optional)", "certification_status", "notes (optional)"),
                list("warden_id must exist.", "certification_name is required.", "Dates must match YYYY-MM-DD.", "expiration_date cannot be earlier than issue_date."),
                "POST",
                WardenEndpoints.wardenCertifications(wardenId),
                "Create a certification record for an existing Warden.",
                JsonFormatter.pretty(payload),
                "SUCCESS (simulated) - Backend would create the certification record for Warden " + wardenId + "."
        );
    }

    // --------------------------------------------------------
    // UPDATE: Simulate expiring a certification record
    // --------------------------------------------------------
    @Override
    public SimulatedRequest markCertificationExpired(long certificationId) {
        LinkedHashMap<String, Object> payload = new LinkedHashMap<String, Object>();
        payload.put("certification_status", CertificationStatus.EXPIRED.getDisplayName());
        return new SimulatedRequest(
                "Mark Certification Expired",
                list("certification_id"),
                list("certification_id must exist in the current certification snapshot."),
                "PUT",
                WardenEndpoints.certificationStatus(certificationId),
                "Update the certification status to Expired.",
                JsonFormatter.pretty(payload),
                "SUCCESS (simulated) - Backend would mark certification_id " + certificationId + " as Expired."
        );
    }

    // --------------------------------------------------------
    // DELETE: Simulate removing a certification record
    // --------------------------------------------------------
    @Override
    public SimulatedRequest removeCertification(long certificationId) {
        return new SimulatedRequest(
                "Remove Certification",
                list("certification_id"),
                list("certification_id must exist in the current certification snapshot."),
                "DELETE",
                WardenEndpoints.certificationById(certificationId),
                "Remove the certification record.",
                "{ }",
                "SUCCESS (simulated) - Backend would remove certification_id " + certificationId + "."
        );
    }

    // --------------------------------------------------------
    // UPDATE: Simulate deactivating a Warden record
    // --------------------------------------------------------
    @Override
    public SimulatedRequest deactivateWarden(long wardenId) {
        LinkedHashMap<String, Object> payload = new LinkedHashMap<String, Object>();
        payload.put("employment_status_id", EmploymentStatus.ON_LEAVE.getDbId());
        return new SimulatedRequest(
                "Deactivate Warden",
                list("warden_id"),
                list("warden_id must exist.", "employment_status_id will be set to the OnLeave lookup value."),
                "PUT",
                WardenEndpoints.wardenStatus(wardenId),
                "Deactivate a Warden by changing the employment status.",
                JsonFormatter.pretty(payload),
                "SUCCESS (simulated) - Backend would deactivate Warden " + wardenId + "."
        );
    }

    // --------------------------------------------------------
    // UPDATE: Simulate terminating a Warden record
    // --------------------------------------------------------
    @Override
    public SimulatedRequest terminateWarden(long wardenId, String endDate) {
        LinkedHashMap<String, Object> payload = new LinkedHashMap<String, Object>();
        payload.put("employment_status_id", EmploymentStatus.TERMINATED.getDbId());
        payload.put("end_date", endDate);
        return new SimulatedRequest(
                "Terminate Warden",
                list("warden_id", "end_date"),
                list("warden_id must exist.", "end_date must match YYYY-MM-DD.", "end_date cannot be earlier than start_date."),
                "PUT",
                WardenEndpoints.wardenTermination(wardenId),
                "Terminate a Warden by setting status and end_date together.",
                JsonFormatter.pretty(payload),
                "SUCCESS (simulated) - Backend would terminate Warden " + wardenId + "."
        );
    }

    // --------------------------------------------------------
    // PRIVATE HELPER: Build a mutable list from varargs values
    // --------------------------------------------------------
    private List<String> list(String... values) {
        List<String> items = new ArrayList<String>();
        for (String value : values) {
            items.add(value);
        }
        return items;
    }

    // --------------------------------------------------------
    // PRIVATE HELPER: Convert blank strings into JSON nulls
    // --------------------------------------------------------
    private Object emptyToNull(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return value;
    }
}
