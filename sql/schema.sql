-- Sweet Crumbs bakery database.
-- The app creates all of this by itself on first start (dao/SchemaDAO.java),
-- so running this file is OPTIONAL. It is here so you can see or run the schema by hand.

CREATE DATABASE IF NOT EXISTS bakery;
USE bakery;

CREATE TABLE IF NOT EXISTS users (
  id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(100),
  email VARCHAR(100) NOT NULL UNIQUE,      -- the login username
  password VARCHAR(255) NOT NULL,
  role VARCHAR(20) NOT NULL DEFAULT 'customer'   -- admin | supplier | customer
);

CREATE TABLE IF NOT EXISTS products (
  id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(100) NOT NULL UNIQUE,
  category VARCHAR(100) NOT NULL,
  price INT NOT NULL
);

CREATE TABLE IF NOT EXISTS orders (
  id INT AUTO_INCREMENT PRIMARY KEY,
  customer VARCHAR(100) NOT NULL,
  product VARCHAR(100) NOT NULL,
  quantity INT NOT NULL,
  total INT NOT NULL,
  address VARCHAR(255) NOT NULL,
  payment VARCHAR(100) NOT NULL,
  status VARCHAR(60) NOT NULL,
  username VARCHAR(100) NOT NULL
) AUTO_INCREMENT = 1001;

CREATE TABLE IF NOT EXISTS order_items (
  id INT AUTO_INCREMENT PRIMARY KEY,
  order_id INT NOT NULL,
  product VARCHAR(100) NOT NULL,
  quantity INT NOT NULL,
  unit_price INT NOT NULL,
  line_total INT NOT NULL,
  INDEX idx_order_items_order (order_id),
  CONSTRAINT fk_order_items_order FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS list_items (
  id INT AUTO_INCREMENT PRIMARY KEY,
  list_type VARCHAR(20) NOT NULL,          -- category | area | discount | deal
  item_value VARCHAR(100) NOT NULL,
  UNIQUE KEY uq_list (list_type, item_value)
);

-- Starter data
INSERT INTO users (name, email, password, role)
SELECT 'Admin', 'admin', 'admin123', 'admin' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'admin');
INSERT INTO users (name, email, password, role)
SELECT 'Supplier', 'supplier', 'supplier123', 'supplier' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'supplier');

INSERT IGNORE INTO products (name, category, price) VALUES
  ('Chocolate Cake', 'Cakes', 1500), ('Vanilla Cake', 'Cakes', 1200),
  ('Cupcakes', 'Cupcakes', 300), ('Donuts', 'Donuts', 150),
  ('Cookies', 'Cookies', 250), ('Bread', 'Bread', 200);

INSERT IGNORE INTO list_items (list_type, item_value) VALUES
  ('category', 'Cakes'), ('category', 'Cupcakes'), ('category', 'Donuts'),
  ('category', 'Cookies'), ('category', 'Bread'),
  ('area', 'Taxila'), ('area', 'Wah Cantt'), ('area', 'Islamabad'), ('area', 'Rawalpindi'),
  ('discount', 'WELCOME10 - 10% off'), ('deal', 'Weekend Bakery Deal');
