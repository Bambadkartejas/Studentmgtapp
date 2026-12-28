# Student Management System

A standard Java desktop application (Swing UI) for managing student records (`id`, `name`, `course`) using an `ArrayList`. Running the app pops up a clean GUI window instead of a console menu.

## Features

- **Add Student** — Enter ID, Name, and Course in the form and click **Add Student** (or press Enter). Validates positive unique IDs and non-empty fields.
- **View All Students** — Displays all records in a sortable table with a live total student count badge.
- **Search Student** — Filters records live as you type (or when clicking **Search**) by ID, Name, or Course. Click **View All** to clear the filter.
- **Delete Student** — Select a row in the table and click **Delete Selected** (with a confirmation dialog).

## Project Structure

```text
Studentmgtapp/
├── src/
│   ├── Student.java                  # Student model class (id, name, course)
│   ├── StudentManager.java           # Record storage and CRUD/search operations
│   ├── StudentManagementUI.java      # Swing desktop GUI window
│   └── StudentManagementSystem.java  # Application entry point (launches the UI)
├── .gitignore
└── README.md
```

## How to Compile and Run

From the project root directory (`Studentmgtapp`):

```powershell
javac -d out src\*.java
java -cp out StudentManagementSystem
```

If `javac` via `javapath` is slow on Windows, use your JDK path directly:

```powershell
& 'C:\Program Files\Java\jdk-24\bin\javac.exe' -d out src\*.java
& 'C:\Program Files\Java\jdk-24\bin\java.exe' -cp out StudentManagementSystem
```

## Notes

- Records are stored in memory using `ArrayList<Student>` for the duration of the session.
- Compiled `.class` files are written to `out/` (ignored by Git).
