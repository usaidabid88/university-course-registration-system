# University Course Registration System (Java Swing + FlatLaf + MySQL)

A desktop course-registration app with a modern light-themed GUI:
a sidebar-navigated window with a dashboard, admin management panels
(JTables + dialogs), and a student self-service portal.

Built with:

- Java (Swing for the GUI, styled with **FlatLaf 3.5.4** — Nimbus fallback if the jar is missing)
- JDBC + MySQL

## Features

**Application shell**

- Sidebar navigation with a header showing who is signed in, plus Logout
- Colored status bar at the bottom for success/error feedback on every action
- Admin areas are gated: you must sign in as an admin before using them
- Student portal requires a student login; cancelling keeps you where you were

**Admin Portal** *(sign in as `admin` / `admin123`)*

- **Dashboard** — welcome banner + live stat cards (Students / Courses / Departments / Enrollments)
- **Departments** — table view; Add / Edit / Delete via modal dialog (double-click a row to edit)
- **Students** — table view with department names; Add / Edit / Delete;
  Add also creates the login account; deleting warns about cascade
- **Courses** — table view with department names; Add / Edit / Delete;
  keyword search box (matches code or name)

**Student Portal** *(e.g. `aarav` / `pass123`)*

- My Courses table for the signed-in student
- Enroll in a course via dropdown (only courses you are NOT enrolled in are listed)
- Drop Selected with confirmation
- Course search results in a split view below your courses

## Project Structure

```
DBS2/
├── src/                  Java sources, organized by package
│   ├── app/              Main.java (entry point)
│   ├── ui/               MainFrame, panels, dialogs, UiTheme, Refreshable
│   ├── db/               DatabaseOperations, DBConnection
│   └── model/            Student, Course, Department
├── lib/                  flatlaf-3.5.4.jar, mysql-connector-j-26.7.0.jar
├── sql/                  database.sql, sample_data.sql
├── docs/                 PROGRESS.md
├── out/                  Compiled classes (created by the build; safe to delete)
└── run.bat               One-click clean-build-and-run script (Windows)
```

## Source Files

| File | Purpose |
|---|---|
| `src/app/Main.java` | Entry point — initializes the theme and opens the main window |
| `src/ui/MainFrame.java` | App shell — header, sidebar nav, card content host, status bar, login state |
| `src/ui/UiTheme.java` | FlatLaf setup + shared UI factories (buttons, cards, tables, labels) |
| `src/ui/Refreshable.java` | Interface — panels reload their data whenever shown |
| `src/ui/LoginDialog.java` | One modal login dialog, used for both admin and student modes |
| `src/ui/DashboardPanel.java` | Welcome banner + stat cards |
| `src/ui/DepartmentsPanel.java`, `DepartmentDialog.java` | Department list + add/edit form |
| `src/ui/StudentsPanel.java`, `StudentDialog.java` | Student list + add/edit form |
| `src/ui/CoursesPanel.java`, `CourseDialog.java` | Course list + search + add/edit form |
| `src/ui/StudentPortalPanel.java` | Enroll / drop / search for the logged-in student |
| `src/db/DatabaseOperations.java` | All SQL operations (CRUD, auth, counts, enroll/drop) |
| `src/db/DBConnection.java` | MySQL connection settings |
| `src/model/Student.java`, `Course.java`, `Department.java` | Data model classes |

The two jar files needed at runtime are already included in the `lib/`
folder: `flatlaf-3.5.4.jar` and `mysql-connector-j-26.7.0.jar`.

## Setup

### 1) Create Database and Tables

Open the MySQL command line (or MySQL Workbench SQL editor) and run **both**
scripts, in this order:

```sql
SOURCE path_to_project/sql/database.sql;
```

```sql
SOURCE path_to_project/sql/sample_data.sql;
```

Example on Windows:

```sql
SOURCE D:/DBS/DBS2/sql/database.sql;
SOURCE D:/DBS/DBS2/sql/sample_data.sql;
```

> **Important:** `database.sql` contains the schema plus only the admin
> account. Every demo row comes from `sample_data.sql`. Run both scripts,
> otherwise you will have an empty database apart from the admin account.

### 2) Update Database Credentials

Open `src/db/DBConnection.java` and set:

```java
private static final String USERNAME = "root";
private static final String PASSWORD = "your_password";
```

### 3) Compile and Run

**Easiest (Windows):** double-click `run.bat` — it cleans `out/`, compiles
everything under `src/`, and starts the app.

Manual, from the project folder (Windows — note the `;` classpath separator):

```bash
mkdir -p out
find src -name "*.java" > out/sources.txt
javac -encoding UTF-8 -cp "lib/mysql-connector-j-26.7.0.jar;lib/flatlaf-3.5.4.jar" -d out @out/sources.txt
```

```bash
java --enable-native-access=ALL-UNNAMED -cp "out;lib/mysql-connector-j-26.7.0.jar;lib/flatlaf-3.5.4.jar" app.Main
```

On Linux/Mac use `:` instead of `;` in both classpaths.

## Login Credentials (after loading sample data)

| Role    | Username | Password   |
|---------|----------|------------|
| Admin   | `admin`  | `admin123` |
| Student | `aarav`  | `pass123`  |
| Student | `diya`   | `pass123`  |
| Student | `rohan`  | `pass123`  |
| Student | `sneha`  | `pass123`  |

Click a sidebar item → log in when prompted → the panel unlocks.
Logout returns you to the Dashboard.

## Enrollment Logic

When a student enrolls:

1. Check student exists
2. Check course exists
3. Check not already enrolled (duplicates are rejected)
4. Insert into `enrollments`
5. Show success/error message in the status bar

Deleting a student cascades to their enrollments (you get a warning first).
Adding a student is transactional — if the login-account insert fails, the
student row is rolled back too, so no orphaned students can be created.

This project is intentionally simple for learning Java + JDBC + MySQL basics.
