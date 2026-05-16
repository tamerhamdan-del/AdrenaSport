package adrenasport.dao;

import adrenasport.database.DBConnection;
import adrenasport.database.DatabaseSchema;
import adrenasport.model.CustomerOrderRecord;
import adrenasport.model.CustomerRecord;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class CustomerDAO {

    public CustomerDAO() {
        DatabaseSchema.ensureCoreSchema();
        createColumnsIfNeeded();
    }

    public List<CustomerRecord> findCustomers(String searchType, String search,
                                              String sortField, String sortOrder) {
        List<CustomerRecord> rows = new ArrayList<>();
        List<Object> params = new ArrayList<>();
        StringBuilder sql = new StringBuilder("""
            SELECT u.user_id,
                   COALESCE(u.first_name, '') AS first_name,
                   COALESCE(u.last_name, '') AS last_name,
                   COALESCE(u.email, '') AS email,
                   COALESCE(u.phone, '') AS phone,
                   COALESCE(u.status, 'active') AS status,
                   COALESCE(u.registered_date, u.birth_date, CURRENT_DATE) AS registered_date,
                   COUNT(DISTINCT o.order_id) AS order_count,
                   COALESCE(SUM(COALESCE(o.final_amount, o.total_amount, 0)), 0) AS total_spent
            FROM Users u
            LEFT JOIN Orders o ON o.user_id = u.user_id
            WHERE LOWER(COALESCE(u.role, '')) = 'customer'
            """);

        if (hasText(search)) {
            String value = "%" + search.trim().toLowerCase() + "%";
            if ("Customer ID".equalsIgnoreCase(searchType)) {
                sql.append(" AND CAST(u.user_id AS CHAR) LIKE ? ");
                params.add("%" + search.trim() + "%");
            } else if ("Email".equalsIgnoreCase(searchType)) {
                sql.append(" AND LOWER(COALESCE(u.email, '')) LIKE ? ");
                params.add(value);
            } else if ("Phone".equalsIgnoreCase(searchType)) {
                sql.append(" AND LOWER(COALESCE(u.phone, '')) LIKE ? ");
                params.add(value);
            } else {
                sql.append("""
                    AND LOWER(CONCAT(COALESCE(u.first_name, ''), ' ', COALESCE(u.last_name, ''))) LIKE ?
                    """);
                params.add(value);
            }
        }

        sql.append("""
            GROUP BY u.user_id, u.first_name, u.last_name, u.email, u.phone,
                     u.status, u.registered_date, u.birth_date
            ORDER BY
            """);
        sql.append(sortColumn(sortField));
        sql.append(" ").append("Descending".equalsIgnoreCase(sortOrder) ? "DESC" : "ASC");
        sql.append(", u.user_id ASC");

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {

            if (con == null) {
                return rows;
            }

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(readCustomer(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Find customers error: " + e.getMessage());
        }

        return rows;
    }

    public CustomerStats getStats() {
        CustomerStats stats = new CustomerStats();
        String sql = """
            SELECT COUNT(*) AS total_customers,
                   SUM(CASE WHEN LOWER(COALESCE(status, 'active')) = 'active' THEN 1 ELSE 0 END) AS active_customers,
                   SUM(CASE WHEN LOWER(COALESCE(status, 'active')) <> 'active' THEN 1 ELSE 0 END) AS inactive_customers
            FROM Users
            WHERE LOWER(COALESCE(role, '')) = 'customer'
            """;
        String orderSql = "SELECT COUNT(*) FROM Orders";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                stats.totalCustomers = rs.getInt("total_customers");
                stats.activeCustomers = rs.getInt("active_customers");
                stats.inactiveCustomers = rs.getInt("inactive_customers");
            }

            try (PreparedStatement ops = con.prepareStatement(orderSql);
                 ResultSet ors = ops.executeQuery()) {
                stats.totalOrders = ors.next() ? ors.getInt(1) : 0;
            }
        } catch (SQLException e) {
            System.out.println("Customer stats error: " + e.getMessage());
        }

        return stats;
    }

    public List<CustomerOrderRecord> findOrdersForCustomer(int customerId) {
        List<CustomerOrderRecord> rows = new ArrayList<>();
        String sql = """
            SELECT o.order_id,
                   o.order_date,
                   COALESCE(oi.product_name, 'Product') AS product_name,
                   COALESCE(oi.quantity, 0) AS quantity,
                   COALESCE(oi.unit_price, 0) AS price,
                   COALESCE(oi.subtotal, o.final_amount, o.total_amount, 0) AS total,
                   COALESCE(o.status, 'Pending') AS status
            FROM Orders o
            LEFT JOIN Order_Items oi ON oi.order_id = o.order_id
            WHERE o.user_id = ?
            ORDER BY o.order_date DESC, o.order_id DESC
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (con == null) {
                return rows;
            }

            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    CustomerOrderRecord row = new CustomerOrderRecord();
                    row.setOrderId(rs.getInt("order_id"));
                    Timestamp ts = rs.getTimestamp("order_date");
                    row.setOrderDate(ts == null ? "" : String.valueOf(ts).substring(0, 10));
                    row.setProductName(rs.getString("product_name"));
                    row.setQuantity(rs.getInt("quantity"));
                    row.setPrice(rs.getDouble("price"));
                    row.setTotal(rs.getDouble("total"));
                    row.setStatus(rs.getString("status"));
                    rows.add(row);
                }
            }
        } catch (SQLException e) {
            System.out.println("Find customer orders error: " + e.getMessage());
        }

        return rows;
    }

    public boolean hasOrders(int customerId) {
        String sql = "SELECT 1 FROM Orders WHERE user_id = ? LIMIT 1";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (con == null) {
                return true;
            }

            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            System.out.println("Check customer orders error: " + e.getMessage());
            return true;
        }
    }

    public boolean removeCustomer(int customerId) {
        if (hasOrders(customerId)) {
            return false;
        }

        String sql = "DELETE FROM Users WHERE user_id = ? AND LOWER(COALESCE(role, '')) = 'customer'";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (con == null) {
                return false;
            }

            ps.setInt(1, customerId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Remove customer error: " + e.getMessage());
            return false;
        }
    }

    private void createColumnsIfNeeded() {
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement()) {

            if (con == null) {
                return;
            }

            if (!hasColumn(con, "Users", "status")) {
                st.execute("ALTER TABLE Users ADD COLUMN status VARCHAR(30) NOT NULL DEFAULT 'active'");
            }
            if (!hasColumn(con, "Users", "registered_date")) {
                st.execute("ALTER TABLE Users ADD COLUMN registered_date DATE DEFAULT (CURRENT_DATE)");
            }
        } catch (SQLException e) {
            System.out.println("Create customer columns error: " + e.getMessage());
        }
    }

    private CustomerRecord readCustomer(ResultSet rs) throws SQLException {
        CustomerRecord row = new CustomerRecord();
        row.setCustomerId(rs.getInt("user_id"));
        row.setFirstName(rs.getString("first_name"));
        row.setLastName(rs.getString("last_name"));
        row.setEmail(rs.getString("email"));
        row.setPhone(rs.getString("phone"));
        row.setOrderCount(rs.getInt("order_count"));
        row.setTotalSpent(rs.getDouble("total_spent"));
        row.setStatus(normalizeStatus(rs.getString("status")));
        Date registered = rs.getDate("registered_date");
        row.setRegisteredDate(registered == null ? "" : registered.toString());
        return row;
    }

    private boolean hasColumn(Connection con, String tableName, String columnName) throws SQLException {
        String sql = """
            SELECT 1
            FROM information_schema.columns
            WHERE table_schema = DATABASE() AND LOWER(table_name) = LOWER(?) AND LOWER(column_name) = LOWER(?)
            """;
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, tableName);
            ps.setString(2, columnName);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private String sortColumn(String sortField) {
        if ("First Name".equalsIgnoreCase(sortField)) {
            return "LOWER(COALESCE(u.first_name, ''))";
        }
        if ("Last Name".equalsIgnoreCase(sortField)) {
            return "LOWER(COALESCE(u.last_name, ''))";
        }
        if ("Email".equalsIgnoreCase(sortField)) {
            return "LOWER(COALESCE(u.email, ''))";
        }
        if ("Orders".equalsIgnoreCase(sortField)) {
            return "order_count";
        }
        if ("Total Spent".equalsIgnoreCase(sortField)) {
            return "total_spent";
        }
        if ("Registered Date".equalsIgnoreCase(sortField)) {
            return "COALESCE(u.registered_date, u.birth_date, CURRENT_DATE)";
        }
        return "u.user_id";
    }

    private String normalizeStatus(String status) {
        if (status == null || status.isBlank()) {
            return "Active";
        }
        return "active".equalsIgnoreCase(status) ? "Active" : "Inactive";
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }

    public static class CustomerStats {
        public int totalCustomers;
        public int activeCustomers;
        public int inactiveCustomers;
        public int totalOrders;
    }
}

