package adrenasport.database;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public final class DatabaseSchema {

    private static boolean ensured;

    private DatabaseSchema() {
    }

    public static synchronized void ensureCoreSchema() {
        if (ensured) {
            return;
        }

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement()) {

            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS Users (
                    user_id INT PRIMARY KEY AUTO_INCREMENT,
                    first_name VARCHAR(50) NOT NULL,
                    last_name VARCHAR(50) NOT NULL,
                    email VARCHAR(100) NOT NULL UNIQUE,
                    password VARCHAR(255) NOT NULL,
                    phone VARCHAR(20),
                    role VARCHAR(20) NOT NULL,
                    gender VARCHAR(10),
                    birth_date DATE,
                    balance DECIMAL(10,2) DEFAULT 0.00,
                    status VARCHAR(20) DEFAULT 'active',
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                )
                """);

            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS Categories (
                    category_id INT PRIMARY KEY AUTO_INCREMENT,
                    category_name VARCHAR(100) NOT NULL UNIQUE,
                    description TEXT
                )
                """);

            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS Brands (
                    brand_id INT PRIMARY KEY AUTO_INCREMENT,
                    brand_name VARCHAR(100) NOT NULL UNIQUE,
                    description TEXT
                )
                """);

            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS Sport_Types (
                    sport_type_id INT PRIMARY KEY AUTO_INCREMENT,
                    sport_type_name VARCHAR(100) NOT NULL UNIQUE,
                    description TEXT
                )
                """);

            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS Discounts (
                    discount_id INT PRIMARY KEY AUTO_INCREMENT,
                    discount_name VARCHAR(100) NOT NULL,
                    discount_type VARCHAR(50) NOT NULL,
                    discount_value DECIMAL(10,2) NOT NULL,
                    start_date DATE,
                    end_date DATE,
                    conditions TEXT
                )
                """);

            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS Products (
                    product_id INT PRIMARY KEY AUTO_INCREMENT,
                    product_name VARCHAR(150) NOT NULL,
                    description TEXT,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    category_id INT,
                    brand_id INT,
                    sport_type_id INT
                )
                """);

            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS Product_Variants (
                    variant_id INT PRIMARY KEY AUTO_INCREMENT,
                    product_id INT,
                    sku VARCHAR(100) UNIQUE,
                    price DECIMAL(10,2),
                    stock_quantity INT,
                    color VARCHAR(50),
                    size VARCHAR(50)
                )
                """);

            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS Carts (
                    cart_id INT PRIMARY KEY AUTO_INCREMENT,
                    user_id INT UNIQUE,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                )
                """);

            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS Cart_Items (
                    cart_item_id INT PRIMARY KEY AUTO_INCREMENT,
                    cart_id INT,
                    variant_id INT,
                    quantity INT,
                    unit_price DECIMAL(10,2)
                )
                """);

            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS Orders (
                    order_id INT PRIMARY KEY AUTO_INCREMENT,
                    user_id INT,
                    discount_id INT,
                    order_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    total_amount DECIMAL(10,2),
                    final_amount DECIMAL(10,2)
                )
                """);

            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS Order_Items (
                    order_item_id INT PRIMARY KEY AUTO_INCREMENT,
                    order_id INT,
                    variant_id INT,
                    quantity INT,
                    unit_price DECIMAL(10,2),
                    subtotal DECIMAL(10,2)
                )
                """);

            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS Payments (
                    payment_id INT PRIMARY KEY AUTO_INCREMENT,
                    order_id INT,
                    amount DECIMAL(10,2),
                    payment_method VARCHAR(50),
                    payment_status VARCHAR(50),
                    payment_date TIMESTAMP
                )
                """);

            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS Wishlists (
                    wishlist_id INT PRIMARY KEY AUTO_INCREMENT,
                    user_id INT,
                    variant_id INT,
                    added_at TIMESTAMP
                )
                """);

            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS Loyalty_Transactions (
                    loyalty_id INT PRIMARY KEY AUTO_INCREMENT,
                    user_id INT,
                    order_id INT,
                    points_earned INT,
                    transaction_date DATE
                )
                """);

            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS Employee_Profiles (
                    user_id INT PRIMARY KEY,
                    position VARCHAR(80) NOT NULL DEFAULT 'Employee',
                    salary DECIMAL(10,2) NOT NULL DEFAULT 0,
                    hire_date DATE NOT NULL DEFAULT (CURRENT_DATE)
                )
                """);

            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS Job_Applications (
                    application_id INT PRIMARY KEY AUTO_INCREMENT,
                    full_name VARCHAR(100) NOT NULL,
                    email VARCHAR(100) NOT NULL,
                    phone VARCHAR(20),
                    position VARCHAR(80) NOT NULL,
                    experience TEXT,
                    status VARCHAR(20) NOT NULL DEFAULT 'Pending',
                    submitted_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                    reviewed_at TIMESTAMP NULL
                )
                """);

            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS App_Settings (
                    setting_key VARCHAR(100) PRIMARY KEY,
                    setting_value VARCHAR(100)
                )
                """);

            addColumnIfMissing(con, st, "Users", "registered_date", "registered_date DATE DEFAULT (CURRENT_DATE)");
            addColumnIfMissing(con, st, "Cart_Items", "added_at", "added_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP");
            addColumnIfMissing(con, st, "Orders", "customer_name_snapshot", "customer_name_snapshot VARCHAR(160)");
            addColumnIfMissing(con, st, "Orders", "status", "status VARCHAR(30) NOT NULL DEFAULT 'Pending'");
            addColumnIfMissing(con, st, "Order_Items", "product_name", "product_name VARCHAR(160) NOT NULL DEFAULT 'Product'");
            addColumnIfMissing(con, st, "Payments", "discount_amount", "discount_amount DECIMAL(10,2) NOT NULL DEFAULT 0");
            addColumnIfMissing(con, st, "Payments", "final_amount", "final_amount DECIMAL(10,2) NOT NULL DEFAULT 0");
            addColumnIfMissing(con, st, "Payments", "invoice_number", "invoice_number VARCHAR(60)");

            ensured = true;
        } catch (SQLException e) {
            System.out.println("Ensure core schema error: " + e.getMessage());
        }
    }

    private static void addColumnIfMissing(Connection con, Statement st, String table, String column, String definition)
            throws SQLException {
        if (columnExists(con, table, column)) {
            return;
        }
        st.executeUpdate("ALTER TABLE " + table + " ADD COLUMN " + definition);
    }

    private static boolean columnExists(Connection con, String table, String column) throws SQLException {
        DatabaseMetaData metaData = con.getMetaData();
        try (ResultSet rs = metaData.getColumns(con.getCatalog(), null, table, column)) {
            if (rs.next()) {
                return true;
            }
        }
        try (ResultSet rs = metaData.getColumns(con.getCatalog(), null, table.toLowerCase(), column)) {
            return rs.next();
        }
    }
}
