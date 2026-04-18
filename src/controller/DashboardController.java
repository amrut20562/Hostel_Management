package controller;

import db.DBConnection;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.stage.Stage;

import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ResourceBundle;

/**
 * Controller for the Dashboard screen.
 * Displays summary stats and provides navigation to all modules.
 */
public class DashboardController implements Initializable {

    @FXML private Label lblTotalStudents;
    @FXML private Label lblTotalRooms;
    @FXML private Label lblAvailableRooms;
    @FXML private Label lblPendingFees;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        loadStats();
    }

    /**
     * Loads summary statistics from the database.
     */
    private void loadStats() {
        Connection conn = DBConnection.getConnection();
        if (conn == null) {
            utils.AlertHelper.showError("Database Error", "Cannot connect to database. Please check your MySQL settings.");
            return;
        }

        try {
            // Total students
            PreparedStatement ps1 = conn.prepareStatement("SELECT COUNT(*) FROM students");
            ResultSet rs1 = ps1.executeQuery();
            if (rs1.next()) lblTotalStudents.setText(String.valueOf(rs1.getInt(1)));

            // Total rooms
            PreparedStatement ps2 = conn.prepareStatement("SELECT COUNT(*) FROM rooms");
            ResultSet rs2 = ps2.executeQuery();
            if (rs2.next()) lblTotalRooms.setText(String.valueOf(rs2.getInt(1)));

            // Available rooms (where occupied < capacity)
            PreparedStatement ps3 = conn.prepareStatement("SELECT COUNT(*) FROM rooms WHERE occupied < capacity");
            ResultSet rs3 = ps3.executeQuery();
            if (rs3.next()) lblAvailableRooms.setText(String.valueOf(rs3.getInt(1)));

            // Unpaid fees count
            PreparedStatement ps4 = conn.prepareStatement("SELECT COUNT(*) FROM fees WHERE status = 'Unpaid'");
            ResultSet rs4 = ps4.executeQuery();
            if (rs4.next()) lblPendingFees.setText(String.valueOf(rs4.getInt(1)));

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Navigation methods - each opens a different management screen.
     */
    @FXML
    private void openStudents() {
        navigateTo("/view/students.fxml", "Student Management");
    }

    @FXML
    private void openRooms() {
        navigateTo("/view/rooms.fxml", "Room Management");
    }

    @FXML
    private void openAllocations() {
        navigateTo("/view/allocations.fxml", "Room Allocation");
    }

    @FXML
    private void openFees() {
        navigateTo("/view/fees.fxml", "Fee Management");
    }

    @FXML
    private void handleLogout() {
        navigateTo("/view/login.fxml", "Hostel_Management - Login");
    }

    /**
     * Helper method to navigate to a different screen.
     */
    private void navigateTo(String fxmlPath, String title) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource(fxmlPath));
            Stage stage = (Stage) lblTotalStudents.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle(title);
            stage.centerOnScreen();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
