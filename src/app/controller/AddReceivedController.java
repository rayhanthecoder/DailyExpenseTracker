package app.controller;

import app.dao.ReceivedDAO;
import app.model.Received;
import app.model.User;
import app.session.UserSession;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import java.time.LocalDate;

public class AddReceivedController {

    @FXML private TextField amountField;
    @FXML private ComboBox<String> categoryCombo;
    @FXML private DatePicker datePicker;
    @FXML private TextField sourceField;

    @FXML
    public void initialize() {

        // Load categories
        categoryCombo.getItems().addAll(
                "Cash", "Bkash", "Nagad", "Bank"
        );

        // Set current date
        datePicker.setValue(LocalDate.now());
    }

    @FXML
    private void handleSave() {

        String amountText = amountField.getText().trim();
        String category = categoryCombo.getValue();
        LocalDate date = datePicker.getValue();
        String source = sourceField.getText().trim();

        // Basic validation
        if (amountText.isEmpty() || category == null || date == null || source.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Missing Info", "Please fill all fields.");
            return;
        }

        // Amount validation
        double amount;
        try {
            amount = Double.parseDouble(amountText);
            if (amount <= 0) {
                showAlert(Alert.AlertType.ERROR, "Invalid Amount", "Amount must be greater than 0.");
                return;
            }
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Invalid Amount", "Please enter a valid number.");
            return;
        }

        // Check user session
        User user = UserSession.getInstance().getUser();
        if (user == null) {
            showAlert(Alert.AlertType.ERROR, "Session Error", "Session expired. Please login again.");
            NavigationManager.navigate("LoginView.fxml");
            return;
        }

        // Create received object
        Received received = new Received();
        received.setId(0);
        received.setUserId(user.getId());
        received.setAmount(amount);
        received.setCategory(category);
        received.setDate(date);
        received.setSource(source); // saving source into note field

        // Save to DB
        boolean success = ReceivedDAO.insert(received);

        if (success) {
            showAlert(Alert.AlertType.INFORMATION, "Success", "Received money saved successfully.");
            NavigationManager.navigate("DashboardView.fxml");
        } else {
            showAlert(Alert.AlertType.ERROR, "Error", "Could not save received money.");
        }
    }

    @FXML
    private void handleBack() {
        NavigationManager.navigate("DashboardView.fxml");
    }

    private void showAlert(Alert.AlertType type, String title, String msg) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}
