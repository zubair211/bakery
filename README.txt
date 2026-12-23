SWEET CRUMBS - BAKERY ORDER AND DELIVERY SYSTEM
================================================

UPDATED PROJECT: Java Swing + MySQL using a three-tier architecture.

REQUIREMENTS
- JDK 11 or later
- MySQL running on localhost:3306 (XAMPP MySQL is fine)
- VS Code with Extension Pack for Java, IntelliJ IDEA, or NetBeans

HOW TO RUN ON WINDOWS
1. Extract the ZIP folder.
2. Start MySQL in XAMPP. Apache is only needed if you want to open phpMyAdmin.
3. Open the folder containing src, lib, sql and run.bat in VS Code.
4. Open src/Main.java and run it, OR double-click run.bat.
5. On first run, the application creates the bakery database and required tables.

DATABASE CONNECTION
Default: jdbc:mysql://localhost:3306/bakery, username root, blank password.
If your MySQL credentials differ, set these environment variables before running:
- BAKERY_DB_URL
- BAKERY_DB_USER
- BAKERY_DB_PASSWORD

DEMO ACCOUNTS
- Admin: admin / admin123
- Supplier: supplier / supplier123
- Customer: create an account using Sign Up

CUSTOMER FEATURES
- Browse bakery products.
- Add multiple products to a real cart.
- Add more quantity to an existing cart line, remove a selected line, or clear the cart.
- See the cart total before placing the order.
- Select a delivery area from the admin-managed dropdown; free-text addresses are not accepted.
- Place a multi-product order or make an advance booking up to 90 days ahead.
- Choose Cash on Delivery or demo online payment reference.
- Open My Orders to view order details. Orders can be cancelled only before preparation starts.

ADMIN FEATURES
- View product, order, sales-value and delivery-area summary.
- Add, edit and remove products.
- View categories with product counts and examples.
- Manage categories, delivery areas, discounts and deals (add/remove list entries).
- Products with undelivered orders cannot be removed.

SUPPLIER FEATURES
- View incoming orders and delivery details.
- Update order status in sequence: Order Placed -> Preparing -> Ready for Delivery -> Out for Delivery -> Delivered.
- Advance bookings cannot enter preparation before the booking date.

SECURITY AND VALIDATION
- New passwords are stored using PBKDF2-HMAC-SHA256 with a random salt.
- Existing legacy plain-text passwords are upgraded to hashes after a successful login.
- Prepared statements are used for database operations.
- Dashboards and actions enforce user roles in the business tier.
- Customer order history is restricted to the logged-in customer.
- Input validation checks names, quantities, prices, delivery areas, booking dates and payment references.

THREE-TIER ARCHITECTURE
- Presentation tier: src/ui (Swing windows, panels and components).
- Business tier: src/controller (validation, role checks, ordering and delivery rules).
- Data tier: src/dao (JDBC and SQL).
- Models: src/model (plain data objects passed between tiers).

DATABASE NOTES
- Database name: bakery.
- order_items stores the individual product lines for multi-product orders.
- Existing orders and users are preserved; tables are created if missing.
- The application adds starter users/products/lists only when the relevant records are missing.

KNOWN LIMITATIONS
- Online payment is a demonstration reference only; no real payment gateway is connected.
- Discounts and deals are managed as admin lists but are not automatically deducted from order totals.
- Product stock/inventory quantities are not yet implemented.
- The app requires a running MySQL server.
