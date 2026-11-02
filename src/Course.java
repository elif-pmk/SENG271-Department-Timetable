public class Course {

  private
    String courseCode;
    private String courseTitle;
    private int yearGroup;
    private int theoryHours;
    private int labHours;
    private int studentCount;
    private String roomType;


    public Course(String code, String title, int year, int theory, int lab, int students, String type) {
      
       this.courseCode = code;
       this.courseTitle = title;
       this.yearGroup = year;
       this.theoryHours = theory;
       this.labHours = lab;
       this.studentCount = students;
       this.roomType = type;
   }
   public String getCourseCode() {
        return courseCode;
    }

    public String getCourseTitle() {
        return courseTitle;
    }

    public int getYearGroup() {
        return yearGroup;
    }

    public int getTheoryHours() {
        return theoryHours;
    }

    public int getLabHours() {
        return labHours;
    }

    public int getStudentCount() {
        return studentCount;
    }

    public String getRoomType() {
        return roomType;
    }
}
