import java.util.ArrayList;
import java.util.List;

public class Timetable {
    private List<String> scheduledSessions;

    public Timetable() {
        this.scheduledSessions = new ArrayList<>();
    }

    public void addSession(String sessionDetails) {
        this.scheduledSessions.add(sessionDetails);
    }

    public List<String> getScheduledSessions() {
        return scheduledSessions;
    }

    public void printTimetable() {
        System.out.println("=== WEEKLY TIMETABLE ===");
        if (scheduledSessions.isEmpty()) {
            System.out.println("No sessions scheduled yet.");
        } else {
            for (String session : scheduledSessions) {
                System.out.println(session);
            }
        }
    }
}
