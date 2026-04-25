package app.dao;

import app.db.DBHelper;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * ReportDAO: helper methods to fetch monthly/yearly numbers for charts.
 */
public class ReportDAO {

    /**
     * Returns an array of 12 doubles : expenses for months 1..12 for given year.
     */
    public static double[] getMonthlyExpenses(int userId, int year) {
        double[] months = new double[12];
        String sql = "SELECT strftime('%m', date) AS m, SUM(amount) AS total " +
                     "FROM expenses WHERE user_id=? AND strftime('%Y', date)=? " +
                     "GROUP BY m ORDER BY m";
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, String.valueOf(year));
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String m = rs.getString("m"); // "01" .. "12"
                int idx = Integer.parseInt(m) - 1;
                months[idx] = rs.getDouble("total");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return months;
    }

    /**
     * Returns an array of 12 doubles : received (income) for months 1..12 for given year.
     */
    public static double[] getMonthlyReceived(int userId, int year) {
        double[] months = new double[12];
        String sql = "SELECT strftime('%m', date) AS m, SUM(amount) AS total " +
                     "FROM received_money WHERE user_id=? AND strftime('%Y', date)=? " +
                     "GROUP BY m ORDER BY m";
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, String.valueOf(year));
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String m = rs.getString("m");
                int idx = Integer.parseInt(m) - 1;
                months[idx] = rs.getDouble("total");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return months;
    }

    /**
     * Category totals for the given year (category -> total).
     * Returns LinkedHashMap to preserve insertion order of result rows.
     */
    public static Map<String, Double> getCategoryTotals(int userId, int year) {
        Map<String, Double> map = new LinkedHashMap<>();
        String sql = "SELECT category, SUM(amount) AS total FROM expenses " +
                     "WHERE user_id=? AND strftime('%Y', date)=? " +
                     "GROUP BY category ORDER BY total DESC";
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, String.valueOf(year));
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                map.put(rs.getString("category"), rs.getDouble("total"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return map;
    }

    /**
     * Yearly total expense (sum).
     */
    public static double getYearlyExpenseTotal(int userId, int year) {
        double total = 0.0;
        String sql = "SELECT SUM(amount) AS total FROM expenses WHERE user_id=? AND strftime('%Y', date)=?";
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, String.valueOf(year));
            ResultSet rs = ps.executeQuery();
            if (rs.next()) total = rs.getDouble("total");
        } catch (Exception e) {
            e.printStackTrace();
        }
        return total;
    }

    /**
     * Yearly total received (sum).
     */
    public static double getYearlyReceivedTotal(int userId, int year) {
        double total = 0.0;
        String sql = "SELECT SUM(amount) AS total FROM received_money WHERE user_id=? AND strftime('%Y', date)=?";
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, String.valueOf(year));
            ResultSet rs = ps.executeQuery();
            if (rs.next()) total = rs.getDouble("total");
        } catch (Exception e) {
            e.printStackTrace();
        }
        return total;
    }
}
