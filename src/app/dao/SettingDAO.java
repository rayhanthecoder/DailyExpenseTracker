package app.dao;

import app.db.DBHelper;
import app.model.Setting;

import java.sql.*;

public class SettingDAO {

    // ===================== GET SETTINGS =====================
    public static Setting getSetting(int userId) {
        String sql = "SELECT saving_enabled, monthly_income FROM settings WHERE user_id=?";

        try (Connection conn = DBHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    boolean enabled = rs.getInt("saving_enabled") == 1;
                    double income  = rs.getDouble("monthly_income");
                    return new Setting(userId, enabled, income);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        // If no data found → return default
        return new Setting(userId, true, 0.0);
    }

    // ===================== UPDATE SETTINGS =====================
    public static boolean updateSetting(Setting s) {

        String update = "UPDATE settings SET saving_enabled=?, monthly_income=? WHERE user_id=?";
        String insert = "INSERT INTO settings(user_id, saving_enabled, monthly_income) VALUES(?,?,?)";

        try (Connection conn = DBHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(update)) {

            // Try update first
            ps.setInt(1, s.isSavingEnabled() ? 1 : 0);
            ps.setDouble(2, s.getMonthlyIncome());
            ps.setInt(3, s.getUserId());

            int rows = ps.executeUpdate();

            // If update didn't affect any row → insert new row
            if (rows == 0) {
                try (PreparedStatement ps2 = conn.prepareStatement(insert)) {
                    ps2.setInt(1, s.getUserId());
                    ps2.setInt(2, s.isSavingEnabled() ? 1 : 0);
                    ps2.setDouble(3, s.getMonthlyIncome());
                    ps2.executeUpdate();
                }
            }

            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
