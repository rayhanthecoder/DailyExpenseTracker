package app.dao;

import app.db.DBHelper;
import app.model.Received;

import java.sql.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;

public class ReceivedDAO {

    /** Insert new received money record */
public static boolean insert(Received r) {
    String sql = "INSERT INTO received_money(user_id, amount, category, note, date) VALUES(?,?,?,?,?)";

    try (Connection conn = DBHelper.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setInt(1, r.getUserId());
        ps.setDouble(2, r.getAmount());
        ps.setString(3, r.getCategory());
        ps.setString(4, r.getSource());
        ps.setString(5, r.getDate().toString());

        return ps.executeUpdate() > 0;
    } catch (Exception e) {
        e.printStackTrace();
        return false;
    }
}


    /** Total received of a specific month */
    public static double getMonthlyTotal(int userId, int year, int month) {
        String sql =
                "SELECT SUM(amount) AS total FROM received_money " +
                "WHERE user_id=? AND strftime('%Y', date)=? AND strftime('%m', date)=?";

        double total = 0;
        String yearStr = String.valueOf(year);
        String monthStr = String.format("%02d", month);

        try (Connection conn = DBHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setString(2, yearStr);
            ps.setString(3, monthStr);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) total = rs.getDouble("total");

        } catch (Exception e) {
            e.printStackTrace();
        }

        return total;
    }

    /** Current month total received */
    public static double getCurrentMonthTotal(int userId) {
        YearMonth now = YearMonth.now();
        return getMonthlyTotal(userId, now.getYear(), now.getMonthValue());
    }

    /** List all received records of a month (for TableView in UI) */
    public static List<Received> getMonthlyList(int userId, int year, int month) {
        String sql =
                "SELECT id, amount, category, note, date FROM received_money " +
                "WHERE user_id=? AND strftime('%Y', date)=? AND strftime('%m', date)=? " +
                "ORDER BY date DESC";

        List<Received> list = new ArrayList<>();

        try (Connection conn = DBHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setString(2, String.valueOf(year));
            ps.setString(3, String.format("%02d", month));

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Received r = new Received(
                        rs.getInt("id"),
                        userId,
                        rs.getDouble("amount"),
                        rs.getString("category"),
                        rs.getString("note"),
                        LocalDate.parse(rs.getString("date"))
                );
                list.add(r);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    /** Yearly total income received */
    public static double getYearlyTotal(int userId, int year) {
        String sql =
                "SELECT SUM(amount) AS total FROM received_money " +
                "WHERE user_id=? AND strftime('%Y', date)=?";

        double total = 0;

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

    /** Yearly month-wise totals → for bar chart / yearly report */
    public static Map<String, Double> getYearlyMonthWiseTotals(int userId, int year) {
        String sql =
                "SELECT strftime('%m', date) AS m, SUM(amount) AS total " +
                "FROM received_money WHERE user_id=? AND strftime('%Y', date)=? " +
                "GROUP BY m ORDER BY m";

        Map<String, Double> result = new LinkedHashMap<>();

        try (Connection conn = DBHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setString(2, String.valueOf(year));

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                String month = rs.getString("m");
                double total = rs.getDouble("total");
                result.put(month, total);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return result;
    }

    /** Delete received record */
    public static boolean delete(int id) {
        String sql = "DELETE FROM received_money WHERE id=?";

        try (Connection conn = DBHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /** Update received record */
    public static boolean update(Received r) {
        String sql =
                "UPDATE received_money SET amount=?, category=?, note=?, date=? WHERE id=?";

        try (Connection conn = DBHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDouble(1, r.getAmount());
            ps.setString(2, r.getCategory());
            ps.setString(3, r.getSource());
            ps.setString(4, r.getDate().toString());
            ps.setInt(5, r.getId());

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
