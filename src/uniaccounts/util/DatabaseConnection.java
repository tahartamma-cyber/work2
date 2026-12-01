package uniaccounts.util;

import java.sql.*;

public class DatabaseConnection {
    private static DatabaseConnection instance;//استخدمنا مبدء السنجلتون مبد النسخه الواحده
    private Connection connection;

    private DatabaseConnection() { }// تمنع انشاء كاين من الكلاس بطريق العاديه

    public static DatabaseConnection getInstance() {
        if (instance == null) instance = new DatabaseConnection();
        return instance;
    }

    public Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                connection = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/uniaccounts", "root", "");
            }
            return connection;
        } catch (SQLException e) {
            throw new IllegalStateException("Connexion BD impossible: " + e.getMessage(), e);//يعدر الاتصال بقاعدة البيانات
        }
    }
}