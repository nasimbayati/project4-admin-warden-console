package edu.acc.neonark.project4restart.service;

// ============================================================
// Interface: WardenOperations.java
// Description: Defines the service methods used by the menu.
//              Keeps menu flow separate from validation,
//              snapshot reads, and simulated request logic.
// Author   : Nasim Bayati
// Date     : 2026-04-21
// ============================================================

import edu.acc.neonark.project4restart.api.SimulatedRequest;
import edu.acc.neonark.project4restart.domain.AddWardenCommand;
import edu.acc.neonark.project4restart.domain.CertificationRecord;
import edu.acc.neonark.project4restart.domain.CertificationStatus;
import edu.acc.neonark.project4restart.domain.ClearanceLevel;
import edu.acc.neonark.project4restart.domain.EmploymentStatus;
import edu.acc.neonark.project4restart.domain.IdentifierType;
import edu.acc.neonark.project4restart.domain.Role;
import edu.acc.neonark.project4restart.domain.WardenRecord;

import java.util.List;

public interface WardenOperations {
    List<WardenRecord> listAllWardens();

    WardenRecord findWardenById(long wardenId);

    List<WardenRecord> findWardensByRole(Role role);

    List<WardenRecord> findWardensByEmploymentStatus(EmploymentStatus status);

    List<CertificationRecord> findCertificationsByWardenId(long wardenId);

    void validateRequiredText(String fieldName, String value);

    void validateEmailForCreate(String email);

    void validateEmailForUpdate(long wardenId, String email);

    void validateIdentifierForCreate(IdentifierType type, String identifierValue);

    void validateDate(String fieldName, String value, boolean required);

    void validateDateOrder(String startFieldName, String startDate, String endFieldName, String endDate);

    WardenRecord requireExistingWarden(long wardenId);

    SimulatedRequest addNewWarden(AddWardenCommand command);

    SimulatedRequest updateRole(long wardenId, Role newRole);

    SimulatedRequest updateClearanceLevel(long wardenId, ClearanceLevel level);

    SimulatedRequest updateEmploymentStatus(long wardenId, EmploymentStatus status);

    SimulatedRequest updateStartDate(long wardenId, String startDate);

    SimulatedRequest updateEndDate(long wardenId, String endDate);

    SimulatedRequest updateEmail(long wardenId, String email);

    SimulatedRequest addCertification(long wardenId,
                                      String certificationName,
                                      String issueDate,
                                      String expirationDate,
                                      CertificationStatus status,
                                      String notes);

    SimulatedRequest markCertificationExpired(long certificationId);

    SimulatedRequest removeCertification(long certificationId);

    SimulatedRequest deactivateWarden(long wardenId);

    SimulatedRequest terminateWarden(long wardenId, String endDate);

    String lookupLegend();
}
