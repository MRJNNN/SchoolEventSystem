public class Participant {
    // Attributes
    private String studentID;
    private String studentName;
    private String gradeLevel;
    private String section;

    // Constructor
    public Participant(String studentID, String studentName, String gradeLevel, String section) {
        this.studentID = studentID;
        this.studentName = studentName;
        this.gradeLevel = gradeLevel;
        this.section = section;
    }

    // Getters
    public String getStudentID() {
        return studentID;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getGradeLevel() {
        return gradeLevel;
    }

    public String getSection() {
        return section;
    }

    // Method to display participant details
    public void displayParticipant() {
        System.out.println("Student ID: " + studentID);
        System.out.println("Name: " + studentName);
        System.out.println("Grade Level: " + gradeLevel);
        System.out.print
