import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class DataLoader {
    private List<Instructor> instructors = new ArrayList<>();
    private List<Room> rooms = new ArrayList<>();
    private List<Course> courses = new ArrayList<>();
    private List<ConstraintRule> constraints = new ArrayList<>();
    private List<String> warnings = new ArrayList<>();

    public void loadAll(String dataDir) {
        instructors.clear();
        rooms.clear();
        courses.clear();
        constraints.clear();
        warnings.clear();

        loadInstructors(new File(dataDir, "instructors.txt").getPath());
        loadRooms(new File(dataDir, "rooms.csv").getPath());
        loadCourses(new File(dataDir, "courses.csv").getPath());
        loadConstraints(new File(dataDir, "constraints.txt").getPath());
    }

    public boolean hasLoadedData() {
        return !instructors.isEmpty() && !rooms.isEmpty() && !courses.isEmpty();
    }

    private void loadInstructors(String filePath) {
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            int lineNum = 0;
            while ((line = br.readLine()) != null) {
                lineNum++;
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;

                String[] parts = line.split("\\|");
                if (parts.length < 4) {
                    warnings.add("instructors.txt line " + lineNum + ": Missing columns, skipped.");
                    continue;
                }
                try {
                    String id = parts[0].trim();
                    String name = parts[1].trim();
                    String unavailStr = parts[2].trim();
                    String prefStr = parts[3].trim();

                    if (id.isEmpty() || name.isEmpty()) {
                        warnings.add("instructors.txt line " + lineNum + ": Empty instructorId or name, skipped.");
                        continue;
                    }
                    if (findInstructorById(id) != null) {
                        warnings.add("instructors.txt line " + lineNum + ": Duplicate instructorId '" + id + "', skipped.");
                        continue;
                    }

                    Instructor inst = new Instructor(id, name);
                    if (!unavailStr.equalsIgnoreCase("NONE")) {
                        for (String s : unavailStr.split(",")) {
                            inst.addUnavailableSlot(TimeSlot.parse(s.trim()));
                        }
                    }
                    if (!prefStr.equalsIgnoreCase("NONE")) {
                        for (String s : prefStr.split(",")) {
                            inst.addPreferredSlot(TimeSlot.parse(s.trim()));
                        }
                    }
                    instructors.add(inst);
                } catch (Exception e) {
                    warnings.add("instructors.txt line " + lineNum + ": Invalid data (" + e.getMessage() + "), skipped.");
                }
            }
        } catch (IOException e) {
            warnings.add("Could not read file " + filePath + ": " + e.getMessage());
        }
    }

    private void loadRooms(String filePath) {
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            int lineNum = 0;
            while ((line = br.readLine()) != null) {
                lineNum++;
                line = line.trim();
                if (line.isEmpty() || lineNum == 1 && line.startsWith("roomId")) continue;

                String[] parts = line.split(",");
                if (parts.length < 3) {
                    warnings.add("rooms.csv line " + lineNum + ": Missing columns, skipped.");
                    continue;
                }
                try {
                    String id = parts[0].trim();
                    String type = parts[1].trim();
                    int cap = Integer.parseInt(parts[2].trim());

                    if (id.isEmpty()) {
                        warnings.add("rooms.csv line " + lineNum + ": Empty roomId, skipped.");
                        continue;
                    }
                    if (findRoomById(id) != null) {
                        warnings.add("rooms.csv line " + lineNum + ": Duplicate roomId '" + id + "', skipped.");
                        continue;
                    }
                    if (!type.equalsIgnoreCase("Classroom") && !type.equalsIgnoreCase("Laboratory")) {
                        warnings.add("rooms.csv line " + lineNum + ": Invalid room type '" + type + "', skipped.");
                        continue;
                    }
                    if (cap <= 0) {
                        warnings.add("rooms.csv line " + lineNum + ": Room capacity must be > 0, skipped.");
                        continue;
                    }

                    Room room = new Room(id, type, cap);

                    if (parts.length >= 4 && !parts[3].trim().equalsIgnoreCase("NONE")) {
                        for (String s : parts[3].trim().split(";")) {
                            room.addUnavailableSlot(TimeSlot.parse(s.trim()));
                        }
                    }
                    rooms.add(room);
                } catch (Exception e) {
                    warnings.add("rooms.csv line " + lineNum + ": Invalid number or format (" + e.getMessage() + "), skipped.");
                }
            }
        } catch (IOException e) {
            warnings.add("Could not read file " + filePath + ": " + e.getMessage());
        }
    }

    private void loadCourses(String filePath) {
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            int lineNum = 0;
            while ((line = br.readLine()) != null) {
                lineNum++;
                line = line.trim();
                if (line.isEmpty() || lineNum == 1 && line.startsWith("courseCode")) continue;

                String[] parts = line.split(",");
                if (parts.length < 7) {
                    warnings.add("courses.csv line " + lineNum + ": Missing columns, skipped.");
                    continue;
                }
                try {
                    String code = parts[0].trim();
                    String title = parts[1].trim();
                    int year = Integer.parseInt(parts[2].trim());
                    String instId = parts[3].trim();
                    int theory = Integer.parseInt(parts[4].trim());
                    int lab = Integer.parseInt(parts[5].trim());
                    int students = Integer.parseInt(parts[6].trim());

                    if (code.isEmpty() || title.isEmpty()) {
                        warnings.add("courses.csv line " + lineNum + ": Empty courseCode or title, skipped.");
                        continue;
                    }
                    if (findCourseByCode(code) != null) {
                        warnings.add("courses.csv line " + lineNum + ": Duplicate courseCode '" + code + "', skipped.");
                        continue;
                    }
                    if (year < 1 || year > 4) {
                        warnings.add("courses.csv line " + lineNum + ": Year group must be 1-4 for " + code + ", skipped.");
                        continue;
                    }
                    if (theory < 0 || lab < 0 || (theory == 0 && lab == 0)) {
                        warnings.add("courses.csv line " + lineNum + ": Invalid theory/lab hours for " + code + ", skipped.");
                        continue;
                    }
                    if (students <= 0) {
                        warnings.add("courses.csv line " + lineNum + ": Student count must be > 0 for " + code + ", skipped.");
                        continue;
                    }
                    if (findInstructorById(instId) == null) {
                        warnings.add("courses.csv line " + lineNum + ": Unknown instructorId '" + instId + "' for " + code + ", skipped.");
                        continue;
                    }
                    courses.add(new Course(code, title, year, instId, theory, lab, students));
                } catch (NumberFormatException e) {
                    warnings.add("courses.csv line " + lineNum + ": Non-numeric value (" + e.getMessage() + "), skipped.");
                }
            }
        } catch (IOException e) {
            warnings.add("Could not read file " + filePath + ": " + e.getMessage());
        }
    }

    private void loadConstraints(String filePath) {
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            int lineNum = 0;
            while ((line = br.readLine()) != null) {
                lineNum++;
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;

                String[] parts = line.split("\\|");
                if (parts.length < 5) {
                    warnings.add("constraints.txt line " + lineNum + ": Missing columns, skipped.");
                    continue;
                }
                String priority = parts[0].trim();
                String courseCode = parts[1].trim();
                String sessionType = parts[2].trim();
                String ruleType = parts[3].trim();
                String value = parts[4].trim();

                if (!priority.equalsIgnoreCase("MANDATORY") && !priority.equalsIgnoreCase("PREFERRED")) {
                    warnings.add("constraints.txt line " + lineNum + ": Invalid priority '" + priority + "', rule ignored.");
                    continue;
                }
                if (!sessionType.equalsIgnoreCase("T") && !sessionType.equalsIgnoreCase("L")) {
                    warnings.add("constraints.txt line " + lineNum + ": Invalid sessionType '" + sessionType + "', rule ignored.");
                    continue;
                }
                if (findCourseByCode(courseCode) == null) {
                    warnings.add("constraints.txt line " + lineNum + ": Unknown courseCode '" + courseCode + "', rule ignored.");
                    continue;
                }
                if ("FIXED_ROOM".equalsIgnoreCase(ruleType) && findRoomById(value) == null) {
                    warnings.add("constraints.txt line " + lineNum + ": Unknown roomId '" + value + "', rule ignored.");
                    continue;
                }
                if ("FIXED_TIME".equalsIgnoreCase(ruleType)) {
                    try {
                        TimeSlot.parse(value);
                    } catch (Exception e) {
                        warnings.add("constraints.txt line " + lineNum + ": Invalid time slot '" + value + "', rule ignored.");
                        continue;
                    }
                }
                constraints.add(new ConstraintRule(priority, courseCode, sessionType, ruleType, value));
            }
        } catch (IOException e) {
            warnings.add("Could not read file " + filePath + ": " + e.getMessage());
        }
    }

    public Instructor findInstructorById(String id) {
        for (Instructor i : instructors) {
            if (i.getInstructorId().equalsIgnoreCase(id)) return i;
        }
        return null;
    }

    public Course findCourseByCode(String code) {
        for (Course c : courses) {
            if (c.getCourseCode().equalsIgnoreCase(code)) return c;
        }
        return null;
    }

    public Room findRoomById(String id) {
        for (Room r : rooms) {
            if (r.getRoomId().equalsIgnoreCase(id)) return r;
        }
        return null;
    }

    public String formatLoadSummary() {
        StringBuilder sb = new StringBuilder();
        sb.append("\n=== DATA LOADING SUMMARY ===\n");
        sb.append("Loaded Instructors : ").append(instructors.size()).append("\n");
        sb.append("Loaded Rooms       : ").append(rooms.size()).append("\n");
        sb.append("Loaded Courses     : ").append(courses.size()).append("\n");
        sb.append("Loaded Constraints : ").append(constraints.size()).append("\n");
        if (!warnings.isEmpty()) {
            sb.append("\n[Warnings / Skipped Entries]\n");
            for (String w : warnings) {
                sb.append(" - ").append(w).append("\n");
            }
        }
        return sb.toString();
    }

    public void printLoadSummary() {
        System.out.print(formatLoadSummary());
    }

    public List<Instructor> getInstructors() { return instructors; }
    public List<Room> getRooms() { return rooms; }
    public List<Course> getCourses() { return courses; }
    public List<ConstraintRule> getConstraints() { return constraints; }
    public List<String> getWarnings() { return warnings; }
}
