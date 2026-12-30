# CampusFlow — Student Portal Management System

A Java Swing-based Student Portal Management System designed to manage academic activities through a user-friendly graphical interface and role-based access.

## About the Project

CampusFlow is a desktop application developed using Java. It provides separate dashboards for students, teachers, accountants, and administrators, allowing each user to access the features relevant to their role.

The project demonstrates Object-Oriented Programming concepts, GUI development, and file handling through Java Serialization.

## Features

### Student
- View personal profile and academic information.
- View enrolled courses and assessment marks.
- Check attendance records.
- View fee details and notices.
- Access academic results.

### Teacher
- View student information.
- Manage student marks and attendance.
- Access class-related information.
- Post notices.

### Accountant
- Manage student fee-related records.
- View fee information and summaries.

### Administrator
- Manage users and student information.
- Manage academic and course-related assignments.
- Manage notices and system information.

## Technologies Used

- **Language:** Java
- **GUI:** Java Swing
- **IDE:** IntelliJ IDEA
- **Data Storage:** Java Object Serialization
- **Concepts:** Object-Oriented Programming

## Object-Oriented Programming Concepts

The project demonstrates:

- **Encapsulation:** Using private data members with getters and setters.
- **Inheritance:** Creating specialized classes from parent classes.
- **Polymorphism:** Using method overriding and runtime behavior.
- **Abstraction:** Organizing common behavior through abstract classes.
- **Interfaces:** Defining shared functionality through interfaces.
- **Exception Handling:** Managing errors using exception-handling mechanisms.
- **File Handling:** Saving and loading application data using serialization.

## Application Screenshots

### Login Screen
![Login Screen](screenshots/login.png)

### Student Dashboard
![Student Dashboard](screenshots/student-dashboard.png)

### Teacher Dashboard
![Teacher Dashboard](screenshots/teacher-dashboard.png)

### Accountant Dashboard
![Accountant Dashboard](screenshots/accountant-dashboard.png)

### Admin Dashboard
![Admin Dashboard](screenshots/admin-dashboard.png)

## How to Run

1. Clone or download this repository.
2. Open the project in IntelliJ IDEA.
3. Open `StudentPortal.java`.
4. Run the `StudentPortal` class.

Alternatively, if Java is installed and the file has no external dependencies:

```bash
javac StudentPortal.java
java StudentPortal
```

## Data Storage

The application uses Java Serialization to save and load application data locally, allowing information to persist between application sessions.

## Author

**Eman Ali**

Undergraduate Software Engineering Student  
COMSATS University Islamabad

---

*Developed as an Object-Oriented Programming academic project.*
