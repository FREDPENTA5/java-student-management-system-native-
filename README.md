# Student Management System (Java + MySQL)
Modern Swing-based Student Management System with authentication, role-based access, students/courses CRUD, attendance tracking, analytics, and CSV export.

[Step by Step guide to design and develop this application](https://iq.opengenus.org/student-management-system-in-java/)

# Features
* Login with roles (admin, teacher, student)
* Role-based dashboard (tabs enabled per role)
    * Students: CRUD, search, view records, CSV export
    * Courses (admin/teacher): CRUD, view records, CSV export
    * Admin (admin only): user management (add/delete users, roles)
    * Analytics (admin/teacher): GPA by major (avg/min/max)
    * Attendance (admin/teacher): CRUD and records view
* Modernized UI (Nimbus look if available)
* CSV export for table views

# Requirements
* Java 8 or higher
* MySQL Server (8.x recommended)
* MySQL Connector/J (jar present at `lib/mysql-connector.jar`)

# Setup
1. Clone the repository
```bash
git clone https://github.com/your_username/student-management-system.git
cd student-management-system
```
2. Configure MySQL and import the schema
    * The app expects a database named `studata`.
    * Import `database_schema.sql` to create tables and seed sample data/users.
      ```bash
      mysql -u <username> -p < database_schema.sql
      ```
3. Configure DB connection
    * Update credentials in `src/dbConnect.java` (defaults to user `root`, empty password, host `localhost:3306`, db `studata`).
4. Dependencies
    * Ensure `lib/mysql-connector.jar` exists (already referenced by `MANIFEST.MF` and `run.bat`).

# Running
On Windows (recommended in this repo):
```bat
run.bat
```

Or run the bundled jar (ensure `lib/mysql-connector.jar` is present):
```bash
java -jar StudentManagementSystem.jar
```

From sources (if compiling yourself):
```bash
javac -cp lib/mysql-connector.jar -d bin src/*.java
java -cp bin;lib/mysql-connector.jar Main
```

# Usage
* Log in using seeded credentials (default admin): `admin / admin123`
* Navigate dashboard tabs:
    * Students: add/update/delete, search, view, export CSV
    * Courses: manage courses (admin/teacher)
    * Admin: manage users and roles (admin only)
    * Analytics: GPA by major (admin/teacher)
    * Attendance: add/update/delete records (admin/teacher)

# Database Overview
Core tables created by `database_schema.sql`:
* `users(user_id, username, password, email, role, created_at)` — login/auth
* `students(student_id, first_name, last_name, email, phone, major, gpa, date_of_birth, ...)`
* `courses(course_id, course_name, course_code, instructor, credits, ...)`
* `enrollments(enrollment_id, student_id, course_id, ...)`
* `grades(grade_id, student_id, course_id, grade_value, ...)`
* `attendance(...)` — auto-created on first run if missing

# Configuration
Update `src/dbConnect.java` to match your local MySQL setup:
```java
String db = "studata", user = "root", pass = "";
String url = "jdbc:mysql://localhost:3306/" + db;
```

# Troubleshooting
* Cannot connect to DB: verify MySQL is running, credentials/URL in `dbConnect.java`, and that `studata` exists.
* Login fails: ensure `database_schema.sql` was imported (it seeds default users).
* Running jar fails to find driver: confirm `lib/mysql-connector.jar` exists; `MANIFEST.MF` includes the class-path.

# License
MIT (or your preferred license)
