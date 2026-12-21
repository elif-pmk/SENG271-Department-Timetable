import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final String DATA_DIR = "data";
    private static final String OUTPUT_DIR = "output";

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        DataLoader dataLoader = new DataLoader();
        Timetable timetable = new Timetable();
        Scheduler scheduler = new Scheduler();

        boolean dataLoaded = false;
        boolean scheduleGenerated = false;

        while (true) {
            System.out.println("\n==============================================");
            System.out.println("  DEPARTMENT COURSE TIMETABLE SYSTEM (TEAM 04)");
            System.out.println("==============================================");
            System.out.println("1. Load Data Files (data/)");
            System.out.println("2. Generate Automatic Timetable");
            System.out.println("3. View Weekly Timetable by Year Group (1-4)");
            System.out.println("4. View All Scheduled Sessions");
            System.out.println("5. View Unscheduled Sessions & Conflict Report");
            System.out.println("6. Manual Move / Remove Session");
            System.out.println("7. Generate Classroom Request Email Draft");
            System.out.println("8. Export Timetable & Conflict Reports to File");
            System.out.println("0. Exit");
            System.out.print("Select an option: ");

            String input = readLine(scanner);
            if (input == null) {
                System.out.println("\nInput stream closed. Exiting system.");
                break;
            }

            int choice;
            try {
                choice = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("[!] Invalid input. Please enter a number between 0 and 8.");
                continue;
            }

            switch (choice) {
                case 1:
                    dataLoader.loadAll(DATA_DIR);
                    dataLoader.printLoadSummary();
                    dataLoaded = dataLoader.hasLoadedData();
                    if (!dataLoaded) {
                        System.out.println("[!] Required data records are missing. Fix data/ files before generating.");
                    }
                    scheduleGenerated = false;
                    break;

                case 2:
                    if (!dataLoaded) {
                        System.out.println("[!] Please load data files first (Option 1).");
                        break;
                    }
                    scheduler.generateTimetable(dataLoader, timetable);
                    scheduleGenerated = true;
                    break;

                case 3:
                    if (!scheduleGenerated) {
                        System.out.println("[!] Please generate the timetable first (Option 2).");
                        break;
                    }
                    System.out.print("Enter Year Group (1, 2, 3, or 4): ");
                    String yearStr = readLine(scanner);
                    if (yearStr == null) break;
                    try {
                        int year = Integer.parseInt(yearStr);
                        if (year < 1 || year > 4) {
                            System.out.println("[!] Year group must be between 1 and 4.");
                        } else {
                            timetable.printYearTimetable(year);
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("[!] Invalid year input.");
                    }
                    break;

                case 4:
                    if (!scheduleGenerated) {
                        System.out.println("[!] Please generate the timetable first (Option 2).");
                        break;
                    }
                    timetable.printAllScheduledSessions();
                    break;

                case 5:
                    if (!scheduleGenerated) {
                        System.out.println("[!] Please generate the timetable first (Option 2).");
                        break;
                    }
                    timetable.printConflictReport();
                    break;

                case 6:
                    if (!scheduleGenerated) {
                        System.out.println("[!] Please generate the timetable first (Option 2).");
                        break;
                    }
                    handleManualModification(scanner, dataLoader, timetable, scheduler);
                    break;

                case 7:
                    if (!scheduleGenerated) {
                        System.out.println("[!] Please generate the timetable first (Option 2).");
                        break;
                    }
                    handleClassroomRequest(scanner, dataLoader, timetable, scheduler);
                    break;

                case 8:
                    if (!scheduleGenerated) {
                        System.out.println("[!] Please generate the timetable first (Option 2).");
                        break;
                    }
                    handleExportReports(dataLoader, timetable);
                    break;

                case 0:
                    System.out.println("Exiting system. Goodbye!");
                    scanner.close();
                    return;

                default:
                    System.out.println("[!] Invalid option. Please choose 0-8.");
            }
        }
        scanner.close();
    }

    private static String readLine(Scanner scanner) {
        if (!scanner.hasNextLine()) {
            return null;
        }
        return scanner.nextLine().trim();
    }

    private static void handleManualModification(Scanner scanner, DataLoader dataLoader,
                                                 Timetable timetable, Scheduler scheduler) {
        System.out.println("\n=== MANUAL SESSION MODIFICATION (SCREEN 6) ===");
        System.out.println("1. Move / Reassign a Session");
        System.out.println("2. Remove a Scheduled Session");
        System.out.println("0. Back to Main Menu");
        System.out.print("Select action: ");

        String actionStr = readLine(scanner);
        if (actionStr == null || "0".equals(actionStr)) return;

        if ("1".equals(actionStr)) {
            handleManualMove(scanner, dataLoader, timetable, scheduler);
        } else if ("2".equals(actionStr)) {
            handleManualRemove(scanner, dataLoader, timetable, scheduler);
        } else {
            System.out.println("[!] Invalid selection. Returning to main menu.");
        }
    }

    private static void handleManualMove(Scanner scanner, DataLoader dataLoader,
                                         Timetable timetable, Scheduler scheduler) {
        List<Session> sessions = timetable.getAllSessions();
        if (sessions.isEmpty()) {
            System.out.println("[!] No sessions available.");
            return;
        }

        System.out.println("\n[Available Sessions]");
        for (int i = 0; i < sessions.size(); i++) {
            Session s = sessions.get(i);
            String current = s.isScheduled()
                    ? s.getAssignedSlot() + " in " + s.getAssignedRoom().getRoomId()
                    : "UNSCHEDULED (" + s.getFailureCategory() + ")";
            System.out.printf(" %2d. %-10s | Year %d | %dh | Req: %-10s | Current: %s%n",
                    i + 1, s.getSessionCode(), s.getCourse().getYearGroup(),
                    s.getDurationHours(), s.getRequiredRoomType(), current);
        }

        System.out.print("Enter session number or session code (e.g., SENG201-T, or 0 to cancel): ");
        String sel = readLine(scanner);
        if (sel == null || "0".equals(sel)) return;

        Session targetSession = resolveSessionSelection(sel, sessions, timetable);
        if (targetSession == null) {
            System.out.println("[!] Session not found: " + sel);
            return;
        }

        System.out.println("\nSelected: " + targetSession.getSessionCode()
                + " (" + targetSession.getCourse().getCourseTitle() + ", "
                + targetSession.getDurationHours() + "h, "
                + targetSession.getCourse().getStudentCount() + " students, requires "
                + targetSession.getRequiredRoomType() + ")");
        if (targetSession.isScheduled()) {
            System.out.println("Current : " + targetSession.getAssignedSlot()
                    + " in " + targetSession.getAssignedRoom().getRoomId());
        }

        System.out.println("\nAvailable Rooms:");
        for (Room r : dataLoader.getRooms()) {
            System.out.printf(" - %-5s (%-10s, capacity %d)%n", r.getRoomId(), r.getRoomType(), r.getCapacity());
        }

        System.out.print("Enter target day (Mon/Tue/Wed/Thu/Fri): ");
        String dayInput = readLine(scanner);
        if (dayInput == null) return;
        String normalizedDay = TimeSlot.normalizeDay(dayInput);
        if (normalizedDay == null) {
            System.out.println("[X] HC-04 Working hours: Invalid day '" + dayInput + "'. Move cancelled (rollback).");
            return;
        }

        System.out.print("Enter target start hour (9-16 or HH:00): ");
        String hourInput = readLine(scanner);
        if (hourInput == null) return;
        int startHour;
        try {
            startHour = TimeSlot.parseHourToken(hourInput);
        } catch (Exception e) {
            System.out.println("[X] HC-04 Working hours: Invalid hour '" + hourInput + "' (" + e.getMessage() + "). Move cancelled.");
            return;
        }
        int endHour = startHour + targetSession.getDurationHours();
        TimeSlot targetSlot = new TimeSlot(normalizedDay, startHour, endHour);

        System.out.print("Enter target room ID (e.g., A101): ");
        String roomId = readLine(scanner);
        if (roomId == null) return;
        Room targetRoom = dataLoader.findRoomById(roomId);
        if (targetRoom == null) {
            System.out.println("[X] Unknown room ID '" + roomId + "'. Move cancelled (rollback).");
            return;
        }

        String error = scheduler.tryManualMove(targetSession, targetSlot, targetRoom, dataLoader, timetable);
        if (error == null) {
            System.out.println("\n[OK] Moved " + targetSession.getSessionCode()
                    + " to " + targetSlot + " in " + targetRoom.getRoomId() + ".");
            printSessionSoftWarnings(targetSession, targetSlot, dataLoader, timetable, scheduler);
            timetable.printYearTimetable(targetSession.getCourse().getYearGroup());
            return;
        }

        System.out.println("\n[!] Move REJECTED due to hard constraint violation(s):");
        System.out.println(error);
        if (targetSession.isScheduled()) {
            System.out.println("[Rollback] Original assignment preserved: " + targetSession.getSessionCode()
                    + " -> " + targetSession.getAssignedSlot() + " in " + targetSession.getAssignedRoom().getRoomId() + ".");
        } else {
            System.out.println("[Rollback] Session remains unscheduled (" + targetSession.getFailureCategory() + ").");
        }

        List<String> alternatives = scheduler.findValidAlternatives(targetSession, dataLoader, timetable, 8);
        if (alternatives.isEmpty()) {
            System.out.println("\n[Info] No valid alternative (slot, room) found under current hard constraints.");
            return;
        }

        System.out.println("\n[Suggested Valid Alternatives for " + targetSession.getSessionCode() + "]");
        for (int i = 0; i < alternatives.size(); i++) {
            System.out.printf(" %d. %s%n", i + 1, alternatives.get(i));
        }
        System.out.print("Select an alternative number to apply (or 0 to keep original): ");
        String altChoiceStr = readLine(scanner);
        if (altChoiceStr == null || "0".equals(altChoiceStr)) {
            System.out.println("[Info] Kept original assignment.");
            return;
        }

        try {
            int altIdx = Integer.parseInt(altChoiceStr) - 1;
            if (altIdx < 0 || altIdx >= alternatives.size()) {
                System.out.println("[!] Invalid alternative number. Kept original assignment.");
                return;
            }
            String[] parts = alternatives.get(altIdx).split("\\|");
            TimeSlot altSlot = TimeSlot.parse(parts[0].trim());
            Room altRoom = dataLoader.findRoomById(parts[1].trim());
            String altErr = scheduler.tryManualMove(targetSession, altSlot, altRoom, dataLoader, timetable);
            if (altErr == null) {
                System.out.println("\n[OK] Applied alternative: " + targetSession.getSessionCode()
                        + " -> " + altSlot + " in " + altRoom.getRoomId() + ".");
                printSessionSoftWarnings(targetSession, altSlot, dataLoader, timetable, scheduler);
                timetable.printYearTimetable(targetSession.getCourse().getYearGroup());
            } else {
                System.out.println("[!] Alternative failed unexpectedly:\n" + altErr);
            }
        } catch (Exception e) {
            System.out.println("[!] Invalid selection. Kept original assignment.");
        }
    }

    private static void printSessionSoftWarnings(Session session, TimeSlot slot, DataLoader dataLoader,
                                                 Timetable timetable, Scheduler scheduler) {
        List<String> warnings = scheduler.evaluateSoftConstraints(session, slot, dataLoader, timetable);
        if (!warnings.isEmpty()) {
            System.out.println("[Soft Constraint Warnings for this Move]");
            for (String w : warnings) {
                System.out.println(" - " + w);
            }
        }
    }

    private static void handleManualRemove(Scanner scanner, DataLoader dataLoader,
                                           Timetable timetable, Scheduler scheduler) {
        List<Session> scheduled = timetable.getScheduledSessions();
        if (scheduled.isEmpty()) {
            System.out.println("[!] No scheduled sessions to remove.");
            return;
        }

        System.out.println("\n[Scheduled Sessions]");
        for (int i = 0; i < scheduled.size(); i++) {
            Session s = scheduled.get(i);
            System.out.printf(" %2d. %-10s | Year %d | %-17s | Room: %s%n",
                    i + 1, s.getSessionCode(), s.getCourse().getYearGroup(),
                    s.getAssignedSlot(), s.getAssignedRoom().getRoomId());
        }

        System.out.print("Enter session number or session code to remove (or 0 to cancel): ");
        String sel = readLine(scanner);
        if (sel == null || "0".equals(sel)) return;

        Session targetSession = resolveSessionSelection(sel, scheduled, timetable);
        if (targetSession == null || !targetSession.isScheduled()) {
            System.out.println("[!] Scheduled session not found: " + sel);
            return;
        }

        System.out.print("Confirm removal of " + targetSession.getSessionCode()
                + " (" + targetSession.getAssignedSlot() + ", " + targetSession.getAssignedRoom().getRoomId() + ")? (y/n): ");
        String confirm = readLine(scanner);
        if (confirm != null && confirm.equalsIgnoreCase("y")) {
            scheduler.removeSessionAssignment(targetSession, dataLoader, timetable);
            System.out.println("[OK] Removed " + targetSession.getSessionCode() + " from the timetable.");
            timetable.printYearTimetable(targetSession.getCourse().getYearGroup());
        } else {
            System.out.println("[Info] Removal cancelled.");
        }
    }

    private static Session resolveSessionSelection(String input, List<Session> list, Timetable timetable) {
        try {
            int idx = Integer.parseInt(input) - 1;
            if (idx >= 0 && idx < list.size()) {
                return list.get(idx);
            }
            return null;
        } catch (NumberFormatException e) {
            return timetable.findSessionByCode(input);
        }
    }

    private static void handleClassroomRequest(Scanner scanner, DataLoader dataLoader,
                                               Timetable timetable, Scheduler scheduler) {
        System.out.println("\n=== CLASSROOM REQUEST EMAIL DRAFT (SCREEN 7) ===");
        List<Session> noRoomSessions = timetable.getNoRoomSessions();
        if (noRoomSessions.isEmpty()) {
            System.out.println("[Info] No sessions are currently unscheduled due to room shortage (NO ROOM).");
            return;
        }

        System.out.println("Sessions Requiring External Room / Laboratory:");
        for (int i = 0; i < noRoomSessions.size(); i++) {
            Session s = noRoomSessions.get(i);
            System.out.printf(" %d. %-10s | Year %d | %d students | Requires: %s (%dh)%n",
                    i + 1, s.getSessionCode(), s.getCourse().getYearGroup(),
                    s.getCourse().getStudentCount(), s.getRequiredRoomType(), s.getDurationHours());
        }

        System.out.print("Select a session number (or 0 to cancel): ");
        String sel = readLine(scanner);
        if (sel == null || "0".equals(sel)) return;

        Session chosen;
        try {
            int idx = Integer.parseInt(sel) - 1;
            if (idx < 0 || idx >= noRoomSessions.size()) {
                System.out.println("[!] Invalid selection.");
                return;
            }
            chosen = noRoomSessions.get(idx);
        } catch (NumberFormatException e) {
            System.out.println("[!] Invalid number.");
            return;
        }

        TimeSlot suggestedSlot = scheduler.findSuggestedFreeSlotForRoomRequest(chosen, dataLoader, timetable);
        String emailDraft = scheduler.buildClassroomRequestEmail(chosen, suggestedSlot, dataLoader);

        System.out.println("\n--- GENERATED EMAIL DRAFT PREVIEW ---");
        System.out.println(emailDraft);
        System.out.println("--- END OF DRAFT ---");

        Path targetPath = Paths.get(OUTPUT_DIR, "classroom_request_" + chosen.getSessionCode() + ".txt");
        String overwriteNote = Files.exists(targetPath) ? " (existing file will be overwritten)" : "";
        System.out.print("Save this email draft to " + targetPath + overwriteNote + "? (y/n): ");
        String confirm = readLine(scanner);
        if (confirm != null && confirm.equalsIgnoreCase("y")) {
            try {
                String savedPath = scheduler.saveClassroomRequestEmail(chosen, emailDraft, OUTPUT_DIR);
                System.out.println("[OK] Classroom request email saved to: " + savedPath);
            } catch (IOException e) {
                System.out.println("[!] Failed to save email draft: " + e.getMessage());
            }
        } else {
            System.out.println("[Info] Draft was not saved.");
        }
    }

    private static void handleExportReports(DataLoader dataLoader, Timetable timetable) {
        System.out.println("\n=== EXPORT TIMETABLE & CONFLICT REPORTS ===");
        try {
            List<String> savedFiles = timetable.exportAllReports(OUTPUT_DIR, dataLoader);
            System.out.println("[OK] Exported " + savedFiles.size() + " report files:");
            for (String path : savedFiles) {
                System.out.println(" - " + path);
            }
        } catch (IOException e) {
            System.out.println("[!] Failed to export timetable reports: " + e.getMessage());
        }
    }
}
