<div align="center">

# 🎓 University Course Registration System 🖥️

**A modern, production-grade desktop enterprise application for academic catalog management, student self-service enrollment, and role-based administrative control built with Java Swing, FlatLaf, and MySQL.**

[![Language](https://img.shields.io/badge/Language-Java_17+-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://www.java.com/)
[![GUI Engine](https://img.shields.io/badge/GUI-Java_Swing_%2B_FlatLaf_3.5.4-4B8BBE?style=for-the-badge&logo=java&logoColor=white)](https://www.formdev.com/flatlaf/)
[![Database](https://img.shields.io/badge/Database-MySQL_8.0+-4479A1?style=for-the-badge&logo=mysql&logoColor=white)](https://www.mysql.com/)
[![Architecture](https://img.shields.io/badge/Architecture-MVC_Desktop_Pattern-2ea44f?style=for-the-badge)](https://github.com/usaidabid88/university-course-registration-system)
[![Status](https://img.shields.io/badge/Status-Completed_Coursework-blueviolet?style=for-the-badge)](https://github.com/usaidabid88/university-course-registration-system)
[![University](https://img.shields.io/badge/Coursework-MUET-red?style=for-the-badge)](https://www.muet.edu.pk/)

<br/>

> *"Bridging academic administration and student self-service with clean desktop UI architecture, robust relational data modeling, and atomic transactional integrity."*  
> Complete enterprise desktop system featuring role-based portals, responsive card layouts, and live database synchronization.

</div>

---

## ✨ Key Highlights

- 🎨 **Modern FlatLaf UI & Clean Design System** — Sleek desktop user experience with custom typography (`Segoe UI`), consistent card surfaces, styled tables with accent headers, and automatic Nimbus fallback.
- 🛡️ **Role-Based Access Control (RBAC)** — Secure separation of privileges between Administrative Staff (department/student/course CRUD, live metric dashboards) and Students (course discovery, self-service enrollment, course dropping).
- 🔄 **Atomic Transactional Operations** — Multi-table synchronized inserts (`students` + `users` credentials) wrapped in explicit JDBC transactions (`commit`/`rollback`) ensuring zero orphaned database records.
- ⚡ **Live Real-Time Dashboard** — Instant aggregate metrics computation (`COUNT(*)` across departments, students, courses, and active enrollments) with dynamic panel refresh hooks (`Refreshable`).
- 🔍 **Instant Search & Query Filtration** — Real-time wildcard search across course codes and titles with multi-table JOINs and foreign key relation resolution.
- 🗄️ **Robust Relational Data Layer** — Fully normalized 3NF MySQL database schema with foreign key constraints, `ON DELETE CASCADE`, and uniqueness enforcement.

---

## 📂 Repository Architecture

```plaintext
university-course-registration-system/
├── 📁 src/
│   ├── 📁 app/
│   │   └── Main.java                         # Application entry point & LookAndFeel bootstrap
│   │
│   ├── 📁 model/                             # Core domain entities
│   │   ├── Department.java                   # Department data structure & accessors
│   │   ├── Student.java                      # Student record entity with department binding
│   │   └── Course.java                       # Course catalog entity with department metadata
│   │
│   ├── 📁 db/                                # Data Access Layer & JDBC Operations
│   │   ├── DBConnection.java                 # Centralized MySQL connection provider
│   │   └── DatabaseOperations.java           # Complete JDBC CRUD, auth, transactions & queries
│   │
│   └── 📁 ui/                                # View & Presentation Layer (Swing + FlatLaf)
│       ├── UiTheme.java                      # Centralized design system, color palette & factories
│       ├── Refreshable.java                  # Observer lifecycle interface for dynamic panel reload
│       ├── MainFrame.java                    # App shell: responsive sidebar, card container, status bar
│       ├── LoginDialog.java                  # Modal authentication dialog for Admin & Student roles
│       ├── DashboardPanel.java               # Welcome banner & live metric stat cards
│       ├── DepartmentsPanel.java             # Department list, table view & action toolbar
│       ├── DepartmentDialog.java             # Modal form for department creation & updates
│       ├── StudentsPanel.java                # Student directory with department resolution & actions
│       ├── StudentDialog.java                # Modal form for student onboarding & credential creation
│       ├── CoursesPanel.java                 # Course catalog with live keyword search & management
│       ├── CourseDialog.java                 # Modal form for course creation & department assignment
│       └── StudentPortalPanel.java           # Student self-service: enrolled courses, enroll & drop
│
├── 📁 lib/                                   # Bundled runtime dependencies
│   ├── flatlaf-3.5.4.jar                     # FlatLaf Modern Light Theme Engine
│   └── mysql-connector-j-26.7.0.jar          # Official MySQL Type-4 JDBC Driver
│
├── 📁 sql/                                   # Database scripts
│   ├── database.sql                          # Normalized schema definition & admin credentials
│   └── sample_data.sql                       # Comprehensive sample dataset for testing & evaluation
│
├── 📁 docs/
│   └── PROGRESS.md                           # Development notes & feature milestones
│
└── 📄 run.bat                                # Windows 1-click clean build & execution script
```

---

## 📊 System Architecture & Data Flow

```plaintext
┌────────────────────────────────────────────────────────────────────────┐
│                        PRESENTATION LAYER (UI)                         │
│   ┌────────────────────────────────────────────────────────────────┐   │
│   │            MainFrame (Sidebar Navigation + Status Bar)         │   │
│   └───────┬────────────────────────┬───────────────────────┬───────┘   │
│           │                        │                       │           │
│   ┌───────▼───────────┐   ┌────────▼───────────┐  ┌────────▼────────┐  │
│   │   Admin Panels    │   │   Student Portal   │  │ Metric Dash     │  │
│   │ (Dept/Student/Cr) │   │ (Enroll/Drop/View) │  │  (Live Cards)   │  │
│   └─────────┬─────────┘   └────────┬───────────┘  └────────┬────────┘  │
└─────────────┼──────────────────────┼───────────────────────┼───────────┘
              │                      │                       │
              ▼                      ▼                       ▼
┌────────────────────────────────────────────────────────────────────────┐
│                        DATA ACCESS LAYER (JDBC)                        │
│   ┌────────────────────────────────────────────────────────────────┐   │
│   │                      DatabaseOperations                        │   │
│   │   - CRUD Operations     - PreparedStatements   - Auth Engine   │   │
│   │   - Transaction Guard   - Count Aggregations   - Search Filter │   │
│   └────────────────────────────────┬───────────────────────────────┘   │
│                                    │                                   │
│                        DBConnection (Pool / URL)                       │
└────────────────────────────────────┼───────────────────────────────────┘
                                     │
                                     ▼
┌────────────────────────────────────────────────────────────────────────┐
│                        RELATIONAL STORAGE (MySQL)                      │
│   [ departments ] ──< [ students ] ──< [ enrollments ] >── [ courses ] │
│                             │                                          │
│                             └── 1:1 ──> [ users (logins) ]             │
└────────────────────────────────────────────────────────────────────────┘
```

---

## 🛠️ Deep Dives by Topic

<details>
<summary><b>🎨 1. Desktop GUI Architecture & FlatLaf UI Theme System</b></summary>

<br/>

### Overview
The user interface is engineered with **Java Swing** and styled using the modern **FlatLaf** Look and Feel framework, providing flat, clean component styling with high-DPI scaling and consistent design tokens.

### Key Architectural Elements
- **Theme Bootstrap (`UiTheme.java`):**
  Initializes `FlatLightLaf` at runtime with an automatic fallback to `Nimbus` if external libraries are missing:
  ```java
  public static void init() {
      try {
          UIManager.setLookAndFeel(new com.formdev.flatlaf.FlatLightLaf());
      } catch (Throwable flatLafUnavailable) {
          tryNimbusFallback();
      }
      applyThemeDefaults();
  }
  ```
- **Unified Color Palette:**
  - `ACCENT` (`#1F4E79`): Deep academic blue for primary headers, active selection, and primary action buttons.
  - `PAGE_BG` (`#F4F6F9`): Clean neutral slate background.
  - `CARD_BG` (`#FFFFFF`): Elevated white card containers with subtle borders (`#E1E5EB`).
  - `DANGER` (`#BA2C2C`): High-visibility crimson reserved for destructive deletion/drop actions.
  - `SUCCESS` (`#1B7A3E`): Forest green for confirmations and positive status messages.
- **Component Factories & Table Styling:**
  Reusable factory methods produce uniform UI elements (`primaryButton`, `dangerButton`, `card()`, `styleTable()`) with alternating table row colors, non-reorderable headers, and hand-cursor affordances.
- **Dynamic View Lifecycle (`Refreshable`):**
  Panels implement `Refreshable`, ensuring data is automatically re-queried from MySQL whenever a user navigates to that view.

```plaintext
CardLayout Switching Mechanism:
[ Sidebar Button ] ──> [ MainFrame.showCard("STUDENTS") ] ──> [ ((Refreshable) panel).refreshData() ]
```

</details>

<details>
<summary><b>🗄️ 2. Relational Database Schema & Entity Relationships</b></summary>

<br/>

### Overview
The database backend is structured in Third Normal Form (3NF), strictly enforcing referential integrity and preventing data redundancy through foreign keys and cascade rules.

### Entity Relationship Diagram (ERD)
```plaintext
┌────────────────────────┐         1:N         ┌────────────────────────┐
│      departments       │────────────────────<│        students        │
├────────────────────────┤                     ├────────────────────────┤
│ PK  department_id      │                     │ PK  student_id         │
│     department_name    │                     │     full_name          │
└───────────┬────────────┘                     │     email (UNIQUE)     │
            │                                  │ FK  department_id      │
            │ 1:N                              └───────────┬────────────┘
            │                                              │
            ▼                                  ┌───────────┴────────────┐
┌────────────────────────┐                     │ 1:1                    │ 1:N
│        courses         │                     ▼                        ▼
├────────────────────────┤          ┌────────────────────┐   ┌────────────────────┐
│ PK  course_id          │          │       users        │   │    enrollments     │
│     course_code (UQ)   │          ├────────────────────┤   ├────────────────────┤
│     course_name        │          │ PK  user_id        │   │ PK  enrollment_id  │
│ FK  department_id      │          │     username (UQ)  │   │ FK  student_id     │
└───────────┬────────────┘          │     password       │   │ FK  course_id      │
            │                       │ FK  student_id (UQ)│   │     enrollment_date│
            │                       └────────────────────┘   └────────────────────┘
            └──────────────────────────────── 1:N ─────────────────────▲
```

### Key Schema Constraints
- **Uniqueness Rules:** `department_name`, `email`, `course_code`, `username`, and `(student_id, course_id)` compound pairs are strictly unique.
- **Referential Actions:**
  - Deleting a department sets associated `students.department_id` and `courses.department_id` to `NULL` (`ON DELETE SET NULL`), preserving historical student and course records.
  - Deleting a student automatically cascades and removes their login account (`users`) and all associated course registrations (`enrollments`) (`ON DELETE CASCADE`).

</details>

<details>
<summary><b>🔐 3. Authentication & Role-Based Access Control (RBAC)</b></summary>

<br/>

### Overview
Security is enforced using role-gated navigation and modal authentication barriers to distinguish between administrative staff and students.

### Privileges & Access Matrix

| Feature / Action | Guest / Unauthenticated | Student Role | Administrator Role |
| :--- | :---: | :---: | :---: |
| **View Dashboard Stats** | ✅ Allowed | ✅ Allowed | ✅ Allowed |
| **Department Management** | ❌ Gated | ❌ Forbidden | ✅ Full CRUD |
| **Student Directory & Onboarding** | ❌ Gated | ❌ Forbidden | ✅ Full CRUD |
| **Course Catalog Management** | ❌ Gated | ❌ Forbidden | ✅ Full CRUD |
| **Student Self-Enrollment** | ❌ Gated | ✅ Enrolled Only | ❌ Forbidden |
| **Drop Enrolled Courses** | ❌ Gated | ✅ Enrolled Only | ❌ Forbidden |
| **Course Catalog Search** | ❌ Gated | ✅ Active Search | ✅ Active Search |

### Authentication Architecture
- **Unified Login Modal (`LoginDialog.java`):**
  A single reusable modal dialog handles credential verification for both `Admin` and `Student` modes.
- **Session Tracking in `MainFrame`:**
  Tracks the active role (`Admin` vs `Student`), stores current `loggedInStudentId`, updates header user badges, and enables/disables privileged sidebar routes dynamically.

```plaintext
Authentication Workflow:
[ Click Admin Nav ] ──> [ Check State ] ──> If Unauthenticated ──> [ Open LoginDialog ]
                                                                          │
                                                                   [ Check DB ]
                                                                          │
[ Render Target Panel ] ◄── [ Update User Badge & Unlock State ] ◄── [ Authenticated ]
```

</details>

<details>
<summary><b>🔄 4. Transactional Enrollment & Data Integrity Engine</b></summary>

<br/>

### Overview
Complex multi-entity operations are executed using **ACID-compliant JDBC transactions** with prepared statements, preventing data corruption and race conditions.

### 1️⃣ Atomic Student Onboarding
When creating a new student, the system must create both the demographic record in `students` and the login credentials in `users`. If credential creation fails (e.g., duplicate username), the entire transaction is rolled back:

```java
connection.setAutoCommit(false);
try {
    // 1. Insert Student Record
    studentStatement.executeUpdate();
    ResultSet generatedKeys = studentStatement.getGeneratedKeys();
    int studentId = generatedKeys.getInt(1);

    // 2. Insert User Login Record
    userStatement.setString(1, username);
    userStatement.setString(2, password);
    userStatement.setInt(3, studentId);
    userStatement.executeUpdate();

    // 3. Commit Atomic Transaction
    connection.commit();
} catch (SQLException ex) {
    connection.rollback(); // Prevents orphaned student records
    throw ex;
} finally {
    connection.setAutoCommit(true);
}
```

### 2️⃣ Multi-Stage Enrollment Validation Pipeline
Before enrolling a student into a course, the business logic validates:
1. **Student Existence:** Verifies the `student_id` exists in the database.
2. **Course Existence:** Verifies the `course_id` exists in the catalog.
3. **Duplicate Prevention:** Checks whether an active enrollment record already exists for the pair.
4. **Execution:** Executes `INSERT INTO enrollments` and yields descriptive feedback to the UI status bar.

```plaintext
Enrollment Pipeline:
[ Select Course ] ──► [ Check Student ID ] ──► [ Check Course ID ] ──► [ Check Duplicate ] ──► [ Commit Enrollment ]
```

</details>

<details>
<summary><b>📊 5. Administrative Analytics & CRUD Operations</b></summary>

<br/>

### Overview
The administration suite provides full lifecycle management across the university's academic catalog with real-time statistics and responsive modal forms.

### Modules Breakdown
- **Dashboard (`DashboardPanel.java`):**
  Displays 4 live stat cards querying aggregate database counts:
  - 👥 **Total Students:** `SELECT COUNT(*) FROM students`
  - 📚 **Active Courses:** `SELECT COUNT(*) FROM courses`
  - 🏛️ **Academic Departments:** `SELECT COUNT(*) FROM departments`
  - 📝 **Total Enrollments:** `SELECT COUNT(*) FROM enrollments`
- **Department Manager (`DepartmentsPanel.java`):**
  Table-based interface for adding, editing, and deleting academic divisions. Double-clicking a row immediately opens the edit modal.
- **Student Directory (`StudentsPanel.java`):**
  Displays student names, emails, and resolved department names using SQL `LEFT JOIN`. Onboarding wizard captures personal details and creates portal login credentials in one flow.
- **Course Catalog (`CoursesPanel.java`):**
  Table view with real-time keyword search filtering by course code (e.g., `"CS-101"`) or title (e.g., `"Data Structures"`).

</details>

---

## 👥 User Portals & Feature Walkthrough

### 🛠️ 1. Administrator Portal

*Sign in with administrative credentials (`admin` / `admin123`) to unlock:*

| Module | Core Functionality | UI Highlights |
| :--- | :--- | :--- |
| **Dashboard** | Instant aggregate university metric evaluation | Stat cards with accent borders & welcome banner |
| **Departments** | Manage academic departments | Table view, Add/Edit modal dialogs, Delete with safety checks |
| **Students** | Directory management & auto-credential generation | Full name, email, department resolution, user account binding |
| **Courses** | Catalog creation, code assignment & search | Live keyword search bar, department linking, dialog forms |

---

### 🎓 2. Student Self-Service Portal

*Sign in with student credentials (e.g., `aarav` / `pass123`) to access:*

- 📋 **My Enrolled Courses:** Clean table listing all courses currently enrolled in with course codes and department affiliations.
- ➕ **Course Enrollment Dropdown:** Smart dropdown showing only available courses the student is **not** currently enrolled in.
- ➖ **Drop Selected Course:** One-click course removal with interactive confirmation dialog.
- 🔍 **Course Catalog Search:** Split-view live search tool allowing students to inspect all university course offerings.

---

## ⚡ Database Setup & Configuration

### 1️⃣ Execute Database Initialization Scripts
Launch the MySQL CLI or MySQL Workbench and execute the scripts in the following order:

```sql
SOURCE D:/DBS/DBS2/sql/database.sql;
SOURCE D:/DBS/DBS2/sql/sample_data.sql;
```

> ⚠️ **Important:** `database.sql` initializes the schema and the default admin account. `sample_data.sql` populates departments, students, courses, logins, and enrollments. Always run **both** scripts!

### 2️⃣ Configure Database Credentials
Open `src/db/DBConnection.java` and configure your local MySQL credentials:

```java
private static final String URL      = "jdbc:mysql://localhost:3306/university_registration_db";
private static final String USERNAME = "root";
private static final String PASSWORD = "your_mysql_password";
```

---

## ▶️ Compilation & Execution Guide

The required runtime dependencies (`flatlaf-3.5.4.jar` and `mysql-connector-j-26.7.0.jar`) are included in the `lib/` directory.

### 1️⃣ Option A: 1-Click Launch (Windows)
Double-click `run.bat` in the project root to automatically clean, compile, and launch the application:
```bash
run.bat
```

### 2️⃣ Option B: Command Line (Windows)
```bash
# 1. Create build directory
mkdir out

# 2. Compile Java source files
javac -encoding UTF-8 -cp "lib/mysql-connector-j-26.7.0.jar;lib/flatlaf-3.5.4.jar" -d out src/model/*.java src/db/*.java src/ui/*.java src/app/*.java

# 3. Launch application
java --enable-native-access=ALL-UNNAMED -cp "out;lib/mysql-connector-j-26.7.0.jar;lib/flatlaf-3.5.4.jar" app.Main
```

### 3️⃣ Option C: Command Line (Linux / macOS)
```bash
# 1. Create build directory
mkdir -p out

# 2. Compile Java source files
javac -encoding UTF-8 -cp "lib/mysql-connector-j-26.7.0.jar:lib/flatlaf-3.5.4.jar" -d out src/model/*.java src/db/*.java src/ui/*.java src/app/*.java

# 3. Launch application
java --enable-native-access=ALL-UNNAMED -cp "out:lib/mysql-connector-j-26.7.0.jar:lib/flatlaf-3.5.4.jar" app.Main
```

---

## 🔑 Demo Login Credentials

*The sample dataset provides pre-configured accounts for testing:*

| Role | Username | Password | Assigned Identity | Assigned Department |
| :--- | :--- | :--- | :--- | :--- |
| **Administrator** | `admin` | `admin123` | System Administrator | Department of Administration |
| **Student** | `aarav` | `pass123` | Aarav Sharma | Computer Science |
| **Student** | `diya` | `pass123` | Diya Patel | Computer Science |
| **Student** | `rohan` | `pass123` | Rohan Verma | Software Engineering |
| **Student** | `sneha` | `pass123` | Sneha Rao | Electrical Engineering |

---

<div align="center">

### 👨‍💻 Maintained by **[Usaid Abid](https://github.com/usaidabid88)**
*Coursework & Projects at MUET (Department of Software Engineering)*

⭐ **Star this repository** if you find this course registration system helpful!

</div>
