package app.controller;

import app.dao.ExpenseDAO;
import app.dao.ReceivedDAO;
import app.model.Expense;
import app.model.Received;
import app.model.SummaryItem;
import app.session.UserSession;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.LocalDate;
import java.util.List;

public class MonthlySummaryController {

    @FXML private TableView<SummaryItem> summaryTable;
    @FXML private TableColumn<SummaryItem, String> dateColumn;
    @FXML private TableColumn<SummaryItem, String> categoryColumn;
    @FXML private TableColumn<SummaryItem, String> descColumn;
    @FXML private TableColumn<SummaryItem, Double> amountColumn;

    @FXML private ComboBox<String> monthBox;
    @FXML private ComboBox<String> yearBox;
    @FXML private ComboBox<String> typeBox;

    @FXML
    public void initialize() {

        // Table columns mapping
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("date"));
        categoryColumn.setCellValueFactory(new PropertyValueFactory<>("category"));
        descColumn.setCellValueFactory(new PropertyValueFactory<>("description"));
        amountColumn.setCellValueFactory(new PropertyValueFactory<>("amount"));

        // Month List
        monthBox.getItems().addAll(
                "January","February","March","April","May","June",
                "July","August","September","October","November","December"
        );

        // Year List
        int currentYear = LocalDate.now().getYear();
        for (int y = currentYear; y >= currentYear - 5; y--) {
            yearBox.getItems().add(String.valueOf(y));
        }

        // Type List
        typeBox.setItems(FXCollections.observableArrayList(
                "All", "Expense", "Received Money"
        ));
        typeBox.setValue("All");

        // Default selections
        monthBox.getSelectionModel().select(LocalDate.now().getMonthValue() - 1);
        yearBox.getSelectionModel().select(String.valueOf(currentYear));

        loadSelectedMonth();
    }

    @FXML
    private void loadSelectedMonth() {

        if (monthBox.getValue() == null || yearBox.getValue() == null)
            return;

        int month = monthBox.getSelectionModel().getSelectedIndex() + 1;
        int year = Integer.parseInt(yearBox.getValue());
        String type = typeBox.getValue();

        loadTable(year, month, type);
    }

    private void loadTable(int year, int month, String type) {

        ObservableList<SummaryItem> list = FXCollections.observableArrayList();

        int userId = UserSession.getInstance().getUser().getId();

        /** LOAD EXPENSES **/
        if (type.equals("All") || type.equals("Expense")) {

            List<Expense> expenses = ExpenseDAO.getExpensesByMonth(userId, year, month);

            for (Expense e : expenses) {
                list.add(new SummaryItem(
                        e.getDate(),
                        e.getCategory(),
                        e.getDescription(),
                        e.getAmount()
                ));
            }
        }

        /** LOAD RECEIVED MONEY **/
        if (type.equals("All") || type.equals("Received Money")) {

            List<Received> receivedList = ReceivedDAO.getMonthlyList(userId, year, month);

            for (Received r : receivedList) {
                list.add(new SummaryItem(
                        r.getDate().toString(),
                        r.getCategory(),
                        r.getSource(),
                        r.getAmount()
                ));
            }
        }

        // Sort by date DESC
        list.sort((a, b) -> b.getDate().compareTo(a.getDate()));

        summaryTable.setItems(list);
    }

    @FXML
    private void handleBack() {
        NavigationManager.navigate("DashboardView.fxml");
    }
}
