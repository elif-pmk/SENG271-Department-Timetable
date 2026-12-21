import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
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

    public void clearSoftWarnings() {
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

    public List<Session> getNoRoomSessions() {
        List<Session> list = new ArrayList<>();
        for (Session s : getUnscheduledSessions()) {
            if ("NO ROOM".equalsIgnoreCase(s.getFailureCategory())) {
                list.add(s);
            }
        }
        return list;
    }

    public Session findSessionByCode(String sessionCode) {
        if (sessionCode == null) return null;
        for (Session s : allSessions) {
            if (s.getSessionCode().equalsIgnoreCase(sessionCode.trim())) {
                return s;
            }
        }
        return null;
    }

    // HC-01: Ayni hocaya ayni saatte iki ders atanamaz
    public boolean hasInstructorConflict(String instructorId, TimeSlot candidate) {
        return findInstructorConflict(instructorId, candidate, null) != null;
    }

    public Session findInstructorConflict(String instructorId, TimeSlot candidate, Session excludedSession) {
        for (Session s : getScheduledSessions()) {
            if (s == excludedSession) continue;
            if (s.getCourse().getInstructorId().equalsIgnoreCase(instructorId)
                    && s.getAssignedSlot().overlapsWith(candidate)) {
                return s;
            }
        }
        return null;
    }

    // HC-02: Ayni odaya/laba ayni saatte iki ders atanamaz
    public boolean hasRoomConflict(String roomId, TimeSlot candidate) {
        return findRoomConflict(roomId, candidate, null) != null;
    }

    public Session findRoomConflict(String roomId, TimeSlot candidate, Session excludedSession) {
        for (Session s : getScheduledSessions()) {
            if (s == excludedSession) continue;
            if (s.getAssignedRoom().getRoomId().equalsIgnoreCase(roomId)
                    && s.getAssignedSlot().overlapsWith(candidate)) {
                return s;
            }
        }
        return null;
    }

    // HC-03: Ayni sinif duzeyindeki (Year 1-4) dersler cakisamaz
    public boolean hasYearGroupConflict(int yearGroup, TimeSlot candidate) {
        return findYearGroupConflict(yearGroup, candidate, null) != null;
    }

    public Session findYearGroupConflict(int yearGroup, TimeSlot candidate, Session excludedSession) {
        for (Session s : getScheduledSessions()) {
            if (s == excludedSession) continue;
            if (s.getCourse().getYearGroup() == yearGroup
                    && s.getAssignedSlot().overlapsWith(candidate)) {
                return s;
            }
        }
        return null;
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

    public Session getScheduledLabSession(String courseCode) {
        for (Session s : getScheduledSessions()) {
            if (s.getCourse().getCourseCode().equalsIgnoreCase(courseCode)
                    && "L".equalsIgnoreCase(s.getSessionType())) {
                return s;
            }
        }
        return null;
    }

    // SC-03: Ogrenci programinda ayni gun icinde bosluk (gap) kontrolu
    public boolean hasGapForYearOnDay(int yearGroup, TimeSlot candidate) {
        return hasGapForYearOnDay(yearGroup, candidate, null);
    }

    public boolean hasGapForYearOnDay(int yearGroup, TimeSlot candidate, Session excludedSession) {
        return getMaxIdleGapForYearOnDay(yearGroup, candidate, excludedSession) > 0;
    }

    public int getMaxIdleGapForYearOnDay(int yearGroup, TimeSlot candidate, Session excludedSession) {
        List<TimeSlot> slotsOnDay = new ArrayList<>();
        slotsOnDay.add(candidate);

        for (Session s : getScheduledSessions()) {
            if (s == excludedSession) continue;
            if (s.getCourse().getYearGroup() == yearGroup
                    && s.getAssignedSlot().getDay().equalsIgnoreCase(candidate.getDay())) {
                slotsOnDay.add(s.getAssignedSlot());
            }
        }
        if (slotsOnDay.size() < 2) return 0;

        slotsOnDay.sort(Comparator.comparingInt(TimeSlot::getStartHour));
        int maxGap = 0;
        int prevEnd = slotsOnDay.get(0).getEndHour();
        for (int i = 1; i < slotsOnDay.size(); i++) {
            TimeSlot curr = slotsOnDay.get(i);
            if (curr.getStartHour() > prevEnd) {
                maxGap = Math.max(maxGap, curr.getStartHour() - prevEnd);
            }
            prevEnd = Math.max(prevEnd, curr.getEndHour());
        }
        return maxGap;
    }

    // SC-04: Ayni gun icinde bir hocanin kesintisiz maksimum ders saati
    public int getMaxConsecutiveTeachingHours(String instructorId, TimeSlot candidate, Session excludedSession) {
        List<TimeSlot> slotsOnDay = new ArrayList<>();
        slotsOnDay.add(candidate);

        for (Session s : getScheduledSessions()) {
            if (s == excludedSession) continue;
            if (s.getCourse().getInstructorId().equalsIgnoreCase(instructorId)
                    && s.getAssignedSlot().getDay().equalsIgnoreCase(candidate.getDay())) {
                slotsOnDay.add(s.getAssignedSlot());
            }
        }

        slotsOnDay.sort(Comparator.comparingInt(TimeSlot::getStartHour));
        int maxRun = 0;
        int currentStart = slotsOnDay.get(0).getStartHour();
        int currentEnd = slotsOnDay.get(0).getEndHour();
        for (int i = 1; i < slotsOnDay.size(); i++) {
            TimeSlot next = slotsOnDay.get(i);
            if (next.getStartHour() <= currentEnd) {
                currentEnd = Math.max(currentEnd, next.getEndHour());
            } else {
                maxRun = Math.max(maxRun, currentEnd - currentStart);
                currentStart = next.getStartHour();
                currentEnd = next.getEndHour();
            }
        }
        maxRun = Math.max(maxRun, currentEnd - currentStart);
        return maxRun;
    }

    // SCREEN 4: Sinif duzeyine gore haftalik tablo ve o sinifin yerlesemeyen dersleri
    public String formatYearTimetable(int year) {
        StringBuilder sb = new StringBuilder();
        sb.append("\n==================== YEAR ").append(year).append(" WEEKLY TIMETABLE ====================\n");
        sb.append(String.format("%-13s | %-15s | %-15s | %-15s | %-15s | %-15s%n",
                "TIME", "Mon", "Tue", "Wed", "Thu", "Fri"));
        sb.append("----------------------------------------------------------------------------------------------------\n");

        for (int hour = 9; hour < 17; hour++) {
            String timeLabel = String.format("%02d:00-%02d:00", hour, hour + 1);
            String[] cells = new String[5];
            for (int d = 0; d < DAYS.length; d++) {
                cells[d] = findCellLabel(year, DAYS[d], hour);
            }
            sb.append(String.format("%-13s | %-15s | %-15s | %-15s | %-15s | %-15s%n",
                    timeLabel, cells[0], cells[1], cells[2], cells[3], cells[4]));
        }

        sb.append("\n[Unscheduled Sessions for Year ").append(year).append("]\n");
        boolean anyUnscheduled = false;
        for (Session s : getUnscheduledSessions()) {
            if (s.getCourse().getYearGroup() == year) {
                anyUnscheduled = true;
                sb.append(" - ").append(s.getSessionCode())
                        .append(" [").append(s.getFailureCategory()).append("]: ")
                        .append(s.getFailureReason()).append("\n");
            }
        }
        if (!anyUnscheduled) {
            sb.append(" - None (All Year ").append(year).append(" sessions scheduled).\n");
        }
        return sb.toString();
    }

    public void printYearTimetable(int year) {
        System.out.print(formatYearTimetable(year));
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
    public String formatAllScheduledSessions() {
        StringBuilder sb = new StringBuilder();
        sb.append("\n=== ALL SCHEDULED SESSIONS ===\n");
        List<Session> scheduled = getScheduledSessions();
        if (scheduled.isEmpty()) {
            sb.append("No sessions scheduled yet.\n");
            return sb.toString();
        }
        for (Session s : scheduled) {
            sb.append(String.format("%-10s | %-34s | Year %d | Inst: %-4s | %-17s | Room: %s (%s)%n",
                    s.getSessionCode(),
                    s.getCourse().getCourseTitle(),
                    s.getCourse().getYearGroup(),
                    s.getCourse().getInstructorId(),
                    s.getAssignedSlot().toString(),
                    s.getAssignedRoom().getRoomId(),
                    s.getAssignedRoom().getRoomType()));
        }
        return sb.toString();
    }

    public void printAllScheduledSessions() {
        System.out.print(formatAllScheduledSessions());
    }

    // SCREEN 5: Yerlesemeyen oturumlar (NO ROOM vs CONSTRAINT) + Soft Constraint uyarilari
    public String formatConflictReport() {
        StringBuilder sb = new StringBuilder();
        sb.append("\n=== UNSCHEDULED SESSIONS & CONFLICT REPORT ===\n");

        sb.append("\n[1] NO ROOM (Capacity / Room Type Shortage):\n");
        boolean hasNoRoom = false;
        for (Session s : getUnscheduledSessions()) {
            if ("NO ROOM".equalsIgnoreCase(s.getFailureCategory())) {
                hasNoRoom = true;
                sb.append(" - ").append(s.getSessionCode())
                        .append(" (Year ").append(s.getCourse().getYearGroup())
                        .append(", ").append(s.getCourse().getStudentCount())
                        .append(" students): ").append(s.getFailureReason()).append("\n");
            }
        }
        if (!hasNoRoom) sb.append(" - None\n");

        sb.append("\n[2] CONSTRAINT CONFLICTS & MANUAL REMOVALS:\n");
        boolean hasConstraint = false;
        for (Session s : getUnscheduledSessions()) {
            if (!"NO ROOM".equalsIgnoreCase(s.getFailureCategory())) {
                hasConstraint = true;
                sb.append(" - ").append(s.getSessionCode())
                        .append(" [").append(s.getFailureCategory()).append("]")
                        .append(" (Year ").append(s.getCourse().getYearGroup())
                        .append(", Inst ").append(s.getCourse().getInstructorId())
                        .append("): ").append(s.getFailureReason()).append("\n");
            }
        }
        if (!hasConstraint) sb.append(" - None\n");

        sb.append("\n[3] SOFT CONSTRAINT WARNINGS (SC-01..SC-04):\n");
        if (softWarnings.isEmpty()) {
            sb.append(" - None\n");
        } else {
            for (String w : softWarnings) {
                sb.append(" - ").append(w).append("\n");
            }
        }
        return sb.toString();
    }

    public void printConflictReport() {
        System.out.print(formatConflictReport());
    }

    public String formatWarningsLog(List<String> inputWarnings) {
        StringBuilder sb = new StringBuilder();
        sb.append("=== SYSTEM WARNINGS LOG ===\n");
        sb.append("\n[1] Input Loading Warnings:\n");
        if (inputWarnings == null || inputWarnings.isEmpty()) {
            sb.append(" - None\n");
        } else {
            for (String w : inputWarnings) {
                sb.append(" - ").append(w).append("\n");
            }
        }
        sb.append("\n[2] Soft Constraint Warnings (SC-01..SC-04):\n");
        if (softWarnings.isEmpty()) {
            sb.append(" - None\n");
        } else {
            for (String w : softWarnings) {
                sb.append(" - ").append(w).append("\n");
            }
        }
        return sb.toString();
    }

    // MENU 8 / FR-08: Tum yil tablolari, oturum listesi, cakisma ve uyari raporlarini output/ altina kaydet
    public List<String> exportAllReports(String outputDir, DataLoader data) throws IOException {
        Path dirPath = Paths.get(outputDir);
        Files.createDirectories(dirPath);

        List<String> savedFiles = new ArrayList<>();
        for (int year = 1; year <= 4; year++) {
            Path yearPath = dirPath.resolve("timetable_year_" + year + ".txt");
            Files.writeString(yearPath, formatYearTimetable(year).trim() + System.lineSeparator(), StandardCharsets.UTF_8);
            savedFiles.add(yearPath.toString());
        }

        Path allSessionsPath = dirPath.resolve("all_scheduled_sessions.txt");
        Files.writeString(allSessionsPath, formatAllScheduledSessions().trim() + System.lineSeparator(), StandardCharsets.UTF_8);
        savedFiles.add(allSessionsPath.toString());

        Path unscheduledPath = dirPath.resolve("unscheduled_report.txt");
        Files.writeString(unscheduledPath, formatConflictReport().trim() + System.lineSeparator(), StandardCharsets.UTF_8);
        savedFiles.add(unscheduledPath.toString());

        Path warningsPath = dirPath.resolve("warnings_log.txt");
        List<String> inputWarnings = (data != null) ? data.getWarnings() : new ArrayList<>();
        Files.writeString(warningsPath, formatWarningsLog(inputWarnings).trim() + System.lineSeparator(), StandardCharsets.UTF_8);
        savedFiles.add(warningsPath.toString());

        return savedFiles;
    }
}