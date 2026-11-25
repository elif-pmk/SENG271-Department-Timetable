import java.util.ArrayList;
import java.util.List;

public class Instructor {
    private String instructorId;
    private String instructorName;
    private List<TimeSlot> unavailableSlots;
    private List<TimeSlot> preferredSlots;

    public Instructor(String instructorId, String instructorName) {
        this.instructorId = instructorId;
        this.instructorName = instructorName;
        this.unavailableSlots = new ArrayList<>();
        this.preferredSlots = new ArrayList<>();
    }

    public void addUnavailableSlot(TimeSlot slot) {
        this.unavailableSlots.add(slot);
    }

    public void addPreferredSlot(TimeSlot slot) {
        this.preferredSlots.add(slot);
    }

    public boolean isAvailable(TimeSlot slot) {
        for (TimeSlot u : unavailableSlots) {
            if (u.getDay().equalsIgnoreCase(slot.getDay()) &&
                u.getStartHour() < slot.getEndHour() &&
                slot.getStartHour() < u.getEndHour()) {
                return false;
            }
        }
        return true;
    }

    public boolean hasPreferences() {
        return !preferredSlots.isEmpty();
    }

    public boolean isPreferred(TimeSlot slot) {
        if (preferredSlots.isEmpty()) {
            return true;
        }
        for (TimeSlot p : preferredSlots) {
            if (p.getDay().equalsIgnoreCase(slot.getDay())
                    && slot.getStartHour() >= p.getStartHour()
                    && slot.getEndHour() <= p.getEndHour()) {
                return true;
            }
        }
        return false;
    }

    public String getInstructorId() {
        return instructorId;
    }

    public String getInstructorName() {
        return instructorName;
    }

    public List<TimeSlot> getUnavailableSlots() {
        return unavailableSlots;
    }

    public List<TimeSlot> getPreferredSlots() {
        return preferredSlots;
    }
}
