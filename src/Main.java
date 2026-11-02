
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {

        // COURSE
        Course c1 = new Course("SENG301", "Algorithms", 3, 3, 0, 45, "CLASSROOM");

        System.out.println("Course Code: " + c1.getCourseCode());
        System.out.println("Course Title: " + c1.getCourseTitle());
        System.out.println("Year Group: " + c1.getYearGroup());
        System.out.println("Theory Hours: " + c1.getTheoryHours());
        System.out.println("Lab Hours: " + c1.getLabHours());
        System.out.println("Student Count: " + c1.getStudentCount());
        System.out.println("Room Type: " + c1.getRoomType());

        // ROOM
        Room room1 = new Room("B201", "CLASSROOM", 60);

        System.out.println("Room ID: " + room1.getRoomId());
        System.out.println("Room Capacity: " + room1.getCapacity());

        if (room1.hasEnoughCapacity(c1.getStudentCount())) {
            System.out.println("Room capacity is sufficient.");
        } else {
            System.out.println("Room capacity is insufficient.");
        }

        // TIME SLOT
        TimeSlot t1 = new TimeSlot("Monday", 9, 11);

        System.out.println("Day: " + t1.getDay());
        System.out.println("Start Hour: " + t1.getStartHour());
        System.out.println("End Hour: " + t1.getEndHour());

        if (t1.isValid()) {
            System.out.println("Time slot is valid.");
        } else {
            System.out.println("Time slot is invalid.");
        }
        Timetable timetable = new Timetable();
Scheduler scheduler = new Scheduler(timetable);

System.out.println("Scheduler Capacity Check: "
        + scheduler.checkRoomCapacity(c1, room1));

System.out.println("Scheduler Room Type Check: "
        + scheduler.checkRoomType(c1, room1));

System.out.println("Scheduler Time Check: "
        + scheduler.checkTimeSlot(t1));

scheduler.generateTimetable();

timetable.addAssignment("Monday 09:00 - SENG301 - B201");
timetable.addAssignment("Tuesday 11:00 - SENG201 - LAB101");

timetable.displayTimetable();   
        // MAIN MENU
        Scanner input = new Scanner(System.in);
        int choice = 0;

        while (choice != 3) {

            System.out.println("\nDEPARTMENT TIMETABLE SYSTEM");
            System.out.println("1. Generate Timetable");
            System.out.println("2. View Timetable");
            System.out.println("3. Exit");

            System.out.print("Enter your choice: ");
            choice = input.nextInt();

            if (choice == 1) {
                System.out.println("Generate Timetable selected.");
            } else if (choice == 2) {
                System.out.println("View Timetable selected.");
            } else if (choice == 3) {
                System.out.println("Exiting program...");
            } else {
                System.out.println("Invalid choice!");
            }
        }

        input.close();
    }
}

