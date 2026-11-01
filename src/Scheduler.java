public class Scheduler {

    Timetable timetable;

    public Scheduler(Timetable timetable) {
        this.timetable = timetable;
    }

    public boolean checkRoomCapacity(Course course, Room room) {
        return room.hasEnoughCapacity(course.studentCount);
    }

    public boolean checkRoomType(Course course, Room room) {
        return room.hasCorrectType(course.roomType);
    }

    public boolean checkTimeSlot(TimeSlot slot) {
        return slot.isValid();
    }

    public void generateTimetable() {
        System.out.println("Timetable generation is not implemented yet.");
    }
}
