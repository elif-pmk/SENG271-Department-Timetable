import java.util.ArrayList;

public class Timetable {

    ArrayList<String> assignments;

    public Timetable() {
        assignments = new ArrayList<>();
    }

    public void addAssignment(String assignment) {
        assignments.add(assignment);
    }

    public void displayTimetable() {
        System.out.println("WEEKLY TIMETABLE");

        if (assignments.isEmpty()) {
            System.out.println("No courses scheduled yet.");
        } else {
            for (String assignment : assignments) {
                System.out.println(assignment);
            }
        }
    }
}
