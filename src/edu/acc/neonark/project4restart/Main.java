package edu.acc.neonark.project4restart;

// ============================================================
// Main     : Main.java
// Description: Entry point for the Project 4 CLI. Builds the
//              CSV reader, service layer, and simulated request
//              client, then starts the console menu.
// Author   : Nasim Bayati
// Date     : 2026-04-21
// ============================================================

import edu.acc.neonark.project4restart.api.SimulatedWardenApiClient;
import edu.acc.neonark.project4restart.api.WardenRequestClient;
import edu.acc.neonark.project4restart.gateway.ReadOnlyCsvWardenGateway;
import edu.acc.neonark.project4restart.gateway.WardenSnapshotGateway;
import edu.acc.neonark.project4restart.service.WardenOperations;
import edu.acc.neonark.project4restart.service.WardenService;
import edu.acc.neonark.project4restart.ui.WardenMenu;

import java.io.IOException;
import java.nio.file.Paths;

public class Main {
    // --------------------------------------------------------
    // ENTRY POINT: Build the application objects and run the
    // console with safe error messages for startup/runtime issues
    // --------------------------------------------------------
    public static void main(String[] args) {
        WardenSnapshotGateway snapshotGateway = new ReadOnlyCsvWardenGateway(
                Paths.get("data", "wardens.csv"),
                Paths.get("data", "certifications.csv")
        );
        WardenRequestClient apiClient = new SimulatedWardenApiClient();

        try {
            WardenOperations service = new WardenService(snapshotGateway, apiClient);
            WardenMenu menu = new WardenMenu(service);
            menu.run();
        } catch (IOException ex) {
            System.out.println("Unable to start the Neon Ark CLI.");
            System.out.println("Reason: " + ex.getMessage());
            System.out.println("Confirm that the read-only CSV snapshot files exist in the data folder.");
        } catch (RuntimeException ex) {
            System.out.println("The program ended safely.");
            System.out.println("Reason: " + ex.getMessage());
            System.out.println("Run the program again if you still need to continue the session.");
        }
    }
}
