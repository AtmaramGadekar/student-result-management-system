# Student Result Management System (SRMS)

A full-stack web application built with **Spring Boot**, **MySQL**, and **Tailwind CSS** to manage student records, configure subjects, upload examination marks, and generate printable student report cards with automated grade and percentage calculations.

---

## Features

- **Student Management:** Register, search, update, filter (by department and semester), and delete student records with automatic roll number normalization and duplicate prevention.
- **Subject Configuration:** Create and manage subjects with customizable maximum marks and passing thresholds.
- **Automated Report Card Generation:** Dynamically computes subject-wise grades, total marks obtained, overall percentage, and `PASS` / `FAIL` status on the backend.
- **Student Portal (`index.html`):** Clean search interface where students can look up their official statement of marks by roll number and print their report card.
- **Admin Dashboard (`admin.html`):** Unified management console to register students, add subjects, assign or update marks, and review all student results in real time.
- **Centralized Error Handling:** Structured JSON error responses for missing records, validation failures, and constraint checks via `@RestControllerAdvice`.

---

## Tech Stack

| Layer | Technology |
| :--- | :--- |
| **Backend** | Java 17, Spring Boot 4.x, Spring Web (REST), Spring Data JPA (Hibernate), Lombok |
| **Database** | MySQL 8.x |
| **Frontend** | HTML5, Tailwind CSS, Vanilla JavaScript (Fetch API) |
| **Build Tool** | Apache Maven (Maven Wrapper) |

---

## Project Structure

```text
result-management-system/
├── src/
│   ├── main/
│   │   ├── java/com/srms/result_management_system/
│   │   │   ├── controller/       # REST API endpoints (Student, Subject, Result)
│   │   │   ├── dto/              # Request and Report Card response payloads
│   │   │   ├── entity/           # JPA entities (Student, Subject, Result)
│   │   │   ├── exception/        # Custom exceptions and GlobalExceptionHandler
│   │   │   ├── repository/       # Spring Data JPA repositories
│   │   │   └── service/          # Business logic and grade calculation engine
│   │   └── resources/
│   │       ├── static/
│   │       │   ├── index.html    # Student Result Portal
│   │       │   └── admin.html    # Admin Management Dashboard
│   │       └── application.properties
├── pom.xml
└── README.md
