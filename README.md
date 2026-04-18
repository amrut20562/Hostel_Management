# 🏠 Hostel Management System

A comprehensive, desktop-based **Hostel Management System** developed using **JavaFX** and **MySQL**. This system is designed to streamline administrative tasks such as student registration, room allocation, and fee management for hostels and dormitories.

---

## 🚀 Overview

The **Hostel Management System** provides an intuitive dashboard for administrators to manage student records, monitor room availability, and track payment statuses in real-time. It features a modern UI with rich aesthetics, gradients, and a user-friendly navigation system.

---

## 🛠️ Languages & Technologies Used

*   **Java (JDK 8+ / 21+)**: The core programming language used for application logic.
*   **JavaFX**: A powerful framework for building modern and responsive graphical user interfaces (GUI).
*   **FXML**: XML-based language used to define the UI layout and structure.
*   **MySQL**: Relational database management system (RDBMS) for persistent data storage.
*   **JDBC (Java Database Connectivity)**: Used to connect the Java application with the MySQL database.
*   **Vanilla CSS**: Custom styling for JavaFX components to achieve a premium look.

---

## 📖 Key Terminologies

| Terminology | Description |
| :--- | :--- |
| **Student** | Any resident registered in the hostel system with personal and academic details. |
| **Room** | A physical space identifier (e.g., Room 101) with a specific type (Single/Double) and capacity. |
| **Allocation** | The process of assigning a student to a specific room for a defined period. |
| **Fee** | Monthly or yearly charges applicable to students, tracked by status (Paid/Unpaid). |
| **Dashboard** | The central hub showing live statistics like total students, rooms, and pending payments. |

---

## 📂 Project Structure

```text
Hostel_Management/
├── lib/                  # External JARs (MySQL Connector)
├── javafx-sdk-26/        # JavaFX SDK modules
├── out/                  # Compiled .class files
└── src/
    ├── MainApp.java      # Application Entry Point
    ├── controller/       # UI Logic (Event handling)
    ├── model/            # Data Entities (POJOs)
    ├── view/             # FXML layouts
    ├── db/               # Database Connection & SQL Scripts
    └── utils/            # Shared helper classes (Alerts, etc.)
```

---

## ⚙️ How to Implement & Execute

Follow these steps to set up the project on your local machine:

### 1. Database Setup
1.  Open **MySQL Workbench** or your preferred MySQL terminal.
2.  Log in as `root`.
3.  Navigate to `src/db/schema.sql` and execute the script to create the database and tables.
    ```sql
    source src/db/schema.sql;
    ```

### 2. Configure Credentials
Open `src/db/DBConnection.java` and update your MySQL password:
```java
private static final String PASSWORD = "your_mysql_password"; 
```

### 3. Execution (Command Line)
If you are not using an IDE, you can compile and run using the following commands:

**Compile:**
```bash
javac -cp "lib/*;javafx-sdk-26/lib/*" -d out @sources.txt
```

**Run:**
```bash
java --module-path javafx-sdk-26/lib --add-modules javafx.controls,javafx.fxml -cp "out;lib/*" MainApp
```

---

## ✨ Features

*   🔐 **Secure Admin Login**: Hardcoded credentials for administrative access (`admin` / `admin123`).
*   👥 **Student Management**: Add new students and view/delete records seamlessly.
*   🏨 **Room Inventory**: Monitor room types, occupancy levels, and availability.
*   📅 **Smart Allocation**: Prevents overbooking and ensures students are placed in available rooms.
*   💰 **Fee Tracking**: Easy-to-use interface to mark fees as paid and track pending dues.
*   📊 **Live Dashboard**: Instant visual summary of the entire hostel's status.

---

## 👤 Author

*   **Amrut More** (GitHub: [amrut20562](https://github.com/amrut20562))

---

## 📜 License

This project is open-source and available under the **MIT License**.
