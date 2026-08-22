# Project Progress Tracker

University Course Registration System — frontend overhaul (Java Swing + FlatLaf + MySQL).

Each phase below is independently compilable and runnable, so the app always works
at the end of any completed phase.

## Phase Checklist

### Phase 1 — Housekeeping
- [x] Delete stale `.class` build artifacts
- [x] Download `flatlaf-3.5.4.jar` into project root (Maven Central)
- [x] Add `admins` table + seed row (`admin` / `admin123`) to `database.sql`
- [x] Create `run.bat` one-click compile & run script
- [x] Create this `PROGRESS.md`

### Phase 2 — Application Shell
- [x] `UiTheme.java` — FlatLaf light theme, deep-blue accent, Nimbus fallback, UI factories
- [x] `Main.java` — slim entry point only
- [x] `MainFrame.java` — header bar, sidebar navigation, CardLayout content host, status bar

### Phase 3 — Backend Expansion
- [x] `authenticateAdmin`, `updateDepartment`, `updateStudent`, `updateCourse`,
      `dropEnrollment`, count methods in `DatabaseOperations.java`
- [x] `LEFT JOIN departments` so student/course rows carry department names
- [x] Transaction wrap in `addStudent` (students + users inserts)
- [x] `departmentName` field on `Student` / `Course` models

### Phase 4 — Dashboard
- [x] Welcome banner + 4 stat cards (Students / Courses / Departments / Enrollments)

### Phase 5 — Departments Panel
- [x] JTable view, Add/Edit dialog, delete with confirmation, status-bar feedback

### Phase 6 — Students Panel
- [x] JTable with department names, Add/Edit dialog with department dropdown

### Phase 7 — Courses Panel
- [x] JTable with department names, Add/Edit dialog, keyword search box

### Phase 8 — Student Portal
- [x] Reusable login dialog (admin + student modes)
- [x] My Courses table, Enroll via course dropdown, Drop selected, Search

### Phase 9 — Polish & Verification
- [ ] Full manual test matrix passes (see plan: logins, CRUD round-trips,
      duplicate rejection, dashboard counts vs SQL COUNTs, cascades)
      *(backend side done: 26/26 automated DB checks pass — remaining item is
      the human visual click-through)*
- [x] README.md rewritten for new structure and run steps
- [x] `how_to_run` updated

### Phase 10 — Package & Folder Restructure (2026-08-22)
- [x] 18 sources moved into `src/{app,ui,db,model}` with package declarations
      and cross-package imports (logic untouched)
- [x] Jars moved to `lib/`, SQL scripts to `sql/`, HANDOFF/PROGRESS to `docs/`
- [x] Stale root `.class` files deleted; builds now go to a clean `out/` dir
- [x] `run.bat` rewritten: cleans `out/`, compiles via generated source list,
      launches `app.Main`
- [x] README.md / how_to_run updated for the new layout
- [ ] Re-run the manual click-through against the restructured build

## Login Credentials

| Role   | Username | Password  |
|--------|----------|-----------|
| Admin  | admin    | admin123  |
| Student| aarav    | pass123   |
| Student| diya     | pass123   |

## Notes / Decisions
- Synchronous JDBC on the EDT kept deliberately (local MySQL, coursework scope).
- ~~Default package + flat files kept so `javac *.java` stays simple.~~
  Superseded by Phase 10: proper packages (`app`/`ui`/`db`/`model`) with a
  hand-rolled build (`run.bat`) — still no Maven/Gradle by choice.
- Password hashing intentionally out of scope.
- **Seed-collision fix (2026-08-22):** `database.sql` used to seed
  `user_id 1 = student1/pass123`, while `sample_data.sql` tried to insert
  `aarav` also at id 1 — `INSERT IGNORE` silently dropped aarav and its
  enrollment row, so the documented `aarav/pass123` demo login never worked
  after a fresh setup. Resolution: `database.sql` is now schema-only plus the
  `admins` seed; ALL demo rows come solely from `sample_data.sql`. After this
  split, re-running both scripts in order gives the clean sample state
  (5 departments, 4 students, 5 courses, 5 enrollments, 1 admin).
