package app.dao;

import app.db.DBHelper;
import app.model.Expense;

import java.sql.*;
import java.util.*;

public class ExpenseDAO {

    public static boolean addExpense(Expense e) {
        String sql = "INSERT INTO expenses(user_id, category, description, amount, date) VALUES(?,?,?,?,?)";
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, e.getUserId());
            ps.setString(2, e.getCategory());
            ps.setString(3, e.getDescription());
            ps.setDouble(4, e.getAmount());
            ps.setString(5, e.getDate());
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            ex.printStackTrace();
            return false;
        }
    }

    public static double getMonthlyTotal(int userId, int year, int month) {
        String sql = "SELECT SUM(amount) as total FROM expenses WHERE user_id=? AND strftime('%Y', date)=? AND strftime('%m', date)=?";
        String y = String.valueOf(year);
        String m = String.format("%02d", month);
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, y);
            ps.setString(3, m);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getDouble("total") : 0.0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return 0.0;
        }
    }

    public static int getMonthlyCount(int userId, int year, int month) {
        String sql = "SELECT COUNT(id) as cnt FROM expenses WHERE user_id=? AND strftime('%Y', date)=? AND strftime('%m', date)=?";
        String y = String.valueOf(year);
        String m = String.format("%02d", month);
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, y);
            ps.setString(3, m);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("cnt") : 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }

    public static String getHighestCategory(int userId, int year, int month) {
        String sql = "SELECT category, SUM(amount) as total FROM expenses WHERE user_id=? AND strftime('%Y', date)=? AND strftime('%m', date)=? GROUP BY category ORDER BY total DESC LIMIT 1";
        String y = String.valueOf(year);
        String m = String.format("%02d", month);
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, y);
            ps.setString(3, m);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString("category") : "N/A";
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return "N/A";
        }
    }

    public static Map<String, Double> getCategoryTotals(int userId) {
        String sql = "SELECT category, SUM(amount) as total_amount FROM expenses WHERE user_id=? GROUP BY category ORDER BY total_amount DESC";
        Map<String, Double> map = new LinkedHashMap<>();
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    map.put(rs.getString("category"), rs.getDouble("total_amount"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return map;
    }

    public static List<Expense> searchExpenses(int userId, String category, String fromDate, String toDate) {
        List<Expense> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM expenses WHERE user_id=?");
        if (category != null) sql.append(" AND category=?");
        if (fromDate != null) sql.append(" AND date>=?");
        if (toDate != null) sql.append(" AND date<=?");
        sql.append(" ORDER BY date DESC");
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            ps.setInt(idx++, userId);
            if (category != null) ps.setString(idx++, category);
            if (fromDate != null) ps.setString(idx++, fromDate);
            if (toDate != null) ps.setString(idx++, toDate);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Expense(
                            rs.getInt("id"),
                            rs.getInt("user_id"),
                            rs.getString("category"),
                            rs.getString("description"),
                            rs.getDouble("amount"),
                            rs.getString("date")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
    public static List<Expense> getExpensesByMonth(int userId, int year, int month) {
    List<Expense> list = new ArrayList<>();

    String sql = "SELECT * FROM expenses " +
            "WHERE user_id=? " +
            "AND strftime('%Y', date)=? " +
            "AND strftime('%m', date)=? " +
            "ORDER BY date ASC";

    try (Connection conn = DBHelper.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setInt(1, userId);
        ps.setString(2, String.valueOf(year));
        ps.setString(3, String.format("%02d", month));

        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Expense(
                        rs.getInt("id"),
                        rs.getInt("user_id"),
                        rs.getString("category"),
                        rs.getString("description"),
                        rs.getDouble("amount"),
                        rs.getString("date")
                ));
            }
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }

    return list;
}
    public static Map<String, Double> getCategoryTotalsByMonth(int userId, int year, int month) {
    Map<String, Double> map = new LinkedHashMap<>();

    String sql = "SELECT category, SUM(amount) as total_amount FROM expenses " +
            "WHERE user_id=? AND strftime('%Y', date)=? AND strftime('%m', date)=? " +
            "GROUP BY category ORDER BY total_amount DESC";

    try (Connection conn = DBHelper.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setInt(1, userId);
        ps.setString(2, String.valueOf(year));
        ps.setString(3, String.format("%02d", month));

        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                map.put(rs.getString("category"), rs.getDouble("total_amount"));
            }
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }

    return map;
}


}
