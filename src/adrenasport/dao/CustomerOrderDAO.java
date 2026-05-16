package adrenasport.dao;

import adrenasport.database.DBConnection;
import adrenasport.database.DatabaseSchema;
import adrenasport.model.CustomerOrderSummary;
import adrenasport.model.User;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class CustomerOrderDAO {

    public CustomerOrderDAO() {
        DatabaseSchema.ensureCoreSchema();
        new CartDAO();
        createPaymentTableIfNeeded();
    }

    public List<CustomerOrderSummary> findOrders(User user, String searchOrderId,
                                                 String sortBy, String sortDirection,
                                                 String statusFilter) {
        List<CustomerOrderSummary> rows = new ArrayList<>();
        if (user == null || user.getUserId() <= 0) {
            return rows;
        }

        String order = "Descending".equalsIgnoreCase(sortDirection) ? "DESC" : "ASC";
        String sortColumn = switch (sortBy == null ? "" : sortBy) {
            case "Total Price" -> "COALESCE(NULLIF(o.final_amount, 0), o.total_amount, 0)";
            case "Order ID" -> "o.order_id";
            case "Status" -> "COALESCE(o.status, 'Pending')";
            default -> "o.order_date";
        };

        StringBuilder sql = new StringBuilder("""
            SELECT o.order_id,
                   COALESCE(o.user_id, 0) AS customer_id,
                   o.order_date,
                   COALESCE(o.status, 'Pending') AS status,
                   COALESCE(NULLIF(o.final_amount, 0), o.total_amount, 0) AS total_price,
                   COALESCE((
                       SELECT p.payment_status
                       FROM Payments p
                       WHERE p.order_id = o.order_id
                       ORDER BY p.payment_date DESC, p.payment_id DESC
                       LIMIT 1
                   ),
                       CASE
                           WHEN LOWER(COALESCE(o.status, '')) IN ('completed', 'paid') THEN 'Completed'
                           WHEN LOWER(COALESCE(o.status, '')) IN ('cancelled', 'canceled') THEN 'Cancelled'
                           ELSE 'Pending'
                       END) AS payment_status,
                   COUNT(oi.order_item_id) AS item_count
            FROM Orders o
            LEFT JOIN Order_Items oi ON oi.order_id = o.order_id
            WHERE o.user_id = ?
            """);

        List<Object> params = new ArrayList<>();
        params.add(user.getUserId());

        if (hasText(searchOrderId)) {
            String value = "%" + searchOrderId.trim().toLowerCase() + "%";
            sql.append("""
                AND (LOWER(CAST(o.order_id AS CHAR)) LIKE ?
                     OR LOWER(CONCAT('ord', o.order_id)) LIKE ?
                     OR LOWER(CONCAT('ord', o.order_id + 1000)) LIKE ?)
                """);
            params.add(value);
            params.add(value);
            params.add(value);
        }

        if (hasText(statusFilter) && !"All Status".equalsIgnoreCase(statusFilter)) {
            if ("Completed".equalsIgnoreCase(statusFilter)) {
                sql.append(" AND LOWER(COALESCE(o.status, '')) IN ('completed', 'paid') ");
            } else if ("Cancelled".equalsIgnoreCase(statusFilter) || "Canceled".equalsIgnoreCase(statusFilter)) {
                sql.append(" AND LOWER(COALESCE(o.status, '')) IN ('cancelled', 'canceled') ");
            } else {
                sql.append(" AND LOWER(COALESCE(o.status, '')) = LOWER(?) ");
                params.add(statusFilter);
            }
        }

        sql.append("""
            GROUP BY o.order_id, o.user_id, o.order_date, o.status,
                     o.final_amount, o.total_amount
            ORDER BY
            """).append(sortColumn).append(' ').append(order).append(", o.order_id DESC");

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
                    rows.add(readOrder(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Find customer orders error: " + e.getMessage());
        }
        return rows;
    }

    public CustomerOrderStats loadStats(User user) {
        if (user == null || user.getUserId() <= 0) {
            return new CustomerOrderStats(0, 0, 0, 0);
        }
        String sql = """
            SELECT COUNT(*) AS total,
                   SUM(CASE WHEN LOWER(COALESCE(status, '')) = 'pending' THEN 1 ELSE 0 END) AS pending,
                   SUM(CASE WHEN LOWER(COALESCE(status, '')) IN ('completed', 'paid') THEN 1 ELSE 0 END) AS completed,
                   SUM(CASE WHEN LOWER(COALESCE(status, '')) IN ('cancelled', 'canceled') THEN 1 ELSE 0 END) AS cancelled
            FROM Orders
            WHERE user_id = ?
            """;
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (con == null) {
                return new CustomerOrderStats(0, 0, 0, 0);
            }
            ps.setInt(1, user.getUserId());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new CustomerOrderStats(
                            rs.getInt("total"),
                            rs.getInt("pending"),
                            rs.getInt("completed"),
                            rs.getInt("cancelled"));
                }
            }
        } catch (SQLException e) {
            System.out.println("Customer order stats error: " + e.getMessage());
        }
        return new CustomerOrderStats(0, 0, 0, 0);
    }

    public double loadBalance(User user) {
        if (user == null || user.getUserId() <= 0) {
            return 0;
        }
        String sql = "SELECT COALESCE(balance, 0) FROM Users WHERE user_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (con == null) {
                return user.getBalance();
            }
            ps.setInt(1, user.getUserId());
            try (ResultSet rs = ps.executeQuery()) {
                double balance = rs.next() ? rs.getDouble(1) : user.getBalance();
                user.setBalance(balance);
                return balance;
            }
        } catch (SQLException e) {
            System.out.println("Load balance error: " + e.getMessage());
            return user.getBalance();
        }
    }

    public OperationResult changeBalance(User user, double delta) {
        if (user == null || user.getUserId() <= 0) {
            return OperationResult.fail("Please login again before updating balance.");
        }
        String sql = "UPDATE Users SET balance = GREATEST(COALESCE(balance, 0) + ?, 0) WHERE user_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (con == null) {
                return OperationResult.fail("Database connection is not available.");
            }
            ps.setDouble(1, delta);
            ps.setInt(2, user.getUserId());
            ps.executeUpdate();
            double balance = loadBalance(user);
            return OperationResult.ok("Balance updated successfully.", balance);
        } catch (SQLException e) {
            return OperationResult.fail("Could not update balance: " + e.getMessage());
        }
    }

    public OperationResult payOrder(User user, int orderId) {
        if (user == null || user.getUserId() <= 0) {
            return OperationResult.fail("Please login again before payment.");
        }
        if (orderId <= 0) {
            return OperationResult.fail("Please select an order first.");
        }

        try (Connection con = DBConnection.getConnection()) {
            if (con == null) {
                return OperationResult.fail("Database connection is not available.");
            }

            con.setAutoCommit(false);
            try {
                double balance = readBalanceForUpdate(con, user.getUserId());
                OrderPaymentInfo order = readOrderForUpdate(con, user.getUserId(), orderId);
                if (order == null) {
                    con.rollback();
                    return OperationResult.fail("Selected order was not found.");
                }
                if (isCancelled(order.status)) {
                    con.rollback();
                    return OperationResult.fail("Cancelled orders cannot be paid.");
                }
                if (isCompleted(order.status)) {
                    con.rollback();
                    return OperationResult.fail("This order is already completed.");
                }
                if (balance < order.totalPrice) {
                    con.rollback();
                    return OperationResult.fail("Insufficient balance!");
                }

                updateBalance(con, user.getUserId(), balance - order.totalPrice);
                updateOrderStatus(con, orderId, "Completed");
                int paymentId = insertPayment(con, orderId, order.totalPrice);
                con.commit();

                double newBalance = loadBalance(user);
                return OperationResult.ok("Payment completed. Invoice INV" + paymentId + " was created.", newBalance);
            } catch (SQLException e) {
                con.rollback();
                return OperationResult.fail("Could not complete payment: " + e.getMessage());
            } finally {
                con.setAutoCommit(true);
            }
        } catch (SQLException e) {
            return OperationResult.fail("Could not complete payment: " + e.getMessage());
        }
    }

    public OperationResult cancelOrder(User user, int orderId) {
        if (user == null || user.getUserId() <= 0) {
            return OperationResult.fail("Please login again before cancelling orders.");
        }
        if (orderId <= 0) {
            return OperationResult.fail("Please select an order first.");
        }

        try (Connection con = DBConnection.getConnection()) {
            if (con == null) {
                return OperationResult.fail("Database connection is not available.");
            }
            con.setAutoCommit(false);
            try {
                OrderPaymentInfo order = readOrderForUpdate(con, user.getUserId(), orderId);
                if (order == null) {
                    con.rollback();
                    return OperationResult.fail("Selected order was not found.");
                }
                if (isCompleted(order.status)) {
                    con.rollback();
                    return OperationResult.fail("Completed orders cannot be cancelled.");
                }
                if (isCancelled(order.status)) {
                    con.rollback();
                    return OperationResult.fail("This order is already cancelled.");
                }

                restoreStock(con, orderId);
                updateOrderStatus(con, orderId, "Cancelled");
                updatePaymentStatus(con, orderId, "Cancelled");
                con.commit();
                return OperationResult.ok("Order cancelled successfully.", loadBalance(user));
            } catch (SQLException e) {
                con.rollback();
                return OperationResult.fail("Could not cancel order: " + e.getMessage());
            } finally {
                con.setAutoCommit(true);
            }
        } catch (SQLException e) {
            return OperationResult.fail("Could not cancel order: " + e.getMessage());
        }
    }

    private void createPaymentTableIfNeeded() {
        DatabaseSchema.ensureCoreSchema();
    }

    private CustomerOrderSummary readOrder(ResultSet rs) throws SQLException {
        CustomerOrderSummary row = new CustomerOrderSummary();
        row.setOrderId(rs.getInt("order_id"));
        row.setCustomerId(rs.getInt("customer_id"));
        Timestamp ts = rs.getTimestamp("order_date");
        row.setOrderDate(ts == null ? "" : String.valueOf(ts).substring(0, 16));
        row.setStatus(rs.getString("status"));
        row.setPaymentStatus(rs.getString("payment_status"));
        row.setTotalPrice(rs.getDouble("total_price"));
        row.setItemCount(rs.getInt("item_count"));
        return row;
    }

    private double readBalanceForUpdate(Connection con, int userId) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT COALESCE(balance, 0) FROM Users WHERE user_id = ? FOR UPDATE")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getDouble(1) : 0;
            }
        }
    }

    private OrderPaymentInfo readOrderForUpdate(Connection con, int userId, int orderId) throws SQLException {
        String sql = """
            SELECT order_id,
                   COALESCE(NULLIF(final_amount, 0), total_amount, 0) AS total_price,
                   COALESCE(status, 'Pending') AS status
            FROM Orders
            WHERE user_id = ? AND order_id = ?
            FOR UPDATE
            """;
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new OrderPaymentInfo(
                            rs.getInt("order_id"),
                            rs.getDouble("total_price"),
                            rs.getString("status"));
                }
            }
        }
        return null;
    }

    private void updateBalance(Connection con, int userId, double balance) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "UPDATE Users SET balance = ? WHERE user_id = ?")) {
            ps.setDouble(1, balance);
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }

    private void updateOrderStatus(Connection con, int orderId, String status) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "UPDATE Orders SET status = ? WHERE order_id = ?")) {
            ps.setString(1, status);
            ps.setInt(2, orderId);
            ps.executeUpdate();
        }
    }

    private int insertPayment(Connection con, int orderId, double amount) throws SQLException {
        String sql = """
            INSERT INTO Payments
                (order_id, amount, payment_method, payment_status, final_amount)
            VALUES (?, ?, 'Balance', 'Approved', ?)
            """;
        int paymentId;
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, orderId);
            ps.setDouble(2, amount);
            ps.setDouble(3, amount);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("Could not create payment record.");
                }
                paymentId = keys.getInt(1);
            }
        }
        try (PreparedStatement ps = con.prepareStatement(
                "UPDATE Payments SET invoice_number = ? WHERE payment_id = ?")) {
            ps.setString(1, "INV" + paymentId);
            ps.setInt(2, paymentId);
            ps.executeUpdate();
        }
        return paymentId;
    }

    private void updatePaymentStatus(Connection con, int orderId, String status) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "UPDATE Payments SET payment_status = ? WHERE order_id = ? AND payment_status <> 'Approved'")) {
            ps.setString(1, status);
            ps.setInt(2, orderId);
            ps.executeUpdate();
        } catch (SQLException ignored) {
            // Some orders do not have payment records yet.
        }
    }

    private void restoreStock(Connection con, int orderId) throws SQLException {
        String sql = """
            SELECT variant_id, COALESCE(quantity, 0) AS quantity
            FROM Order_Items
            WHERE order_id = ? AND variant_id IS NOT NULL
            """;
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    try (PreparedStatement update = con.prepareStatement(
                            "UPDATE Product_Variants SET stock_quantity = COALESCE(stock_quantity, 0) + ? WHERE variant_id = ?")) {
                        update.setInt(1, rs.getInt("quantity"));
                        update.setInt(2, rs.getInt("variant_id"));
                        update.executeUpdate();
                    }
                }
            }
        }
    }

    private boolean isCompleted(String status) {
        return status != null && (status.equalsIgnoreCase("Completed") || status.equalsIgnoreCase("Paid"));
    }

    private boolean isCancelled(String status) {
        return status != null && (status.equalsIgnoreCase("Cancelled") || status.equalsIgnoreCase("Canceled"));
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }

    private record OrderPaymentInfo(int orderId, double totalPrice, String status) {
    }

    public record CustomerOrderStats(int total, int pending, int completed, int cancelled) {
    }

    public static class OperationResult {
        public final boolean success;
        public final String message;
        public final double balance;

        private OperationResult(boolean success, String message, double balance) {
            this.success = success;
            this.message = message;
            this.balance = balance;
        }

        public static OperationResult ok(String message, double balance) {
            return new OperationResult(true, message, balance);
        }

        public static OperationResult fail(String message) {
            return new OperationResult(false, message, 0);
        }
    }
}

