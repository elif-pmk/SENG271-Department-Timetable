import java.util.ArrayList;
import java.util.List;

public class Scheduler {
    private Timetable timetable;
    private List<String> unscheduledSessions;

    public Scheduler(Timetable timetable) {
        this.timetable = timetable;
        this.unscheduledSessions = new ArrayList<>();
    }

    public boolean checkRoomCapacity(Course course, Room room) {
        return room.hasEnoughCapacity(course.getStudentCount());
    }

    public boolean checkRoomType(Course course, Room room) {
        return room.hasCorrectType(course.getRoomType());
    }

    public boolean checkTimeSlot(TimeSlot slot) {
        return slot.isValid();
    }

    public boolean checkInstructorAvailability(Instructor instructor, TimeSlot slot) {
        return instructor.isAvailable(slot);
    }

    public void generateTimetable() {
        System.out.println("Automatic timetable generation will be implemented in Code v3.");
    }

    public List<String> getUnscheduledSessions() {
        return unscheduledSessions;
    }

    public Timetable getTimetable() {
        return timetable;
    }
}