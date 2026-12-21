import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class Scheduler {
    private static final String[] DAYS = {"Mon", "Tue", "Wed", "Thu", "Fri"};

    public void generateTimetable(DataLoader data, Timetable timetable) {
        timetable.clear();

        List<Course> courses = data.getCourses();
        List<Room> rooms = data.getRooms();
        List<ConstraintRule> rules = data.getConstraints();

        // 1. Her ders icin -T (Teori) ve -L (Lab) kesintisiz oturum bloklarini olustur
        List<Session> allSessions = new ArrayList<>();
        for (Course c : courses) {
            if (c.getTheoryHours() > 0) {
                Session tSession = new Session(c, "T", c.getTheoryHours());
                allSessions.add(tSession);
                timetable.addSession(tSession);
            }
            if (c.getLabHours() > 0) {
                Session lSession = new Session(c, "L", c.getLabHours());
                allSessions.add(lSession);
                timetable.addSession(lSession);
            }
        }

        // SC-01 destegi: Teori (-T) oturumlarini Lab (-L) oturumlarindan once sirala
        allSessions.sort((a, b) -> {
            if (a.getSessionType().equals(b.getSessionType())) return 0;
            return "T".equalsIgnoreCase(a.getSessionType()) ? -1 : 1;
        });

        System.out.println("\n=== AUTOMATIC TIMETABLE GENERATION ===");
        System.out.println("Stage 1: Processing MANDATORY fixed constraints (HC-08)...");

        // ASAMA 1: MANDATORY FIXED_TIME ve FIXED_ROOM kurallarini uygula
        for (Session session : allSessions) {
            ConstraintRule fixedTimeRule = findMandatoryRule(rules, session, "FIXED_TIME");
            ConstraintRule fixedRoomRule = findMandatoryRule(rules, session, "FIXED_ROOM");

            if (fixedTimeRule != null) {
                try {
                    TimeSlot fixedSlot = TimeSlot.parse(fixedTimeRule.getValue());
                    if (fixedSlot.getDuration() != session.getDurationHours()) {
                        session.markFailed("CONSTRAINT", "HC-08: Fixed slot duration (" + fixedSlot.getDuration()
                                + "h) does not match required (" + session.getDurationHours() + "h).");
                        continue;
                    }

                    List<Room> candidateRooms = getCandidateRooms(session, fixedRoomRule, data, rooms);
                    Room chosenRoom = null;
                    for (Room r : candidateRooms) {
                        if (isHardValid(session, fixedSlot, r, data, timetable)) {
                            chosenRoom = r;
                            break;
                        }
                    }

                    if (chosenRoom != null) {
                        session.assign(fixedSlot, chosenRoom);
                    } else {
                        String cat = hasAnyCapableRoom(session, candidateRooms) ? "CONSTRAINT" : "NO ROOM";
                        session.markFailed(cat, "HC-08: Cannot satisfy mandatory slot " + fixedSlot
                                + " (instructor/year/room conflict or no suitable room).");
                    }
                } catch (Exception e) {
                    session.markFailed("CONSTRAINT", "Invalid fixed time rule: " + e.getMessage());
                }
            }
        }

        System.out.println("Stage 2: Scheduling remaining sessions with HC-01..HC-09 & SC-01..SC-04...");

        // ASAMA 2: Kalan oturumlari yerlestir
        for (Session session : allSessions) {
            if (session.isScheduled() || !"NONE".equals(session.getFailureCategory())) {
                continue;
            }

            ConstraintRule fixedRoomRule = findMandatoryRule(rules, session, "FIXED_ROOM");
            List<Room> candidateRooms = getCandidateRooms(session, fixedRoomRule, data, rooms);

            // Aday odalarda kapasite + oda tipini karsilayan hic oda yoksa dogrudan NO ROOM isaretle
            if (!hasAnyCapableRoom(session, candidateRooms)) {
                String scope = (fixedRoomRule != null)
                        ? "Mandatory fixed room " + fixedRoomRule.getValue() + " does not satisfy "
                        : "No ";
                session.markFailed("NO ROOM", "HC-05/HC-06: " + scope + session.getRequiredRoomType()
                        + " with capacity >= " + session.getCourse().getStudentCount() + " exists.");
                continue;
            }

            boolean placed = tryPlaceSession(session, candidateRooms, data, timetable, true);
            if (!placed) {
                placed = tryPlaceSession(session, candidateRooms, data, timetable, false);
            }

            if (!placed) {
                session.markFailed("CONSTRAINT", "No conflict-free slot found within Mon-Fri 09:00-17:00 "
                        + "(blocked by HC-01 instructor, HC-02 room, HC-03 year-group, or HC-07/09 availability).");
            }
        }

        recomputeSoftWarnings(data, timetable);
        printGenerationSummary(timetable);
    }

    private List<Room> getCandidateRooms(Session session, ConstraintRule fixedRoomRule,
                                         DataLoader data, List<Room> rooms) {
        List<Room> candidateRooms = new ArrayList<>();
        if (fixedRoomRule != null) {
            Room r = data.findRoomById(fixedRoomRule.getValue());
            if (r != null) candidateRooms.add(r);
        } else {
            candidateRooms.addAll(rooms);
        }
        return candidateRooms;
    }

    private boolean tryPlaceSession(Session session, List<Room> candidateRooms,
                                    DataLoader data, Timetable timetable, boolean strictSoft) {
        int duration = session.getDurationHours();
        for (String day : DAYS) {
            for (int start = 9; start + duration <= 17; start++) {
                TimeSlot candidateSlot = new TimeSlot(day, start, start + duration);
                for (Room room : candidateRooms) {
                    if (!isHardValid(session, candidateSlot, room, data, timetable)) {
                        continue;
                    }
                    if (strictSoft && !isSoftValid(session, candidateSlot, data, timetable)) {
                        continue;
                    }
                    session.assign(candidateSlot, room);
                    return true;
                }
            }
        }
        return false;
    }

    // Reused by both automatic scheduling and Option 6 manual move validation
    public boolean isHardValid(Session session, TimeSlot slot, Room room,
                               DataLoader data, Timetable timetable) {
        return validateHardConstraints(session, slot, room, data, timetable) == null;
    }

    public String validateHardConstraints(Session session, TimeSlot slot, Room room,
                                          DataLoader data, Timetable timetable) {
        Course course = session.getCourse();
        Instructor inst = data.findInstructorById(course.getInstructorId());
        List<String> violations = new ArrayList<>();

        // HC-04: Working hours
        if (slot == null || !slot.isValid()) {
            violations.add("[X] HC-04 Working hours: " + session.getSessionCode()
                    + " exceeds Mon-Fri 09:00-17:00 boundaries.");
        }
        if (room == null) {
            violations.add("[X] HC-05/HC-06 Room missing: Selected room does not exist.");
        } else {
            // HC-05: Room capacity
            if (!room.hasEnoughCapacity(course.getStudentCount())) {
                violations.add("[X] HC-05 Room capacity: " + room.getRoomId()
                        + " (cap " + room.getCapacity() + ") cannot fit "
                        + course.getStudentCount() + " students.");
            }
            // HC-06: Room type
            if (!room.hasCorrectType(session.getRequiredRoomType())) {
                violations.add("[X] HC-06 Room type mismatch: " + session.getSessionCode()
                        + " requires " + session.getRequiredRoomType()
                        + ", but " + room.getRoomId() + " is " + room.getRoomType() + ".");
            }
            // HC-09: Room availability
            if (slot != null && !room.isAvailable(slot)) {
                violations.add("[X] HC-09 Room unavailable: " + room.getRoomId()
                        + " is closed or unavailable on " + slot + ".");
            }
        }

        // HC-07: Instructor availability
        if (inst == null) {
            violations.add("[X] HC-07 Instructor missing: Unknown instructor '" + course.getInstructorId() + "'.");
        } else if (slot != null && !inst.isAvailable(slot)) {
            violations.add("[X] HC-07 Instructor unavailable: " + inst.getInstructorName()
                    + " (" + inst.getInstructorId() + ") is unavailable on " + slot + ".");
        }

        if (slot != null) {
            // HC-01: Instructor conflict (excluding the session being moved)
            if (inst != null) {
                Session instConflict = timetable.findInstructorConflict(inst.getInstructorId(), slot, session);
                if (instConflict != null) {
                    violations.add("[X] HC-01 Instructor conflict: " + inst.getInstructorName()
                            + " is already teaching " + instConflict.getSessionCode()
                            + " on " + instConflict.getAssignedSlot() + ".");
                }
            }
            // HC-02: Room conflict (excluding the session being moved)
            if (room != null) {
                Session roomConflict = timetable.findRoomConflict(room.getRoomId(), slot, session);
                if (roomConflict != null) {
                    violations.add("[X] HC-02 Room conflict: " + room.getRoomId()
                            + " is already used by " + roomConflict.getSessionCode()
                            + " on " + roomConflict.getAssignedSlot() + ".");
                }
            }
            // HC-03: Year-group conflict (excluding the session being moved)
            Session yearConflict = timetable.findYearGroupConflict(course.getYearGroup(), slot, session);
            if (yearConflict != null) {
                violations.add("[X] HC-03 Year-group conflict: Year " + course.getYearGroup()
                        + " already has " + yearConflict.getSessionCode()
                        + " on " + yearConflict.getAssignedSlot() + ".");
            }
        }

        return violations.isEmpty() ? null : String.join("\n", violations);
    }

    // HC-08 check for manual edits so mandatory fixed-time/fixed-room constraints cannot be silently broken
    public String validateMandatoryRules(Session session, TimeSlot slot, Room room, DataLoader data) {
        List<ConstraintRule> rules = data.getConstraints();
        List<String> violations = new ArrayList<>();

        ConstraintRule fixedTimeRule = findMandatoryRule(rules, session, "FIXED_TIME");
        if (fixedTimeRule != null && slot != null) {
            try {
                TimeSlot requiredSlot = TimeSlot.parse(fixedTimeRule.getValue());
                if (!requiredSlot.matches(slot)) {
                    violations.add("[X] HC-08 Fixed-time conflict: " + session.getSessionCode()
                            + " has a mandatory fixed slot at " + requiredSlot + ".");
                }
            } catch (Exception ignored) {
                // Invalid fixed time already handled during loading/generation
            }
        }

        ConstraintRule fixedRoomRule = findMandatoryRule(rules, session, "FIXED_ROOM");
        if (fixedRoomRule != null && room != null) {
            if (!room.getRoomId().equalsIgnoreCase(fixedRoomRule.getValue())) {
                violations.add("[X] HC-08 Fixed-room conflict: " + session.getSessionCode()
                        + " has a mandatory fixed room " + fixedRoomRule.getValue() + ".");
            }
        }

        return violations.isEmpty() ? null : String.join("\n", violations);
    }

    // OPTION 6 (FR-13): Manual move with HC-01..HC-09 validation and automatic rollback on failure
    public String tryManualMove(Session session, TimeSlot targetSlot, Room targetRoom,
                                DataLoader data, Timetable timetable) {
        TimeSlot prevSlot = session.getAssignedSlot();
        Room prevRoom = session.getAssignedRoom();
        String prevCategory = session.getFailureCategory();
        String prevReason = session.getFailureReason();

        if (targetSlot == null) {
            return "[X] HC-04 Working hours: Target time slot is invalid.";
        }
        if (targetSlot.getDuration() != session.getDurationHours()) {
            return "[X] Duration mismatch: " + session.getSessionCode() + " requires "
                    + session.getDurationHours() + " consecutive hour(s), got " + targetSlot.getDuration() + "h.";
        }

        List<String> allViolations = new ArrayList<>();
        String mandatoryError = validateMandatoryRules(session, targetSlot, targetRoom, data);
        if (mandatoryError != null) {
            allViolations.add(mandatoryError);
        }
        String hardError = validateHardConstraints(session, targetSlot, targetRoom, data, timetable);
        if (hardError != null) {
            allViolations.add(hardError);
        }

        if (!allViolations.isEmpty()) {
            // Explicit rollback to guarantee original state is preserved
            if (prevSlot != null && prevRoom != null) {
                session.assign(prevSlot, prevRoom);
            } else if (!"NONE".equals(prevCategory)) {
                session.markFailed(prevCategory, prevReason);
            } else {
                session.clearAssignment();
            }
            return String.join("\n", allViolations);
        }

        session.assign(targetSlot, targetRoom);
        recomputeSoftWarnings(data, timetable);
        return null;
    }

    // OPTION 6 (FR-13): Manual removal of an existing scheduled session
    public void removeSessionAssignment(Session session, DataLoader data, Timetable timetable) {
        session.markFailed("MANUAL", "Manually removed by coordinator.");
        recomputeSoftWarnings(data, timetable);
    }

    // OPTION 6: Suggest valid conflict-free (TimeSlot, Room) alternatives
    public List<String> findValidAlternatives(Session session, DataLoader data,
                                              Timetable timetable, int maxResults) {
        List<String> preferredOptions = new ArrayList<>();
        List<String> fallbackOptions = new ArrayList<>();
        List<Room> candidateRooms = getCandidateRooms(
                session, findMandatoryRule(data.getConstraints(), session, "FIXED_ROOM"), data, data.getRooms());
        int duration = session.getDurationHours();

        for (String day : DAYS) {
            for (int start = 9; start + duration <= 17; start++) {
                TimeSlot candidateSlot = new TimeSlot(day, start, start + duration);
                for (Room room : candidateRooms) {
                    if (session.isScheduled()
                            && session.getAssignedSlot().matches(candidateSlot)
                            && session.getAssignedRoom().getRoomId().equalsIgnoreCase(room.getRoomId())) {
                        continue;
                    }
                    if (validateMandatoryRules(session, candidateSlot, room, data) != null) {
                        continue;
                    }
                    if (!isHardValid(session, candidateSlot, room, data, timetable)) {
                        continue;
                    }
                    String entry = candidateSlot + " | " + room.getRoomId();
                    if (isSoftValid(session, candidateSlot, data, timetable)) {
                        preferredOptions.add(entry + " | Recommended");
                    } else {
                        fallbackOptions.add(entry + " | Soft Warning");
                    }
                }
            }
        }

        List<String> combined = new ArrayList<>();
        for (String s : preferredOptions) {
            if (combined.size() >= maxResults) break;
            combined.add(s);
        }
        for (String s : fallbackOptions) {
            if (combined.size() >= maxResults) break;
            combined.add(s);
        }
        return combined;
    }

    // OPTION 7 (FR-07): Find a conflict-free suggested time slot for a NO ROOM session
    public TimeSlot findSuggestedFreeSlotForRoomRequest(Session session, DataLoader data, Timetable timetable) {
        TimeSlot bestStrict = searchSlotWithoutRoom(session, data, timetable, true);
        if (bestStrict != null) return bestStrict;
        return searchSlotWithoutRoom(session, data, timetable, false);
    }

    private TimeSlot searchSlotWithoutRoom(Session session, DataLoader data,
                                           Timetable timetable, boolean strictSoft) {
        Course course = session.getCourse();
        Instructor inst = data.findInstructorById(course.getInstructorId());
        int duration = session.getDurationHours();

        for (String day : DAYS) {
            for (int start = 9; start + duration <= 17; start++) {
                TimeSlot candidate = new TimeSlot(day, start, start + duration);
                if (!candidate.isValid()) continue;
                if (inst == null || !inst.isAvailable(candidate)) continue;
                if (timetable.findInstructorConflict(inst.getInstructorId(), candidate, session) != null) continue;
                if (timetable.findYearGroupConflict(course.getYearGroup(), candidate, session) != null) continue;
                if (strictSoft && !isSoftValid(session, candidate, data, timetable)) continue;
                return candidate;
            }
        }
        return null;
    }

    // OPTION 7 (FR-07): Build formal classroom request email text
    public String buildClassroomRequestEmail(Session session, TimeSlot suggestedSlot, DataLoader data) {
        Course c = session.getCourse();
        Instructor inst = data.findInstructorById(c.getInstructorId());
        String instLabel = (inst != null)
                ? inst.getInstructorName() + " (" + inst.getInstructorId() + ")"
                : c.getInstructorId();
        String slotText = (suggestedSlot != null)
                ? suggestedSlot.toString() + " (conflict-free for Year " + c.getYearGroup() + " and instructor)"
                : "No completely conflict-free Mon-Fri 09:00-17:00 slot available; manual coordination required";

        StringBuilder sb = new StringBuilder();
        sb.append("To: Student Affairs Office <studentaffairs@university.edu>\n");
        sb.append("From: Department Course Timetable Coordinator (Software Engineering Department)\n");
        sb.append("Subject: Classroom / Laboratory Allocation Request - ")
                .append(session.getSessionCode()).append(" (").append(c.getCourseTitle()).append(")\n");
        sb.append("----------------------------------------------------------------------\n\n");
        sb.append("Dear Student Affairs Office,\n\n");
        sb.append("We kindly request assistance in allocating an external ")
                .append(session.getRequiredRoomType().toLowerCase())
                .append(" for the upcoming semester timetable, as our departmental facilities ")
                .append("do not currently have a suitable room with sufficient capacity.\n\n");
        sb.append("Session Details:\n");
        sb.append("  - Course Code & Title  : ").append(c.getCourseCode()).append(" - ").append(c.getCourseTitle()).append("\n");
        sb.append("  - Session Block        : ").append(session.getSessionCode())
                .append(" (").append(session.getDurationHours()).append(" consecutive hours)\n");
        sb.append("  - Year Group           : Year ").append(c.getYearGroup()).append("\n");
        sb.append("  - Instructor           : ").append(instLabel).append("\n");
        sb.append("  - Estimated Students   : ").append(c.getStudentCount()).append("\n");
        sb.append("  - Required Room Type   : ").append(session.getRequiredRoomType()).append("\n");
        sb.append("  - Suggested Time Slot  : ").append(slotText).append("\n");
        sb.append("  - Shortage Reason      : ").append(session.getFailureReason()).append("\n\n");
        sb.append("Please let us know if a ").append(session.getRequiredRoomType())
                .append(" accommodating at least ").append(c.getStudentCount())
                .append(" students can be assigned for the suggested time slot, or propose an available alternative.\n\n");
        sb.append("Thank you for your support.\n\n");
        sb.append("Sincerely,\n");
        sb.append("Department Course Timetable Coordinator\n");
        sb.append("Department of Software Engineering\n");
        return sb.toString();
    }

    // OPTION 7 (FR-14): Save email draft to output/classroom_request_<SessionCode>.txt
    public String saveClassroomRequestEmail(Session session, String emailContent, String outputDir) throws IOException {
        Path dirPath = Paths.get(outputDir);
        Files.createDirectories(dirPath);
        Path filePath = dirPath.resolve("classroom_request_" + session.getSessionCode() + ".txt");
        Files.writeString(filePath, emailContent, StandardCharsets.UTF_8);
        return filePath.toString();
    }

    public boolean isSoftValid(Session session, TimeSlot slot, DataLoader data, Timetable timetable) {
        Course course = session.getCourse();
        Instructor inst = data.findInstructorById(course.getInstructorId());

        // SC-02: Hoca tercih saatleri
        if (inst != null && inst.hasPreferences() && !inst.isPreferred(slot)) {
            return false;
        }
        // SC-01: Lab oturumu teoriden sonra gelmeli (istisna yoksa)
        if (!isLabBeforeTheoryAllowed(data.getConstraints(), course.getCourseCode())) {
            if ("L".equalsIgnoreCase(session.getSessionType())) {
                Session theory = timetable.getScheduledTheorySession(course.getCourseCode());
                if (theory != null && theory.isScheduled() && !comesAfter(slot, theory.getAssignedSlot())) {
                    return false;
                }
            } else if ("T".equalsIgnoreCase(session.getSessionType())) {
                Session lab = timetable.getScheduledLabSession(course.getCourseCode());
                if (lab != null && lab.isScheduled() && !comesAfter(lab.getAssignedSlot(), slot)) {
                    return false;
                }
            }
        }
        // SC-03: Pass 1'de ogrenci programinda gun ici bosluk olusturmama
        if (timetable.hasGapForYearOnDay(course.getYearGroup(), slot, session)) {
            return false;
        }
        // SC-04: Hoca ayni gun 4 ardisik ders saatini asmamali
        if (inst != null && timetable.getMaxConsecutiveTeachingHours(inst.getInstructorId(), slot, session) > 4) {
            return false;
        }
        return true;
    }

    public List<String> evaluateSoftConstraints(Session session, TimeSlot slot, DataLoader data, Timetable timetable) {
        List<String> warnings = new ArrayList<>();
        Course course = session.getCourse();
        Instructor inst = data.findInstructorById(course.getInstructorId());

        // SC-02
        if (inst != null && inst.hasPreferences() && !inst.isPreferred(slot)) {
            warnings.add("[WARN] SC-02: " + session.getSessionCode() + " scheduled at " + slot
                    + " outside " + inst.getInstructorName() + "'s preferred hours.");
        }
        // SC-01
        if (!isLabBeforeTheoryAllowed(data.getConstraints(), course.getCourseCode())) {
            if ("L".equalsIgnoreCase(session.getSessionType())) {
                Session theory = timetable.getScheduledTheorySession(course.getCourseCode());
                if (theory != null && theory.isScheduled() && !comesAfter(slot, theory.getAssignedSlot())) {
                    warnings.add("[WARN] SC-01: " + session.getSessionCode() + " (" + slot
                            + ") is scheduled before " + theory.getSessionCode() + " (" + theory.getAssignedSlot() + ").");
                }
            } else if ("T".equalsIgnoreCase(session.getSessionType())) {
                Session lab = timetable.getScheduledLabSession(course.getCourseCode());
                if (lab != null && lab.isScheduled() && !comesAfter(lab.getAssignedSlot(), slot)) {
                    warnings.add("[WARN] SC-01: " + lab.getSessionCode() + " (" + lab.getAssignedSlot()
                            + ") is scheduled before " + session.getSessionCode() + " (" + slot + ").");
                }
            }
        }
        // SC-03: Warn when daily idle gap exceeds 2 hours (SRS v2 §4.2)
        int maxGap = timetable.getMaxIdleGapForYearOnDay(course.getYearGroup(), slot, session);
        if (maxGap > 2) {
            warnings.add("[WARN] SC-03: Year " + course.getYearGroup() + " has a " + maxGap
                    + "-hour idle gap on " + slot.getDay() + ".");
        }
        // SC-04: Warn when instructor exceeds 4 consecutive teaching hours on a day (SRS v2 §4.2)
        if (inst != null) {
            int maxConsecutive = timetable.getMaxConsecutiveTeachingHours(inst.getInstructorId(), slot, session);
            if (maxConsecutive > 4) {
                warnings.add("[WARN] SC-04: " + inst.getInstructorName() + " exceeds 4 consecutive teaching hours on "
                        + slot.getDay() + " (" + maxConsecutive + "h).");
            }
        }
        return warnings;
    }

    public void recomputeSoftWarnings(DataLoader data, Timetable timetable) {
        timetable.clearSoftWarnings();
        for (Session s : timetable.getScheduledSessions()) {
            for (String w : evaluateSoftConstraints(s, s.getAssignedSlot(), data, timetable)) {
                timetable.addSoftWarning(w);
            }
        }
    }

    private boolean comesAfter(TimeSlot labSlot, TimeSlot theorySlot) {
        int labDay = dayIndex(labSlot.getDay());
        int theoryDay = dayIndex(theorySlot.getDay());
        if (labDay > theoryDay) return true;
        if (labDay == theoryDay) return labSlot.getStartHour() >= theorySlot.getEndHour();
        return false;
    }

    private int dayIndex(String day) {
        for (int i = 0; i < DAYS.length; i++) {
            if (DAYS[i].equalsIgnoreCase(day)) return i;
        }
        return -1;
    }

    private boolean hasAnyCapableRoom(Session session, List<Room> rooms) {
        for (Room r : rooms) {
            if (r.hasCorrectType(session.getRequiredRoomType())
                    && r.hasEnoughCapacity(session.getCourse().getStudentCount())) {
                return true;
            }
        }
        return false;
    }

    private ConstraintRule findMandatoryRule(List<ConstraintRule> rules, Session session, String ruleType) {
        for (ConstraintRule r : rules) {
            if (r.isMandatory()
                    && r.getCourseCode().equalsIgnoreCase(session.getCourse().getCourseCode())
                    && r.getSessionType().equalsIgnoreCase(session.getSessionType())
                    && r.getRuleType().equalsIgnoreCase(ruleType)) {
                return r;
            }
        }
        return null;
    }

    private boolean isLabBeforeTheoryAllowed(List<ConstraintRule> rules, String courseCode) {
        for (ConstraintRule r : rules) {
            if (r.getCourseCode().equalsIgnoreCase(courseCode)
                    && "ALLOW_LAB_BEFORE_THEORY".equalsIgnoreCase(r.getRuleType())
                    && "true".equalsIgnoreCase(r.getValue())) {
                return true;
            }
        }
        return false;
    }

    private void printGenerationSummary(Timetable timetable) {
        int total = timetable.getAllSessions().size();
        int scheduled = timetable.getScheduledSessions().size();
        int unscheduled = timetable.getUnscheduledSessions().size();

        System.out.println("\n--- SCHEDULING RESULT SUMMARY ---");
        System.out.println("Total Sessions Created : " + total);
        System.out.println("Successfully Scheduled : " + scheduled);
        System.out.println("Unscheduled Sessions   : " + unscheduled);
        System.out.println("Soft Constraint Notes  : " + timetable.getSoftWarnings().size());
    }
}
