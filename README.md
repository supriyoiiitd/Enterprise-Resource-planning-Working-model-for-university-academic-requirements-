University ERP System
A comprehensive, desktop-based Enterprise Resource Planning (ERP) system designed for university management. This project features a robust dual-database architecture, role-based access control, and secure data management, built using Java Swing and MySQL.

🚀 Overview
The University ERP System provides a centralized platform for administrators, students, and instructors to manage academic workflows. It is designed with a focus on data integrity and security, utilizing a decoupled architecture that separates authentication credentials from academic records.

🛠️ Key Features
🔐 Security & Access Control
Decoupled Authentication: Credential data is stored in a dedicated univ_auth database, while academic profiles reside in univ_erp.

SHA-256 Hashing: User passwords are secured using SHA-256 hashing to ensure no plain-text credentials are ever stored.

Role-Based Dashboards: Tailored interfaces for Admins, Students, and Instructors, ensuring users only access relevant functionality.

👔 Administrator Capabilities
User Management: Unified creation of student and instructor accounts with transactional consistency across databases.

Academic Setup: Tools to define courses (credits, codes) and schedule specific sections with assigned instructors and rooms.

System Maintenance: A global "Maintenance Mode" toggle that restricts Student and Instructor write-access during system updates, complete with a real-time UI notification banner.

🎓 Student Features
Course Registration: Real-time catalog viewing and section registration with built-in capacity checks and duplicate enrollment prevention.

Academic Tracking: Personal timetable views and "Manage Registrations" panel.

Digital Transcript: One-click "Download Transcript" feature that exports academic performance to a CSV file.

📖 Instructor Tools
Section Management: Dedicated view of assigned courses and enrolled student lists.

Grading System: Secure interface for recording student scores and viewing class performance statistics (Average/Max/Min).

🏗️ Technical Architecture
Decoupled Database Design
The system employs two distinct MySQL databases to enhance security and modularity:

univ_auth: Contains users_auth, storing user IDs, roles, and password hashes.

univ_erp: Contains academic tables including students, instructors, courses, sections, enrollments, grades, and settings.

ACID-Compliant State Management
The project ensures data consistency using manual transaction management. For operations affecting both databases—such as adding a new user—the AdminService utilizes setAutoCommit(false) to ensure that either both database records are created or the entire operation is rolled back in case of failure.

💻 Technology Stack
Language: Java (JDK 8+)

GUI Framework: Java Swing (CardLayout, BorderLayout)

Database: MySQL 8.0+

Driver: MySQL Connector/J

Security: SHA-256 Hashing

⚙️ Setup & Installation
1. Database Configuration
Open MySQL Workbench and execute the provided datascript.sql to initialize both univ_auth and univ_erp databases.

Ensure MySQL is running on localhost:3306.

The default credentials in DBconnection.java are root / slava. Update these if your local configuration differs.

2. Compilation and Execution
Navigate to the src directory and run the following commands:

Compile:

Bash
javac -d ../bin -cp ".;../lib/*" edu/univ/erp/domain/*.java edu/univ/erp/data/*.java edu/univ/erp/util/*.java edu/univ/erp/ui/*.java
Run:

Bash
java -cp ".;../bin;../lib/*" edu.univ.erp.ui.MainFrame
🧪 Testing & Quality Assurance
The system has undergone extensive functional and security testing with 45/46 test cases passed:

Functional Tests: Validated enrollment logic, grade entry, and administrative workflows.

Security Tests: Confirmed SHA-256 hashing, session isolation, and SQL injection prevention via PreparedStatement.

Edge Cases: Handled section capacity limits, duplicate registrations, and cascading deletes for academic records.

Test Credentials
Role	Username	Password
Admin	admin1	admin123
Student	stu1	student123
Instructor	inst1	instructor123
