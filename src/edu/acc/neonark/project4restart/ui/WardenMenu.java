package edu.acc.neonark.project4restart.ui;

// ============================================================
// UI       : WardenMenu.java
// Description: Displays the Project 4 console menus, gathers
//              user input, and sends each action to the service
//              layer for validation and simulated requests.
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
import edu.acc.neonark.project4restart.service.WardenOperations;
import edu.acc.neonark.project4restart.util.InputRules;
import edu.acc.neonark.project4restart.util.TableFormatter;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class WardenMenu {
    private final WardenOperations service;
    private final Scanner scanner;

    // --------------------------------------------------------
    // Constructor: Create the CLI menu and bind the service
    // methods used for validation, lookup, and simulations
    // --------------------------------------------------------
    public WardenMenu(WardenOperations service) {
        this.service = service;
        this.scanner = new Scanner(System.in);
    }

    // --------------------------------------------------------
    // MAIN LOOP: Display the root menu until the user exits
    // --------------------------------------------------------
    public void run() {
        boolean running = true;
        while (running) {
            printMainMenu();
            String choice = promptMenuChoice();
            if ("1".equals(choice)) {
                addNewWarden();
            } else if ("2".equals(choice)) {
                viewWardensMenu();
            } else if ("3".equals(choice)) {
                updateWardenMenu();
            } else if ("4".equals(choice)) {
                manageCertificationsMenu();
            } else if ("5".equals(choice)) {
                deactivateTerminateMenu();
            } else if ("6".equals(choice)) {
                running = false;
            } else {
                System.out.println("Choose one of the listed menu options.");
                pause();
            }
        }
        System.out.println("Exiting Neon Ark - Admin Warden Onboarding Console.");
    }

    // --------------------------------------------------------
    // CREATE FLOW: Gather the Warden input fields, validate
    // them, and display the simulated create request
    // --------------------------------------------------------
    private void addNewWarden() {
        printSection("ADD NEW WARDEN");
        String firstName = promptRequiredText("first_name");
        String lastName = promptOptionalText("last_name");
        IdentifierType identifierType = promptIdentifierType();
        String identifierValue = promptUniqueIdentifier(identifierType);
        String email = promptCreateEmail();
        Role role = promptRole();
        EmploymentStatus employmentStatus = promptEmploymentStatus();
        ClearanceLevel clearanceLevel = promptClearanceLevel();
        String startDate = promptRequiredDate("start_date");
        String endDate = promptOptionalDate("end_date");
        while (true) {
            try {
                service.validateDateOrder("start_date", startDate, "end_date", endDate);
                break;
            } catch (IllegalArgumentException ex) {
                System.out.println(ex.getMessage());
                endDate = promptOptionalDate("end_date");
            }
        }

        AddWardenCommand command = new AddWardenCommand(
                firstName,
                lastName,
                identifierType,
                identifierValue,
                email,
                role,
                employmentStatus,
                clearanceLevel,
                startDate,
                endDate
        );

        printSimulation(service.addNewWarden(command));
        pause();
    }

    // --------------------------------------------------------
    // SUBMENU: Route the Warden viewing options
    // --------------------------------------------------------
    private void viewWardensMenu() {
        boolean inMenu = true;
        while (inMenu) {
            printSection("VIEW WARDENS");
            System.out.println("1. View All Wardens");
            System.out.println("2. View Warden by ID");
            System.out.println("3. View Wardens by Employment Status");
            System.out.println("4. View Wardens by Role");
            System.out.println("5. Return to Main Menu");
            String choice = promptMenuChoice();
            if ("1".equals(choice)) {
                viewAllWardens();
            } else if ("2".equals(choice)) {
                viewWardenById();
            } else if ("3".equals(choice)) {
                viewWardensByEmploymentStatus();
            } else if ("4".equals(choice)) {
                viewWardensByRole();
            } else if ("5".equals(choice)) {
                inMenu = false;
            } else {
                System.out.println("Choose one of the listed menu options.");
                pause();
            }
        }
    }

    // --------------------------------------------------------
    // SUBMENU: Route Warden update actions
    // --------------------------------------------------------
    private void updateWardenMenu() {
        boolean inMenu = true;
        while (inMenu) {
            printSection("UPDATE WARDEN");
            System.out.println("1. Update Role");
            System.out.println("2. Update Clearance Level");
            System.out.println("3. Update Employment Status");
            System.out.println("4. Update Start Date");
            System.out.println("5. Update End Date");
            System.out.println("6. Update Email");
            System.out.println("7. Return to Main Menu");
            String choice = promptMenuChoice();
            try {
                if ("1".equals(choice)) {
                    long wardenId = promptExistingWardenId();
                    printSimulation(service.updateRole(wardenId, promptRole()));
                    pause();
                } else if ("2".equals(choice)) {
                    long wardenId = promptExistingWardenId();
                    printSimulation(service.updateClearanceLevel(wardenId, promptClearanceLevel()));
                    pause();
                } else if ("3".equals(choice)) {
                    long wardenId = promptExistingWardenId();
                    printSimulation(service.updateEmploymentStatus(wardenId, promptEmploymentStatus()));
                    pause();
                } else if ("4".equals(choice)) {
                    long wardenId = promptExistingWardenId();
                    printSimulation(service.updateStartDate(wardenId, promptRequiredDate("start_date")));
                    pause();
                } else if ("5".equals(choice)) {
                    long wardenId = promptExistingWardenId();
                    printSimulation(service.updateEndDate(wardenId, promptRequiredDate("end_date")));
                    pause();
                } else if ("6".equals(choice)) {
                    long wardenId = promptExistingWardenId();
                    printSimulation(service.updateEmail(wardenId, promptUpdateEmail(wardenId)));
                    pause();
                } else if ("7".equals(choice)) {
                    inMenu = false;
                } else {
                    System.out.println("Choose one of the listed menu options.");
                    pause();
                }
            } catch (IllegalArgumentException ex) {
                System.out.println(ex.getMessage());
                pause();
            }
        }
    }

    // --------------------------------------------------------
    // SUBMENU: Route certification actions for the CLI
    // --------------------------------------------------------
    private void manageCertificationsMenu() {
        boolean inMenu = true;
        while (inMenu) {
            printSection("MANAGE CERTIFICATIONS");
            System.out.println("1. Add Certification");
            System.out.println("2. View Certifications for a Warden");
            System.out.println("3. Mark Certification Expired");
            System.out.println("4. Remove Certification");
            System.out.println("5. Return to Main Menu");
            String choice = promptMenuChoice();
            try {
                if ("1".equals(choice)) {
                    long wardenId = promptExistingWardenId();
                    String certificationName = promptRequiredText("certification_name");
                    String issueDate = promptOptionalDate("issue_date");
                    String expirationDate = promptOptionalDate("expiration_date");
                    if (!issueDate.trim().isEmpty() && !expirationDate.trim().isEmpty()) {
                        service.validateDateOrder("issue_date", issueDate, "expiration_date", expirationDate);
                    }
                    CertificationStatus status = promptCertificationStatus();
                    String notes = promptOptionalText("notes");
                    printSimulation(service.addCertification(wardenId, certificationName, issueDate, expirationDate, status, notes));
                    pause();
                } else if ("2".equals(choice)) {
                    long wardenId = promptExistingWardenId();
                    viewCertificationsForWarden(wardenId);
                } else if ("3".equals(choice)) {
                    long certificationId = promptPositiveLong("certification_id");
                    printSimulation(service.markCertificationExpired(certificationId));
                    pause();
                } else if ("4".equals(choice)) {
                    long certificationId = promptPositiveLong("certification_id");
                    printSimulation(service.removeCertification(certificationId));
                    pause();
                } else if ("5".equals(choice)) {
                    inMenu = false;
                } else {
                    System.out.println("Choose one of the listed menu options.");
                    pause();
                }
            } catch (IllegalArgumentException ex) {
                System.out.println(ex.getMessage());
                pause();
            }
        }
    }

    // --------------------------------------------------------
    // SUBMENU: Route deactivate and terminate actions
    // --------------------------------------------------------
    private void deactivateTerminateMenu() {
        boolean inMenu = true;
        while (inMenu) {
            printSection("DEACTIVATE / TERMINATE WARDEN");
            System.out.println("1. Deactivate Warden");
            System.out.println("2. Terminate Warden");
            System.out.println("3. Return to Main Menu");
            String choice = promptMenuChoice();
            try {
                if ("1".equals(choice)) {
                    long wardenId = promptExistingWardenId();
                    printSimulation(service.deactivateWarden(wardenId));
                    pause();
                } else if ("2".equals(choice)) {
                    long wardenId = promptExistingWardenId();
                    printSimulation(service.terminateWarden(wardenId, promptRequiredDate("end_date")));
                    pause();
                } else if ("3".equals(choice)) {
                    inMenu = false;
                } else {
                    System.out.println("Choose one of the listed menu options.");
                    pause();
                }
            } catch (IllegalArgumentException ex) {
                System.out.println(ex.getMessage());
                pause();
            }
        }
    }

    // --------------------------------------------------------
    // READ: Show the full read-only Warden snapshot table
    // --------------------------------------------------------
    private void viewAllWardens() {
        printSection("VIEW ALL WARDENS");
        List<WardenRecord> wardens = service.listAllWardens();
        System.out.println("Read-only CSV snapshot loaded. Showing Wardens across all statuses.\n");
        printWardenSnapshotTables(wardens);
        System.out.println("Lookup Reference");
        System.out.println(service.lookupLegend());
        pause();
    }

    // --------------------------------------------------------
    // READ: Show one Warden row and related certifications
    // --------------------------------------------------------
    private void viewWardenById() {
        printSection("VIEW WARDEN BY ID");
        long wardenId = promptExistingWardenId();
        WardenRecord record = service.findWardenById(wardenId);
        List<WardenRecord> records = new ArrayList<WardenRecord>();
        records.add(record);
        printWardenSnapshotTables(records);
        List<CertificationRecord> certifications = service.findCertificationsByWardenId(wardenId);
        if (certifications.isEmpty()) {
            System.out.println("No certifications were found for warden_id " + wardenId + ".");
        } else {
            List<String[]> certificationRows = new ArrayList<String[]>();
            for (CertificationRecord certification : certifications) {
                certificationRows.add(certification.toTableRow());
            }
            System.out.println("Certifications for warden_id " + wardenId);
            System.out.println(TableFormatter.render(CertificationRecord.headers(), certificationRows, 22));
        }
        pause();
    }

    // --------------------------------------------------------
    // READ: Filter Warden rows by employment status
    // --------------------------------------------------------
    private void viewWardensByEmploymentStatus() {
        printSection("VIEW WARDENS BY EMPLOYMENT STATUS");
        EmploymentStatus status = promptEmploymentStatus();
        List<WardenRecord> records = service.findWardensByEmploymentStatus(status);
        if (records.isEmpty()) {
            System.out.println("No Wardens matched employment_status_id " + status.getDbId() + ".");
        } else {
            printWardenSnapshotTables(records);
        }
        pause();
    }

    // --------------------------------------------------------
    // READ: Filter Warden rows by role
    // --------------------------------------------------------
    private void viewWardensByRole() {
        printSection("VIEW WARDENS BY ROLE");
        Role role = promptRole();
        List<WardenRecord> records = service.findWardensByRole(role);
        if (records.isEmpty()) {
            System.out.println("No Wardens matched role_id " + role.getDbId() + ".");
        } else {
            printWardenSnapshotTables(records);
        }
        pause();
    }

    // --------------------------------------------------------
    // READ: Show all certifications for one Warden
    // --------------------------------------------------------
    private void viewCertificationsForWarden(long wardenId) {
        printSection("VIEW CERTIFICATIONS FOR A WARDEN");
        List<CertificationRecord> records = service.findCertificationsByWardenId(wardenId);
        if (records.isEmpty()) {
            System.out.println("No certifications were found for warden_id " + wardenId + ".");
        } else {
            List<String[]> rows = new ArrayList<String[]>();
            for (CertificationRecord record : records) {
                rows.add(record.toTableRow());
            }
            System.out.println(TableFormatter.render(CertificationRecord.headers(), rows, 22));
        }
        pause();
    }

    private void printWardenSnapshotTables(List<WardenRecord> records) {
        List<String[]> identityRows = new ArrayList<String[]>();
        List<String[]> assignmentRows = new ArrayList<String[]>();
        for (WardenRecord record : records) {
            identityRows.add(record.toIdentityAccessRow());
            assignmentRows.add(record.toAssignmentHistoryRow());
        }
        System.out.println("Warden Snapshot - Identity and Access");
        System.out.println(TableFormatter.render(WardenRecord.identityAccessHeaders(), identityRows, 22));
        System.out.println("Warden Snapshot - Assignment and History");
        System.out.println(TableFormatter.render(WardenRecord.assignmentHistoryHeaders(), assignmentRows, 22));
    }

    // --------------------------------------------------------
    // OUTPUT: Render the simulated request summary
    // --------------------------------------------------------
    private void printSimulation(SimulatedRequest request) {
        System.out.println("ACTION: " + request.getAction());
        System.out.println("INPUTS REQUIRED: " + join(request.getInputsRequired()));
        System.out.println("VALIDATION:");
        for (String validation : request.getValidations()) {
            System.out.println("- " + validation);
        }
        System.out.println("WOULD SEND: " + request.getMethod() + " " + request.getEndpoint());
        System.out.println("BRIEF DESCRIPTION: " + request.getBriefDescription());
        System.out.println("PAYLOAD (JSON)");
        System.out.println(request.getPayloadJson());
        System.out.println("RESULT: " + request.getResult());
    }

    // --------------------------------------------------------
    // OUTPUT: Render the root console menu
    // --------------------------------------------------------
    private void printMainMenu() {
        System.out.println();
        System.out.println("=========================================================");
        System.out.println(" NEON ARK - ADMIN WARDEN ONBOARDING CONSOLE");
        System.out.println("=========================================================");
        System.out.println("[ MAIN MENU ]");
        System.out.println("---------------------------------------------------------");
        System.out.println("1. Add New Warden");
        System.out.println("2. View Wardens");
        System.out.println("3. Update Warden");
        System.out.println("4. Manage Certifications");
        System.out.println("5. Deactivate / Terminate Warden");
        System.out.println("6. Exit");
    }

    // --------------------------------------------------------
    // OUTPUT: Render a labeled section banner
    // --------------------------------------------------------
    private void printSection(String title) {
        System.out.println();
        System.out.println("=========================================================");
        System.out.println(" " + title);
        System.out.println("=========================================================");
    }

    // --------------------------------------------------------
    // INPUT: Read a menu choice from the console
    // --------------------------------------------------------
    private String promptMenuChoice() {
        System.out.print("Select an option: ");
        return readLine().trim();
    }

    private String promptRequiredText(String fieldName) {
        while (true) {
            System.out.print(fieldName + ": ");
            String value = readLine();
            try {
                service.validateRequiredText(fieldName, value);
                return value.trim();
            } catch (IllegalArgumentException ex) {
                System.out.println(ex.getMessage());
            }
        }
    }

    private String promptOptionalText(String fieldName) {
        System.out.print(fieldName + " (optional): ");
        return readLine().trim();
    }

    private String promptRequiredDate(String fieldName) {
        while (true) {
            System.out.print(fieldName + " (YYYY-MM-DD): ");
            String value = readLine().trim();
            try {
                service.validateDate(fieldName, value, true);
                return value;
            } catch (IllegalArgumentException ex) {
                System.out.println(ex.getMessage());
            }
        }
    }

    private String promptOptionalDate(String fieldName) {
        while (true) {
            System.out.print(fieldName + " (optional, YYYY-MM-DD): ");
            String value = readLine().trim();
            try {
                service.validateDate(fieldName, value, false);
                return value;
            } catch (IllegalArgumentException ex) {
                System.out.println(ex.getMessage());
            }
        }
    }

    private long promptPositiveLong(String fieldName) {
        while (true) {
            System.out.print(fieldName + ": ");
            String raw = readLine();
            try {
                return InputRules.requirePositiveId(raw, fieldName);
            } catch (IllegalArgumentException ex) {
                System.out.println(ex.getMessage());
            }
        }
    }

    private long promptExistingWardenId() {
        while (true) {
            long wardenId = promptPositiveLong("warden_id");
            try {
                service.requireExistingWarden(wardenId);
                return wardenId;
            } catch (IllegalArgumentException ex) {
                System.out.println(ex.getMessage());
            }
        }
    }

    private String promptCreateEmail() {
        while (true) {
            System.out.print("email: ");
            String email = readLine().trim();
            try {
                service.validateEmailForCreate(email);
                return email;
            } catch (IllegalArgumentException ex) {
                System.out.println(ex.getMessage());
            }
        }
    }

    private String promptUpdateEmail(long wardenId) {
        while (true) {
            System.out.print("email: ");
            String email = readLine().trim();
            try {
                service.validateEmailForUpdate(wardenId, email);
                return email;
            } catch (IllegalArgumentException ex) {
                System.out.println(ex.getMessage());
            }
        }
    }

    private String promptUniqueIdentifier(IdentifierType type) {
        while (true) {
            System.out.print("identifier_value: ");
            String value = readLine().trim();
            try {
                service.validateIdentifierForCreate(type, value);
                return value;
            } catch (IllegalArgumentException ex) {
                System.out.println(ex.getMessage());
            }
        }
    }

    private IdentifierType promptIdentifierType() {
        while (true) {
            System.out.println("identifier_type_id options: " + IdentifierType.optionsText());
            System.out.print("identifier_type_id: ");
            IdentifierType type = IdentifierType.fromInput(readLine().trim());
            if (type != null) {
                return type;
            }
            System.out.println("Choose one of the allowed identifier_type_id values.");
        }
    }

    private Role promptRole() {
        while (true) {
            System.out.println("role_id options: " + Role.optionsText());
            System.out.print("role_id: ");
            Role role = Role.fromInput(readLine().trim());
            if (role != null) {
                return role;
            }
            System.out.println("Choose one of the allowed role_id values.");
        }
    }

    private EmploymentStatus promptEmploymentStatus() {
        while (true) {
            System.out.println("employment_status_id options: " + EmploymentStatus.optionsText());
            System.out.print("employment_status_id: ");
            EmploymentStatus status = EmploymentStatus.fromInput(readLine().trim());
            if (status != null) {
                return status;
            }
            System.out.println("Choose one of the allowed employment_status_id values.");
        }
    }

    private ClearanceLevel promptClearanceLevel() {
        while (true) {
            System.out.println("clearance_level_id options: " + ClearanceLevel.optionsText());
            System.out.print("clearance_level_id: ");
            ClearanceLevel level = ClearanceLevel.fromInput(readLine().trim());
            if (level != null) {
                return level;
            }
            System.out.println("Choose one of the allowed clearance_level_id values.");
        }
    }

    private CertificationStatus promptCertificationStatus() {
        while (true) {
            System.out.println("certification_status options: " + CertificationStatus.optionsText());
            System.out.print("certification_status: ");
            String raw = readLine().trim();
            CertificationStatus status = CertificationStatus.fromInput(raw);
            if (status != null) {
                return status;
            }
            System.out.println("Choose one of the allowed certification_status values.");
        }
    }

    private void pause() {
        System.out.print("Press Enter to continue...");
        readLine();
    }

    // --------------------------------------------------------
    // PRIVATE HELPER: Read one console line safely so closed
    // stdin does not leak a raw exception to the terminal
    // --------------------------------------------------------
    private String readLine() {
        try {
            return scanner.nextLine();
        } catch (IllegalStateException ex) {
            throw new IllegalStateException("Console input is no longer available. Close the program and run it again.");
        } catch (NoSuchElementException ex) {
            throw new IllegalStateException("Console input ended unexpectedly. Close the program and run it again.");
        }
    }

    private String join(List<String> items) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) {
                builder.append(", ");
            }
            builder.append(items.get(i));
        }
        return builder.toString();
    }
}
