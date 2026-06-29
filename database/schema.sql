-- Өгөгдлийн сан үүсгэх (utf8mb4 — кирилл бичиг бүрэн дэмжинэ)
CREATE DATABASE IF NOT EXISTS grocery_db
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE grocery_db;

-- Ангилал
CREATE TABLE categories (
    id   INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE
);

-- Нийлүүлэгч
CREATE TABLE suppliers (
    id    INT AUTO_INCREMENT PRIMARY KEY,
    name  VARCHAR(150) NOT NULL,
    phone VARCHAR(30),
    email VARCHAR(100)
);

-- Хэрэглэгч (нэвтрэх систем)
CREATE TABLE users (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(50)  NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,             -- ЗӨВХӨН хэш, plaintext БИШ
    full_name     VARCHAR(100),
    role          ENUM('ADMIN','STAFF') NOT NULL DEFAULT 'STAFF',
    created_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Бараа
CREATE TABLE products (
    id                  INT AUTO_INCREMENT PRIMARY KEY,
    name                VARCHAR(150) NOT NULL,
    category_id         INT,
    price               DECIMAL(12,2) NOT NULL DEFAULT 0,
    quantity            INT NOT NULL DEFAULT 0,        -- одоогийн үлдэгдэл
    expiry_date         DATE,
    supplier_id         INT,
    low_stock_threshold INT NOT NULL DEFAULT 10,
    created_at          TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_product_category FOREIGN KEY (category_id)
        REFERENCES categories(id) ON DELETE SET NULL,
    CONSTRAINT fk_product_supplier FOREIGN KEY (supplier_id)
        REFERENCES suppliers(id) ON DELETE SET NULL
);

-- Агуулахын хөдөлгөөн (ирэх / гарах)
CREATE TABLE stock_movements (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    product_id    INT NOT NULL,
    movement_type ENUM('IN','OUT') NOT NULL,           -- IN=нийлүүлэлт, OUT=борлуулалт
    quantity      INT NOT NULL,
    movement_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    user_id       INT,
    note          VARCHAR(255),
    CONSTRAINT fk_movement_product FOREIGN KEY (product_id)
        REFERENCES products(id) ON DELETE CASCADE,
    CONSTRAINT fk_movement_user FOREIGN KEY (user_id)
        REFERENCES users(id) ON DELETE SET NULL
);

-- Хайлт/шүүлтийг хурдасгах индексүүд
CREATE INDEX idx_products_name     ON products(name);
CREATE INDEX idx_products_category ON products(category_id);
CREATE INDEX idx_products_expiry   ON products(expiry_date);

-- Жишээ ангиллууд
INSERT INTO categories (name) VALUES
    ('Сүү, цагаан идээ'), ('Талх, нарийн боов'),
    ('Хүнсний ногоо'), ('Ундаа');