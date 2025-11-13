# E-Commerce Cart Simulator - SDG 12

A pure Java backend application promoting SDG 12: Responsible Consumption and Production.

## Features

- Object-Oriented Design with inheritance and polymorphism
- Singleton pattern for Cart management
- Interface-based payment system
- MySQL database connectivity using JDBC
- File I/O for invoice generation
- Exception handling for robust operation
- Collections framework (ArrayList)

## Database Setup

### Create Database

```sql
CREATE DATABASE ecart;
USE ecart;
```

### Create Tables

```sql
CREATE TABLE products (
  id INT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(100),
  category VARCHAR(50),
  price DOUBLE,
  quantity INT
);

CREATE TABLE orders (
  id INT PRIMARY KEY AUTO_INCREMENT,
  total_amount DOUBLE,
  payment_method VARCHAR(50),
  date TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

### Insert Sample Data

```sql
INSERT INTO products (name, category, price, quantity) VALUES
('Laptop', 'Electronics', 98899.99, 10),
('Smartphone', 'Electronics', 55999.99, 15),
('Headphones', 'Electronics', 1279.99, 25),
('Organic Rice', 'Grocery', 60.99, 50),
('Fresh Milk', 'Grocery', 51.00, 30),
('Whole Wheat Bread', 'Grocery', 120.00, 40);
```

## Environment Variables

Set these environment variables for database configuration:

```bash
export DB_URL=jdbc:mysql://localhost:3306/ecart
export DB_USER=root
export DB_PASSWORD=root123
```

## Dependencies

Add MySQL Connector/J to your classpath:

```
mysql-connector-java-8.0.33.jar
```

## Project Structure

```
/Ecart
├── src/
│   ├── model/
│   │   ├── Product.java
│   │   ├── Electronics.java
│   │   ├── Grocery.java
│   │   └── Cart.java
│   ├── payment/
│   │   ├── Payment.java
│   │   ├── UPIPayment.java
│   │   ├── CardPayment.java
│   │   └── CashOnDelivery.java
│   ├── dao/
│   │   ├── ProductDAO.java
│   │   └── OrderDAO.java
│   ├── utils/
│   │   ├── DBConnection.java
│   │   └── InvoiceGenerator.java
│   └── Main.java
└── README.md
```

## Compilation

javac -cp "bin;bin/mysql-connector-j-8.0.33.jar" -d bin src/Main.java src/dao/*.java src/model/*.java src/payment/*.java src/utils/*.java

## Execution

java -cp "bin;bin/mysql-connector-j-8.0.33.jar" Main

## Features Breakdown

### 1. Product Module
- Abstract Product class with concrete implementations
- Electronics and Grocery subclasses
- Database integration for product management
- Stock management and updates

### 2. Cart Module
- Singleton pattern ensures single cart instance
- Add, remove, and view cart items
- Calculate total amount
- Maintains ArrayList of products

### 3. Payment Module
- Payment interface with three implementations
- UPIPayment with random success simulation
- CardPayment with validation
- CashOnDelivery with guaranteed success
- Payment processing with success/failure handling

### 4. Order History Module
- Save orders to MySQL database
- Generate text-based invoices using File I/O
- View complete order history
- Timestamp tracking for all orders

### 5. Database Layer
- DBConnection utility for connection management
- ProductDAO for product operations
- OrderDAO for order operations
- Environment variable support for credentials
- Prepared statements to prevent SQL injection

## Exception Handling

The application handles:
- SQLException for database operations
- IOException for file operations
- NumberFormatException for input validation
- ClassNotFoundException for JDBC driver loading
- General exceptions with appropriate error messages

## SDG 12 Integration

The application promotes responsible consumption through:
- Stock awareness messages
- Invoice reminders about reduce, reuse, recycle
- Category-specific sustainability notes
- Encouraging mindful purchasing decisions

## Usage Flow

1. List available products from database
2. Add desired products to cart with quantity
3. View cart contents and total amount
4. Select payment method (UPI/Card/COD)
5. Complete payment and receive order confirmation
6. Invoice generated as text file and saved to database
7. View order history anytime

## Notes

- No Spring Boot or other frameworks used
- Pure Java with JDBC for database operations
- Console-based interface for backend simulation
- All operations include proper error handling
- Singleton pattern ensures cart consistency
- File I/O generates invoices in project directory

## Database Credentials

Default configuration (can be overridden with environment variables):
- URL: jdbc:mysql://localhost:3306/ecart
- User: root
- Password: root123


## Output Files

Invoices are saved as:
- invoice_[ORDER_ID].txt

Each invoice contains:
- Order details
- Itemized list with quantities and prices
- Total amount
- Payment method
- Timestamp
