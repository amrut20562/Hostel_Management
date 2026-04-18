package controller;

import db.DBConnection;
import model.Fee;
import model.Student;
import utils.AlertHelper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.ResourceBundle;

/**
 * Controller for the Fee Management screen.
 * Handles adding fees, marking as paid, and viewing fee records.
 */
public class FeeController implements Initializable {

    @FXML private ComboBox<Student> cmbStudent;
    @FXML private TextField txtAmount;
    @FXML private ComboBox<String> cmbStatus;
    @FXML private DatePicker datePicker;
    @FXML private TableView<Fee> tableFees;

    private ObservableList<Fee> feeList = FXCollections.observableArrayList();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Populate status dropdown
        cmbStatus.setItems(FXCollections.observableArrayList("Paid", "Unpaid"));
        loadStudentDropdown();
        loadFees();
    }

    /**
     * Adds a new fee record.
     */
    @FXML
    private void addFee() {
        Student selectedStudent = cmbStudent.getValue();
        String amountStr = txtAmount.getText().trim();
        String status = cmbStatus.getValue();

        if (selectedStudent == null || AlertHelper.isEmpty(amountStr) || status == null) {
            AlertHelper.showWarning("Validation Error", "Student, Amount, and Status are required!");
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountStr);
        } catch (NumberFormatException e) {
            AlertHelper.showWarning("Invalid Input", "Amount must be a valid number.");
            return;
        }

        // Payment date is required only if status is "Paid"
        String paymentDate = null;
        if ("Paid".equals(status)) {
            if (datePicker.getValue() == null) {
                AlertHelper.showWarning("Validation Error", "Payment date is required for Paid status.");
                return;
            }
            paymentDate = datePicker.getValue().toString();
        }

        Connection conn = DBConnection.getConnection();
        if (conn == null) {
            AlertHelper.showError("Database Error", "Cannot connect to database.");
            return;
        }

        try {
            String sql = "INSERT INTO fees (student_id, amount, status, payment_date) VALUES (?, ?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, selectedStudent.getStudentId());
            ps.setDouble(2, amount);
            ps.setString(3, status);
            ps.setString(4, paymentDate);
            ps.executeUpdate();

            AlertHelper.showInfo("Success", "Fee record added successfully!");
            clearForm();
            loadFees();
        } catch (Exception e) {
            AlertHelper.showError("Error", "Failed to add fee: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Marks the selected fee as "Paid" with today's date.
     */
    @FXML
    private void markAsPaid() {
        Fee selected = tableFees.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showWarning("No Selection", "Please select a fee record to mark as paid.");
            return;
        }

        if ("Paid".equals(selected.getStatus())) {
            AlertHelper.showInfo("Already Paid", "This fee is already marked as Paid.");
            return;
        }

        Connection conn = DBConnection.getConnection();
        if (conn == null) return;

        try {
            String sql = "UPDATE fees SET status = 'Paid', payment_date = ? WHERE fee_id = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, LocalDate.now().toString());
            ps.setInt(2, selected.getFeeId());
            ps.executeUpdate();

            AlertHelper.showInfo("Updated", "Fee marked as Paid!");
            loadFees();
        } catch (Exception e) {
            AlertHelper.showError("Error", "Failed to update fee: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Deletes the selected fee record.
     */
    @FXML
    private void deleteFee() {
        Fee selected = tableFees.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showWarning("No Selection", "Please select a fee record to delete.");
            return;
        }

        Connection conn = DBConnection.getConnection();
        if (conn == null) return;

        try {
            String sql = "DELETE FROM fees WHERE fee_id = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, selected.getFeeId());
            ps.executeUpdate();

            AlertHelper.showInfo("Deleted", "Fee record deleted!");
            loadFees();
        } catch (Exception e) {
            AlertHelper.showError("Error", "Failed to delete fee: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void refreshTable() {
        loadFees();
        loadStudentDropdown();
    }

    /**
     * Loads all fee records with student names (using JOIN).
     */
    private void loadFees() {
        feeList.clear();
        Connection conn = DBConnection.getConnection();
        if (conn == null) return;

        try {
            String sql = "SELECT f.*, s.name AS student_name " +
                         "FROM fees f " +
                         "JOIN students s ON f.student_id = s.student_id " +
                         "ORDER BY f.fee_id";
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Fee fee = new Fee(
                    rs.getInt("fee_id"),
                    rs.getInt("student_id"),
                    rs.getDouble("amount"),
                    rs.getString("status"),
                    rs.getString("payment_date")
                );
                fee.setStudentName(rs.getString("student_name"));
                feeList.add(fee);
            }
            tableFees.setItems(feeList);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Populates the student dropdown.
     */
    private void loadStudentDropdown() {
        ObservableList<Student> students = FXCollections.observableArrayList();
        Connection conn = DBConnection.getConnection();
        if (conn == null) return;

        try {
            PreparedStatement ps = conn.prepareStatement("SELECT * FROM students ORDER BY name");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                students.add(new Student(
                    rs.getInt("student_id"),
                    rs.getString("name"),
                    rs.getString("phone"),
                    rs.getString("email"),
                    rs.getString("course")
                ));
            }
            cmbStudent.setItems(students);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Clears the form fields.
     */
    private void clearForm() {
        cmbStudent.setValue(null);
        txtAmount.clear();
        cmbStatus.setValue(null);
        datePicker.setValue(null);
    }

    /**
     * Navigates back to the dashboard.
     */
    @FXML
    private void goBack() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/view/dashboard.fxml"));
            Stage stage = (Stage) tableFees.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Hostel_Management - Dashboard");
            stage.centerOnScreen();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
