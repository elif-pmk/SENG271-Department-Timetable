import java.util.ArrayList;
import java.util.List;

public class Timetable {
    private List<Session> allSessions;
    private List<String> softWarnings;
    private static final String[] DAYS = {"Mon", "Tue", "Wed", "Thu", "Fri"};

    public Timetable() {
        this.allSessions = new ArrayList<>();
        this.softWarnings = new ArrayList<>();
    }

    public void clear() {
        allSessions.clear();
        softWarnings.clear();
    }

    public void addSession(Session session) {
        allSessions.add(session);
    }

    public void addSoftWarning(String warning) {
        if (!softWarnings.contains(warning)) {
            softWarnings.add(warning);
        }
    }

    public List<Session> getAllSessions() {
        return allSessions;
    }

    public List<String> getSoftWarnings() {
        return softWarnings;
    }

    public List<Session> getScheduledSessions() {
        List<Session> list = new ArrayList<>();
        for (Session s : allSessions) {
            if (s.isScheduled()) list.add(s);
        }
        return list;
    }

    public List<Session> getUnscheduledSessions() {
        List<Session> list = new ArrayList<>();
        for (Session s : allSessions) {
            if (!s.isScheduled()) list.add(s);
        }
        return list;
    }

    // HC-01: Ayni hocaya ayni saatte iki ders atanamaz
    public boolean hasInstructorConflict(String instructorId, TimeSlot candidate) {
        for (Session s : getScheduledSessions()) {
            if (s.getCourse().getInstructorId().equalsIgnoreCase(instructorId)
                    && s.getAssignedSlot().overlapsWith(candidate)) {
                return true;
            }
        }
        return false;
    }

    // HC-02: Ayni odaya/laba ayni saatte iki ders atanamaz
    public boolean hasRoomConflict(String roomId, TimeSlot candidate) {
        for (Session s : getScheduledSessions()) {
            if (s.getAssignedRoom().getRoomId().equalsIgnoreCase(roomId)
                    && s.getAssignedSlot().overlapsWith(candidate)) {
                return true;
            }
        }
        return false;
    }

    // HC-03: Ayni sinif duzeyindeki (Year 1-4) dersler cakisamaz
    public boolean hasYearGroupConflict(int yearGroup, TimeSlot candidate) {
        for (Session s : getScheduledSessions()) {
            if (s.getCourse().getYearGroup() == yearGroup
                    && s.getAssignedSlot().overlapsWith(candidate)) {
                return true;
            }
        }
        return false;
    }

    public Session getScheduledTheorySession(String courseCode) {
        for (Session s : getScheduledSessions()) {
            if (s.getCourse().getCourseCode().equalsIgnoreCase(courseCode)
                    && "T".equalsIgnoreCase(s.getSessionType())) {
                return s;
            }
        }
        return null;
    }

    // SC-03: Ogrenci programinda ayni gun icinde bosluk (gap) kontrolu
    public boolean hasGapForYearOnDay(int yearGroup, TimeSlot candidate) {
        int minStart = candidate.getStartHour();
        int maxEnd = candidate.getEndHour();
        int totalHours = candidate.getDuration();
        int countOnDay = 0;

        for (Session s : getScheduledSessions()) {
            if (s.getCourse().getYearGroup() == yearGroup
                    && s.getAssignedSlot().getDay().equalsIgnoreCase(candidate.getDay())) {
                countOnDay++;
                minStart = Math.min(minStart, s.getAssignedSlot().getStartHour());
                maxEnd = Math.max(maxEnd, s.getAssignedSlot().getEndHour());
                totalHours += s.getAssignedSlot().getDuration();
            }
        }
        if (countOnDay == 0) return false;
        return (maxEnd - minStart) > totalHours;
    }

    // SCREEN 4: Sinif duzeyine gore haftalik tablo ve o sinifin yerlesemeyen dersleri
    public void printYearTimetable(int year) {
        System.out.println("\n==================== YEAR " + year + " WEEKLY TIMETABLE ====================");
        System.out.printf("%-13s | %-15s | %-15s | %-15s | %-15s | %-15s%n",
                "TIME", "Mon", "Tue", "Wed", "Thu", "Fri");
        System.out.println("----------------------------------------------------------------------------------------------------");

        for (int hour = 9; hour < 17; hour++) {
            String timeLabel = String.format("%02d:00-%02d:00", hour, hour + 1);
            String[] cells = new String[5];
            for (int d = 0; d < DAYS.length; d++) {
                cells[d] = findCellLabel(year, DAYS[d], hour);
            }
            System.out.printf("%-13s | %-15s | %-15s | %-15s | %-15s | %-15s%n",
                    timeLabel, cells[0], cells[1], cells[2], cells[3], cells[4]);
        }

        System.out.println("\n[Unscheduled Sessions for Year " + year + "]");
        boolean anyUnscheduled = false;
        for (Session s : getUnscheduledSessions()) {
            if (s.getCourse().getYearGroup() == year) {
                anyUnscheduled = true;
                System.out.println(" - " + s.getSessionCode() + " [" + s.getFailureCategory() + "]: " + s.getFailureReason());
            }
        }
        if (!anyUnscheduled) {
            System.out.println(" - None (All Year " + year + " sessions scheduled).");
        }
    }

    private String findCellLabel(int year, String day, int hour) {
        for (Session s : getScheduledSessions()) {
            if (s.getCourse().getYearGroup() == year
                    && s.getAssignedSlot().getDay().equalsIgnoreCase(day)
                    && hour >= s.getAssignedSlot().getStartHour()
                    && hour < s.getAssignedSlot().getEndHour()) {
                return s.getSessionCode() + "(" + s.getAssignedRoom().getRoomId() + ")";
            }
        }
        return "-";
    }

    // MENU 4: Tum yerlesen oturumlarin listesi
    public void printAllScheduledSessions() {
        System.out.println("\n=== ALL SCHEDULED SESSIONS ===");
        List<Session> scheduled = getScheduledSessions();
        if (scheduled.isEmpty()) {
            System.out.println("No sessions scheduled yet.");
            return;
        }
        for (Session s : scheduled) {
            System.out.printf("%-10s | Year %d | Inst: %-4s | %-17s | Room: %s (%s)%n",
                    s.getSessionCode(),
                    s.getCourse().getYearGroup(),
                    s.getCourse().getInstructorId(),
                    s.getAssignedSlot().toString(),
                    s.getAssignedRoom().getRoomId(),
                    s.getAssignedRoom().getRoomType());
        }
    }

    // SCREEN 5: Yerlesemeyen oturumlar (NO ROOM vs CONSTRAINT) + Soft Constraint uyarilari
    public void printConflictReport() {
        System.out.println("\n=== UNSCHEDULED SESSIONS & CONFLICT REPORT ===");

        System.out.println("\n[1] NO ROOM (Capacity / Room Type Shortage):");
        boolean hasNoRoom = false;
        for (Session s : getUnscheduledSessions()) {
            if ("NO ROOM".equalsIgnoreCase(s.getFailureCategory())) {
                hasNoRoom = true;
                System.out.println(" - " + s.getSessionCode() + " (Year " + s.getCourse().getYearGroup()
                        + ", " + s.getCourse().getStudentCount() + " students): " + s.getFailureReason());
            }
        }
        if (!hasNoRoom) System.out.println(" - None");

        System.out.println("\n[2] CONSTRAINT CONFLICTS (Instructor / Year / Fixed-Time):");
        boolean hasConstraint = false;
        for (Session s : getUnscheduledSessions()) {
            if (!"NO ROOM".equalsIgnoreCase(s.getFailureCategory())) {
                hasConstraint = true;
                System.out.println(" - " + s.getSessionCode() + " (Year " + s.getCourse().getYearGroup()
                        + ", Inst " + s.getCourse().getInstructorId() + "): " + s.getFailureReason());
            }
        }
        if (!hasConstraint) System.out.println(" - None");

        System.out.println("\n[3] SOFT CONSTRAINT WARNINGS (SC-01..SC-04):");
        if (softWarnings.isEmpty()) {
            System.out.println(" - None");
        } else {
            for (String w : softWarnings) {
                System.out.println(" - " + w);
            }
        }
    }
}