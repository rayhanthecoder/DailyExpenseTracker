package app.controller;

import app.dao.ExpenseDAO;
import app.model.Expense;
import app.session.UserSession;
import app.model.User;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import java.time.LocalDate;

public class AddExpenseController {

    @FXML private TextField titleField;
    @FXML private TextField amountField;
    @FXML private ComboBox<String> categoryBox;
    @FXML private DatePicker datePicker;

    @FXML
    public void initialize() {

        // Load categories
        categoryBox.getItems().addAll(
                "Food", "Transport", "Bills", "Shopping", "Other"
        );

        // Default date = today
        datePicker.setValue(LocalDate.now());
    }

    @FXML
    private void saveExpense() {

        String title = titleField.getText().trim();
        String amountText = amountField.getText().trim();
        String category = categoryBox.getValue();
        LocalDate date = datePicker.getValue();

        // Basic validation
        if (title.isEmpty() || amountText.isEmpty() || category == null || date == null) {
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

        // Get user
        User user = UserSession.getInstance().getUser();
        if (user == null) {
            showAlert(Alert.AlertType.ERROR, "Session Error", "User session expired! Please login again.");
            NavigationManager.navigate("LoginView.fxml");
            return;
        }

        // Create expense
        Expense expense = new Expense(
                0,
                user.getId(),
                category,
                title,
                amount,
                date.toString()
        );

        // Save to DB
        boolean success = ExpenseDAO.addExpense(expense);

        if (success) {
            showAlert(Alert.AlertType.INFORMATION, "Success", "Expense saved successfully.");
            NavigationManager.navigate("DashboardView.fxml");
        } else {
            showAlert(Alert.AlertType.ERROR, "Error", "Could not save expense.");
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
