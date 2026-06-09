# 📚 Student Management System

A **Java console application** for managing student records, built with clean OOP principles — a great portfolio project for GitHub.

---

## ✨ Features

| Feature | Details |
|---|---|
| **Add Students** | Full name, email, phone, DOB, course, year |
| **View / Search** | All students, by ID, by name, by course |
| **Update Students** | Edit any field; press Enter to keep existing value |
| **Delete Students** | Confirmation prompt before deletion |
| **Grade Management** | Add subject grades, view GPA & letter grades |
| **Statistics** | Enrollment by course, top performers, average GPA |
| **Persistence** | Data saved to a CSV file — survives app restarts |
| **Validation** | Email, phone, student ID, dates all validated |

---

## 🏗️ Project Structure

```
StudentManagementSystem/
├── src/
│   └── com/sms/
│       ├── Main.java                   ← Entry point
│       ├── model/
│       │   └── Student.java            ← Student entity
│       ├── repository/
│       │   ├── StudentRepository.java  ← Repository interface
│       │   └── FileStudentRepository.java ← CSV-backed implementation
│       ├── service/
│       │   └── StudentService.java     ← Business logic
│       ├── ui/
│       │   └── ConsoleUI.java          ← Console menus & I/O
│       ├── util/
│       │   ├── Validator.java          ← Input validation helpers
│       │   └── TableFormatter.java     ← Console formatting
│       └── exception/
│           ├── StudentNotFoundException.java
│           └── DuplicateStudentException.java
├── data/
│   └── students.csv                    ← Auto-created on first run
├── .gitignore
└── README.md
```

---

## 🚀 How to Run

### Prerequisites
- Java 11 or higher

### Compile

From the project root:

```bash
# Create output directory
mkdir -p out

# Compile all source files
javac -d out -sourcepath src $(find src -name "*.java")
```

### Run

```bash
java -cp out com.sms.Main
```

### One-liner (compile + run)

```bash
mkdir -p out && javac -d out -sourcepath src $(find src -name "*.java") && java -cp out com.sms.Main
```

---

## 🧩 Student ID Format

Student IDs follow the pattern: **2–4 uppercase letters + 3–6 digits**

Examples: `CS12345`, `BBA001`, `MECH2024`

---

## 💾 Data Persistence

Student records are saved to `data/students.csv` automatically after every change. The file is created on first run. You can version-control or back it up as needed.

---

## 🎓 OOP Concepts Demonstrated

- **Encapsulation** – Student fields exposed only via getters/setters
- **Interface / Abstraction** – `StudentRepository` interface with a file-backed implementation
- **Separation of Concerns** – Model / Repository / Service / UI layers
- **Exception Handling** – Custom exceptions for business rule violations
- **Java Collections** – `HashMap`, `LinkedHashMap`, streams and lambdas

---

## 📝 License

MIT — free to use, modify, and distribute.
