package adrenasport.dao;

import adrenasport.database.DBConnection;
import adrenasport.database.DatabaseSchema;
import adrenasport.model.OrderReportRecord;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ReportDAO {

    public ReportDAO() {
        DatabaseSchema.ensureCoreSchema();
    }

    public List<OrderReportRecord> findOrderReport(String startDate, String endDate,
                                                   String status, String search) {
        List<OrderReportRecord> rows = new ArrayList<>();
        List<Object> params = new ArrayList<>();
        StringBuilder sql = new StringBuilder("""
            SELECT o.order_id,
                   COALESCE(o.customer_name_snapshot,
                            CONCAT(COALESCE(u.first_name, ''), ' ', COALESCE(u.last_name, '')),
                            'Customer') AS customer_name,
                   COALESCE(oi.product_name, 'Product') AS product_name,
                   COALESCE(oi.quantity, 0) AS quantity,
                   COALESCE(oi.unit_price, 0) AS price,
                   COALESCE(oi.subtotal, o.total_amount, 0) AS total,
                   COALESCE(o.status, 'Pending') AS status,
                   o.order_date
            FROM Orders o
            LEFT JOIN Users u ON u.user_id = o.user_id
            LEFT JOIN Order_Items oi ON oi.order_id = o.order_id
            WHERE 1 = 1
            """);

        LocalDate start = parseDate(startDate);
        LocalDate end = parseDate(endDate);
        if (start != null) {
            sql.append(" AND o.order_date >= ? ");
            params.add(Timestamp.valueOf(start.atStartOfDay()));
        }
        if (end != null) {
            sql.append(" AND o.order_date < ? ");
            params.add(Timestamp.valueOf(end.plusDays(1).atStartOfDay()));
        }
        if (hasText(status) && !"All Status".equalsIgnoreCase(status)) {
            sql.append(" AND o.status = ? ");
            params.add(status);
        }
        if (hasText(search)) {
            sql.append("""
                AND (CAST(o.order_id AS CHAR) LIKE ?
                     OR LOWER(COALESCE(o.customer_name_snapshot,
                              CONCAT(COALESCE(u.first_name, ''), ' ', COALESCE(u.last_name, '')), '')) LIKE ?)
                """);
            params.add("%" + search.trim() + "%");
            params.add("%" + search.trim().toLowerCase() + "%");
        }

        sql.append(" ORDER BY o.order_date DESC, o.order_id DESC ");

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(readRow(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Find report error: " + e.getMessage());
        }

        return rows;
    }

    public int countOrders(String startDate, String endDate, String status, String search) {
        List<Object> params = new ArrayList<>();
        StringBuilder sql = new StringBuilder("""
            SELECT COUNT(DISTINCT o.order_id)
            FROM Orders o
            LEFT JOIN Users u ON u.user_id = o.user_id
            WHERE 1 = 1
            """);

        LocalDate start = parseDate(startDate);
        LocalDate end = parseDate(endDate);
        if (start != null) {
            sql.append(" AND o.order_date >= ? ");
            params.add(Timestamp.valueOf(start.atStartOfDay()));
        }
        if (end != null) {
            sql.append(" AND o.order_date < ? ");
            params.add(Timestamp.valueOf(end.plusDays(1).atStartOfDay()));
        }
        if (hasText(status) && !"All Status".equalsIgnoreCase(status)) {
            sql.append(" AND o.status = ? ");
            params.add(status);
        }
        if (hasText(search)) {
            sql.append("""
                AND (CAST(o.order_id AS CHAR) LIKE ?
                     OR LOWER(COALESCE(o.customer_name_snapshot,
                              CONCAT(COALESCE(u.first_name, ''), ' ', COALESCE(u.last_name, '')), '')) LIKE ?)
                """);
            params.add("%" + search.trim() + "%");
            params.add("%" + search.trim().toLowerCase() + "%");
        }

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            System.out.println("Count report orders error: " + e.getMessage());
            return 0;
        }
    }

    private OrderReportRecord readRow(ResultSet rs) throws SQLException {
        OrderReportRecord row = new OrderReportRecord();
        row.setOrderId(rs.getInt("order_id"));
        row.setCustomerName(rs.getString("customer_name"));
        row.setProductName(rs.getString("product_name"));
        row.setQuantity(rs.getInt("quantity"));
        row.setPrice(rs.getDouble("price"));
        row.setTotal(rs.getDouble("total"));
        row.setStatus(rs.getString("status"));
        Timestamp ts = rs.getTimestamp("order_date");
        row.setOrderDate(ts == null ? "" : String.valueOf(ts).substring(0, 16));
        return row;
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

