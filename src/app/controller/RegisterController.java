package app.controller;

import app.dao.UserDAO;
import app.model.User;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/**
 * Controller for RegisterView.fxml
 */
public class RegisterController {

    @FXML private TextField nameField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;

    @FXML
    private void handleRegister() {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String pass = passwordField.getText();
        String pass2 = confirmPasswordField.getText();

        if (name.isEmpty() || email.isEmpty() || pass.isEmpty() || pass2.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Missing Info", "Please fill all fields.");
            return;
        }

        if (!pass.equals(pass2)) {
            showAlert(Alert.AlertType.ERROR, "Password Mismatch", "Passwords do not match.");
            return;
        }

        User newUser = new User(0, name, email, pass, 0.0);
        boolean ok = UserDAO.register(newUser);

        if (ok) {
            showAlert(Alert.AlertType.INFORMATION, "Success", "Account created. You can login now.");
            NavigationManager.navigate("LoginView.fxml");
        } else {
            showAlert(Alert.AlertType.ERROR, "Registration Failed", "Email may already exist or database error.");
        }
    }

    @FXML
    private void goToLogin() {
        NavigationManager.navigate("LoginView.fxml");
    }

    private void showAlert(Alert.AlertType t, String title, String msg) {
        Alert a = new Alert(t);
        a.setTitle(title);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}
