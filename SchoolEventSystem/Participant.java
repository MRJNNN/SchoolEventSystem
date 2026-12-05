
package schooleventsystem;

public class Participant {

    private String studentId;
    private String fullName;
    private String gradeSection;

    // Creates a participant using student information.
    public Participant(String studentId, String fullName,
                       String gradeSection) {

        setStudentId(studentId);
        setFullName(fullName);
        setGradeSection(gradeSection);
    }

    // Returns the student ID.
    public String getStudentId() {
        return studentId;
    }

    // Returns the student's full name.
    public String getFullName() {
        return fullName;
    }

    // Returns the student's grade and section.
    public String getGradeSection() {
        return gradeSection;
    }

    // Updates the student ID after validation.
    public void setStudentId(String studentId) {
        if (studentId == null || studentId.trim().isEmpty()) {
            throw new IllegalArgumentException("Student ID cannot be empty.");
        }
        this.studentId = studentId.trim();
    }

    // Updates the full name after validation.
    public void setFullName(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("Full name cannot be empty.");
        }
        this.fullName = fullName.trim();
    }

    // Updates the grade and section after validation.
    public void setGradeSection(String gradeSection) {
        if (gradeSection == null || gradeSection.trim().isEmpty()) {
            throw new IllegalArgumentException("Grade and section cannot be empty.");
        }
        this.gradeSection = gradeSection.trim();
    }

    // Returns readable participant information.
    @Override
    public String toString() {
        return "Student ID: " + studentId
                + "\nFull Name: " + fullName
                + "\nGrade and Section: " + gradeSection;
    }
}

