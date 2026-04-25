package app.dao;

import app.db.DBHelper;
import app.model.User;

import java.sql.*;

public class UserDAO {

    public static boolean register(User u) {
        String sql = "INSERT INTO users(name,email,password,income) VALUES(?,?,?,?)";
        String settingSql = "INSERT INTO settings(user_id, monthly_income) VALUES(?,?)";

        try (Connection conn = DBHelper.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, u.getName());
                ps.setString(2, u.getEmail());
                ps.setString(3, u.getPassword());
                ps.setDouble(4, u.getIncome());
                int rows = ps.executeUpdate();
                if (rows == 0) throw new SQLException("No rows inserted");

                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        int userId = rs.getInt(1);
                        try (PreparedStatement ps2 = conn.prepareStatement(settingSql)) {
                            ps2.setInt(1, userId);
                            ps2.setDouble(2, u.getIncome());
                            ps2.executeUpdate();
                        }
                    } else {
                        throw new SQLException("No ID obtained");
                    }
                }
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            System.err.println("Registration error: " + e.getMessage());
            return false;
        }
    }

    public static User login(String email, String pass) {
        String sql = "SELECT * FROM users WHERE email=? AND password=?";
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setString(2, pass);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new User(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getString("email"),
                            rs.getString("password"),
                            rs.getDouble("income")
                    );
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static boolean updateUser(User u) {
        String sql = "UPDATE users SET name=?, email=?, income=? WHERE id=?";
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, u.getName());
            ps.setString(2, u.getEmail());
            ps.setDouble(3, u.getIncome());
            ps.setInt(4, u.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
