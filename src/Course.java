public class Course {

    String courseCode;
    String courseTitle;
    int yearGroup;
    int theoryHours;
    int labHours;
    int studentCount;
    String roomType;


    public Course(String code, String title, int year, int theory, int lab, int students, String type) {
      
       courseCode = code;
       courseTitle = title;
       yearGroup = year;
       theoryHours = theory;
       labHours = lab;
       studentCount = students;
       roomType = type;
   }
}
