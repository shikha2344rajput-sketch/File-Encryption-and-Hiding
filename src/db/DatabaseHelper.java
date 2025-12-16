package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class DatabaseHelper {

    private static final String URL = "jdbc:oracle:thin:@localhost:1521:xe";
    private static final String USER = "system";  // apna Oracle username
    private static final String PASS = "password"; // apna Oracle password

    public static Connection connect() {
        try {
            Class.forName("oracle.jdbc.driver.OracleDriver");
            return DriverManager.getConnection(URL, USER, PASS);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // ✅ Add these methods below connect()
    public static boolean setPasswordTime(String time) {
        try (Connection conn = connect()) {
            PreparedStatement ps = conn.prepareStatement(
                "MERGE INTO password p USING (SELECT 1 AS id FROM dual) d " +
                "ON (p.id = 1) " +
                "WHEN MATCHED THEN UPDATE SET time_str = ? " +
                "WHEN NOT MATCHED THEN INSERT (id, time_str) VALUES (1, ?)"
            );
            ps.setString(1, time);
            ps.setString(2, time);
            ps.executeUpdate();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public static String getPasswordTime() {
        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement("SELECT time_str FROM password WHERE id = 1");
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getString(1);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}