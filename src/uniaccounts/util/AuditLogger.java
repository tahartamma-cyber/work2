package uniaccounts.util;

import java.sql.*;

/**
 * Pattern: Singleton.
 * Role: the one and only audit log of the program (stored in MySQL).
 */
public class AuditLogger {

    // Singleton: the single instance
    private static AuditLogger instance;

    // Singleton: private constructor, nobody else can call "new"
    private AuditLogger() { }

    // Singleton: lazy initialization, created on first request then always reused
    public static AuditLogger getInstance() {
        if (instance == null) {
            instance = new AuditLogger();
        }
        return instance;
    }

    public void log(String message) {
        try (PreparedStatement ps = DatabaseConnection.getInstance().getConnection()
                .prepareStatement("INSERT INTO audit_log (message) VALUES (?)")) {
            ps.setString(1, message);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Audit log error: " + e.getMessage());
        }
    }

    public void printAll() {
        System.out.println("--- Audit log ---");
        try (Statement st = DatabaseConnection.getInstance().getConnection().createStatement();
             ResultSet rs = st.executeQuery("SELECT message FROM audit_log ORDER BY id")) {
            int i = 1;
            while (rs.next()) {
                System.out.println((i++) + ". " + rs.getString("message"));
            }
        } catch (SQLException e) {
            System.err.println("Audit log error: " + e.getMessage());
        }
    }

    // empties the audit log (used by the demos)
    public void clear() {
        try (Statement st = DatabaseConnection.getInstance().getConnection().createStatement()) {
            st.executeUpdate("DELETE FROM audit_log");
        } catch (SQLException e) {
            System.err.println("Audit log error: " + e.getMessage());
        }
    }
}