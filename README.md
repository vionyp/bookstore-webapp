# 📚 Bookstore Web Application

A full-stack online bookstore web application built with **Java Servlets** and **Apache Tomcat**, backed by a **MySQL** database. The app supports browsing books, managing a shopping cart, placing orders, and viewing order history — all through a classic multi-page servlet architecture, with no frameworks abstracting away the request/response cycle or SQL.

## ✨ Features

- **Browse & search** the book catalogue with sorting by title or price (`EshopHomeServlet` → `/home`)
- **View book details** including synopsis, stock level, and cover image (`BookDetailServlet` → `/bookdetail`)
- **Shopping cart**: add, remove, and clear items, with live subtotal/total calculation (`CartServlet` → `/cart`)
- **Checkout flow**: review order summary and submit customer details (`CartCheckoutServlet` → `/cartcheckout`, `CartOrderServlet` → `/cartorder`)
- **Direct order flow** (alternate path via author-based query): select books by author, then place an order (`EshopQueryServlet` → `/eshopquery`, `OrderFormServlet` → `/orderform`, `EshopOrderServlet` → `/eshoporder`)
- **Order history**: view all past orders joined with book details (`OrderHistoryServlet` → `/orderhistory`)
- Stock automatically decrements on order placement

## 🛠️ Tech Stack

- **Backend:** Java Servlets (Jakarta Servlet API), JDK 17
- **Server:** Apache Tomcat
- **Database:** MySQL, accessed via JDBC (MySQL Connector/J 9.6.0)
- **Frontend:** Server-rendered HTML with Bootstrap 5.3 (via CDN)

## 📁 Project Structure

```
bookstore-webapp/
├── WEB-INF/
│   ├── classes/          # Servlet source (.java) and compiled (.class) files
│   ├── lib/               # mysql-connector-j-9.6.0.jar
│   └── web.xml
├── images/                # Book cover images and UI icons
├── tutorial/               # Standalone servlet tutorial/reference examples
├── querybookmp.html
└── querybookmv.html
```

## 🗄️ Database Schema

The app expects a MySQL database named **`ebookshop`** with at least two tables:

**`books`**
| Column     | Type          | Notes                          |
|------------|---------------|---------------------------------|
| `id`       | INT (PK)      | Book ID                         |
| `title`    | VARCHAR       |                                  |
| `author`   | VARCHAR       |                                  |
| `price`    | DECIMAL       |                                  |
| `qty`      | INT           | Stock quantity                  |
| `image`    | VARCHAR       | Filename, resolved under `images/` |
| `synopsis` | TEXT          |                                  |

**`order_records`**
| Column        | Type     | Notes                              |
|---------------|----------|--------------------------------------|
| `id`          | INT      | Book ID (references `books.id`)    |
| `qty_ordered` | INT      |                                     |
| `cust_name`   | VARCHAR  |                                     |
| `cust_email`  | VARCHAR  |                                     |
| `cust_phone`  | VARCHAR  |                                     |

## 🚀 Getting Started

### Prerequisites

- [JDK 17](https://www.oracle.com/java/technologies/downloads/) or later
- [Apache Tomcat](https://tomcat.apache.org/) (9.x or later, with Jakarta Servlet API support)
- [MySQL Server](https://dev.mysql.com/downloads/mysql/)
- An IDE such as IntelliJ IDEA (recommended, since this project was developed with it)

### 1. Set Up the Database

```sql
CREATE DATABASE ebookshop;
USE ebookshop;

CREATE TABLE books (
  id INT PRIMARY KEY AUTO_INCREMENT,
  title VARCHAR(255),
  author VARCHAR(255),
  price DECIMAL(10,2),
  qty INT,
  image VARCHAR(255),
  synopsis TEXT
);

CREATE TABLE order_records (
  id INT,
  qty_ordered INT,
  cust_name VARCHAR(255),
  cust_email VARCHAR(255),
  cust_phone VARCHAR(255)
);
```

Then insert some sample books to populate the catalogue.

### 2. Configure the Database Connection

Every servlet connects using this JDBC URL and credentials:

```java
DriverManager.getConnection(
    "jdbc:mysql://localhost:3306/ebookshop?allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=UTC",
    "myuser", "xxxx");
```

> ⚠️ These are placeholder credentials used for a coursework project running on `localhost`. If you're running this yourself, create a MySQL user matching these credentials (or update all servlets to use your own).

```sql
CREATE USER 'myuser'@'localhost' IDENTIFIED BY 'xxxx';
GRANT ALL PRIVILEGES ON ebookshop.* TO 'myuser'@'localhost';
FLUSH PRIVILEGES;
```

### 3. Deploy to Tomcat

**Option A — Deploy via folder copy:**
1. Copy this entire project folder into Tomcat's `webapps/` directory (e.g. `tomcat/webapps/ebookshop`).
2. Make sure `mysql-connector-j-9.6.0.jar` is in `WEB-INF/lib/`.
3. Start Tomcat:
   - Windows: run `tomcat/bin/startup.bat`
   - Mac/Linux: run `tomcat/bin/startup.sh`
4. Visit `http://localhost:8080/ebookshop/home` in your browser.

**Option B — Deploy via IntelliJ IDEA:**
1. Open the project in IntelliJ IDEA.
2. Configure a local Tomcat server under **Run > Edit Configurations > Add New Configuration > Tomcat Server > Local**.
3. Set the deployment artifact to this project's exploded WAR, with context path `/ebookshop`.
4. Run the configuration and visit `/home`.

### 4. Stop the Server

- Windows: run `tomcat/bin/shutdown.bat`
- Mac/Linux: run `tomcat/bin/shutdown.sh`

## 📝 Notes

This project was built as a hands-on exercise in Java Servlet development — covering end-to-end HTTP request handling, session-based cart management (`HttpSession`), and direct JDBC persistence — without relying on higher-level frameworks like Spring. It's a good reference point for understanding how web applications work "under the hood" before adopting frameworks that abstract these concerns away.

The SQL queries in this project are built via string concatenation rather than prepared statements, which is fine for a coursework context but would need to be hardened against SQL injection for any real-world deployment.

## 👤 Author

**Viony Prajogo**
Information Engineering & Media, Nanyang Technological University (NTU)
[LinkedIn](https://linkedin.com/in/viony-p) · [GitHub](https://github.com/vionyp)

