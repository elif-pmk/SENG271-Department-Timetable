import java.util.Scanner;

public class Main {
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
            System.out.println("6. Manual Move / Remove Session (Checkpoint 3)");
            System.out.println("7. Generate Room Request Email Draft (Checkpoint 3)");
            System.out.println("8. Export Timetable to File (Checkpoint 3)");
            System.out.println("0. Exit");
            System.out.print("Select an option: ");

            String input = scanner.nextLine().trim();
            int choice;
            try {
                choice = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("[!] Invalid input. Please enter a number between 0 and 8.");
                continue;
            }

            switch (choice) {
                case 1:
                    dataLoader.loadAll("data");
                    dataLoader.printLoadSummary();
                    dataLoaded = true;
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
                    try {
                        int year = Integer.parseInt(scanner.nextLine().trim());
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
                case 7:
                case 8:
                    System.out.println("[Info] This feature is scheduled for Checkpoint 3 (Weeks 11-13).");
                    break;

                case 0:
                    System.out.println("Exiting system. Goodbye!");
                    scanner.close();
                    return;

                default:
                    System.out.println("[!] Invalid option. Please choose 0-8.");
            }
        }
    }
}
