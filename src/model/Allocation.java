package model;

/**
 * Represents a room allocation for a student.
 */
public class Allocation {
    private int allocationId;
    private int studentId;
    private int roomId;
    private String dateOfJoining;

    // Extra fields for display in TableView (joined data)
    private String studentName;
    private String roomInfo;

    // Default constructor
    public Allocation() {}

    // Constructor with all fields
    public Allocation(int allocationId, int studentId, int roomId, String dateOfJoining) {
        this.allocationId = allocationId;
        this.studentId = studentId;
        this.roomId = roomId;
        this.dateOfJoining = dateOfJoining;
    }

    // Getters and Setters
    public int getAllocationId() { return allocationId; }
    public void setAllocationId(int allocationId) { this.allocationId = allocationId; }

    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }

    public int getRoomId() { return roomId; }
    public void setRoomId(int roomId) { this.roomId = roomId; }

    public String getDateOfJoining() { return dateOfJoining; }
    public void setDateOfJoining(String dateOfJoining) { this.dateOfJoining = dateOfJoining; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getRoomInfo() { return roomInfo; }
    public void setRoomInfo(String roomInfo) { this.roomInfo = roomInfo; }
}
