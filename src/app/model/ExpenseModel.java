package app.model;

import app.db.DBHelper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.chart.PieChart;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;

public class ExpenseModel {

    // ---------------------- TOTAL INCOME (FROM USERS TABLE) ----------------------
    public static double getTotalIncomeForCurrentMonth(int userId) {
        double income = 0;

        try (Connection conn = DBHelper.getConnection()) {
            String sql = "SELECT income FROM users WHERE id = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                income = rs.getDouble("income");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return income;
    }


    // ---------------------- TOTAL EXPENSE THIS MONTH ----------------------
    public static double getTotalExpenseForCurrentMonth(int userId) {
        double total = 0;

        try (Connection conn = DBHelper.getConnection()) {
            String sql =
                    "SELECT SUM(amount) FROM expenses " +
                    "WHERE user_id = ? AND strftime('%m', date)=strftime('%m', 'now')";

            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                total = rs.getDouble(1);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return total;
    }


    // ---------------------- HIGHEST SPENDING CATEGORY ----------------------
    public static String getHighestSpendingCategory(int userId) {
        String category = "None";

        try (Connection conn = DBHelper.getConnection()) {
            String sql =
                    "SELECT category, SUM(amount) AS total " +
                    "FROM expenses WHERE user_id = ? " +
                    "GROUP BY category ORDER BY total DESC LIMIT 1";

            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                category = rs.getString("category");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return category;
    }


    // ---------------------- TOTAL RECORD COUNT ----------------------
    public static int getRecordCount(int userId) {
        int count = 0;

        try (Connection conn = DBHelper.getConnection()) {
            String sql = "SELECT COUNT(*) FROM expenses WHERE user_id = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                count = rs.getInt(1);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return count;
    }


    // ---------------------- PIE CHART DATA ----------------------
    public static ObservableList<PieChart.Data> getPieChartData(int userId) {
        ObservableList<PieChart.Data> data = FXCollections.observableArrayList();

        try (Connection conn = DBHelper.getConnection()) {
            String sql =
                    "SELECT category, SUM(amount) AS total " +
                    "FROM expenses WHERE user_id = ? GROUP BY category";

            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String category = rs.getString("category");
                double total = rs.getDouble("total");

                data.add(new PieChart.Data(category, total));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return data;
    }
}
