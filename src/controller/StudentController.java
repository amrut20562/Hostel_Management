package controller;

import db.DBConnection;
import model.Student;
import utils.AlertHelper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ResourceBundle;

/**
 * Controller for the Student Management screen.
 * Handles adding, viewing, and deleting students.
 */
public class StudentController implements Initializable {

    @FXML private TextField txtName;
    @FXML private TextField txtPhone;
    @FXML private TextField txtEmail;
    @FXML private TextField txtCourse;
    @FXML private TableView<Student> tableStudents;

    private ObservableList<Student> studentList = FXCollections.observableArrayList();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        loadStudents();
    }

    /**
     * Adds a new student to the database.
     */
    @FXML
    private void addStudent() {
        String name = txtName.getText().trim();
        String phone = txtPhone.getText().trim();
        String email = txtEmail.getText().trim();
        String course = txtCourse.getText().trim();

        // Validate inputs
        if (AlertHelper.isEmpty(name) || AlertHelper.isEmpty(phone) ||
            AlertHelper.isEmpty(email) || AlertHelper.isEmpty(course)) {
            AlertHelper.showWarning("Validation Error", "All fields are required!");
            return;
        }

        Connection conn = DBConnection.getConnection();
        if (conn == null) {
            AlertHelper.showError("Database Error", "Cannot connect to database.");
            return;
        }

        try {
            String sql = "INSERT INTO students (name, phone, email, course) VALUES (?, ?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, name);
            ps.setString(2, phone);
            ps.setString(3, email);
            ps.setString(4, course);
            ps.executeUpdate();

            AlertHelper.showInfo("Success", "Student added successfully!");
            clearForm();
            loadStudents();
        } catch (Exception e) {
            AlertHelper.showError("Error", "Failed to add student: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Deletes the selected student from the database.
     */
    @FXML
    private void deleteStudent() {
        Student selected = tableStudents.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showWarning("No Selection", "Please select a student to delete.");
            return;
        }

        Connection conn = DBConnection.getConnection();
        if (conn == null) return;

        try {
            String sql = "DELETE FROM students WHERE student_id = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, selected.getStudentId());
            ps.executeUpdate();

            AlertHelper.showInfo("Deleted", "Student deleted successfully!");
            loadStudents();
        } catch (Exception e) {
            AlertHelper.showError("Error", "Failed to delete student: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Loads all students from the database into the table.
     */
    @FXML
    private void refreshTable() {
        loadStudents();
    }

    private void loadStudents() {
        studentList.clear();
        Connection conn = DBConnection.getConnection();
        if (conn == null) return;

        try {
            String sql = "SELECT * FROM students ORDER BY student_id";
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Student s = new Student(
                    rs.getInt("student_id"),
                    rs.getString("name"),
                    rs.getString("phone"),
                    rs.getString("email"),
                    rs.getString("course")
                );
                studentList.add(s);
            }
            tableStudents.setItems(studentList);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Clears the input form.
     */
    private void clearForm() {
        txtName.clear();
        txtPhone.clear();
        txtEmail.clear();
        txtCourse.clear();
    }

    /**
     * Navigates back to the dashboard.
     */
    @FXML
    private void goBack() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/view/dashboard.fxml"));
            Stage stage = (Stage) tableStudents.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Hostel_Management - Dashboard");
            stage.centerOnScreen();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
