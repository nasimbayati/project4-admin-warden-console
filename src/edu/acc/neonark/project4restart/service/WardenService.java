package edu.acc.neonark.project4restart.service;

// ============================================================
// Service  : WardenService.java
// Description: Holds the main Project 4 business rules for
//              validation, snapshot lookup, and simulated
//              request building.
// Author   : Nasim Bayati
// Date     : 2026-04-21
// ============================================================

import edu.acc.neonark.project4restart.api.SimulatedRequest;
import edu.acc.neonark.project4restart.api.WardenRequestClient;
import edu.acc.neonark.project4restart.domain.AddWardenCommand;
import edu.acc.neonark.project4restart.domain.CertificationRecord;
import edu.acc.neonark.project4restart.domain.CertificationStatus;
import edu.acc.neonark.project4restart.domain.ClearanceLevel;
import edu.acc.neonark.project4restart.domain.EmploymentStatus;
import edu.acc.neonark.project4restart.domain.IdentifierType;
import edu.acc.neonark.project4restart.domain.Role;
import edu.acc.neonark.project4restart.domain.WardenRecord;
import edu.acc.neonark.project4restart.gateway.WardenSnapshotGateway;
import edu.acc.neonark.project4restart.util.InputRules;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class WardenService implements WardenOperations {
    private final WardenRequestClient apiClient;
    private final List<WardenRecord> wardens;
    private final List<CertificationRecord> certifications;
    private final Set<String> knownEmails = new LinkedHashSet<String>();
    private final Set<String> knownIdentityKeys = new LinkedHashSet<String>();
    private long nextSimulatedWardenId;

    // --------------------------------------------------------
    // Constructor: Load the snapshot and seed the duplicate
    // checks used during this CLI session
    // --------------------------------------------------------
    public WardenService(WardenSnapshotGateway snapshotGateway, WardenRequestClient apiClient) throws IOException {
        this.apiClient = apiClient;
        this.wardens = new ArrayList<WardenRecord>(snapshotGateway.loadWardens());
        this.certifications = new ArrayList<CertificationRecord>(snapshotGateway.loadCertifications());
        Collections.sort(this.wardens, new Comparator<WardenRecord>() {
            @Override
            public int compare(WardenRecord left, WardenRecord right) {
                return Long.compare(left.getWardenId(), right.getWardenId());
            }
        });
        seedSessionState();
    }

    // --------------------------------------------------------
    // READ: Return all Warden rows from the in-memory snapshot
    // --------------------------------------------------------
    @Override
    public List<WardenRecord> listAllWardens() {
        return new ArrayList<WardenRecord>(wardens);
    }

    // --------------------------------------------------------
    // READ: Find one Warden by primary key from the snapshot
    // --------------------------------------------------------
    @Override
    public WardenRecord findWardenById(long wardenId) {
        for (WardenRecord record : wardens) {
            if (record.getWardenId() == wardenId) {
                return record;
            }
        }
        return null;
    }

    // --------------------------------------------------------
    // READ: Filter Wardens by role lookup value
    // --------------------------------------------------------
    @Override
    public List<WardenRecord> findWardensByRole(Role role) {
        List<WardenRecord> matches = new ArrayList<WardenRecord>();
        for (WardenRecord record : wardens) {
            if (record.getRoleId() == role.getDbId()) {
                matches.add(record);
            }
        }
        return matches;
    }

    // --------------------------------------------------------
    // READ: Filter Wardens by employment-status lookup value
    // --------------------------------------------------------
    @Override
    public List<WardenRecord> findWardensByEmploymentStatus(EmploymentStatus status) {
        List<WardenRecord> matches = new ArrayList<WardenRecord>();
        for (WardenRecord record : wardens) {
            if (record.getEmploymentStatusId() == status.getDbId()) {
                matches.add(record);
            }
        }
        return matches;
    }

    // --------------------------------------------------------
    // READ: Return certification rows for one Warden
    // --------------------------------------------------------
    @Override
    public List<CertificationRecord> findCertificationsByWardenId(long wardenId) {
        List<CertificationRecord> matches = new ArrayList<CertificationRecord>();
        for (CertificationRecord record : certifications) {
            if (record.getWardenId() == wardenId) {
                matches.add(record);
            }
        }
        return matches;
    }

    // --------------------------------------------------------
    // VALIDATION: Require non-blank text input
    // --------------------------------------------------------
    @Override
    public void validateRequiredText(String fieldName, String value) {
        InputRules.requireText(fieldName, value);
    }

    // --------------------------------------------------------
    // VALIDATION: Require a unique syntactically-valid email
    // --------------------------------------------------------
    @Override
    public void validateEmailForCreate(String email) {
        InputRules.requireEmail(email);
        if (knownEmails.contains(normalizeEmail(email))) {
            throw new IllegalArgumentException("email already exists in the Warden snapshot or this session.");
        }
    }

    // --------------------------------------------------------
    // VALIDATION: Require a unique email for an existing Warden
    // --------------------------------------------------------
    @Override
    public void validateEmailForUpdate(long wardenId, String email) {
        InputRules.requireEmail(email);
        WardenRecord existing = requireExistingWarden(wardenId);
        String normalizedNew = normalizeEmail(email);
        if (!normalizeEmail(existing.getEmail()).equals(normalizedNew) && knownEmails.contains(normalizedNew)) {
            throw new IllegalArgumentException("email already exists in the Warden snapshot or this session.");
        }
    }

    // --------------------------------------------------------
    // VALIDATION: Require a unique identifier-type/value pair
    // --------------------------------------------------------
    @Override
    public void validateIdentifierForCreate(IdentifierType type, String identifierValue) {
        InputRules.requireText("identifier_value", identifierValue);
        if (knownIdentityKeys.contains(identityKey(type, identifierValue))) {
            throw new IllegalArgumentException("identifier_type_id + identifier_value already exists in the Warden snapshot or this session.");
        }
    }

    // --------------------------------------------------------
    // VALIDATION: Require a date and date format rule
    // --------------------------------------------------------
    @Override
    public void validateDate(String fieldName, String value, boolean required) {
        InputRules.requireDate(fieldName, value, required);
    }

    // --------------------------------------------------------
    // VALIDATION: Enforce start/end chronological order
    // --------------------------------------------------------
    @Override
    public void validateDateOrder(String startFieldName, String startDate, String endFieldName, String endDate) {
        InputRules.requireDateOrder(startFieldName, startDate, endFieldName, endDate);
    }

    // --------------------------------------------------------
    // LOOKUP: Require a Warden that exists in the snapshot
    // --------------------------------------------------------
    @Override
    public WardenRecord requireExistingWarden(long wardenId) {
        WardenRecord record = findWardenById(wardenId);
        if (record == null) {
            throw new IllegalArgumentException("warden_id " + wardenId + " does not exist in the current Warden snapshot.");
        }
        return record;
    }

    public CertificationRecord requireExistingCertification(long certificationId) {
        for (CertificationRecord record : certifications) {
            if (record.getCertificationId() == certificationId) {
                return record;
            }
        }
        throw new IllegalArgumentException("certification_id " + certificationId + " does not exist in the current certification snapshot.");
    }

    // --------------------------------------------------------
    // CREATE: Validate the add flow and build the request
    // --------------------------------------------------------
    @Override
    public SimulatedRequest addNewWarden(AddWardenCommand command) {
        validateRequiredText("first_name", command.getFirstName());
        validateIdentifierForCreate(command.getIdentifierType(), command.getIdentifierValue());
        validateEmailForCreate(command.getEmail());
        validateDate("start_date", command.getStartDate(), true);
        validateDate("end_date", command.getEndDate(), false);
        validateDateOrder("start_date", command.getStartDate(), "end_date", command.getEndDate());

        long simulatedWardenId = nextSimulatedWardenId++;
        knownEmails.add(normalizeEmail(command.getEmail()));
        knownIdentityKeys.add(identityKey(command.getIdentifierType(), command.getIdentifierValue()));
        return apiClient.createWarden(command, simulatedWardenId);
    }

    // --------------------------------------------------------
    // UPDATE: Validate the Warden id and request a role update
    // --------------------------------------------------------
    @Override
    public SimulatedRequest updateRole(long wardenId, Role newRole) {
        requireExistingWarden(wardenId);
        return apiClient.updateRole(wardenId, newRole);
    }

    // --------------------------------------------------------
    // UPDATE: Validate the Warden id and request a clearance update
    // --------------------------------------------------------
    @Override
    public SimulatedRequest updateClearanceLevel(long wardenId, ClearanceLevel level) {
        requireExistingWarden(wardenId);
        return apiClient.updateClearanceLevel(wardenId, level);
    }

    // --------------------------------------------------------
    // UPDATE: Validate the Warden id and request a status update
    // --------------------------------------------------------
    @Override
    public SimulatedRequest updateEmploymentStatus(long wardenId, EmploymentStatus status) {
        requireExistingWarden(wardenId);
        return apiClient.updateEmploymentStatus(wardenId, status);
    }

    // --------------------------------------------------------
    // UPDATE: Validate a new start date against historical data
    // --------------------------------------------------------
    @Override
    public SimulatedRequest updateStartDate(long wardenId, String startDate) {
        WardenRecord existing = requireExistingWarden(wardenId);
        validateDate("start_date", startDate, true);
        if (existing.getEndDate() != null && !existing.getEndDate().trim().isEmpty()) {
            validateDateOrder("start_date", startDate, "end_date", existing.getEndDate());
        }
        return apiClient.updateStartDate(wardenId, startDate);
    }

    // --------------------------------------------------------
    // UPDATE: Validate a new end date against the start date
    // --------------------------------------------------------
    @Override
    public SimulatedRequest updateEndDate(long wardenId, String endDate) {
        WardenRecord existing = requireExistingWarden(wardenId);
        validateDate("end_date", endDate, true);
        validateDateOrder("start_date", existing.getStartDate(), "end_date", endDate);
        return apiClient.updateEndDate(wardenId, endDate);
    }

    // --------------------------------------------------------
    // UPDATE: Validate a unique email before building the request
    // --------------------------------------------------------
    @Override
    public SimulatedRequest updateEmail(long wardenId, String email) {
        validateEmailForUpdate(wardenId, email);
        return apiClient.updateEmail(wardenId, email);
    }

    // --------------------------------------------------------
    // CREATE: Validate and build a certification add request
    // --------------------------------------------------------
    @Override
    public SimulatedRequest addCertification(long wardenId,
                                             String certificationName,
                                             String issueDate,
                                             String expirationDate,
                                             CertificationStatus status,
                                             String notes) {
        requireExistingWarden(wardenId);
        validateRequiredText("certification_name", certificationName);
        validateDate("issue_date", issueDate, false);
        validateDate("expiration_date", expirationDate, false);
        if (!issueDate.trim().isEmpty() && !expirationDate.trim().isEmpty()) {
            validateDateOrder("issue_date", issueDate, "expiration_date", expirationDate);
        }
        return apiClient.addCertification(wardenId, certificationName, issueDate, expirationDate, status, notes);
    }

    // --------------------------------------------------------
    // UPDATE: Expire an existing certification record
    // --------------------------------------------------------
    @Override
    public SimulatedRequest markCertificationExpired(long certificationId) {
        requireExistingCertification(certificationId);
        return apiClient.markCertificationExpired(certificationId);
    }

    // --------------------------------------------------------
    // DELETE: Remove an existing certification record
    // --------------------------------------------------------
    @Override
    public SimulatedRequest removeCertification(long certificationId) {
        requireExistingCertification(certificationId);
        return apiClient.removeCertification(certificationId);
    }

    // --------------------------------------------------------
    // UPDATE: Deactivate a Warden unless already terminated
    // --------------------------------------------------------
    @Override
    public SimulatedRequest deactivateWarden(long wardenId) {
        WardenRecord existing = requireExistingWarden(wardenId);
        if (existing.getEmploymentStatusId() == EmploymentStatus.TERMINATED.getDbId()) {
            throw new IllegalArgumentException("A terminated Warden cannot be deactivated. Use the historical record as-is.");
        }
        return apiClient.deactivateWarden(wardenId);
    }

    // --------------------------------------------------------
    // UPDATE: Terminate a Warden using an end date
    // --------------------------------------------------------
    @Override
    public SimulatedRequest terminateWarden(long wardenId, String endDate) {
        WardenRecord existing = requireExistingWarden(wardenId);
        if (existing.getEmploymentStatusId() == EmploymentStatus.TERMINATED.getDbId()) {
            throw new IllegalArgumentException("This Warden is already terminated. Keep the historical record as-is.");
        }
        validateDate("end_date", endDate, true);
        validateDateOrder("start_date", existing.getStartDate(), "end_date", endDate);
        return apiClient.terminateWarden(wardenId, endDate);
    }

    // --------------------------------------------------------
    // READ: Provide lookup guidance for menu prompts and views
    // --------------------------------------------------------
    @Override
    public String lookupLegend() {
        return "identifier_type_id: " + IdentifierType.optionsText() + "\n"
                + "role_id: " + Role.optionsText() + "\n"
                + "employment_status_id: " + EmploymentStatus.optionsText() + "\n"
                + "clearance_level_id: " + ClearanceLevel.optionsText();
    }

    // --------------------------------------------------------
    // PRIVATE HELPER: Seed duplicate-check state from the CSV
    // snapshot without mutating the source files
    // --------------------------------------------------------
    private void seedSessionState() {
        long maxId = 0L;
        for (WardenRecord record : wardens) {
            knownEmails.add(normalizeEmail(record.getEmail()));
            IdentifierType type = IdentifierType.fromDbId(record.getIdentifierTypeId());
            if (type != null) {
                knownIdentityKeys.add(identityKey(type, record.getIdentifierValue()));
            }
            if (record.getWardenId() > maxId) {
                maxId = record.getWardenId();
            }
        }
        nextSimulatedWardenId = maxId + 1L;
    }

    // --------------------------------------------------------
    // PRIVATE HELPER: Normalize email values for duplicate checks
    // --------------------------------------------------------
    private String normalizeEmail(String email) {
        return email.trim().toLowerCase();
    }

    // --------------------------------------------------------
    // PRIVATE HELPER: Build a consistent uniqueness key for ids
    // --------------------------------------------------------
    private String identityKey(IdentifierType type, String identifierValue) {
        return type.getDbId() + "::" + identifierValue.trim().toUpperCase();
    }
}
