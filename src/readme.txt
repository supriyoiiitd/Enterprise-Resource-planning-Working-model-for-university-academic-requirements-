University ERP Project
======================

HOW TO RUN:
1. Database Setup:
   - Open MySQL Workbench.
   - Open 'database_setup.sql' and Run All.
   - Ensure MySQL is running on localhost:3306.
   - Database Credentials in code: root / slava (Update DBConnection.java if needed).

2. Compile & Run (Command Line):
   - Navigate to the 'src' folder.
   - Compile: javac -d ../bin -cp ".;../lib/*" edu/univ/erp/domain/*.java edu/univ/erp/data/*.java edu/univ/erp/util/*.java edu/univ/erp/ui/*.java
   - Run: java -cp ".;../bin;../lib/*" edu.univ.erp.ui.MainFrame

3. Test Credentials:
   - ADMIN:      admin1 / admin123
   - STUDENT:    stu1   / student123
   - INSTRUCTOR: inst1  / instructor123

FEATURES IMPLEMENTED:
- Role-based Dashboards (Admin, Student, Instructor).
- Secure Login (SHA-256 Hashing, Dual-Database Architecture).
- Admin: Add Users, Add Courses, Schedule Sections.
- Student: View Catalog, Register, Drop Classes, View Timetable.
- Instructor: View My Sections, Grade Students, View Stats.
- Maintenance Mode: Admin toggles it; Students/Instructors get blocked.
- BONUS: Download Transcript as CSV (Student Dashboard).