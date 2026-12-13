# Employee Management System

A web-based **Employee Management System** built with **Java, MySQL, HTML, CSS and JavaScript** to add, view, update, delete and search employee records.

## ✨ Features

- ➕ **Add employees** – name, email, phone, department, designation, salary
- 📋 **View all employees** in a clean table
- ✏️ **Update** any employee's details
- 🗑️ **Delete** records with a confirmation prompt
- 🔍 **Search** by name or department as you type
- ✅ **Validation** on both the browser (JavaScript/HTML) and the server (Java)
- 🔒 **SQL-injection safe** – all queries use `PreparedStatement`

## 🧰 Tech Stack

| Layer    | Technology       | Used for                        |
|----------|------------------|---------------------------------|
| Frontend | HTML, CSS        | Pages and styling               |
| Frontend | JavaScript       | Form handling, search, API calls|
| Backend  | Java (JDK 17+)   | REST API using `HttpServer`     |
| Database | MySQL            | Storing employee data           |

## 📁 Project Structure

```
employee-management-system/
├── src/                      # Java source code
│   ├── Main.java             # Starts the server
│   ├── EmployeeHandler.java  # REST API (CRUD + search)
│   ├── StaticHandler.java    # Serves the web files
│   └── Db.java               # MySQL connection
├── web/                      # HTML, CSS, JavaScript
├── database/schema.sql       # Database tables
├── config.example.properties # Sample DB settings
└── README.md
```

## ⚙️ Setup

1. **Create the database** – open MySQL Workbench and run `database/schema.sql`.
2. **Add the JDBC driver** – download `mysql-connector-j` (JAR) and put it in a `lib/` folder.
3. **Add your DB settings** – copy `config.example.properties` to `config.properties` and enter your MySQL password.
4. **Compile and run**

   ```bash
   javac -cp "lib/*" -d out src/*.java
   java -cp "out;lib/*" Main
   ```
   (On Mac/Linux use `:` instead of `;` in the second command.)

5. Open **http://localhost:8080** in your browser.

## 🔌 API

| Method | URL                         | Action           |
|--------|-----------------------------|------------------|
| GET    | `/api/employees?search=abc` | List / search    |
| POST   | `/api/employees`            | Add employee     |
| PUT    | `/api/employees?id=1`       | Update employee  |
| DELETE | `/api/employees?id=1`       | Delete employee  |

## 🚀 Future Improvements

- Login for admin and HR roles
- Export to Excel or PDF
- Pagination and sorting

## 👤 Author

**ReddyUgesh-Fullstack** – [GitHub](https://github.com/ReddyUgesh-Fullstack)
