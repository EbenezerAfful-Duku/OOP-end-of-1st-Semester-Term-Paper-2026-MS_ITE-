# Technical Report

## Student Attendance Management System

**Student Name:** [Enter Student Name]  
**Index Number:** [Enter Index Number]  
**Course:** INF811D Object Oriented Programming  
**Project Topic:** 4. Student Attendance Management System  
**Project Type:** Java Swing Desktop Application  
**Submission Date:** July 2026

---

## Table of Contents

1. Title Page
2. Introduction
3. Problem Statement
4. Aim and Objectives
5. Scope of the System
6. System Requirements
7. System Design
8. Description of Classes and Methods
9. GUI Design Explanation
10. OOP Concepts Implemented
11. Testing and Validation
12. Challenges and Solutions
13. Conclusion
14. Recommendations
15. References

---

## 1. Title Page

The project is titled **Student Attendance Management System**. It is a Java Swing desktop application that helps a teacher register classes and students, mark attendance, calculate attendance rates, and generate attendance reports.

---

## 2. Introduction

attendance management is important in schools because it helps teachers and administrators know whether students are regularly attending classes. Manual attendance registers can be misplaced, difficult to summarize, and slow to analyze.

This project applies Object Oriented Programming concepts to develop a desktop attendance system. The system stores student records, class details, attendance entries, and reports. Java Swing is used to provide the graphical user interface.

---

## 3. Problem Statement

Manual attendance management may lead to:

- Loss of paper attendance records.
- Repeated attendance entries for the same student and date.
- Difficulty calculating attendance percentages.
- Slow preparation of class attendance summaries.
- Poor follow-up on absent or late students.

The Student Attendance Management System solves these problems by organizing attendance records electronically and providing automatic summaries.

---

## 4. Aim and Objectives

### Aim

The aim of this project is to design and implement a Student Attendance Management System using Java Swing and Object Oriented Programming.

### Objectives

The objectives are to:

1. Provide a secure teacher login screen.
2. Register classes and class teachers.
3. Register students under class groups.
4. Mark attendance by student, date, and status.
5. Prevent duplicate attendance marking for the same date.
6. Calculate student attendance rate.
7. Generate official and summary attendance profiles.
8. Generate daily, class, and attendance-rate reports.
9. Demonstrate encapsulation, inheritance, polymorphism, and abstraction.
10. Provide simple run and test scripts.

---

## 5. Scope of the System

The system covers:

- Teacher authentication.
- Class registration.
- Student registration.
- Attendance marking.
- Attendance rate calculation.
- Student attendance profile generation.
- Attendance reports.

The system uses in-memory storage. Records remain available while the application is running. A future version can add database storage.

---

## 6. System Requirements

### Hardware Requirements

- Computer capable of running Java.
- At least 2 GB RAM.
- Keyboard and mouse.

### Software Requirements

- Java Development Kit 17 or later.
- Windows operating system.
- PowerShell or Command Prompt.
- Git, if uploading to GitHub.

### Development Tools

- Java programming language.
- Java Swing GUI library.
- Batch scripts for running and testing.

---

## 7. System Design

### 7.1 Package Structure

```text
src/com/attendance/monitor/
  Main.java
  TestHarness.java
  exception/
  formatter/
  gui/
  model/
  service/
```

### 7.2 System Flow

1. Teacher launches the application.
2. Teacher logs in.
3. Teacher views the student register.
4. Teacher may add classes and students.
5. Teacher selects a class and student before marking attendance.
6. The system validates duplicate records.
7. The system calculates attendance rate.
8. Teacher generates profiles and reports.

### 7.3 Main Data Stored

| Data | Description |
|---|---|
| Class Group | Class code, class name, class teacher |
| Student | Student ID, name, contact, class group, guardian |
| Attendance Record | Record ID, student, date, status, remarks |

---

## 8. Description of Classes and Methods

| Class | Description |
|---|---|
| `Main` | Starts the application. |
| `TestHarness` | Tests attendance logic without opening the GUI. |
| `Person` | Abstract parent class for common person details. |
| `Student` | Represents a student in a class group. |
| `ClassGroup` | Represents a class and its teacher. |
| `AttendanceStatus` | Enum for present, absent, late, and excused. |
| `AttendanceRecord` | Represents one student's attendance for one date. |
| `AttendanceService` | Handles students, classes, records, and attendance calculations. |
| `AuthService` | Validates teacher login. |
| `ReportService` | Builds daily, class, and rate reports. |
| `AttendanceFormatter` | Interface for attendance profile formatting. |
| `OfficialAttendanceFormatter` | Produces a detailed official attendance profile. |
| `SummaryAttendanceFormatter` | Produces a short attendance summary. |
| `MainFrame` | Main Swing interface and event handlers. |
| `AppTheme` | Stores colors, fonts, and button styling. |
| `InvalidInputException` | Custom exception for validation errors. |

### Important Methods

| Method | Purpose |
|---|---|
| `login()` | Checks teacher username and PIN. |
| `addClassGroup()` | Adds a class after validation. |
| `addStudent()` | Adds a student to a class. |
| `markAttendance()` | Creates an attendance record after class and student selection. |
| `attendanceRate()` | Calculates a student's attendance percentage. |
| `buildDailyReport()` | Generates attendance record report. |
| `format()` | Formats attendance profiles polymorphically. |

---

## 9. GUI Design Explanation

The GUI uses a login screen and a tabbed workspace.

### Login Screen

The login page displays the project title and accepts the teacher username and PIN.

```text
Username: teacher
PIN: 0404
```

### Student Register

This page displays all students in a table. It also includes forms for adding classes and students. When adding a student, the teacher selects the saved class from a dropdown list.

### Mark Attendance

This page is separated from the student register. At the top, the teacher selects a class and then chooses a student from that class. The page shows students in the selected class beside the attendance records, and the attendance controls remain visible for marking date, status, and remarks.

### Reports

This page generates official or summary student profiles, daily attendance reports, class summaries, and attendance-rate reports.

---

## 10. OOP Concepts Implemented

### Encapsulation

Fields in `Student`, `ClassGroup`, and `AttendanceRecord` are private and accessed through public methods.

### Inheritance

`Student` extends the abstract `Person` class.

### Polymorphism

`AttendanceFormatter` is implemented by `OfficialAttendanceFormatter` and `SummaryAttendanceFormatter`.

### Abstraction

The abstract `Person` class and `AttendanceFormatter` interface define required behavior while hiding details.

### Collections

The system uses `ArrayList` to store classes, students, and attendance records.

### Exception Handling

`InvalidInputException` is used for invalid login, duplicate records, missing input, and invalid class or student IDs.

### Event Handling

Swing action listeners process login, class registration, student registration, attendance marking, and report generation.

---

## 11. Testing and Validation

### Test Command

```powershell
.\test.bat
```

### Tested Areas

- Seeded data creation.
- Student search.
- Attendance marking.
- Attendance rate calculation.
- Official attendance profile generation.

### Sample Test Output

```text
Marked record: ATT-7013
Student: Maame Efua Koomson
Class: Applied Science Level 400
Attendance rate: 100.0%
OFFICIAL STUDENT ATTENDANCE PROFILE
```

### Validation Rules

- Username and PIN must be correct.
- Class code must be unique.
- Student ID must be unique.
- Class code must exist before adding a student.
- A student cannot be marked twice on the same date.
- Date must follow the correct format.

---

## 12. Challenges and Solutions

| Challenge | Solution |
|---|---|
| Avoiding repeated attendance entries | The service checks student and date before saving a record. |
| Calculating attendance percentage | Attendance rate is calculated from present-like records over total records. |
| Keeping the interface organized | The GUI is divided into register, marking, and reports tabs. |
| Demonstrating OOP clearly | Abstract classes, enums, interfaces, and polymorphic formatters were used. |
| Running on Windows easily | `run.bat` and `test.bat` compile to the temporary folder before running. |

---

## 13. Conclusion

The Student Attendance Management System demonstrates how Object Oriented Programming can be used to manage school attendance records. It allows a teacher to manage classes, register students, mark attendance, calculate attendance rates, and generate reports.

The project applies encapsulation, inheritance, polymorphism, abstraction, exception handling, collections, control structures, methods, and event-driven programming.

---

## 14. Recommendations

Future improvements may include:

1. Database storage for permanent records.
2. SMS alerts to guardians for absent students.
3. PDF export for attendance reports.
4. Search and filtering by class or date.
5. Biometric or QR code attendance capture.
6. Admin and teacher user roles.
7. Dashboard charts for attendance trends.

---

## 15. References

1. Oracle. Java Platform Standard Edition Documentation.
2. Oracle. Java Swing Documentation.
3. INF811D Object Oriented Programming course materials.
4. Project source code: Student Attendance Management System.

