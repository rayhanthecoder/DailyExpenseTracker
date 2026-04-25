package app.controller;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;

public class NavigationManager {

    private static Stage mainStage;

    public static void setStage(Stage stage) {
        mainStage = stage;
    }

    public static void navigate(String fxmlFile) {
        try {
            // Only the file name should be passed: "DashboardView.fxml"
            String path = "/app/view/" + fxmlFile;
            FXMLLoader loader = new FXMLLoader(NavigationManager.class.getResource(path));
            if (loader.getLocation() == null) {
                throw new IOException("FXML not found: " + path);
            }
            Parent root = loader.load();
            Scene scene = new Scene(root);
            mainStage.setScene(scene);
            mainStage.show();
        } catch (IOException e) {
            System.err.println("❌ FXML file not found or failed to load: " + fxmlFile);
            e.printStackTrace();
        }
    }
}
