# 🌾 KisanMitra — Direct Farm-to-Consumer Platform

> **Connecting Farmers Directly to Customers · No Middlemen · Fair Prices · Supply Chain Transparency**

---

## 📌 Project Overview

KisanMitra is a Java + MySQL console application that eliminates agricultural middlemen by providing a centralized digital platform where:
- **Farmers** list and manage their produce
- **Customers** browse, search, and purchase farm-fresh products
- **Admins** monitor the entire platform activity

---

## 🏗️ Architecture

```
┌─────────────────────────────────────────────────────────┐
│                  PRESENTATION LAYER                     │
│         FarmerMenu · CustomerMenu · AdminMenu           │
├─────────────────────────────────────────────────────────┤
│                BUSINESS LOGIC LAYER                     │
│   FarmerService · CustomerService · ProductService      │
│                    OrderService                         │
├─────────────────────────────────────────────────────────┤
│               DATA ACCESS LAYER (JDBC)                  │
│    FarmerDAO · CustomerDAO · ProductDAO · OrderDAO      │
├─────────────────────────────────────────────────────────┤
│                   DATABASE LAYER                        │
│            MySQL – kisanmitra_db                        │
└─────────────────────────────────────────────────────────┘
```

---

## 📁 Project Structure

```
KisanMitra/
├── sql/
│   └── kisanmitra_db.sql          ← DB schema + seed data
├── src/com/kisanmitra/
│   ├── Main.java                  ← Entry point
│   ├── model/
│   │   ├── Farmer.java
│   │   ├── Customer.java
│   │   ├── Product.java
│   │   └── Order.java
│   ├── dao/
│   │   ├── FarmerDAO.java
│   │   ├── CustomerDAO.java
│   │   ├── ProductDAO.java
│   │   └── OrderDAO.java
│   ├── service/
│   │   ├── FarmerService.java
│   │   ├── CustomerService.java
│   │   ├── ProductService.java
│   │   └── OrderService.java
│   ├── ui/
│   │   ├── FarmerMenu.java
│   │   ├── CustomerMenu.java
│   │   └── AdminMenu.java
│   └── util/
│       └── DBConnection.java
└── KisanMitra_Demo.html           ← Interactive web demo
```

---

## ⚙️ Setup Instructions

### 1. Prerequisites
| Tool | Version |
|------|---------|
| Java JDK | 17+ |
| MySQL Server | 8.0+ |
| MySQL JDBC Connector | 8.0+ (`mysql-connector-j-8.x.jar`) |
| IDE | Eclipse / IntelliJ IDEA / NetBeans |

### 2. Database Setup
```sql
-- Run the SQL script in MySQL Workbench or CLI:
mysql -u root -p < sql/kisanmitra_db.sql
```

### 3. Configure DB Credentials
Edit `src/com/kisanmitra/util/DBConnection.java`:
```java
private static final String DB_URL  = "jdbc:mysql://localhost:3306/kisanmitra_db";
private static final String USER    = "root";
private static final String PASSWORD = "your_password";  // ← update this
```

### 4. Add JDBC Driver
- Download **mysql-connector-j-8.x.jar** from https://dev.mysql.com/downloads/connector/j/
- **Eclipse**: Right-click project → Build Path → Add External JARs
- **IntelliJ**: File → Project Structure → Libraries → Add JAR

### 5. Compile & Run
```bash
# From project root
javac -cp .;path/to/mysql-connector-j-8.x.jar -d out \
  src/com/kisanmitra/**/*.java

java -cp out;path/to/mysql-connector-j-8.x.jar com.kisanmitra.Main
```

---

## 👥 Default Demo Credentials

| Role     | Phone       | Password  |
|----------|-------------|-----------|
| Farmer 1 | 9876543210  | farmer123 |
| Farmer 2 | 9123456780  | meena456  |
| Customer | 8800112233  | amit123   |
| Admin    | username: `admin` / password: `admin123` |

---

## ✨ Features

### 🌾 Farmer
- [x] Registration & Login
- [x] Add / Update / Delete products
- [x] View incoming orders
- [x] Update order status (CONFIRMED → DISPATCHED → DELIVERED)

### 🛒 Customer
- [x] Registration & Login
- [x] Browse all available products
- [x] Search products by keyword
- [x] Place orders with stock validation
- [x] Track order status

### 🔒 Admin
- [x] View all farmers & customers
- [x] Monitor all products
- [x] View & update all orders
- [x] Platform statistics

---

## 🗄️ Database Schema (ER Summary)

```
farmers(farmer_id PK, name, phone UNIQUE, address, password)
    │
    └──< products(product_id PK, farmer_id FK, product_name, price, quantity, description)
                       │
customers(customer_id PK, name, phone UNIQUE, address, password)
    │                  │
    └──< orders(order_id PK, customer_id FK, product_id FK, quantity, total_price, status, order_date)
```

---

## 🔒 Exception Handling
- `SQLException` caught in every DAO method
- Validation in Service layer throws `IllegalArgumentException`
- Stock shortage throws `RuntimeException` before order persists
- DB connection failure exits gracefully on startup

---

## 🚀 Future Enhancements
- Password hashing (BCrypt)
- JWT-based session management
- REST API with Spring Boot
- Web/mobile frontend
- Payment gateway integration
- SMS notifications via Twilio

---

*Built with ❤️ for Indian farmers.*
