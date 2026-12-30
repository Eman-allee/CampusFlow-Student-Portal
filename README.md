# 🎓CampusFlow - Student Portal 

A Java-based Student Portal Management System developed using **Object-Oriented Programming (OOP)** and **Java Swing**. The application provides a centralized platform for managing students, teachers, academic activities, attendance, assessments, and financial records through a graphical user interface.

Designed with role-based access, structured data management, and persistent file storage, the system aims to simplify academic administration and improve the management of student information.

## ✨ Key Features

### 👨‍💼 Admin Dashboard
- View and manage all registered users.
- Register new students with unique IDs and usernames.
- Update student profiles and assign sections.
- Assign teachers to sections with duplicate assignment prevention.
- Assign courses to teachers and their respective sections.
- View complete student and section reports.
- Reset user passwords.
- Create and view student backups.
- Publish notices for individual sections or all sections.

### 👨‍🏫 Teacher Dashboard
- Access students belonging to the assigned section.
- View assigned courses.
- Search students by ID, name, or roll number.
- Enter course-wise quiz, midterm, and final exam marks.
- Prevent duplicate assessment entries for the same student, course, and assessment type.
- Record student attendance.
- Generate attendance and section reports.
- Publish section-specific notices.

### 👩‍🎓 Student Dashboard
- View personal profile and academic information.
- Access registered courses and credit hours.
- View quiz, midterm, and final examination marks.
- Check academic result summaries.
- View attendance records and percentages.
- Access fee details and payment status.
- Read announcements and notices.
- Print result slips.

### 💰 Accountant Dashboard
- View student fee records.
- Update fee payment status.
- Identify students with outstanding fees.
- View scholarship information.
- Generate section-wise fee summaries.
- Print fee reports.

## 🛠️ Technologies Used

| Technology | Purpose |
|---|---|
| Java | Core application development |
| Java Swing | Graphical User Interface |
| Java AWT | UI components and event handling |
| OOP | Application architecture |
| ArrayList | Dynamic data management |
| Serialization | Saving and retrieving application data |
| File Handling | Persistent local storage |
| Java Time API | Date and attendance management |

## 🧠 Object-Oriented Programming Concepts

This project demonstrates the practical implementation of the following OOP concepts:

- **Encapsulation:** Private data members with controlled access through getters, setters, and methods.
- **Inheritance:** Shared properties and behaviours through parent and child classes.
- **Abstraction:** Abstract classes such as `Person`, `Student`, `Course`, and `Assessment`.
- **Polymorphism:** Method overriding and parent-class references representing different object types.
- **Interfaces:** The `FeeCalculable` interface defines a common fee calculation contract.
- **Constructors:** Parameterized constructors and copy constructors.
- **Method Overriding:** Customized implementations of methods such as `dashboard()`, `details()`, and `calculateFee()`.
- **Upcasting and Downcasting:** Handling different user and student types through parent-class references.
- **Exception Handling:** Custom `AssignmentException` and input validation.
- **Serialization:** Storing and restoring application objects.

## 🏗️ System Architecture

The application is organized into multiple classes, each responsible for a specific part of the system.

| Class | Responsibility |
|---|---|
| `Person` | Abstract parent class for all users |
| `Student` | Common student attributes and academic records |
| `RegularStudent` | Regular student fee calculation |
| `ScholarshipStudent` | Scholarship student fee calculation |
| `StudentBackup` | Creates independent student backups |
| `Teacher` | Teacher details, section and course assignments |
| `Accountant` | Accountant account and role |
| `Admin` | Administrative operations |
| `Course` | Abstract course representation |
| `TheoryCourse` | Theory course implementation |
| `LabCourse` | Laboratory course implementation |
| `Assessment` | Abstract assessment representation |
| `Midterm` | Midterm examination |
| `FinalExam` | Final examination |
| `Quiz` | Quiz assessment |
| `AttendanceRecord` | Individual attendance entry |
| `Notice` | Announcement management |
| `FileManager` | Saving and loading application data |
| `PortalWindow` | Main graphical interface and application operations |

## 🔐 Role-Based Access

The system provides four different login roles:

1. **Admin** – Manages users, sections, teachers, courses, and overall academic records.
2. **Teacher** – Manages academic activities for the assigned section.
3. **Student** – Views personal academic and financial information.
4. **Accountant** – Handles fee records and financial summaries.

Each role has its own dashboard and available operations.

## 💾 Data Persistence

The application uses Java Object Serialization to save and retrieve application data.

- Student and user records are stored in `portal.dat`.
- Notices are saved along with the application records.
- Data is restored when the application starts again.
- Updates are saved to maintain records between application sessions.

## 🚀 How to Run

### Prerequisites
- Java Development Kit (JDK 8 or later)
- IntelliJ IDEA, Eclipse, or another Java IDE

### Steps

1. Clone this repository:

   ```bash
   git clone https://github.com/YOUR-USERNAME/YOUR-REPOSITORY.git
   ```

2. Open the project in your preferred Java IDE.

3. Ensure the main file is named `StudentPortal.java`.

4. Compile and run the `StudentPortal` class.

5. The Student Portal login window will appear.

**Note:** The project uses local file storage. The `portal.dat` file is generated automatically when application data is saved.


## 👥 Project Information

**Project:** Student Portal Management System  
**Language:** Java  
**Framework:** Java Swing  
**Project Type:** Object-Oriented Programming – Academic Group Project

## 🎯 Project Objective

The main objective of this project is to apply Object-Oriented Programming concepts to develop a practical desktop-based academic management system.

It demonstrates how Java can be used to build a structured, role-based application while implementing real-world operations such as student registration, academic assessment management, attendance tracking, fee management, and data persistence.

Author
Eman Ali

*Developed as part of an academic Object-Oriented Programming project.*
