import java.util.ArrayList;

public class Instructor {

    String instructorId;
    String instructorName;

    ArrayList<String> unavailableTimes;
    ArrayList<String> preferredTimes;

    public Instructor(String id, String name) {
        instructorId = id;
        instructorName = name;

        unavailableTimes = new ArrayList<>();
        preferredTimes = new ArrayList<>();
    }

    public void addUnavailableTime(String time) {
        unavailableTimes.add(time);
    }

    public void addPreferredTime(String time) {
        preferredTimes.add(time);
    }

    public boolean isAvailable(String time) {
        return !unavailableTimes.contains(time);
    }
}
