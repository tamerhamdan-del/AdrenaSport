package adrenasport.dao;

import adrenasport.database.DBConnection;
import adrenasport.database.DatabaseSchema;
import adrenasport.model.CartItemRecord;
import adrenasport.model.ProductRecord;
import adrenasport.model.User;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class CartDAO {

    public CartDAO() {
        DatabaseSchema.ensureCoreSchema();
        createTablesIfNeeded();
    }

    public AddResult addToCart(User user, ProductRecord product, int quantity) {
        if (user == null || user.getUserId() <= 0) {
            return AddResult.fail("Please login again before adding items to cart.");
        }
        if (product == null || product.getVariantId() <= 0) {
            return AddResult.fail("This product does not have an available variant.");
        }
        if (quantity <= 0) {
            return AddResult.fail("Quantity must be a positive number.");
        }

        try (Connection con = DBConnection.getConnection()) {
            if (con == null) {
                return AddResult.fail("Database connection is not available.");
            }

            con.setAutoCommit(false);
            StockInfo stock = loadStock(con, product.getVariantId());
            if (stock.stockQuantity <= 0) {
                con.rollback();
                return AddResult.fail(product.getProductName() + " is out of stock.");
            }

            int cartId = ensureCart(con, user.getUserId());
            int currentQuantity = currentCartQuantity(con, cartId, product.getVariantId());
            int requestedTotal = currentQuantity + quantity;
            if (requestedTotal > stock.stockQuantity) {
                con.rollback();
                return AddResult.fail("Only " + stock.stockQuantity + " item(s) available. "
                        + "You already have " + currentQuantity + " in your cart.");
            }

            upsertCartItem(con, cartId, product.getVariantId(), requestedTotal, stock.price);
            con.commit();
            return AddResult.ok(quantity + " item(s) added to cart: " + product.getProductName());
        } catch (SQLException e) {
            return AddResult.fail("Could not add product to cart: " + e.getMessage());
        }
    }

    public List<CartItemRecord> findCartItems(User user, String cartIdSearch,
                                              String sortBy, String sortDirection) {
        List<CartItemRecord> items = new ArrayList<>();
        if (user == null || user.getUserId() <= 0) {
            return items;
        }

        String order = "Descending".equalsIgnoreCase(sortDirection) ? "DESC" : "ASC";
        String sortColumn = switch (sortBy == null ? "" : sortBy) {
            case "Product Name" -> "p.product_name";
            case "Price" -> "ci.unit_price";
            case "Quantity" -> "ci.quantity";
            case "Total" -> "(ci.quantity * ci.unit_price)";
            case "Date Added" -> "COALESCE(ci.added_at, c.created_at)";
            default -> "c.cart_id";
        };

        StringBuilder sql = new StringBuilder("""
            SELECT ci.cart_item_id, c.cart_id, ci.variant_id,
                   COALESCE(p.product_name, 'Product') AS product_name,
                   COALESCE(b.brand_name, '-') AS brand_name,
                   COALESCE(cat.category_name, '-') AS category_name,
                   COALESCE(ci.quantity, 0) AS quantity,
                   COALESCE(NULLIF(ci.unit_price, 0), pv.price, 0) AS unit_price,
                   COALESCE(pv.stock_quantity, 0) AS stock_quantity,
                   COALESCE(ci.added_at, c.created_at) AS date_added
            FROM Carts c
            JOIN Cart_Items ci ON ci.cart_id = c.cart_id
            LEFT JOIN Product_Variants pv ON pv.variant_id = ci.variant_id
            LEFT JOIN Products p ON p.product_id = pv.product_id
            LEFT JOIN Brands b ON b.brand_id = p.brand_id
            LEFT JOIN Categories cat ON cat.category_id = p.category_id
            WHERE c.user_id = ?
            """);

        boolean hasSearch = cartIdSearch != null && !cartIdSearch.trim().isEmpty();
        if (hasSearch) {
            sql.append(" AND CAST(c.cart_id AS CHAR) LIKE ? ");
        }
        sql.append(" ORDER BY ").append(sortColumn).append(" ").append(order)
                .append(", ci.cart_item_id ASC");

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            ps.setInt(1, user.getUserId());
            if (hasSearch) {
                ps.setString(2, "%" + cartIdSearch.trim() + "%");
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    items.add(readItem(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Find cart items error: " + e.getMessage());
        }
        return items;
    }

    public CartSummary calculateSummary(User user) {
        double subtotal = 0;
        for (CartItemRecord item : findCartItems(user, "", "Cart ID", "Ascending")) {
            subtotal += item.getTotal();
        }
        double tax = subtotal * 0.10;
        return new CartSummary(subtotal, 0, tax, subtotal + tax);
    }

    public AddResult updateQuantity(User user, int cartItemId, int quantity) {
        if (user == null || user.getUserId() <= 0) {
            return AddResult.fail("Please login again before updating the cart.");
        }
        if (cartItemId <= 0) {
            return AddResult.fail("Please select an item first.");
        }
        if (quantity <= 0) {
            return AddResult.fail("Quantity must be a positive number.");
        }

        try (Connection con = DBConnection.getConnection()) {
            if (con == null) {
                return AddResult.fail("Database connection is not available.");
            }

            CartOwnerItem item = loadOwnedItem(con, user.getUserId(), cartItemId);
            if (item == null) {
                return AddResult.fail("Selected item was not found in your cart.");
            }
            StockInfo stock = loadStock(con, item.variantId);
            if (quantity > stock.stockQuantity) {
                return AddResult.fail("Only " + stock.stockQuantity + " item(s) available.");
            }

            String sql = """
                UPDATE Cart_Items
                SET quantity = ?, unit_price = ?
                WHERE cart_item_id = ?
                """;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, quantity);
                ps.setDouble(2, stock.price);
                ps.setInt(3, cartItemId);
                ps.executeUpdate();
            }
            return AddResult.ok("Quantity updated successfully.");
        } catch (SQLException e) {
            return AddResult.fail("Could not update quantity: " + e.getMessage());
        }
    }

    public AddResult removeItem(User user, int cartItemId) {
        if (user == null || user.getUserId() <= 0) {
            return AddResult.fail("Please login again before removing items.");
        }
        if (cartItemId <= 0) {
            return AddResult.fail("Please select an item first.");
        }

        String sql = """
            DELETE ci
            FROM Cart_Items ci
            JOIN Carts c ON ci.cart_id = c.cart_id
            WHERE c.user_id = ?
              AND ci.cart_item_id = ?
            """;
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, user.getUserId());
            ps.setInt(2, cartItemId);
            int deleted = ps.executeUpdate();
            return deleted > 0
                    ? AddResult.ok("Item removed from your cart.")
                    : AddResult.fail("Selected item was not found in your cart.");
        } catch (SQLException e) {
            return AddResult.fail("Could not remove item: " + e.getMessage());
        }
    }

    public AddResult placeOrder(User user) {
        if (user == null || user.getUserId() <= 0) {
            return AddResult.fail("Please login again before placing an order.");
        }

        try (Connection con = DBConnection.getConnection()) {
            if (con == null) {
                return AddResult.fail("Database connection is not available.");
            }

            con.setAutoCommit(false);
            try {
                List<CartItemRecord> items = loadCartForOrder(con, user.getUserId());
                if (items.isEmpty()) {
                    con.rollback();
                    return AddResult.fail("Your cart is empty.");
                }

                double subtotal = 0;
                for (CartItemRecord item : items) {
                    StockInfo stock = loadStock(con, item.getVariantId());
                    if (item.getQuantity() > stock.stockQuantity) {
                        con.rollback();
                        return AddResult.fail(item.getProductName() + " only has "
                                + stock.stockQuantity + " item(s) in stock.");
                    }
                    subtotal += item.getTotal();
                }
                double finalTotal = subtotal + (subtotal * 0.10);

                int orderId = insertOrder(con, user, subtotal, finalTotal);
                for (CartItemRecord item : items) {
                    insertOrderItem(con, orderId, item);
                    reduceStock(con, item.getVariantId(), item.getQuantity());
                }

                clearCart(con, user.getUserId());
                con.commit();
                return AddResult.ok("Order #" + orderId + " placed successfully.");
            } catch (SQLException e) {
                con.rollback();
                return AddResult.fail("Could not place order: " + e.getMessage());
            } finally {
                con.setAutoCommit(true);
            }
        } catch (SQLException e) {
            return AddResult.fail("Could not place order: " + e.getMessage());
        }
    }

    private void createTablesIfNeeded() {
        DatabaseSchema.ensureCoreSchema();
    }

    private CartItemRecord readItem(ResultSet rs) throws SQLException {
        CartItemRecord item = new CartItemRecord();
        item.setCartItemId(rs.getInt("cart_item_id"));
        item.setCartId(rs.getInt("cart_id"));
        item.setVariantId(rs.getInt("variant_id"));
        item.setProductName(rs.getString("product_name"));
        item.setBrand(rs.getString("brand_name"));
        item.setCategory(rs.getString("category_name"));
        item.setQuantity(rs.getInt("quantity"));
        item.setUnitPrice(rs.getDouble("unit_price"));
        item.setStockQuantity(rs.getInt("stock_quantity"));
        Timestamp ts = rs.getTimestamp("date_added");
        item.setDateAdded(ts == null
                ? ""
                : ts.toLocalDateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
        return item;
    }

    private List<CartItemRecord> loadCartForOrder(Connection con, int userId) throws SQLException {
        List<CartItemRecord> items = new ArrayList<>();
        String sql = """
            SELECT ci.cart_item_id, c.cart_id, ci.variant_id,
                   COALESCE(p.product_name, 'Product') AS product_name,
                   COALESCE(b.brand_name, '-') AS brand_name,
                   COALESCE(cat.category_name, '-') AS category_name,
                   COALESCE(ci.quantity, 0) AS quantity,
                   COALESCE(NULLIF(ci.unit_price, 0), pv.price, 0) AS unit_price,
                   COALESCE(pv.stock_quantity, 0) AS stock_quantity,
                   COALESCE(ci.added_at, c.created_at) AS date_added
            FROM Carts c
            JOIN Cart_Items ci ON ci.cart_id = c.cart_id
            LEFT JOIN Product_Variants pv ON pv.variant_id = ci.variant_id
            LEFT JOIN Products p ON p.product_id = pv.product_id
            LEFT JOIN Brands b ON b.brand_id = p.brand_id
            LEFT JOIN Categories cat ON cat.category_id = p.category_id
            WHERE c.user_id = ?
            ORDER BY ci.cart_item_id
            """;
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    items.add(readItem(rs));
                }
            }
        }
        return items;
    }

    private StockInfo loadStock(Connection con, int variantId) throws SQLException {
        String sql = "SELECT COALESCE(stock_quantity, 0) AS stock, COALESCE(price, 0) AS price "
                + "FROM Product_Variants WHERE variant_id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, variantId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new StockInfo(rs.getInt("stock"), rs.getDouble("price"));
                }
            }
        }
        return new StockInfo(0, 0);
    }

    private int ensureCart(Connection con, int userId) throws SQLException {
        String insert = "INSERT IGNORE INTO Carts (user_id) VALUES (?)";
        try (PreparedStatement ps = con.prepareStatement(insert)) {
            ps.setInt(1, userId);
            ps.executeUpdate();
        }

        String select = "SELECT cart_id FROM Carts WHERE user_id = ?";
        try (PreparedStatement ps = con.prepareStatement(select)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("cart_id");
                }
            }
        }
        throw new SQLException("Could not create customer cart.");
    }

    private int currentCartQuantity(Connection con, int cartId, int variantId) throws SQLException {
        String sql = "SELECT COALESCE(SUM(quantity), 0) FROM Cart_Items WHERE cart_id = ? AND variant_id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, cartId);
            ps.setInt(2, variantId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private void upsertCartItem(Connection con, int cartId, int variantId,
                                int quantity, double unitPrice) throws SQLException {
        String update = """
            UPDATE Cart_Items
            SET quantity = ?, unit_price = ?
            WHERE cart_id = ? AND variant_id = ?
            """;
        try (PreparedStatement ps = con.prepareStatement(update)) {
            ps.setInt(1, quantity);
            ps.setDouble(2, unitPrice);
            ps.setInt(3, cartId);
            ps.setInt(4, variantId);
            if (ps.executeUpdate() > 0) {
                return;
            }
        }

        String insert = """
            INSERT INTO Cart_Items (cart_id, variant_id, quantity, unit_price)
            VALUES (?, ?, ?, ?)
            """;
        try (PreparedStatement ps = con.prepareStatement(insert)) {
            ps.setInt(1, cartId);
            ps.setInt(2, variantId);
            ps.setInt(3, quantity);
            ps.setDouble(4, unitPrice);
            ps.executeUpdate();
        }
    }

    private CartOwnerItem loadOwnedItem(Connection con, int userId, int cartItemId) throws SQLException {
        String sql = """
            SELECT ci.cart_item_id, ci.variant_id
            FROM Cart_Items ci
            JOIN Carts c ON c.cart_id = ci.cart_id
            WHERE c.user_id = ? AND ci.cart_item_id = ?
            """;
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, cartItemId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new CartOwnerItem(rs.getInt("cart_item_id"), rs.getInt("variant_id"));
                }
            }
        }
        return null;
    }

    private int insertOrder(Connection con, User user, double subtotal, double finalTotal) throws SQLException {
        String sql = """
            INSERT INTO Orders
                (user_id, customer_name_snapshot, total_amount, final_amount, status)
            VALUES (?, ?, ?, ?, 'Pending')
            """;
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, user.getUserId());
            ps.setString(2, fullName(user));
            ps.setDouble(3, subtotal);
            ps.setDouble(4, finalTotal);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Could not create order.");
    }

    private void insertOrderItem(Connection con, int orderId, CartItemRecord item) throws SQLException {
        String sql = """
            INSERT INTO Order_Items
                (order_id, variant_id, product_name, quantity, unit_price, subtotal)
            VALUES (?, ?, ?, ?, ?, ?)
            """;
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            ps.setInt(2, item.getVariantId());
            ps.setString(3, item.getProductName());
            ps.setInt(4, item.getQuantity());
            ps.setDouble(5, item.getUnitPrice());
            ps.setDouble(6, item.getTotal());
            ps.executeUpdate();
        }
    }

    private void reduceStock(Connection con, int variantId, int quantity) throws SQLException {
        String sql = """
            UPDATE Product_Variants
            SET stock_quantity = GREATEST(COALESCE(stock_quantity, 0) - ?, 0)
            WHERE variant_id = ?
            """;
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, quantity);
            ps.setInt(2, variantId);
            ps.executeUpdate();
        }
    }

    private void clearCart(Connection con, int userId) throws SQLException {
        String sql = """
            DELETE ci
            FROM Cart_Items ci
            JOIN Carts c ON ci.cart_id = c.cart_id
            WHERE c.user_id = ?
            """;
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.executeUpdate();
        }
    }

    private String fullName(User user) {
        String first = user.getFirstName() == null ? "" : user.getFirstName().trim();
        String last = user.getLastName() == null ? "" : user.getLastName().trim();
        String name = (first + " " + last).trim();
        return name.isEmpty() ? "Customer" : name;
    }

    private record StockInfo(int stockQuantity, double price) {
    }

    private record CartOwnerItem(int cartItemId, int variantId) {
    }

    public record CartSummary(double subtotal, double discount, double tax, double total) {
    }

    public static class AddResult {
        public final boolean success;
        public final String message;

        private AddResult(boolean success, String message) {
            this.success = success;
            this.message = message;
        }

        public static AddResult ok(String message) {
            return new AddResult(true, message);
        }

        public static AddResult fail(String message) {
            return new AddResult(false, message);
        }
    }
}

