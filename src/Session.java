public class Session {
    private Course course;
    private String sessionType;
    private int durationHours;
    private String requiredRoomType;
    private TimeSlot assignedSlot;
    private Room assignedRoom;
    private String failureCategory;
    private String failureReason;

    public Session(Course course, String sessionType, int durationHours) {
        this.course = course;
        this.sessionType = sessionType;
        this.durationHours = durationHours;
        this.requiredRoomType = "L".equalsIgnoreCase(sessionType) ? "Laboratory" : "Classroom";
        this.failureCategory = "NONE";
        this.failureReason = "";
    }

    public String getSessionCode() {
        return course.getCourseCode() + "-" + sessionType;
    }

    public boolean isScheduled() {
        return assignedSlot != null && assignedRoom != null;
    }

    public void assign(TimeSlot slot, Room room) {
        this.assignedSlot = slot;
        this.assignedRoom = room;
        this.failureCategory = "NONE";
        this.failureReason = "";
    }

    public void clearAssignment() {
        this.assignedSlot = null;
        this.assignedRoom = null;
    }

    public void markFailed(String category, String reason) {
        this.assignedSlot = null;
        this.assignedRoom = null;
        this.failureCategory = category;
        this.failureReason = reason;
    }

    public Course getCourse() { return course; }
    public String getSessionType() { return sessionType; }
    public int getDurationHours() { return durationHours; }
    public String getRequiredRoomType() { return requiredRoomType; }
    public TimeSlot getAssignedSlot() { return assignedSlot; }
    public Room getAssignedRoom() { return assignedRoom; }
    public String getFailureCategory() { return failureCategory; }
    public String getFailureReason() { return failureReason; }
}
