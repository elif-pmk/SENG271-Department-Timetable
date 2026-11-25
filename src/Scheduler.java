import java.util.ArrayList;
import java.util.List;

public class Scheduler {
    private static final String[] DAYS = {"Mon", "Tue", "Wed", "Thu", "Fri"};

    public void generateTimetable(DataLoader data, Timetable timetable) {
        timetable.clear();

        List<Course> courses = data.getCourses();
        List<Room> rooms = data.getRooms();
        List<ConstraintRule> rules = data.getConstraints();

        // 1. Her ders icin -T (Teori) ve -L (Lab) oturum bloklarini olustur (SC-04: kesintisiz blok)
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

                    Room chosenRoom = null;
                    if (fixedRoomRule != null) {
                        Room r = data.findRoomById(fixedRoomRule.getValue());
                        if (r != null && isHardValid(session, fixedSlot, r, data, timetable)) {
                            chosenRoom = r;
                        }
                    } else {
                        for (Room r : rooms) {
                            if (isHardValid(session, fixedSlot, r, data, timetable)) {
                                chosenRoom = r;
                                break;
                            }
                        }
                    }

                    if (chosenRoom != null) {
                        session.assign(fixedSlot, chosenRoom);
                        checkAndLogSoftConstraints(session, fixedSlot, data, timetable);
                    } else {
                        String cat = hasAnyCapableRoom(session, rooms) ? "CONSTRAINT" : "NO ROOM";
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

            // Departmanda kapasite + oda tipini karsilayan hic oda yoksa dogrudan NO ROOM isaretle
            if (!hasAnyCapableRoom(session, rooms)) {
                session.markFailed("NO ROOM", "HC-05/HC-06: No " + session.getRequiredRoomType()
                        + " with capacity >= " + session.getCourse().getStudentCount() + " exists.");
                continue;
            }

            ConstraintRule fixedRoomRule = findMandatoryRule(rules, session, "FIXED_ROOM");
            List<Room> candidateRooms = new ArrayList<>();
            if (fixedRoomRule != null) {
                Room r = data.findRoomById(fixedRoomRule.getValue());
                if (r != null) candidateRooms.add(r);
            } else {
                candidateRooms.addAll(rooms);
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

        printGenerationSummary(timetable);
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
                    if (!strictSoft) {
                        checkAndLogSoftConstraints(session, candidateSlot, data, timetable);
                    }
                    return true;
                }
            }
        }
        return false;
    }

    private boolean isHardValid(Session session, TimeSlot slot, Room room,
                                DataLoader data, Timetable timetable) {
        Course course = session.getCourse();
        Instructor inst = data.findInstructorById(course.getInstructorId());

        if (!slot.isValid()) return false;                                     // HC-04
        if (!room.hasEnoughCapacity(course.getStudentCount())) return false;    // HC-05
        if (!room.hasCorrectType(session.getRequiredRoomType())) return false;  // HC-06
        if (!room.isAvailable(slot)) return false;                              // HC-09
        if (inst == null || !inst.isAvailable(slot)) return false;              // HC-07
        if (timetable.hasInstructorConflict(inst.getInstructorId(), slot)) return false; // HC-01
        if (timetable.hasRoomConflict(room.getRoomId(), slot)) return false;    // HC-02
        if (timetable.hasYearGroupConflict(course.getYearGroup(), slot)) return false;   // HC-03

        return true;
    }

    private boolean isSoftValid(Session session, TimeSlot slot, DataLoader data, Timetable timetable) {
        Course course = session.getCourse();
        Instructor inst = data.findInstructorById(course.getInstructorId());

        // SC-02: Hoca tercih saatleri
        if (inst != null && inst.hasPreferences() && !inst.isPreferred(slot)) {
            return false;
        }
        // SC-01: Lab oturumu teoriden sonra gelmeli (istisna yoksa)
        if ("L".equalsIgnoreCase(session.getSessionType()) && !isLabBeforeTheoryAllowed(data.getConstraints(), course.getCourseCode())) {
            Session theory = timetable.getScheduledTheorySession(course.getCourseCode());
            if (theory != null && theory.isScheduled()) {
                if (!comesAfter(slot, theory.getAssignedSlot())) {
                    return false;
                }
            }
        }
        // SC-03: Ogrenci programinda gun ici gereksiz bosluk olusturmama
        if (timetable.hasGapForYearOnDay(course.getYearGroup(), slot)) {
            return false;
        }
        return true;
    }

    private void checkAndLogSoftConstraints(Session session, TimeSlot slot, DataLoader data, Timetable timetable) {
        Course course = session.getCourse();
        Instructor inst = data.findInstructorById(course.getInstructorId());

        if (inst != null && inst.hasPreferences() && !inst.isPreferred(slot)) {
            timetable.addSoftWarning("[SC-02] " + session.getSessionCode() + " scheduled at " + slot
                    + " outside " + inst.getInstructorName() + "'s preferred hours.");
        }
        if ("L".equalsIgnoreCase(session.getSessionType()) && !isLabBeforeTheoryAllowed(data.getConstraints(), course.getCourseCode())) {
            Session theory = timetable.getScheduledTheorySession(course.getCourseCode());
            if (theory != null && theory.isScheduled() && !comesAfter(slot, theory.getAssignedSlot())) {
                timetable.addSoftWarning("[SC-01] " + session.getSessionCode() + " (" + slot
                        + ") is scheduled before or overlapping Theory (" + theory.getAssignedSlot() + ").");
            }
        }
        if (timetable.hasGapForYearOnDay(course.getYearGroup(), slot)) {
            timetable.addSoftWarning("[SC-03] Year " + course.getYearGroup() + " has an idle gap on "
                    + slot.getDay() + " around " + session.getSessionCode() + ".");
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
