package adrenasport.dao;

import adrenasport.database.DBConnection;
import adrenasport.database.DatabaseSchema;
import adrenasport.model.User;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class UserDAO {

    private static final String PRIMARY_ADMIN_EMAIL = "admin@gmail.com";
    private static final String PRIMARY_ADMIN_PASSWORD = "1234";
    private static final String LEGACY_ADMIN_EMAIL = "admin@example.com";
    private static final String LEGACY_ADMIN_PASSWORD = "admin123";

    private String lastErrorMessage;

    public UserDAO() {
        DatabaseSchema.ensureCoreSchema();
        ensureDemoUser();
    }

    public String getLastErrorMessage() {
        return lastErrorMessage;
    }

    public boolean emailExists(String email) {
        clearLastError();
        String sql = "SELECT user_id FROM Users WHERE LOWER(email) = LOWER(?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email == null ? "" : email.trim());
            ResultSet rs = ps.executeQuery();

            return rs.next();

        } catch (SQLException e) {
            setDatabaseError("checking email", e);
            return false;
        }
    }

    public User login(String email, String password) {
        clearLastError();
        String sql = """
            SELECT user_id, first_name, last_name, email, password,
                   phone, role, gender, birth_date, balance
            FROM Users
            WHERE LOWER(email) = LOWER(?) AND password = ?
        """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email == null ? "" : email.trim());
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return new User(
                    rs.getInt("user_id"),
                    rs.getString("first_name"),
                    rs.getString("last_name"),
                    rs.getString("email"),
                    rs.getString("password"),
                    rs.getString("phone"),
                    rs.getString("role"),
                    rs.getString("gender"),
                    rs.getString("birth_date"),
                    rs.getDouble("balance")
                );
            }

        } catch (SQLException e) {
            setDatabaseError("logging in", e);
        }

        return null;
    }

    public boolean registerCustomer(String firstName, String lastName, String email,
                                    String password, String phone, String gender,
                                    String birthDate, int balance) {

        if (!ensureUsersTable()) {
            return false;
        }
        if (emailExists(email)) {
            return false;
        }
        if (lastErrorMessage != null) {
            return false;
        }

        String sql = """
            INSERT INTO Users
            (first_name, last_name, email, password, phone, role, gender, birth_date, balance, status, created_at)
            VALUES (?, ?, ?, ?, ?, 'customer', ?, ?, ?, 'active', NOW())
        """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, firstName);
            ps.setString(2, lastName);
            ps.setString(3, email);
            ps.setString(4, password);
            ps.setString(5, phone);
            ps.setString(6, gender);
            ps.setString(7, birthDate);
            ps.setInt(8, balance);

            clearLastError();
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            setDatabaseError("registering customer", e);
            return false;
        }
    }

    public boolean resetPassword(String email, String phone, String newPassword) {
        clearLastError();
        String sql = """
            UPDATE Users
            SET password = ?
            WHERE LOWER(email) = LOWER(?) AND phone = ?
        """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, newPassword);
            ps.setString(2, email == null ? "" : email.trim());
            ps.setString(3, phone);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            setDatabaseError("resetting password", e);
            return false;
        }
    }

    public void ensureDemoUser() {
        if (!ensureUsersTable()) {
            return;
        }

        ensureAdminUser(PRIMARY_ADMIN_EMAIL, PRIMARY_ADMIN_PASSWORD);
        ensureAdminUser(LEGACY_ADMIN_EMAIL, LEGACY_ADMIN_PASSWORD);
    }

    private boolean ensureUsersTable() {
        String sql = """
            CREATE TABLE IF NOT EXISTS Users (
                user_id INT AUTO_INCREMENT PRIMARY KEY,
                first_name VARCHAR(80) NOT NULL,
                last_name VARCHAR(80) NOT NULL,
                email VARCHAR(160) NOT NULL UNIQUE,
                password VARCHAR(120) NOT NULL,
                phone VARCHAR(40),
                role VARCHAR(30) NOT NULL,
                gender VARCHAR(20),
                birth_date DATE,
                balance DECIMAL(10,2) NOT NULL DEFAULT 0,
                status VARCHAR(30) NOT NULL DEFAULT 'active',
                created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
            )
        """;

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement()) {

            st.executeUpdate(sql);
            addColumnIfMissing(con, st, "first_name", "first_name VARCHAR(80) NOT NULL DEFAULT ''");
            addColumnIfMissing(con, st, "last_name", "last_name VARCHAR(80) NOT NULL DEFAULT ''");
            addColumnIfMissing(con, st, "email", "email VARCHAR(160) NOT NULL");
            addColumnIfMissing(con, st, "password", "password VARCHAR(120) NOT NULL DEFAULT ''");
            addColumnIfMissing(con, st, "phone", "phone VARCHAR(40)");
            addColumnIfMissing(con, st, "role", "role VARCHAR(30) NOT NULL DEFAULT 'customer'");
            addColumnIfMissing(con, st, "gender", "gender VARCHAR(20)");
            addColumnIfMissing(con, st, "birth_date", "birth_date DATE");
            addColumnIfMissing(con, st, "balance", "balance DECIMAL(10,2) NOT NULL DEFAULT 0");
            addColumnIfMissing(con, st, "status", "status VARCHAR(30) NOT NULL DEFAULT 'active'");
            addColumnIfMissing(con, st, "created_at", "created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP");
            clearLastError();
            return true;
        } catch (SQLException e) {
            setDatabaseError("preparing Users table", e);
            return false;
        }
    }

    private void ensureAdminUser(String email, String password) {
        String updateSql = """
            UPDATE Users
            SET first_name = 'Admin',
                last_name = 'User',
                password = ?,
                phone = '0595',
                role = 'admin',
                gender = 'Male',
                birth_date = '1995-03-12',
                balance = 500,
                status = 'active'
            WHERE LOWER(email) = LOWER(?)
        """;

        String insertSql = """
            INSERT INTO Users
            (first_name, last_name, email, password, phone, role, gender, birth_date, balance, status, created_at)
            VALUES
            ('Admin', 'User', ?, ?, '0595', 'admin', 'Male', '1995-03-12', 500, 'active', NOW())
        """;

        try (Connection con = DBConnection.getConnection()) {
            try (PreparedStatement update = con.prepareStatement(updateSql)) {
                update.setString(1, password);
                update.setString(2, email);
                if (update.executeUpdate() > 0) {
                    clearLastError();
                    return;
                }
            }

            try (PreparedStatement insert = con.prepareStatement(insertSql)) {
                insert.setString(1, email);
                insert.setString(2, password);
                insert.executeUpdate();
            }

            clearLastError();
        } catch (SQLException e) {
            setDatabaseError("preparing demo admin user", e);
        }
    }

    private void addColumnIfMissing(Connection con, Statement st, String column, String definition) throws SQLException {
        if (columnExists(con, column)) {
            return;
        }

        try {
            st.executeUpdate("ALTER TABLE Users ADD COLUMN " + definition);
        } catch (SQLException e) {
            String message = e.getMessage() == null ? "" : e.getMessage().toLowerCase();
            if (!message.contains("duplicate column")) {
                throw e;
            }
        }
    }

    private boolean columnExists(Connection con, String column) throws SQLException {
        DatabaseMetaData metaData = con.getMetaData();
        try (ResultSet rs = metaData.getColumns(con.getCatalog(), null, "Users", column)) {
            if (rs.next()) {
                return true;
            }
        }
        try (ResultSet rs = metaData.getColumns(con.getCatalog(), null, "users", column)) {
            return rs.next();
        }
    }

    private void setDatabaseError(String action, SQLException e) {
        String details = DBConnection.getLastErrorMessage();
        if (details == null || details.isBlank()) {
            details = e.getMessage();
        }
        lastErrorMessage = "Database error while " + action + ": " + details;
        System.out.println(lastErrorMessage);
    }

    private void clearLastError() {
        lastErrorMessage = null;
    }
}
