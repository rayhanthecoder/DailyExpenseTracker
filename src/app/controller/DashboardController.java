package app.controller;

import app.dao.ExpenseDAO;
import app.dao.ReceivedDAO;
import app.model.User;
import app.session.UserSession;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.chart.PieChart;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;

import java.time.YearMonth;
import java.util.Map;

public class DashboardController {

    @FXML private Label welcomeLabel;
    @FXML private ComboBox<String> monthComboBox;
    @FXML private ComboBox<Integer> yearComboBox;
    @FXML private Label incomeLabel;
    @FXML private Label totalExpenseLabel;
    @FXML private Label savingLabel;
    @FXML private Label highestCategoryLabel;
    @FXML private Label recordsCountLabel;
    @FXML private PieChart categoryPieChart;

//    // ===================== INITIAL LOAD =====================
//    @FXML
//    public void initialize() {
//
//        if (!UserSession.isLoggedIn()) {
//            NavigationManager.navigate("LoginView.fxml");
//            return;
//        }
//
//        User user = UserSession.getInstance().getUser();
//        welcomeLabel.setText("Welcome, " + user.getName() + "!");
//
//        loadMonthOptions();
//        monthComboBox.setValue(getCurrentMonthName());
//
//        updateDashboard();
//    }
    
    @FXML
        public void initialize() {

            if (!UserSession.isLoggedIn()) {
                NavigationManager.navigate("LoginView.fxml");
                return;
            }

            User user = UserSession.getInstance().getUser();
            welcomeLabel.setText("Welcome, " + user.getName() + "!");

            loadMonthOptions();
            loadYearOptions();

            monthComboBox.setValue(getCurrentMonthName());
            yearComboBox.setValue(YearMonth.now().getYear());

            updateDashboard();
        }


    // ===================== LOAD MONTH NAMES =====================
    private void loadMonthOptions() {
        monthComboBox.getItems().setAll(
                "January","February","March","April","May","June",
                "July","August","September","October","November","December"
        );
    }
    //Load Year Option
    private void loadYearOptions() {
    int currentYear = YearMonth.now().getYear();

    ObservableList<Integer> years = FXCollections.observableArrayList();
    for (int y = currentYear; y >= 2022; y--) {
        years.add(y);
    }

    yearComboBox.setItems(years);
}


    private String getCurrentMonthName() {
        String month = YearMonth.now().getMonth().name();
        return month.substring(0,1) + month.substring(1).toLowerCase();
    }

    private int getSelectedMonthNumber() {
        return monthComboBox.getSelectionModel().getSelectedIndex() + 1;
    }
    private int getSelectedYear() {
    Integer year = yearComboBox.getSelectionModel().getSelectedItem();
    return (year != null) ? year : YearMonth.now().getYear();
    }

    // ===================== WHEN MONTH CHANGES =====================
    @FXML
    private void onMonthChange() {
        updateDashboard();
    }
    @FXML
    private void onYearChange() {
    updateDashboard();
    }


    // ===================== UPDATE DASHBOARD =====================

    private void updateDashboard() {

    int userId = UserSession.getInstance().getUser().getId();
    int year   = getSelectedYear();
    int month  = getSelectedMonthNumber();

    double received = ReceivedDAO.getMonthlyTotal(userId, year, month);
    double expense  = ExpenseDAO.getMonthlyTotal(userId, year, month);
    int count       = ExpenseDAO.getMonthlyCount(userId, year, month);
    String topCat   = ExpenseDAO.getHighestCategory(userId, year, month);

    double netSavings = received - expense;

    incomeLabel.setText(String.format("%.2f", received));
    totalExpenseLabel.setText(String.format("%.2f", expense));
    savingLabel.setText(String.format("%.2f", netSavings));
    recordsCountLabel.setText(String.valueOf(count));
    highestCategoryLabel.setText(topCat == null ? "N/A" : topCat);

    savingLabel.setStyle(netSavings < 0
            ? "-fx-text-fill: #ffcccc; -fx-font-weight: bold;"
            : "-fx-text-fill: #ffffff; -fx-font-weight: bold;");

    loadPieChart(userId, year, month);
}

    // ===================== PIE CHART LOADER =====================
    private void loadPieChart(int userId, int year, int month) {

        Map<String, Double> categoryTotals =
                ExpenseDAO.getCategoryTotalsByMonth(userId, year, month);

        if (categoryTotals.isEmpty()) {
            categoryPieChart.setTitle("No data available.");
            categoryPieChart.setData(FXCollections.emptyObservableList());
            return;
        }

        ObservableList<PieChart.Data> pieData =
                categoryTotals.entrySet().stream()
                        .map(e -> new PieChart.Data(
                                e.getKey() + " (" + String.format("%.0f", e.getValue()) + ")",
                                e.getValue()))
                        .collect(FXCollections::observableArrayList,
                                ObservableList::add,
                                ObservableList::addAll);

        categoryPieChart.setData(pieData);
        categoryPieChart.setTitle("Category Distribution (" + monthComboBox.getValue() + ")");
    }

    // ===================== NAVIGATION BUTTON HANDLERS =====================

    @FXML private void goDashboard() {
        updateDashboard();
    }

    @FXML private void handleAddExpense() {
        NavigationManager.navigate("AddExpenseView.fxml");
    }

    @FXML private void handleAddReceived() {
        NavigationManager.navigate("AddReceivedView.fxml");
    }

    @FXML private void handleMonthlySummary() {
        NavigationManager.navigate("MonthlySummaryView.fxml");
    }

    @FXML private void handleYearlySummary() {
        NavigationManager.navigate("YearlyReportView.fxml");
    }

    @FXML private void handleSettings() {
        NavigationManager.navigate("SettingsView.fxml");
    }

    @FXML private void handleLogout() {
        UserSession.clearSession();
        NavigationManager.navigate("LoginView.fxml");
    }
}
