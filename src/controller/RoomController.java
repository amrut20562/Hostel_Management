package controller;

import db.DBConnection;
import model.Room;
import utils.AlertHelper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ResourceBundle;

/**
 * Controller for the Room Management screen.
 * Handles adding, viewing, deleting rooms, and filtering available rooms.
 */
public class RoomController implements Initializable {

    @FXML private TextField txtRoomId;
    @FXML private ComboBox<String> cmbRoomType;
    @FXML private TextField txtCapacity;
    @FXML private CheckBox chkAvailableOnly;
    @FXML private TableView<Room> tableRooms;

    private ObservableList<Room> roomList = FXCollections.observableArrayList();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Populate room type dropdown
        cmbRoomType.setItems(FXCollections.observableArrayList("Single", "Double"));
        loadRooms();
    }

    /**
     * Adds a new room to the database.
     */
    @FXML
    private void addRoom() {
        String roomIdStr = txtRoomId.getText().trim();
        String roomType = cmbRoomType.getValue();
        String capacityStr = txtCapacity.getText().trim();

        // Validate inputs
        if (AlertHelper.isEmpty(roomIdStr) || roomType == null || AlertHelper.isEmpty(capacityStr)) {
            AlertHelper.showWarning("Validation Error", "All fields are required!");
            return;
        }

        int roomId, capacity;
        try {
            roomId = Integer.parseInt(roomIdStr);
            capacity = Integer.parseInt(capacityStr);
        } catch (NumberFormatException e) {
            AlertHelper.showWarning("Invalid Input", "Room ID and Capacity must be numbers.");
            return;
        }

        Connection conn = DBConnection.getConnection();
        if (conn == null) {
            AlertHelper.showError("Database Error", "Cannot connect to database.");
            return;
        }

        try {
            String sql = "INSERT INTO rooms (room_id, room_type, capacity, occupied) VALUES (?, ?, ?, 0)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, roomId);
            ps.setString(2, roomType);
            ps.setInt(3, capacity);
            ps.executeUpdate();

            AlertHelper.showInfo("Success", "Room added successfully!");
            clearForm();
            loadRooms();
        } catch (Exception e) {
            if (e.getMessage().contains("Duplicate")) {
                AlertHelper.showError("Error", "Room ID " + roomId + " already exists!");
            } else {
                AlertHelper.showError("Error", "Failed to add room: " + e.getMessage());
            }
            e.printStackTrace();
        }
    }

    /**
     * Deletes the selected room.
     */
    @FXML
    private void deleteRoom() {
        Room selected = tableRooms.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showWarning("No Selection", "Please select a room to delete.");
            return;
        }

        if (selected.getOccupied() > 0) {
            AlertHelper.showWarning("Cannot Delete", "Room is occupied! Remove allocations first.");
            return;
        }

        Connection conn = DBConnection.getConnection();
        if (conn == null) return;

        try {
            String sql = "DELETE FROM rooms WHERE room_id = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, selected.getRoomId());
            ps.executeUpdate();

            AlertHelper.showInfo("Deleted", "Room deleted successfully!");
            loadRooms();
        } catch (Exception e) {
            AlertHelper.showError("Error", "Failed to delete room: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Refreshes the table data.
     */
    @FXML
    private void refreshTable() {
        loadRooms();
    }

    /**
     * Loads rooms from the database. Optionally filters available rooms only.
     */
    private void loadRooms() {
        roomList.clear();
        Connection conn = DBConnection.getConnection();
        if (conn == null) return;

        try {
            String sql;
            if (chkAvailableOnly != null && chkAvailableOnly.isSelected()) {
                sql = "SELECT * FROM rooms WHERE occupied < capacity ORDER BY room_id";
            } else {
                sql = "SELECT * FROM rooms ORDER BY room_id";
            }

            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Room r = new Room(
                    rs.getInt("room_id"),
                    rs.getString("room_type"),
                    rs.getInt("capacity"),
                    rs.getInt("occupied")
                );
                roomList.add(r);
            }
            tableRooms.setItems(roomList);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Clears the input form.
     */
    private void clearForm() {
        txtRoomId.clear();
        cmbRoomType.setValue(null);
        txtCapacity.clear();
    }

    /**
     * Navigates back to the dashboard.
     */
    @FXML
    private void goBack() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/view/dashboard.fxml"));
            Stage stage = (Stage) tableRooms.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Hostel_Management - Dashboard");
            stage.centerOnScreen();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
