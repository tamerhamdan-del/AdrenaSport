package adrenasport.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DBConnection {

    private static final String URL = config(
            "adrenasport.db.url",
            "ADRENASPORT_DB_URL",
            "jdbc:mysql://localhost:3306/adrenasport_smart_sports_retail_management_system?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC");
    private static final String USER = config("adrenasport.db.user", "ADRENASPORT_DB_USER", "root");
    private static final String PASSWORD = config("adrenasport.db.password", "ADRENASPORT_DB_PASSWORD", "");
    private static String lastErrorMessage;
    private static String urlOverride;
    private static String userOverride;
    private static String passwordOverride;

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            lastErrorMessage = "MySQL JDBC driver was not found.";
            System.out.println("Database connection failed: " + lastErrorMessage);
            throw new SQLException(lastErrorMessage, e);
        }

        try {
            Connection connection = DriverManager.getConnection(getUrl(), getUser(), getPassword());
            lastErrorMessage = null;
            return connection;
        } catch (SQLException e) {
            lastErrorMessage = e.getMessage();
            System.out.println("Database connection failed: " + lastErrorMessage);
            throw e;
        }
    }

    public static String getLastErrorMessage() {
        return lastErrorMessage;
    }

    public static String getConfiguredUser() {
        return getUser();
    }

    public static void configure(String url, String user, String password) {
        if (url != null && !url.isBlank()) {
            urlOverride = url.trim();
        }
        if (user != null && !user.isBlank()) {
            userOverride = user.trim();
        }
        if (password != null) {
            passwordOverride = password;
        }
        lastErrorMessage = null;
    }

    private static String getUrl() {
        return urlOverride == null || urlOverride.isBlank() ? URL : urlOverride;
    }

    private static String getUser() {
        return userOverride == null || userOverride.isBlank() ? USER : userOverride;
    }

    private static String getPassword() {
        return passwordOverride == null ? PASSWORD : passwordOverride;
    }

    private static String config(String propertyName, String environmentName, String defaultValue) {
        String property = System.getProperty(propertyName);
        if (property != null && !property.isBlank()) {
            return property;
        }

        String environment = System.getenv(environmentName);
        if (environment != null && !environment.isBlank()) {
            return environment;
        }

        return defaultValue;
    }

    public static String login(String email, String password) {
        String sql = "SELECT role FROM Users WHERE LOWER(email) = LOWER(?) AND password = ?";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email == null ? "" : email.trim());
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getString("role");
            }

        } catch (SQLException e) {
            System.out.println("Login error: " + e.getMessage());
        }

        return null;
    }
}
