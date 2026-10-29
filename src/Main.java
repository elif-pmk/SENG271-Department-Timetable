import java.util.Scanner;

public class Main {
    public static void main(String[] args) {

        Scanner input = new Scanner(System.in);

        System.out.println("DEPARTMENT TIMETABLE SYSTEM");

        System.out.println("1. Generate Timetable");
        System.out.println("2. View Timetable");
        System.out.println("3. Exit");

        System.out.print("Enter your choice: ");
        int choice = input.nextInt();

        if (choice == 1) {
            System.out.println("Generate Timetable selected.");
        } else if (choice == 2) {
            System.out.println("View Timetable selected.");
        } else if (choice == 3) {
            System.out.println("Exiting program...");
        } else {
            System.out.println("Invalid choice!");
        }

        input.close();
    }
}