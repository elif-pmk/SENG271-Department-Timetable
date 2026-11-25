public class Course {
    private String courseCode;
    private String courseTitle;
    private int yearGroup;
    private String instructorId;
    private int theoryHours;
    private int labHours;
    private int studentCount;
    private String roomType;

    public Course(String code, String title, int year, String instructorId, int theory, int lab, int students) {
        this.courseCode = code;
        this.courseTitle = title;
        this.yearGroup = year;
        this.instructorId = instructorId;
        this.theoryHours = theory;
        this.labHours = lab;
        this.studentCount = students;
        this.roomType = (lab > 0) ? "Classroom+Laboratory" : "Classroom";
    }

    public Course(String code, String title, int year, int theory, int lab, int students, String type) {
        this(code, title, year, "UNKNOWN", theory, lab, students);
        this.roomType = type;
    }

    public String getCourseCode() { return courseCode; }
    public String getCourseTitle() { return courseTitle; }
    public int getYearGroup() { return yearGroup; }
    public String getInstructorId() { return instructorId; }
    public int getTheoryHours() { return theoryHours; }
    public int getLabHours() { return labHours; }
    public int getStudentCount() { return studentCount; }
    public String getRoomType() { return roomType; }
}
