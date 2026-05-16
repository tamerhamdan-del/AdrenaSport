package adrenasport.dao;

import adrenasport.database.DBConnection;
import adrenasport.database.DatabaseSchema;
import adrenasport.model.OrderItemRecord;
import adrenasport.model.OrderRecord;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class OrderDAO {

    public OrderDAO() {
        DatabaseSchema.ensureCoreSchema();
    }

    public List<OrderRecord> findOrders(String searchType, String search, String sortField,
                                        String sortOrder, String status, String fromDate, String toDate) {
        List<OrderRecord> rows = new ArrayList<>();
        List<Object> params = new ArrayList<>();
        StringBuilder sql = new StringBuilder("""
            SELECT o.order_id,
                   COALESCE(o.user_id, 0) AS customer_id,
                   COALESCE(o.customer_name_snapshot,
                            CONCAT(COALESCE(u.first_name, ''), ' ', COALESCE(u.last_name, '')),
                            'Customer') AS customer_name,
                   o.order_date,
                   COALESCE(o.status, 'Pending') AS status,
                   COALESCE(o.final_amount, o.total_amount, 0) AS total_price,
                   COALESCE((
                       SELECT p.payment_method
                       FROM Payments p
                       WHERE p.order_id = o.order_id
                       ORDER BY p.payment_date DESC, p.payment_id DESC
                       LIMIT 1
                   ), '-') AS payment_method,
                   COUNT(oi.order_item_id) AS item_count
            FROM Orders o
            LEFT JOIN Users u ON u.user_id = o.user_id
            LEFT JOIN Order_Items oi ON oi.order_id = o.order_id
            WHERE 1 = 1
            """);

        if (hasText(search)) {
            String value = "%" + search.trim().toLowerCase() + "%";
            if ("Customer Name".equalsIgnoreCase(searchType)) {
                sql.append("""
                    AND LOWER(COALESCE(o.customer_name_snapshot,
                        CONCAT(COALESCE(u.first_name, ''), ' ', COALESCE(u.last_name, '')), '')) LIKE ?
                    """);
                params.add(value);
            } else if ("Customer ID".equalsIgnoreCase(searchType)) {
                sql.append("""
                    AND (LOWER(CAST(o.user_id AS CHAR)) LIKE ?
                         OR LOWER(CONCAT('cust', o.user_id)) LIKE ?
                         OR LOWER(CONCAT('cust', o.user_id + 1000)) LIKE ?)
                    """);
                params.add(value);
                params.add(value);
                params.add(value);
            } else {
                sql.append("""
                    AND (LOWER(CAST(o.order_id AS CHAR)) LIKE ?
                         OR LOWER(CONCAT('ord', o.order_id)) LIKE ?
                         OR LOWER(CONCAT('ord', o.order_id + 1000)) LIKE ?)
                    """);
                params.add(value);
                params.add(value);
                params.add(value);
            }
        }

        if (hasText(status) && !"All Status".equalsIgnoreCase(status)) {
            if ("Paid".equalsIgnoreCase(status)) {
                sql.append(" AND LOWER(COALESCE(o.status, '')) IN ('paid', 'completed') ");
            } else if ("In Preparation".equalsIgnoreCase(status)) {
                sql.append(" AND LOWER(COALESCE(o.status, '')) IN ('in preparation', 'pending') ");
            } else if ("Canceled".equalsIgnoreCase(status) || "Cancelled".equalsIgnoreCase(status)) {
                sql.append(" AND LOWER(COALESCE(o.status, '')) IN ('canceled', 'cancelled') ");
            } else {
                sql.append(" AND LOWER(COALESCE(o.status, '')) = LOWER(?) ");
                params.add(status);
            }
        }

        LocalDate from = parseDate(fromDate);
        LocalDate to = parseDate(toDate);
        if (from != null) {
            sql.append(" AND o.order_date >= ? ");
            params.add(Timestamp.valueOf(from.atStartOfDay()));
        }
        if (to != null) {
            sql.append(" AND o.order_date < ? ");
            params.add(Timestamp.valueOf(to.plusDays(1).atStartOfDay()));
        }

        sql.append("""
            GROUP BY o.order_id, o.user_id, o.customer_name_snapshot, u.first_name, u.last_name,
                     o.order_date, o.status, o.final_amount, o.total_amount
            ORDER BY
            """);
        sql.append(sortColumn(sortField))
                .append(' ')
                .append("Ascending".equalsIgnoreCase(sortOrder) ? "ASC" : "DESC")
                .append(", o.order_id DESC");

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
            System.out.println("Find orders error: " + e.getMessage());
        }

        return rows;
    }

    public List<OrderItemRecord> findOrderItems(Integer orderId, String searchType,
                                                String search, String sortOrder) {
        List<OrderItemRecord> rows = new ArrayList<>();
        List<Object> params = new ArrayList<>();
        StringBuilder sql = new StringBuilder("""
            SELECT oi.order_item_id,
                   oi.order_id,
                   COALESCE(p.product_id, oi.variant_id, 0) AS product_id,
                   COALESCE(oi.product_name, p.product_name, 'Product') AS product_name,
                   COALESCE(oi.unit_price, 0) AS price,
                   COALESCE(oi.quantity, 0) AS quantity,
                   COALESCE(oi.subtotal, COALESCE(oi.unit_price, 0) * COALESCE(oi.quantity, 0)) AS total_price
            FROM Order_Items oi
            LEFT JOIN Product_Variants pv ON pv.variant_id = oi.variant_id
            LEFT JOIN Products p ON p.product_id = pv.product_id
            WHERE 1 = 1
            """);

        if (orderId != null) {
            sql.append(" AND oi.order_id = ? ");
            params.add(orderId);
        }

        if (hasText(search)) {
            String value = "%" + search.trim().toLowerCase() + "%";
            if ("Order ID".equalsIgnoreCase(searchType)) {
                sql.append("""
                    AND (LOWER(CAST(oi.order_id AS CHAR)) LIKE ?
                         OR LOWER(CONCAT('ord', oi.order_id)) LIKE ?
                         OR LOWER(CONCAT('ord', oi.order_id + 1000)) LIKE ?)
                    """);
                params.add(value);
                params.add(value);
                params.add(value);
            } else {
                sql.append(" AND LOWER(COALESCE(oi.product_name, p.product_name, '')) LIKE ? ");
                params.add(value);
            }
        }

        sql.append(" ORDER BY COALESCE(oi.unit_price, 0) ")
                .append("Descending".equalsIgnoreCase(sortOrder) ? "DESC" : "ASC")
                .append(", oi.order_item_id ASC");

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
                    rows.add(readItem(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Find order items error: " + e.getMessage());
        }

        return rows;
    }

    public boolean deleteOrder(int orderId) {
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) {
                return false;
            }

            boolean autoCommit = con.getAutoCommit();
            con.setAutoCommit(false);
            try {
                deleteChildren(con, "Loyalty_Transactions", orderId);
                deleteChildren(con, "Payments", orderId);
                deleteChildren(con, "Order_Items", orderId);

                boolean deleted;
                try (PreparedStatement ps = con.prepareStatement(
                        "DELETE FROM Orders WHERE order_id = ?")) {
                    ps.setInt(1, orderId);
                    deleted = ps.executeUpdate() > 0;
                }

                con.commit();
                con.setAutoCommit(autoCommit);
                return deleted;
            } catch (SQLException e) {
                con.rollback();
                con.setAutoCommit(autoCommit);
                throw e;
            }
        } catch (SQLException e) {
            System.out.println("Delete order error: " + e.getMessage());
            return false;
        }
    }

    private void deleteChildren(Connection con, String table, int orderId) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "DELETE FROM " + table + " WHERE order_id = ?")) {
            ps.setInt(1, orderId);
            ps.executeUpdate();
        } catch (SQLException ignored) {
            // Some student schemas do not include every related table.
        }
    }

    public boolean updateStatus(int orderId, String status) {
        String sql = "UPDATE Orders SET status = ? WHERE order_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (con == null) {
                return false;
            }

            ps.setString(1, status);
            ps.setInt(2, orderId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Update order status error: " + e.getMessage());
            return false;
        }
    }

    public boolean updateItemPrice(int orderItemId, double price) {
        String sql = "UPDATE Order_Items SET unit_price = ?, subtotal = quantity * ? WHERE order_item_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (con == null) {
                return false;
            }

            int orderId = findOrderIdForItem(con, orderItemId);
            ps.setDouble(1, price);
            ps.setDouble(2, price);
            ps.setInt(3, orderItemId);
            boolean ok = ps.executeUpdate() > 0;
            if (ok) {
                recalcOrder(con, orderId);
            }
            return ok;
        } catch (SQLException e) {
            System.out.println("Update item price error: " + e.getMessage());
            return false;
        }
    }

    public boolean updateItemQuantity(int orderItemId, int quantity) {
        String sql = "UPDATE Order_Items SET quantity = ?, subtotal = unit_price * ? WHERE order_item_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (con == null) {
                return false;
            }

            int orderId = findOrderIdForItem(con, orderItemId);
            ps.setInt(1, quantity);
            ps.setInt(2, quantity);
            ps.setInt(3, orderItemId);
            boolean ok = ps.executeUpdate() > 0;
            if (ok) {
                recalcOrder(con, orderId);
            }
            return ok;
        } catch (SQLException e) {
            System.out.println("Update item quantity error: " + e.getMessage());
            return false;
        }
    }

    public boolean removeItem(int orderItemId) {
        String sql = "DELETE FROM Order_Items WHERE order_item_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (con == null) {
                return false;
            }

            int orderId = findOrderIdForItem(con, orderItemId);
            ps.setInt(1, orderItemId);
            boolean ok = ps.executeUpdate() > 0;
            if (ok) {
                recalcOrder(con, orderId);
            }
            return ok;
        } catch (SQLException e) {
            System.out.println("Remove order item error: " + e.getMessage());
            return false;
        }
    }

    private void recalcOrder(Connection con, int orderId) throws SQLException {
        String totalSql = "SELECT COALESCE(SUM(subtotal), 0) FROM Order_Items WHERE order_id = ?";
        double total = 0;
        try (PreparedStatement ps = con.prepareStatement(totalSql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                total = rs.next() ? rs.getDouble(1) : 0;
            }
        }

        try (PreparedStatement ps = con.prepareStatement(
                "UPDATE Orders SET total_amount = ?, final_amount = ? WHERE order_id = ?")) {
            ps.setDouble(1, total);
            ps.setDouble(2, total);
            ps.setInt(3, orderId);
            ps.executeUpdate();
        }

        try (PreparedStatement ps = con.prepareStatement(
                "UPDATE Payments SET amount = ?, final_amount = ? - COALESCE(discount_amount, 0) WHERE order_id = ?")) {
            ps.setDouble(1, total);
            ps.setDouble(2, total);
            ps.setInt(3, orderId);
            ps.executeUpdate();
        } catch (SQLException ignored) {
            // Payments may not exist yet; order totals are still updated.
        }
    }

    private int findOrderIdForItem(Connection con, int orderItemId) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT order_id FROM Order_Items WHERE order_item_id = ?")) {
            ps.setInt(1, orderItemId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private OrderRecord readOrder(ResultSet rs) throws SQLException {
        OrderRecord row = new OrderRecord();
        row.setOrderId(rs.getInt("order_id"));
        row.setCustomerId(rs.getInt("customer_id"));
        row.setCustomerName(rs.getString("customer_name"));
        Timestamp ts = rs.getTimestamp("order_date");
        row.setOrderDate(ts == null ? "" : String.valueOf(ts).substring(0, 16));
        row.setStatus(rs.getString("status"));
        row.setTotalPrice(rs.getDouble("total_price"));
        row.setPaymentMethod(rs.getString("payment_method"));
        row.setItemCount(rs.getInt("item_count"));
        return row;
    }

    private OrderItemRecord readItem(ResultSet rs) throws SQLException {
        OrderItemRecord row = new OrderItemRecord();
        row.setOrderItemId(rs.getInt("order_item_id"));
        row.setOrderId(rs.getInt("order_id"));
        row.setProductId(rs.getInt("product_id"));
        row.setProductName(rs.getString("product_name"));
        row.setPrice(rs.getDouble("price"));
        row.setQuantity(rs.getInt("quantity"));
        row.setTotalPrice(rs.getDouble("total_price"));
        return row;
    }

    private String sortColumn(String sortField) {
        if ("Customer Name".equalsIgnoreCase(sortField)) {
            return "LOWER(COALESCE(o.customer_name_snapshot, CONCAT(COALESCE(u.first_name, ''), ' ', COALESCE(u.last_name, '')), ''))";
        }
        if ("Total Price".equalsIgnoreCase(sortField)) {
            return "COALESCE(o.final_amount, o.total_amount, 0)";
        }
        if ("Status".equalsIgnoreCase(sortField)) {
            return "COALESCE(o.status, 'Pending')";
        }
        if ("Items".equalsIgnoreCase(sortField)) {
            return "item_count";
        }
        if ("Order ID".equalsIgnoreCase(sortField)) {
            return "o.order_id";
        }
        return "o.order_date";
    }

    private LocalDate parseDate(String value) {
        if (!hasText(value)) {
            return null;
        }
        try {
            return Date.valueOf(value.trim()).toLocalDate();
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }
}

