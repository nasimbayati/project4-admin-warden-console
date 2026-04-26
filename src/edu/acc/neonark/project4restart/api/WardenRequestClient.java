package edu.acc.neonark.project4restart.api;

// ============================================================
// Interface: WardenRequestClient.java
// Description: Defines the simulated request methods used by
//              the service layer. Keeps request building
//              separate from menu flow and CSV reading.
// Author   : Nasim Bayati
// Date     : 2026-04-21
// ============================================================

import edu.acc.neonark.project4restart.domain.AddWardenCommand;
import edu.acc.neonark.project4restart.domain.CertificationStatus;
import edu.acc.neonark.project4restart.domain.ClearanceLevel;
import edu.acc.neonark.project4restart.domain.EmploymentStatus;
import edu.acc.neonark.project4restart.domain.Role;

public interface WardenRequestClient {
    SimulatedRequest createWarden(AddWardenCommand command, long simulatedWardenId);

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
}
