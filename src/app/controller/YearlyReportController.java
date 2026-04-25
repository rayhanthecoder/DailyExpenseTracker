package app.controller;

import app.dao.ReportDAO;
import app.session.UserSession;
import app.model.User;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.chart.*;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;

import java.time.Year;
import java.util.Map;

public class YearlyReportController {

    @FXML private ComboBox<Integer> yearCombo;
    @FXML private Button backButton;
    @FXML private Label summaryLabel;

    @FXML private BarChart<String, Number> expenseBarChart;
    @FXML private BarChart<String, Number> receivedBarChart;
    @FXML private LineChart<String, Number> savingsLineChart;
    @FXML private PieChart categoryPieChart;

    private final String[] monthNames = {
            "Jan","Feb","Mar","Apr","May","Jun","Jul","Aug","Sep","Oct","Nov","Dec"
    };

    @FXML

    public void initialize() {
        // Load year options: current year and last 4 years
        int now = Year.now().getValue();
        ObservableList<Integer> years = FXCollections.observableArrayList(now, now-1, now-2, now-3, now-4);
        yearCombo.setItems(years);
        yearCombo.setValue(now); // default current year

        // Refresh charts on year change
        yearCombo.setOnAction(e -> refreshCharts());

        // Initial load
        refreshCharts();

        // ✅ Back button handler (only file name)
        backButton.setOnAction(e -> NavigationManager.navigate("DashboardView.fxml"));
    }


    private void refreshCharts() {
        User user = UserSession.getInstance().getUser();
        if (user == null) {
            NavigationManager.navigate("/app/view/LoginView.fxml");
            return;
        }
        int userId = user.getId();
        int year = yearCombo.getValue();

        // Monthly data
        double[] expenses = ReportDAO.getMonthlyExpenses(userId, year);
        double[] received = ReportDAO.getMonthlyReceived(userId, year);

        // Expense Bar Chart
        expenseBarChart.getData().clear();
        XYChart.Series<String, Number> expSeries = new XYChart.Series<>();
        expSeries.setName("Expenses " + year);
        for (int i = 0; i < 12; i++) {
            expSeries.getData().add(new XYChart.Data<>(monthNames[i], expenses[i]));
        }
        expenseBarChart.getData().add(expSeries);

        // Received Bar Chart
        receivedBarChart.getData().clear();
        XYChart.Series<String, Number> recSeries = new XYChart.Series<>();
        recSeries.setName("Received " + year);
        for (int i = 0; i < 12; i++) {
            recSeries.getData().add(new XYChart.Data<>(monthNames[i], received[i]));
        }
        receivedBarChart.getData().add(recSeries);

        // Savings Line Chart
        savingsLineChart.getData().clear();
        XYChart.Series<String, Number> saveSeries = new XYChart.Series<>();
        saveSeries.setName("Savings " + year);
        for (int i = 0; i < 12; i++) {
            saveSeries.getData().add(new XYChart.Data<>(monthNames[i], received[i] - expenses[i]));
        }
        savingsLineChart.getData().add(saveSeries);

        // Category Pie Chart
        categoryPieChart.getData().clear();
        Map<String, Double> catTotals = ReportDAO.getCategoryTotals(userId, year);
        if (catTotals.isEmpty()) {
            categoryPieChart.setTitle("No category data for " + year);
        } else {
            catTotals.forEach((cat, total) -> {
                categoryPieChart.getData().add(
                        new PieChart.Data(cat + " (" + String.format("%.0f", total) + ")", total));
            });
            categoryPieChart.setTitle("Category-wise Spending " + year);
        }

        // Summary label
        double totalExpense = ReportDAO.getYearlyExpenseTotal(userId, year);
        double totalReceived = ReportDAO.getYearlyReceivedTotal(userId, year);
        double totalSavings = totalReceived - totalExpense;
        summaryLabel.setText(String.format("Year %d — Expense: %.2f | Received: %.2f | Savings: %.2f",
                year, totalExpense, totalReceived, totalSavings));
    }
}
