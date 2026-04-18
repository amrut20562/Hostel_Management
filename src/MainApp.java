import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Main entry point for the Hostel Management System.
 * Launches the JavaFX application with the Login screen.
 */
public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/view/login.fxml"));
            Scene scene = new Scene(root);
            primaryStage.setScene(scene);
            primaryStage.setTitle("Hostel Management System - Login");
            primaryStage.setResizable(true);
            primaryStage.centerOnScreen();
            primaryStage.show();
        } catch (Exception e) {
            System.err.println("Failed to load login screen!");
            e.printStackTrace();
        }
    }

    /**
     * Closes DB connection when the app exits.
     */
    @Override
    public void stop() {
        db.DBConnection.closeConnection();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
