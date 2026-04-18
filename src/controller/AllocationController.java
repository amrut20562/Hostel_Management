package controller;

import db.DBConnection;
import model.Allocation;
import model.Room;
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
import javafx.stage.Stage;

import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ResourceBundle;

/**
 * Controller for the Room Allocation screen.
 * Handles assigning rooms to students with capacity checks.
 */
public class AllocationController implements Initializable {

    @FXML private ComboBox<Student> cmbStudent;
    @FXML private ComboBox<Room> cmbRoom;
    @FXML private DatePicker datePicker;
    @FXML private TableView<Allocation> tableAllocations;

    private ObservableList<Allocation> allocationList = FXCollections.observableArrayList();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        loadStudentDropdown();
        loadRoomDropdown();
        loadAllocations();
    }

    /**
     * Allocates a room to a student.
     * Checks for capacity and prevents duplicate allocations.
     */
    @FXML
    private void allocateRoom() {
        Student selectedStudent = cmbStudent.getValue();
        Room selectedRoom = cmbRoom.getValue();

        if (selectedStudent == null || selectedRoom == null || datePicker.getValue() == null) {
            AlertHelper.showWarning("Validation Error", "Please fill all fields!");
            return;
        }

        Connection conn = DBConnection.getConnection();
        if (conn == null) {
            AlertHelper.showError("Database Error", "Cannot connect to database.");
            return;
        }

        try {
            // Check if student already has an allocation
            PreparedStatement checkDup = conn.prepareStatement(
                "SELECT COUNT(*) FROM allocations WHERE student_id = ?");
            checkDup.setInt(1, selectedStudent.getStudentId());
            ResultSet rsDup = checkDup.executeQuery();
            if (rsDup.next() && rsDup.getInt(1) > 0) {
                AlertHelper.showWarning("Duplicate", "This student is already allocated a room!");
                return;
            }

            // Check room capacity
            PreparedStatement checkCap = conn.prepareStatement(
                "SELECT occupied, capacity FROM rooms WHERE room_id = ?");
            checkCap.setInt(1, selectedRoom.getRoomId());
            ResultSet rsCap = checkCap.executeQuery();
            if (rsCap.next()) {
                int occupied = rsCap.getInt("occupied");
                int capacity = rsCap.getInt("capacity");
                if (occupied >= capacity) {
                    AlertHelper.showWarning("Room Full", "This room is already at full capacity!");
                    return;
                }
            }

            // Insert allocation
            String sql = "INSERT INTO allocations (student_id, room_id, date_of_joining) VALUES (?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, selectedStudent.getStudentId());
            ps.setInt(2, selectedRoom.getRoomId());
            ps.setString(3, datePicker.getValue().toString());
            ps.executeUpdate();

            // Update room occupancy (+1)
            PreparedStatement updateRoom = conn.prepareStatement(
                "UPDATE rooms SET occupied = occupied + 1 WHERE room_id = ?");
            updateRoom.setInt(1, selectedRoom.getRoomId());
            updateRoom.executeUpdate();

            AlertHelper.showInfo("Success", "Room allocated successfully!");
            loadAllocations();
            loadRoomDropdown(); // Refresh room dropdown to update availability
        } catch (Exception e) {
            AlertHelper.showError("Error", "Failed to allocate room: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Removes the selected allocation and updates room occupancy.
     */
    @FXML
    private void removeAllocation() {
        Allocation selected = tableAllocations.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showWarning("No Selection", "Please select an allocation to remove.");
            return;
        }

        Connection conn = DBConnection.getConnection();
        if (conn == null) return;

        try {
            // Delete allocation
            String sql = "DELETE FROM allocations WHERE allocation_id = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, selected.getAllocationId());
            ps.executeUpdate();

            // Update room occupancy (-1)
            PreparedStatement updateRoom = conn.prepareStatement(
                "UPDATE rooms SET occupied = occupied - 1 WHERE room_id = ? AND occupied > 0");
            updateRoom.setInt(1, selected.getRoomId());
            updateRoom.executeUpdate();

            AlertHelper.showInfo("Removed", "Allocation removed successfully!");
            loadAllocations();
            loadRoomDropdown();
        } catch (Exception e) {
            AlertHelper.showError("Error", "Failed to remove allocation: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void refreshTable() {
        loadAllocations();
        loadStudentDropdown();
        loadRoomDropdown();
    }

    /**
     * Loads all allocations with student names and room info (using JOIN).
     */
    private void loadAllocations() {
        allocationList.clear();
        Connection conn = DBConnection.getConnection();
        if (conn == null) return;

        try {
            String sql = "SELECT a.*, s.name AS student_name, " +
                         "CONCAT('Room ', r.room_id, ' (', r.room_type, ')') AS room_info " +
                         "FROM allocations a " +
                         "JOIN students s ON a.student_id = s.student_id " +
                         "JOIN rooms r ON a.room_id = r.room_id " +
                         "ORDER BY a.allocation_id";
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Allocation alloc = new Allocation(
                    rs.getInt("allocation_id"),
                    rs.getInt("student_id"),
                    rs.getInt("room_id"),
                    rs.getString("date_of_joining")
                );
                alloc.setStudentName(rs.getString("student_name"));
                alloc.setRoomInfo(rs.getString("room_info"));
                allocationList.add(alloc);
            }
            tableAllocations.setItems(allocationList);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Populates the student dropdown with all students.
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
     * Populates the room dropdown with available rooms only.
     */
    private void loadRoomDropdown() {
        ObservableList<Room> rooms = FXCollections.observableArrayList();
        Connection conn = DBConnection.getConnection();
        if (conn == null) return;

        try {
            PreparedStatement ps = conn.prepareStatement(
                "SELECT * FROM rooms WHERE occupied < capacity ORDER BY room_id");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                rooms.add(new Room(
                    rs.getInt("room_id"),
                    rs.getString("room_type"),
                    rs.getInt("capacity"),
                    rs.getInt("occupied")
                ));
            }
            cmbRoom.setItems(rooms);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Navigates back to the dashboard.
     */
    @FXML
    private void goBack() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/view/dashboard.fxml"));
            Stage stage = (Stage) tableAllocations.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Hostel_Management - Dashboard");
            stage.centerOnScreen();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
