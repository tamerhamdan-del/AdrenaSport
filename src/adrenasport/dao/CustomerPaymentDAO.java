package adrenasport.dao;

import adrenasport.database.DBConnection;
import adrenasport.database.DatabaseSchema;
import adrenasport.model.OrderItemRecord;
import adrenasport.model.PaymentRecord;
import adrenasport.model.User;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class CustomerPaymentDAO {

    private final OrderDAO orderDAO = new OrderDAO();

    public CustomerPaymentDAO() {
        DatabaseSchema.ensureCoreSchema();
        new CustomerOrderDAO();
    }

    public List<PaymentRecord> findPayments(User user, String orderSearch,
                                            String sortField, String sortOrder,
                                            String startDate, String endDate) {
        List<PaymentRecord> rows = new ArrayList<>();
        if (user == null || user.getUserId() <= 0) {
            return rows;
        }

        List<Object> params = new ArrayList<>();
        StringBuilder sql = new StringBuilder("""
            SELECT p.payment_id,
                   p.order_id,
                   COALESCE(o.user_id, 0) AS customer_id,
                   COALESCE(o.customer_name_snapshot,
                            CONCAT(COALESCE(u.first_name, ''), ' ', COALESCE(u.last_name, '')),
                            'Customer') AS customer_name,
                   COALESCE(u.email, '') AS customer_email,
                   COALESCE(u.phone, '') AS customer_phone,
                   COALESCE(oi.product_name, pr.product_name, 'Product') AS product_name,
                   COALESCE(c.category_name, 'General') AS product_category,
                   COALESCE(b.brand_name, 'AdrenaSport') AS product_brand,
                   COALESCE(oi.quantity, 1) AS quantity,
                   COALESCE(oi.unit_price, p.amount) AS unit_price,
                   COALESCE(oi.subtotal, p.amount) AS line_total,
                   p.payment_method,
                   p.amount,
                   COALESCE(p.discount_amount, 0) AS discount_amount,
                   COALESCE(NULLIF(p.final_amount, 0), p.amount, 0) AS final_amount,
                   COALESCE(p.payment_status, 'Pending') AS payment_status,
                   p.payment_date,
                   o.order_date,
                   COALESCE(p.invoice_number, CONCAT('INV', p.payment_id)) AS invoice_number,
                   CASE WHEN COALESCE(p.discount_amount, 0) > 0 THEN TRUE ELSE FALSE END AS opening_discount_applied
            FROM Payments p
            JOIN Orders o ON o.order_id = p.order_id
            LEFT JOIN Users u ON u.user_id = o.user_id
            LEFT JOIN (
                SELECT oi.*
                FROM Order_Items oi
                JOIN (
                    SELECT order_id, MIN(order_item_id) AS order_item_id
                    FROM Order_Items
                    GROUP BY order_id
                ) first_item ON first_item.order_id = oi.order_id
                            AND first_item.order_item_id = oi.order_item_id
            ) oi ON oi.order_id = p.order_id
            LEFT JOIN Product_Variants pv ON pv.variant_id = oi.variant_id
            LEFT JOIN Products pr ON pr.product_id = pv.product_id
            LEFT JOIN Brands b ON b.brand_id = pr.brand_id
            LEFT JOIN Categories c ON c.category_id = pr.category_id
            WHERE o.user_id = ?
            """);
        params.add(user.getUserId());

        if (hasText(orderSearch)) {
            String value = "%" + orderSearch.trim().toLowerCase() + "%";
            sql.append("""
                AND (LOWER(CAST(p.order_id AS CHAR)) LIKE ?
                     OR LOWER(CONCAT('ord', p.order_id)) LIKE ?
                     OR LOWER(CONCAT('ord', p.order_id + 1000)) LIKE ?)
                """);
            params.add(value);
            params.add(value);
            params.add(value);
        }

        LocalDate start = parseDate(startDate);
        LocalDate end = parseDate(endDate);
        if (start != null) {
            sql.append(" AND p.payment_date >= ? ");
            params.add(Timestamp.valueOf(start.atStartOfDay()));
        }
        if (end != null) {
            sql.append(" AND p.payment_date < ? ");
            params.add(Timestamp.valueOf(end.plusDays(1).atStartOfDay()));
        }

        sql.append(" ORDER BY ")
                .append(sortColumn(sortField))
                .append(" ")
                .append("Descending".equalsIgnoreCase(sortOrder) ? "DESC" : "ASC")
                .append(", p.payment_id DESC");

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
                    rows.add(readRow(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Find customer payments error: " + e.getMessage());
        }
        return rows;
    }

    public PaymentSummary loadSummary(User user) {
        if (user == null || user.getUserId() <= 0) {
            return new PaymentSummary(0, 0, 0, 0);
        }
        String sql = """
            SELECT
                COALESCE(SUM(COALESCE(NULLIF(p.final_amount, 0), p.amount, 0)), 0) AS total,
                COALESCE(SUM(CASE
                    WHEN LOWER(COALESCE(p.payment_status, '')) IN ('approved', 'completed', 'paid')
                    THEN COALESCE(NULLIF(p.final_amount, 0), p.amount, 0) ELSE 0 END), 0) AS completed,
                COALESCE(SUM(CASE
                    WHEN LOWER(COALESCE(p.payment_status, '')) = 'pending'
                    THEN COALESCE(NULLIF(p.final_amount, 0), p.amount, 0) ELSE 0 END), 0) AS pending,
                COALESCE(SUM(CASE
                    WHEN LOWER(COALESCE(p.payment_status, '')) IN ('failed', 'cancelled', 'canceled')
                    THEN COALESCE(NULLIF(p.final_amount, 0), p.amount, 0) ELSE 0 END), 0) AS failed
            FROM Payments p
            JOIN Orders o ON o.order_id = p.order_id
            WHERE o.user_id = ?
            """;
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (con == null) {
                return new PaymentSummary(0, 0, 0, 0);
            }
            ps.setInt(1, user.getUserId());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new PaymentSummary(
                            rs.getDouble("total"),
                            rs.getDouble("completed"),
                            rs.getDouble("pending"),
                            rs.getDouble("failed"));
                }
            }
        } catch (SQLException e) {
            System.out.println("Customer payment summary error: " + e.getMessage());
        }
        return new PaymentSummary(0, 0, 0, 0);
    }

    public List<OrderItemRecord> findOrderItems(int orderId) {
        return orderDAO.findOrderItems(orderId, "Product", "", "Ascending");
    }

    private PaymentRecord readRow(ResultSet rs) throws SQLException {
        PaymentRecord row = new PaymentRecord();
        row.setPaymentId(rs.getInt("payment_id"));
        row.setOrderId(rs.getInt("order_id"));
        row.setCustomerId(rs.getInt("customer_id"));
        row.setCustomerName(rs.getString("customer_name"));
        row.setCustomerEmail(rs.getString("customer_email"));
        row.setCustomerPhone(rs.getString("customer_phone"));
        row.setProductName(rs.getString("product_name"));
        row.setProductCategory(rs.getString("product_category"));
        row.setProductBrand(rs.getString("product_brand"));
        row.setQuantity(rs.getInt("quantity"));
        row.setUnitPrice(rs.getDouble("unit_price"));
        row.setLineTotal(rs.getDouble("line_total"));
        row.setPaymentMethod(rs.getString("payment_method"));
        row.setAmount(rs.getDouble("amount"));
        row.setDiscountAmount(rs.getDouble("discount_amount"));
        row.setFinalAmount(rs.getDouble("final_amount"));
        row.setPaymentStatus(rs.getString("payment_status"));
        Timestamp ts = rs.getTimestamp("payment_date");
        row.setPaymentDate(ts == null ? "" : String.valueOf(ts).substring(0, 16));
        Timestamp orderTs = rs.getTimestamp("order_date");
        row.setOrderDate(orderTs == null ? "" : String.valueOf(orderTs).substring(0, 10));
        row.setInvoiceNumber(rs.getString("invoice_number"));
        row.setOpeningDiscountApplied(rs.getBoolean("opening_discount_applied"));
        return row;
    }

    private String sortColumn(String sortField) {
        if ("Payment ID".equalsIgnoreCase(sortField)) {
            return "p.payment_id";
        }
        if ("Date".equalsIgnoreCase(sortField)) {
            return "p.payment_date";
        }
        if ("Payment Method".equalsIgnoreCase(sortField)) {
            return "p.payment_method";
        }
        if ("Order ID".equalsIgnoreCase(sortField)) {
            return "p.order_id";
        }
        return "COALESCE(NULLIF(p.final_amount, 0), p.amount, 0)";
    }

    private LocalDate parseDate(String value) {
        if (!hasText(value)) {
            return null;
        }
        try {
            return LocalDate.parse(value.trim());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }

    public record PaymentSummary(double total, double completed, double pending, double failed) {
    }
}

