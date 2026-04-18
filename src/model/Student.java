package model;

/**
 * Represents a student in the hostel system.
 */
public class Student {
    private int studentId;
    private String name;
    private String phone;
    private String email;
    private String course;

    // Default constructor
    public Student() {}

    // Constructor with all fields
    public Student(int studentId, String name, String phone, String email, String course) {
        this.studentId = studentId;
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.course = course;
    }

    // Constructor without ID (for new students)
    public Student(String name, String phone, String email, String course) {
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.course = course;
    }

    // Getters and Setters
    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getCourse() { return course; }
    public void setCourse(String course) { this.course = course; }

    @Override
    public String toString() {
        return studentId + " - " + name;
    }
}
