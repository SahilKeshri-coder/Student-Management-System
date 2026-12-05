STUDENT MANAGEMENT SYSTEM - NEW NETBEANS MAVEN PROJECT

This project was written to match the database structure shown in your phpMyAdmin screenshots.

DATABASE EXPECTED:
Database: student_management

students:
  id (primary key, manually entered; NOT AUTO_INCREMENT in your screenshot)
  Name, Email, Phone, Course, Semester, City, Cgpa

attendance:
  attendance_id (AUTO_INCREMENT primary key)
  student_id, Name, Subject, Total_classes, Attended_classes, Attendance_percentage

marks:
  Id, Name, Subject, Internal_marks, External_marks, Total_marks
  In your screenshot, marks.Id is used as the student's ID. There is no separate mark_id/student_id column.

OPEN IN NETBEANS:
1. Extract StudentManagementSystem_New.zip.
2. Open NetBeans.
3. File -> Open Project.
4. Select the extracted folder named StudentManagementSystem_New (the folder containing pom.xml).
5. Wait for Maven dependencies to load. Internet may be needed once to download MySQL Connector/J.
6. Start Apache and MySQL in XAMPP.
7. Open DB.java. Default connection is:
   URL: jdbc:mysql://localhost:3306/student_management
   USER: root
   PASSWORD: (blank)
   If your MySQL root has a password, edit PASSWORD in DB.java.
8. Right-click the project -> Clean and Build.
9. Right-click the project -> Run.

IMPORTANT:
- Do not copy this Main.java into your old Ant project. Open this new Maven project folder using pom.xml.
- This application does not automatically refresh tables. Click View Students / View Attendance / View Marks when you want to load the records.
- Add the student first. Then use that student's ID in Attendance and Marks.
- Student IDs must be unique.
- The Marks table's Id column is treated as the student ID, matching the screenshot you supplied.
- The project uses the existing database; database.sql is provided as a reference only. Do not run it over your existing tables unless you intend to recreate them.
