-- ====================================================
-- AdrenaSport database setup for the hosted database
-- This script resets the tables in the selected database.
-- It does NOT drop or create the database itself.
-- DBeaver: run this with Execute SQL Script (Alt+X), not Execute SQL Statement (Ctrl+Enter).
-- Before running, select/open this schema in your SQL tool:
-- adrenasport_smart_sports_retail_management_system
-- ====================================================

DROP TABLE IF EXISTS `Loyalty_Transactions`;
DROP TABLE IF EXISTS `Stock_Requests`;
DROP TABLE IF EXISTS `Wishlists`;
DROP TABLE IF EXISTS `Reviews`;
DROP TABLE IF EXISTS `Payments`;
DROP TABLE IF EXISTS `Order_Items`;
DROP TABLE IF EXISTS `Orders`;
DROP TABLE IF EXISTS `Cart_Items`;
DROP TABLE IF EXISTS `Carts`;
DROP TABLE IF EXISTS `Product_Variants`;
DROP TABLE IF EXISTS `Products`;
DROP TABLE IF EXISTS `Discounts`;
DROP TABLE IF EXISTS `Sport_Types`;
DROP TABLE IF EXISTS `Brands`;
DROP TABLE IF EXISTS `Categories`;
DROP TABLE IF EXISTS `Employee_Profiles`;
DROP TABLE IF EXISTS `Job_Applications`;
DROP TABLE IF EXISTS `App_Settings`;
DROP TABLE IF EXISTS `Users`;

-- ====================================================
-- Schema
-- ====================================================

CREATE TABLE `Users` (
    `user_id` INT PRIMARY KEY AUTO_INCREMENT,
    `first_name` VARCHAR(50) NOT NULL,
    `last_name` VARCHAR(50) NOT NULL,
    `email` VARCHAR(100) NOT NULL UNIQUE,
    `password` VARCHAR(255) NOT NULL,
    `phone` VARCHAR(20),
    `role` VARCHAR(30) NOT NULL,
    `gender` VARCHAR(10),
    `birth_date` DATE,
    `balance` DECIMAL(10,2) DEFAULT 0.00,
    `status` VARCHAR(30) NOT NULL DEFAULT 'active',
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `registered_date` DATE DEFAULT NULL
);

CREATE TABLE `Categories` (
    `category_id` INT PRIMARY KEY AUTO_INCREMENT,
    `category_name` VARCHAR(100) NOT NULL UNIQUE,
    `description` TEXT
);

CREATE TABLE `Brands` (
    `brand_id` INT PRIMARY KEY AUTO_INCREMENT,
    `brand_name` VARCHAR(100) NOT NULL UNIQUE,
    `description` TEXT
);

CREATE TABLE `Sport_Types` (
    `sport_type_id` INT PRIMARY KEY AUTO_INCREMENT,
    `sport_type_name` VARCHAR(100) NOT NULL UNIQUE,
    `description` TEXT
);

CREATE TABLE `Discounts` (
    `discount_id` INT PRIMARY KEY AUTO_INCREMENT,
    `discount_name` VARCHAR(100) NOT NULL,
    `discount_type` VARCHAR(50) NOT NULL,
    `discount_value` DECIMAL(10,2) NOT NULL,
    `start_date` DATE,
    `end_date` DATE,
    `conditions` TEXT
);

CREATE TABLE `Products` (
    `product_id` INT PRIMARY KEY AUTO_INCREMENT,
    `product_name` VARCHAR(150) NOT NULL,
    `description` TEXT,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `category_id` INT,
    `brand_id` INT,
    `sport_type_id` INT,
    CONSTRAINT `fk_products_category`
        FOREIGN KEY (`category_id`) REFERENCES `Categories` (`category_id`)
        ON DELETE SET NULL ON UPDATE CASCADE,
    CONSTRAINT `fk_products_brand`
        FOREIGN KEY (`brand_id`) REFERENCES `Brands` (`brand_id`)
        ON DELETE SET NULL ON UPDATE CASCADE,
    CONSTRAINT `fk_products_sport_type`
        FOREIGN KEY (`sport_type_id`) REFERENCES `Sport_Types` (`sport_type_id`)
        ON DELETE SET NULL ON UPDATE CASCADE
);

CREATE TABLE `Product_Variants` (
    `variant_id` INT PRIMARY KEY AUTO_INCREMENT,
    `product_id` INT,
    `sku` VARCHAR(100) UNIQUE,
    `price` DECIMAL(10,2),
    `stock_quantity` INT,
    `color` VARCHAR(50),
    `size` VARCHAR(50),
    CONSTRAINT `fk_variants_product`
        FOREIGN KEY (`product_id`) REFERENCES `Products` (`product_id`)
        ON DELETE CASCADE ON UPDATE CASCADE
);

CREATE TABLE `Carts` (
    `cart_id` INT PRIMARY KEY AUTO_INCREMENT,
    `user_id` INT UNIQUE,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT `fk_carts_user`
        FOREIGN KEY (`user_id`) REFERENCES `Users` (`user_id`)
        ON DELETE CASCADE ON UPDATE CASCADE
);

CREATE TABLE `Cart_Items` (
    `cart_item_id` INT PRIMARY KEY AUTO_INCREMENT,
    `cart_id` INT,
    `variant_id` INT,
    `quantity` INT,
    `unit_price` DECIMAL(10,2),
    `added_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT `fk_cart_items_cart`
        FOREIGN KEY (`cart_id`) REFERENCES `Carts` (`cart_id`)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT `fk_cart_items_variant`
        FOREIGN KEY (`variant_id`) REFERENCES `Product_Variants` (`variant_id`)
        ON DELETE CASCADE ON UPDATE CASCADE
);

CREATE TABLE `Orders` (
    `order_id` INT PRIMARY KEY AUTO_INCREMENT,
    `user_id` INT,
    `discount_id` INT,
    `order_date` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `total_amount` DECIMAL(10,2),
    `final_amount` DECIMAL(10,2),
    `customer_name_snapshot` VARCHAR(160),
    `status` VARCHAR(30) NOT NULL DEFAULT 'Pending',
    CONSTRAINT `fk_orders_user`
        FOREIGN KEY (`user_id`) REFERENCES `Users` (`user_id`)
        ON DELETE SET NULL ON UPDATE CASCADE,
    CONSTRAINT `fk_orders_discount`
        FOREIGN KEY (`discount_id`) REFERENCES `Discounts` (`discount_id`)
        ON DELETE SET NULL ON UPDATE CASCADE
);

CREATE TABLE `Order_Items` (
    `order_item_id` INT PRIMARY KEY AUTO_INCREMENT,
    `order_id` INT,
    `variant_id` INT,
    `product_name` VARCHAR(160) NOT NULL DEFAULT 'Product',
    `quantity` INT,
    `unit_price` DECIMAL(10,2),
    `subtotal` DECIMAL(10,2),
    CONSTRAINT `fk_order_items_order`
        FOREIGN KEY (`order_id`) REFERENCES `Orders` (`order_id`)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT `fk_order_items_variant`
        FOREIGN KEY (`variant_id`) REFERENCES `Product_Variants` (`variant_id`)
        ON DELETE SET NULL ON UPDATE CASCADE
);

CREATE TABLE `Payments` (
    `payment_id` INT PRIMARY KEY AUTO_INCREMENT,
    `order_id` INT,
    `amount` DECIMAL(10,2),
    `payment_method` VARCHAR(50),
    `payment_status` VARCHAR(50),
    `payment_date` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `discount_amount` DECIMAL(10,2) NOT NULL DEFAULT 0,
    `final_amount` DECIMAL(10,2) NOT NULL DEFAULT 0,
    `invoice_number` VARCHAR(60),
    CONSTRAINT `fk_payments_order`
        FOREIGN KEY (`order_id`) REFERENCES `Orders` (`order_id`)
        ON DELETE CASCADE ON UPDATE CASCADE
);

CREATE TABLE `Reviews` (
    `review_id` INT PRIMARY KEY AUTO_INCREMENT,
    `user_id` INT,
    `variant_id` INT,
    `rating` INT,
    `comment` TEXT,
    `review_date` DATE,
    CONSTRAINT `fk_reviews_user`
        FOREIGN KEY (`user_id`) REFERENCES `Users` (`user_id`)
        ON DELETE SET NULL ON UPDATE CASCADE,
    CONSTRAINT `fk_reviews_variant`
        FOREIGN KEY (`variant_id`) REFERENCES `Product_Variants` (`variant_id`)
        ON DELETE SET NULL ON UPDATE CASCADE
);

CREATE TABLE `Wishlists` (
    `wishlist_id` INT PRIMARY KEY AUTO_INCREMENT,
    `user_id` INT,
    `variant_id` INT,
    `added_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT `fk_wishlists_user`
        FOREIGN KEY (`user_id`) REFERENCES `Users` (`user_id`)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT `fk_wishlists_variant`
        FOREIGN KEY (`variant_id`) REFERENCES `Product_Variants` (`variant_id`)
        ON DELETE CASCADE ON UPDATE CASCADE
);

CREATE TABLE `Stock_Requests` (
    `request_id` INT PRIMARY KEY AUTO_INCREMENT,
    `user_id` INT,
    `variant_id` INT,
    `requested_quantity` INT,
    `request_date` DATE,
    `status` VARCHAR(30),
    CONSTRAINT `fk_stock_requests_user`
        FOREIGN KEY (`user_id`) REFERENCES `Users` (`user_id`)
        ON DELETE SET NULL ON UPDATE CASCADE,
    CONSTRAINT `fk_stock_requests_variant`
        FOREIGN KEY (`variant_id`) REFERENCES `Product_Variants` (`variant_id`)
        ON DELETE SET NULL ON UPDATE CASCADE
);

CREATE TABLE `Loyalty_Transactions` (
    `loyalty_id` INT PRIMARY KEY AUTO_INCREMENT,
    `user_id` INT,
    `order_id` INT,
    `points_earned` INT,
    `transaction_date` DATE,
    CONSTRAINT `fk_loyalty_user`
        FOREIGN KEY (`user_id`) REFERENCES `Users` (`user_id`)
        ON DELETE SET NULL ON UPDATE CASCADE,
    CONSTRAINT `fk_loyalty_order`
        FOREIGN KEY (`order_id`) REFERENCES `Orders` (`order_id`)
        ON DELETE CASCADE ON UPDATE CASCADE
);

CREATE TABLE `Employee_Profiles` (
    `user_id` INT PRIMARY KEY,
    `position` VARCHAR(80) NOT NULL DEFAULT 'Employee',
    `salary` DECIMAL(10,2) NOT NULL DEFAULT 0,
    `hire_date` DATE NOT NULL,
    CONSTRAINT `fk_employee_profiles_user`
        FOREIGN KEY (`user_id`) REFERENCES `Users` (`user_id`)
        ON DELETE CASCADE ON UPDATE CASCADE
);

CREATE TABLE `Job_Applications` (
    `application_id` INT PRIMARY KEY AUTO_INCREMENT,
    `full_name` VARCHAR(100) NOT NULL,
    `email` VARCHAR(100) NOT NULL,
    `phone` VARCHAR(20),
    `position` VARCHAR(80) NOT NULL,
    `experience` TEXT,
    `status` VARCHAR(20) NOT NULL DEFAULT 'Pending',
    `submitted_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `reviewed_at` TIMESTAMP NULL
);

CREATE TABLE `App_Settings` (
    `setting_key` VARCHAR(100) PRIMARY KEY,
    `setting_value` VARCHAR(100)
);

-- ====================================================
-- Sample data
-- ====================================================

INSERT INTO `Users`
    (`first_name`, `last_name`, `email`, `password`, `phone`, `role`, `gender`, `birth_date`, `balance`, `status`, `created_at`, `registered_date`)
VALUES
    ('Ahmad', 'Ali', 'ahmad@example.com', '123456', '0599', 'customer', 'Male', '2002-01-10', 100.00, 'active', NOW(), CURDATE()),
    ('Sara', 'Omar', 'sara@example.com', '123456', '0598', 'customer', 'Female', '2001-05-20', 50.00, 'active', NOW(), CURDATE()),
    ('Lina', 'Khaled', 'lina@example.com', '123456', '0597', 'customer', 'Female', '2000-08-15', 75.00, 'active', NOW(), CURDATE()),
    ('Omar', 'Nasser', 'omar@example.com', '123456', '0596', 'customer', 'Male', '1999-11-25', 200.00, 'active', NOW(), CURDATE()),
    ('Admin', 'User', 'admin@example.com', 'admin123', '0595', 'admin', 'Male', '1995-03-12', 500.00, 'active', NOW(), CURDATE()),
    ('Maya', 'Saleh', 'employee@example.com', '123456', '0594', 'employee', 'Female', '1998-04-18', 0.00, 'active', NOW(), CURDATE());

INSERT INTO `Categories` (`category_name`, `description`)
VALUES
    ('Shoes', 'Sport shoes'),
    ('Clothing', 'Sport clothes'),
    ('Accessories', 'Sports accessories'),
    ('Equipment', 'Training equipment');

INSERT INTO `Brands` (`brand_name`, `description`)
VALUES
    ('Nike', 'Sports brand'),
    ('Adidas', 'Sports brand'),
    ('Puma', 'Sports brand'),
    ('Under Armour', 'Sports brand');

INSERT INTO `Sport_Types` (`sport_type_name`, `description`)
VALUES
    ('Football', 'Football items'),
    ('Basketball', 'Basketball items'),
    ('Running', 'Running items'),
    ('Gym', 'Gym items');

INSERT INTO `Discounts`
    (`discount_name`, `discount_type`, `discount_value`, `start_date`, `end_date`, `conditions`)
VALUES
    ('Summer Sale', 'percentage', 15.00, '2026-06-01', '2026-06-30', 'Applies to selected products'),
    ('VIP Discount', 'fixed', 20.00, '2026-01-01', '2026-12-31', 'For premium customers');

INSERT INTO `Products`
    (`product_name`, `description`, `created_at`, `category_id`, `brand_id`, `sport_type_id`)
VALUES
    ('Football Shoes', 'Nike shoes', NOW(), 1, 1, 1),
    ('Running T-Shirt', 'Light training shirt', NOW(), 2, 2, 3),
    ('Basketball Ball', 'Official size basketball', NOW(), 4, 3, 2),
    ('Gym Gloves', 'Comfortable workout gloves', NOW(), 3, 4, 4),
    ('Running Shoes', 'Professional running shoes', NOW(), 1, 1, 3);

INSERT INTO `Product_Variants`
    (`product_id`, `sku`, `price`, `stock_quantity`, `color`, `size`)
VALUES
    (1, 'SKU1', 120.00, 10, 'Black', '42'),
    (2, 'SKU2', 80.00, 25, 'Blue', 'M'),
    (2, 'SKU3', 80.00, 15, 'Black', 'L'),
    (3, 'SKU4', 150.00, 12, 'Orange', 'Standard'),
    (4, 'SKU5', 60.00, 30, 'Gray', 'M'),
    (4, 'SKU6', 60.00, 20, 'Black', 'L'),
    (5, 'SKU7', 200.00, 8, 'White', '43'),
    (5, 'SKU8', 200.00, 10, 'Black', '42');

INSERT INTO `Carts` (`user_id`, `created_at`)
VALUES
    (1, NOW()),
    (2, NOW()),
    (3, NOW()),
    (4, NOW());

INSERT INTO `Cart_Items`
    (`cart_id`, `variant_id`, `quantity`, `unit_price`, `added_at`)
VALUES
    (1, 1, 2, 120.00, NOW()),
    (2, 3, 1, 80.00, NOW()),
    (2, 4, 2, 150.00, NOW()),
    (3, 5, 1, 60.00, NOW()),
    (4, 7, 1, 200.00, NOW());

INSERT INTO `Orders`
    (`user_id`, `discount_id`, `order_date`, `total_amount`, `final_amount`, `customer_name_snapshot`, `status`)
VALUES
    (1, NULL, NOW(), 240.00, 240.00, 'Ahmad Ali', 'Completed'),
    (2, 1, NOW(), 380.00, 323.00, 'Sara Omar', 'Completed'),
    (3, 2, NOW(), 60.00, 40.00, 'Lina Khaled', 'Completed'),
    (4, NULL, NOW(), 200.00, 200.00, 'Omar Nasser', 'Pending');

INSERT INTO `Order_Items`
    (`order_id`, `variant_id`, `product_name`, `quantity`, `unit_price`, `subtotal`)
VALUES
    (1, 1, 'Football Shoes', 2, 120.00, 240.00),
    (2, 3, 'Running T-Shirt', 1, 80.00, 80.00),
    (2, 4, 'Basketball Ball', 2, 150.00, 300.00),
    (3, 5, 'Gym Gloves', 1, 60.00, 60.00),
    (4, 7, 'Running Shoes', 1, 200.00, 200.00);

INSERT INTO `Payments`
    (`order_id`, `amount`, `payment_method`, `payment_status`, `payment_date`, `discount_amount`, `final_amount`, `invoice_number`)
VALUES
    (1, 240.00, 'Card', 'Approved', NOW(), 0.00, 240.00, 'INV1001'),
    (2, 380.00, 'Card', 'Approved', NOW(), 57.00, 323.00, 'INV1002'),
    (3, 60.00, 'Wallet', 'Approved', NOW(), 20.00, 40.00, 'INV1003'),
    (4, 200.00, 'Cash', 'Pending', NOW(), 0.00, 200.00, 'INV1004');

INSERT INTO `Reviews`
    (`user_id`, `variant_id`, `rating`, `comment`, `review_date`)
VALUES
    (1, 1, 5, 'Excellent shoes', CURDATE()),
    (2, 3, 4, 'Very comfortable shirt', CURDATE()),
    (3, 4, 5, 'Great basketball quality', CURDATE()),
    (4, 7, 4, 'Nice running shoes', CURDATE());

INSERT INTO `Wishlists` (`user_id`, `variant_id`, `added_at`)
VALUES
    (1, 7, NOW()),
    (2, 5, NOW()),
    (3, 8, NOW());

INSERT INTO `Stock_Requests`
    (`user_id`, `variant_id`, `requested_quantity`, `request_date`, `status`)
VALUES
    (2, 7, 5, CURDATE(), 'pending'),
    (3, 8, 3, CURDATE(), 'approved');

INSERT INTO `Loyalty_Transactions`
    (`user_id`, `order_id`, `points_earned`, `transaction_date`)
VALUES
    (1, 1, 24, CURDATE()),
    (2, 2, 32, CURDATE()),
    (3, 3, 4, CURDATE());

INSERT INTO `Employee_Profiles`
    (`user_id`, `position`, `salary`, `hire_date`)
VALUES
    (6, 'Sales Associate', 650.00, CURDATE());

INSERT INTO `Job_Applications`
    (`full_name`, `email`, `phone`, `position`, `experience`, `status`, `submitted_at`, `reviewed_at`)
VALUES
    ('Rami Haddad', 'rami.applicant@example.com', '0593', 'Cashier', 'Two years in retail sales.', 'Pending', NOW(), NULL),
    ('Noor Mansour', 'noor.applicant@example.com', '0592', 'Inventory Assistant', 'Warehouse and stock tracking experience.', 'Accepted', NOW(), NOW()),
    ('Yousef Darwish', 'yousef.applicant@example.com', '0591', 'Customer Support', 'Customer-facing service experience.', 'Rejected', NOW(), NOW());

INSERT INTO `App_Settings` (`setting_key`, `setting_value`)
VALUES
    ('opening_date', CURDATE()),
    ('product_seed_disabled', 'true'),
    ('payment_seed_done', 'true'),
    ('report_seed_done', 'true');

-- ====================================================
-- Main test queries
-- ====================================================

SELECT p.product_name, c.category_name, b.brand_name, s.sport_type_name
FROM `Products` p
JOIN `Categories` c ON p.category_id = c.category_id
JOIN `Brands` b ON p.brand_id = b.brand_id
JOIN `Sport_Types` s ON p.sport_type_id = s.sport_type_id;

SELECT p.product_name, v.sku, v.color, v.size, v.price, v.stock_quantity
FROM `Products` p
JOIN `Product_Variants` v ON p.product_id = v.product_id;

SELECT u.first_name, u.last_name, p.product_name, ci.quantity, ci.unit_price
FROM `Users` u
JOIN `Carts` c ON u.user_id = c.user_id
JOIN `Cart_Items` ci ON c.cart_id = ci.cart_id
JOIN `Product_Variants` v ON ci.variant_id = v.variant_id
JOIN `Products` p ON v.product_id = p.product_id;

SELECT o.order_id, COALESCE(o.customer_name_snapshot, CONCAT(u.first_name, ' ', u.last_name)) AS customer_name,
       p.product_name, oi.quantity, oi.unit_price, oi.subtotal, o.status
FROM `Orders` o
LEFT JOIN `Users` u ON o.user_id = u.user_id
JOIN `Order_Items` oi ON o.order_id = oi.order_id
LEFT JOIN `Product_Variants` v ON oi.variant_id = v.variant_id
LEFT JOIN `Products` p ON v.product_id = p.product_id;

SELECT py.payment_id, u.first_name, py.amount, py.final_amount, py.payment_method, py.payment_status, py.invoice_number
FROM `Payments` py
JOIN `Orders` o ON py.order_id = o.order_id
LEFT JOIN `Users` u ON o.user_id = u.user_id;

SELECT SUM(final_amount) AS total_sales
FROM `Orders`;
