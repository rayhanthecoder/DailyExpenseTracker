package app.controller;

import app.dao.SettingDAO;
import app.model.Setting;
import app.session.UserSession;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class SettingsController {

    @FXML private TextField incomeField;
    @FXML private CheckBox savingCheckBox;

    @FXML
    public void initialize() {

        // If user is not logged in, redirect
        if (!UserSession.isLoggedIn()) {
            NavigationManager.navigate("LoginView.fxml");
            return;
        }

        int userId = UserSession.getInstance().getUser().getId();

        Setting s = SettingDAO.getSetting(userId);

        if (s != null) {
            incomeField.setText(String.format("%.2f", s.getMonthlyIncome()));
            savingCheckBox.setSelected(s.isSavingEnabled());
        }
    }

    @FXML
    private void saveSettings() {
        try {
            double income = Double.parseDouble(incomeField.getText().trim());
            boolean enabled = savingCheckBox.isSelected();
            int userId = UserSession.getInstance().getUser().getId();

            Setting setting = new Setting(userId, enabled, income);

            boolean ok = SettingDAO.updateSetting(setting);

            if (ok) {
                showAlert(Alert.AlertType.INFORMATION, "Saved", "Settings saved successfully.");
            } else {
                showAlert(Alert.AlertType.ERROR, "Error", "Could not save settings.");
            }

        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Invalid Income", "Please enter a valid number.");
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
