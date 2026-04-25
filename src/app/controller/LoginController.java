package app.controller;

import app.dao.UserDAO;
import app.model.User;
import app.session.UserSession;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/**
 * Controller for LoginView.fxml
 */
public class LoginController {

    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;

    @FXML
    private void handleLogin() {
        String email = emailField.getText().trim();
        String pass = passwordField.getText();

        if (email.isEmpty() || pass.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Input Required", "Please enter email and password.");
            return;
        }

        User user = UserDAO.login(email, pass);
        if (user != null) {
            UserSession.createSession(user);
            NavigationManager.navigate("DashboardView.fxml");
        } else {
            showAlert(Alert.AlertType.ERROR, "Login Failed", "Invalid credentials. Please try again.");
        }
    }

    @FXML
    private void goToRegister() {
        NavigationManager.navigate("RegisterView.fxml");
    }

    private void showAlert(Alert.AlertType t, String title, String msg) {
        Alert a = new Alert(t);
        a.setTitle(title);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}
