package app;

import app.controller.NavigationManager;
import app.db.DBHelper;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Main JavaFX application.
 */
public class Main extends Application {

    private static Stage primaryStage;

    @Override
    public void start(Stage stage) throws Exception {
        // Initialize database (creates tables if needed)
        DBHelper.initDatabase();

        primaryStage = stage;
        NavigationManager.setStage(primaryStage);

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/app/view/LoginView.fxml"));
        Scene scene = new Scene(loader.load());

        stage.setTitle("Daily Expense Tracker - Login");
        stage.setScene(scene);
        stage.show();
    }

    public static Stage getPrimaryStage() {
        return primaryStage;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
