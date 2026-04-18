package controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

/**
 * Controller for the Login screen.
 * Uses hardcoded admin credentials for simplicity.
 */
public class LoginController {

    @FXML private TextField txtUsername;
    @FXML private PasswordField txtPassword;
    @FXML private Label lblMessage;

    // Hardcoded admin credentials
    private static final String ADMIN_USER = "admin";
    private static final String ADMIN_PASS = "admin123";

    /**
     * Handles the login button click.
     */
    @FXML
    private void handleLogin() {
        String username = txtUsername.getText().trim();
        String password = txtPassword.getText().trim();

        if (username.isEmpty() || password.isEmpty()) {
            lblMessage.setText("Please enter both username and password.");
            return;
        }

        if (username.equals(ADMIN_USER) && password.equals(ADMIN_PASS)) {
            // Login successful - open dashboard
            try {
                Parent root = FXMLLoader.load(getClass().getResource("/view/dashboard.fxml"));
                Stage stage = (Stage) txtUsername.getScene().getWindow();
                stage.setScene(new Scene(root));
                stage.setTitle("Hostel_Management - Dashboard");
                stage.centerOnScreen();
            } catch (Exception e) {
                lblMessage.setText("Error loading dashboard.");
                e.printStackTrace();
            }
        } else {
            lblMessage.setText("Invalid username or password!");
        }
    }
}
