package edu.acc.neonark.project4restart.gateway;

// ============================================================
// Interface: WardenSnapshotGateway.java
// Description: Defines the read-only snapshot boundary used by
//              the service layer to load Warden and certification
//              data without exposing CSV implementation details.
// Author   : Nasim Bayati
// Date     : 2026-04-21
// ============================================================

import edu.acc.neonark.project4restart.domain.CertificationRecord;
import edu.acc.neonark.project4restart.domain.WardenRecord;

import java.io.IOException;
import java.util.List;

public interface WardenSnapshotGateway {
    // --------------------------------------------------------
    // READ: Load all Warden snapshot rows
    // --------------------------------------------------------
    List<WardenRecord> loadWardens() throws IOException;

    // --------------------------------------------------------
    // READ: Load all certification snapshot rows
    // --------------------------------------------------------
    List<CertificationRecord> loadCertifications() throws IOException;
}
