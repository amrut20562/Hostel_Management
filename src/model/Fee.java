package model;

/**
 * Represents a fee record for a student.
 */
public class Fee {
    private int feeId;
    private int studentId;
    private double amount;
    private String status;       // "Paid" or "Unpaid"
    private String paymentDate;

    // Extra field for display
    private String studentName;

    // Default constructor
    public Fee() {}

    // Constructor with all fields
    public Fee(int feeId, int studentId, double amount, String status, String paymentDate) {
        this.feeId = feeId;
        this.studentId = studentId;
        this.amount = amount;
        this.status = status;
        this.paymentDate = paymentDate;
    }

    // Getters and Setters
    public int getFeeId() { return feeId; }
    public void setFeeId(int feeId) { this.feeId = feeId; }

    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getPaymentDate() { return paymentDate; }
    public void setPaymentDate(String paymentDate) { this.paymentDate = paymentDate; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
}
