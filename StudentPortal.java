import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.time.*;
import java.util.*;
import javax.swing.*;
import javax.swing.table.*;

// Interface: every student type must provide its own fee calculation.
interface FeeCalculable {
    double calculateFee();
}

// This class will be our abstract class
abstract class Person implements Serializable {


    // Data members of our abstract class, encapsulation
    private String name;
    private int id;
    private String username;
    private String password;

    // Constructor
    public Person(String name, int id, String username, String password) {
        this.name = name;
        this.id = id;
        this.username = username;
        this.password = password;
    }

    // Getters and setters for private attributes
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    // Functions associated with password
    protected String getPasswordForCopy() {
        return password;
    }

    public boolean checkPassword(String password) {
        return this.password.equals(password);
    }

    public void changePassword(String newPassword) {
        this.password = newPassword;
    }

    // Every child class provides its own dashboard.
    public abstract String dashboard();
}

// Parent class
abstract class Course implements Serializable {

    protected String courseName;
    protected int creditHours;

    // Constructor
    public Course(String courseName, int creditHours) {
        this.courseName = courseName;
        this.creditHours = creditHours;
    }

    // Displays course information
    public String details() {
        return courseName + " (" + creditHours + " credit hours)";
    }
}

// TheoryCourse inherits from Course.
class TheoryCourse extends Course {

    public TheoryCourse(String name, int creditHours) {
        super(name, creditHours);
    }

    @Override
    public String details() {
        return "[Theory] " + super.details();
    }
}

// LabCourse inherits from Course.
class LabCourse extends Course {

    public LabCourse(String name, int creditHours) {
        super(name, creditHours);
    }

    @Override
    public String details() {
        return "[Lab] " + super.details();
    }
}

// Another abstract class
abstract class Assessment implements Serializable {

    private static final long serialVersionUID = 3102801291915854077L;

    protected String title;
    protected double totalMarks;
    protected double obtainedMarks;
    // The course this assessment belongs to. Null is used only by older saved records.
    protected String courseName;

    // Constructor
    public Assessment(String title, double totalMarks) {
        this(title, totalMarks, "");
    }

    public Assessment(String title, double totalMarks, String courseName) {
        this.title = title;
        this.totalMarks = totalMarks;
        this.obtainedMarks = 0;
        this.courseName = courseName;
    }

    // Conditions to prevent logical errors
    public boolean setObtainedMarks(double marks) {
        if (marks >= 0 && marks <= totalMarks) {
            obtainedMarks = marks;
            return true;
        }
        return false;
    }

    public abstract String details();
}

// Midterm inherits from Assessment.
final class Midterm extends Assessment {

    private static final long serialVersionUID = 3560351737226814335L;

    // A midterm has 30 marks.
    public Midterm() {
        super("Midterm", 30);
    }

    public Midterm(String courseName) {
        super("Midterm", 30, courseName);
    }

    @Override
    public String details() {
        return title + ": " + obtainedMarks + "/" + totalMarks;
    }
}

// FinalExam inherits from Assessment.
final class FinalExam extends Assessment {

    private static final long serialVersionUID = 3978360158082725815L;

    // A final exam has 50 marks.
    public FinalExam() {
        super("Final Exam", 50);
    }

    public FinalExam(String courseName) {
        super("Final Exam", 50, courseName);
    }

    @Override
    public String details() {
        return title + ": " + obtainedMarks + "/" + totalMarks;
    }
}

// Quiz inherits from Assessment.
final class Quiz extends Assessment {

    private static final long serialVersionUID = -4645858057765315737L;

    // A quiz has a maximum of 10 marks.
    public Quiz() {
        super("Quiz", 10);
    }

    public Quiz(String courseName) {
        super("Quiz", 10, courseName);
    }

    @Override
    public String details() {
        return title + ": " + obtainedMarks + "/" + totalMarks;
    }
}

// One attendance entry: a date and whether the student was present.
final class AttendanceRecord implements Serializable {

    private final String date;
    private final boolean present;

    public AttendanceRecord(String date, boolean present) {
        this.date = date;
        this.present = present;
    }

    public String getDate() {
        return date;
    }

    public boolean isPresent() {
        return present;
    }
}

// A notice posted by admin or a teacher. Target is "All" or "A".."D".
final class Notice implements Serializable {

    private final String target; //Who should receive the notice
    private final String message;
    private final String postedBy;
    private final String date;

    public Notice(String target, String message, String postedBy, String date) {
        this.target = target;
        this.message = message;
        this.postedBy = postedBy;
        this.date = date;
    }

    public String getTarget() {
        return target;
    }

    public String getMessage() {
        return message;
    }

    public String getPostedBy() {
        return postedBy;
    }

    public String getDate() {
        return date;
    }

    // True if a student or teacher in this section should see the notice.
    public boolean visibleTo(String section) {
        return target.equals("All") || target.equals(section);
    }
}
// Thrown when a section or teacher is already assigned.
class AssignmentException extends Exception {

    public AssignmentException(String message) {
        super(message);
    }
}


abstract class Student extends Person implements FeeCalculable {

    private static final long serialVersionUID = 1242613302909784050L;

    // Stores the courses registered by this student.
    protected ArrayList<Course> courses;

    // Stores the assessments belonging to this student.
    protected ArrayList<Assessment> assessments;

    // Stores attendance entries for this student.
    protected ArrayList<AttendanceRecord> attendance;

    // Every student belongs to one section: A, B, C or D.
    private String section = "A";
    private String rollNumber = "";
    private int semester = 1;
    private boolean feePaid = false;

    public Student(String name, int id, String username,
                   String password) {
        super(name, id, username, password);
        courses = new ArrayList<>();
        assessments = new ArrayList<>();
        attendance = new ArrayList<>();
    }

    // COPY CONSTRUCTOR (deep copy: new lists and new objects)
    protected Student(Student other) {
        super(other.getName(), other.getId(), other.getUsername(), other.getPasswordForCopy());
        section = other.section;
        rollNumber = other.rollNumber;
        semester = other.semester;
        feePaid = other.feePaid;
        courses = new ArrayList<>();
        assessments = new ArrayList<>();
        attendance = new ArrayList<>();

        // Make independent course objects.
        for (Course course : other.getCourses()) {
            if (course instanceof TheoryCourse) {
                courses.add(new TheoryCourse(course.courseName, course.creditHours));
            } else if (course instanceof LabCourse) {
                courses.add(new LabCourse(course.courseName, course.creditHours));
            }
        }

        // Make independent assessment objects and copy their marks.
        for (Assessment assessment : other.assessments) {
            Assessment copied;
            if (assessment instanceof Midterm) {
                copied = new Midterm();
            } else if (assessment instanceof FinalExam) {
                copied = new FinalExam();
            } else {
                copied = new Quiz();
            }
            copied.courseName = assessment.courseName;
            copied.setObtainedMarks(assessment.obtainedMarks);
            assessments.add(copied);
        }

        // AttendanceRecord objects contain only final values, so sharing
        // them is safe; the list itself is independent.
        attendance.addAll(other.attendance);
    }

    public String getSection() {
        return section;
    }

    public void setSection(String section) {
        this.section = section;
    }

    public String getRollNumber() {
        return rollNumber;
    }

    public void setRollNumber(String rollNumber) {
        this.rollNumber = rollNumber;
    }

    public int getSemester() {
        return semester;
    }

    public void setSemester(int semester) {
        this.semester = semester;
    }

    public boolean isFeePaid() {
        return feePaid;
    }

    public void setFeePaid(boolean feePaid) {
        this.feePaid = feePaid;
    }

    // Each type of student calculates its own fee.
    public abstract double calculateFee();


    // Returns the student's registered courses. Lazy initialization also
    // protects older serialized student records.
    public ArrayList<Course> getCourses() {
        if (courses == null) courses = new ArrayList<>();
        return courses;
    }

    // A student cannot receive the same course twice.
    public boolean addCourse(Course course) {
        if (course == null || course.courseName == null) return false;
        if (hasCourse(course.courseName)) return false;
        getCourses().add(course);
        return true;
    }

    public boolean hasCourse(String courseName) {
        if (courseName == null) return false;
        for (Course course : getCourses()) {
            if (course != null && course.courseName != null
                    && course.courseName.equalsIgnoreCase(courseName.trim())) {
                return true;
            }
        }
        return false;
    }

    // Removes repeated assessment types while keeping the first saved marks.
    public int removeDuplicateAssessments() {
        ArrayList<Assessment> uniqueAssessments = new ArrayList<>();
        int removed = 0;

        for (Assessment current : assessments) {
            boolean alreadyExists = false;

            for (Assessment kept : uniqueAssessments) {
                if (kept.getClass().equals(current.getClass())
                        && sameCourse(kept.courseName, current.courseName)) {
                    alreadyExists = true;
                    break;
                }
            }

            if (alreadyExists) {
                removed++;
            } else {
                uniqueAssessments.add(current);
            }
        }

        assessments.clear();
        assessments.addAll(uniqueAssessments);
        return removed;
    }

    // One assessment of each type is allowed per course.
    public void addAssessment(Assessment assessment) {
        for (Assessment existing : assessments) {
            if (existing.getClass().equals(assessment.getClass())
                    && sameCourse(existing.courseName, assessment.courseName)) {
                return;
            }
        }
        assessments.add(assessment);
    }

    private boolean sameCourse(String first, String second) {
        return first == null ? second == null
                : second != null && first.equalsIgnoreCase(second);
    }

    public void addAttendance(AttendanceRecord record) {
        attendance.add(record);
    }

    // Percentage of classes attended, or -1 when nothing is recorded yet.
    public double attendancePercent() {
        if (attendance.isEmpty()) return -1;
        int present = 0;
        for (AttendanceRecord r : attendance) {
            if (r.isPresent()) present++;
        }
        return present * 100.0 / attendance.size();
    }

    public String courseList() {
        String text = "";
        for (Course course : courses) {
            text += course.details() + "\n";
        }
        return text.isEmpty() ? "No courses registered." : text;
    }

    // true = quizzes (tests), false = midterm and final
    public String marks(boolean quizzes) {
        String text = "";
        for (Assessment assessment : assessments) {
            if ((assessment instanceof Quiz) == quizzes) {
                text += (assessment.courseName == null || assessment.courseName.isEmpty()
                        ? "Course not specified" : assessment.courseName)
                        + " - " + assessment.details() + "\n";
            }
        }
        return text.isEmpty() ? "No marks added yet." : text;
    }

    public String feeDetails() {
        return "Semester Fee: Rs. " + calculateFee()
                + "\nFee status: " + (feePaid ? "Paid" : "Unpaid");
    }

    public String record() {
        return "Name: " + getName()
                + "\nStudent ID: " + getId()
                + "\nRoll number: " + rollNumber
                + "\nSection: " + section
                + "\nSemester: " + semester
                + "\n\nMY COURSES\n" + courseList()
                + "\nTEST MARKS\n" + marks(true)
                + "\nASSESSMENT MARKS\n" + marks(false)
                + "\n" + feeDetails();
    }

    @Override
    public String dashboard() {
        return "Your courses, marks and results are waiting in the menu.";
    }
}

// Student is parent of scholarship and regular students.
class ScholarshipStudent extends Student {

    public ScholarshipStudent(String name, int id,
                              String username, String password) {
        super(name, id, username, password);
    }

    @Override
    public double calculateFee() {
        return 10000;
    }

    // Only scholarship students have this method.
    public double getScholarshipAmount() {
        return 40000;
    }
}

class RegularStudent extends Student {

    public RegularStudent(String name, int id,
                          String username, String password) {
        super(name, id, username, password);
    }

    @Override
    public double calculateFee() {
        return 50000;
    }
}

// A backup is a separate student object created from the Student copy constructor.
class StudentBackup extends Student {
    private double savedFee;

    public StudentBackup(Student original) {
        super(original);
        savedFee = original.calculateFee();
    }

    @Override
    public double calculateFee() {
        return savedFee;
    }
}

// A teacher is assigned to exactly one section.
// A teacher is assigned to one or more sections (the rule is enforced by admin's assignment check).
class Teacher extends Person {

    private static final long serialVersionUID = 2129751215136397828L;

    private ArrayList<String> sections = new ArrayList<>();
    private ArrayList<String> assignedCourses = new ArrayList<>();

    public Teacher(String name, int id, String username,
                   String password, String... sections) {
        super(name, id, username, password);
        for (String s : sections) {
            this.sections.add(s);
        }
    }

    public ArrayList<String> getSections() {
        return sections;
    }

    // Lazy initialization also supports teachers loaded from older portal.dat files.
    public ArrayList<String> getAssignedCourses() {
        if (assignedCourses == null) assignedCourses = new ArrayList<>();
        return assignedCourses;
    }

    public boolean teachesCourse(String courseName) {
        for (String course : getAssignedCourses()) {
            if (course.equalsIgnoreCase(courseName)) return true;
        }
        return false;
    }

    public void assignCourse(String courseName) {
        if (!teachesCourse(courseName)) getAssignedCourses().add(courseName);
    }

    public void setSections(ArrayList<String> newSections) {
        sections = new ArrayList<>(newSections);
    }

    // Returns the first section, or an empty text if none is assigned.
    public String getSection() {
        return sections.isEmpty() ? "" : sections.get(0);
    }

    public boolean teaches(String section) {
        return sections.contains(section);
    }

    public String sectionList() {
        return String.join(", ", sections);
    }

    @Override
    public String dashboard() {
        return "Ready to inspire? Your class is one click away.";
    }
}

class Accountant extends Person {

    private ArrayList<Student> students;

    public Accountant(String name, int id, String username,
                      String password, ArrayList<Student> students) {
        super(name, id, username, password);
        this.students = students;
    }

    @Override
    public String dashboard() {
        return "Fees and records for all four sections, in one place.";
    }
}

// FINAL CLASS
final class Admin extends Person {

    private ArrayList<Student> students;
    private ArrayList<Person> users;
    private StudentBackup backup;

    public Admin(String name, int id, String username, String password,
                 ArrayList<Student> students, ArrayList<Person> users) {
        super(name, id, username, password);
        this.students = students;
        this.users = users;
    }

    @Override
    public String dashboard() {
        return "You are in charge. Manage sections, users and the portal.";
    }

    public boolean resetPassword(String username, String newPassword) {
        for (Person person : users) {
            if (person.getUsername().equals(username)) {
                person.changePassword(newPassword);
                return true;
            }
        }
        return false;
    }

    // Uses the copy constructor
    public void backupStudent(Student student) {
        backup = new StudentBackup(student);
    }

    public String viewBackup() {
        return backup == null ? "No backup available."
                : "BACKUP RECORD\n\n" + backup.record();
    }
}

// FILE HANDLING: saves and loads whole objects in one file.
final class FileManager {

    private static final String FILE_NAME = "portal.dat";

    static void save(ArrayList<Person> users, ArrayList<Student> students,
                     ArrayList<Notice> notices) throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(
                new FileOutputStream(FILE_NAME))) {
            // Written together so shared objects stay shared.
            out.writeObject(new Object[]{users, students, notices});
        }
    }

    // Returns null when nothing has been saved yet.
    static <T> T load(Class<T> expectedType) throws IOException, ClassNotFoundException {
        if (!new File(FILE_NAME).exists()) {
            return null;
        }
        try (ObjectInputStream in = new ObjectInputStream(
                new FileInputStream(FILE_NAME))) {
            return expectedType.cast(in.readObject());
        }
    }
}

// MAIN
public class StudentPortal {

    public static void main(String[] args) {

        // One master list of students for all four sections.
        ArrayList<Student> students = new ArrayList<>();

        // One master list of all user accounts.
        ArrayList<Person> users = new ArrayList<>();

        // One master list of notices.
        ArrayList<Notice> notices = new ArrayList<>();

        Student mahnoor = new ScholarshipStudent(
                "Mahnoor", 1, "mahnoor", "mujhesonedo");
        mahnoor.setSection("A");
        mahnoor.setRollNumber("01");
        mahnoor.setSemester(3);
        mahnoor.setFeePaid(true);

        Student ifra = new RegularStudent(
                "Ifra", 101, "ifra", "imunmuted");
        ifra.setSection("B");
        ifra.setRollNumber("01");
        ifra.setSemester(3);

        // Sample students for sections C and D (rename or replace as needed).
        Student sana = new RegularStudent(
                "Sana", 102, "sana", "sana123");
        sana.setSection("C");
        sana.setRollNumber("01");
        sana.setSemester(3);
        sana.setFeePaid(true);

        Student hamza = new ScholarshipStudent(
                "Hamza", 103, "hamza", "hamza123");
        hamza.setSection("D");
        hamza.setRollNumber("01");
        hamza.setSemester(3);

        mahnoor.addCourse(new TheoryCourse("Database Systems", 3));
        mahnoor.addCourse(new LabCourse("Database Lab", 1));
        ifra.addCourse(new TheoryCourse("Data Structures", 3));
        ifra.addCourse(new LabCourse("DS Lab", 1));

        // Sample attendance: Mahnoor 18 present / 2 absent, Ifra 15 / 5.
        LocalDate start = LocalDate.of(2026, 12, 1);
        for (int i = 0; i < 20; i++) {
            mahnoor.addAttendance(new AttendanceRecord(
                    start.plusDays(i).toString(), i != 8 && i != 18));
            ifra.addAttendance(new AttendanceRecord(
                    start.plusDays(i).toString(), i % 4 != 3));
        }

        students.add(mahnoor);
        students.add(ifra);
        students.add(sana);
        students.add(hamza);

        // One teacher per section.
        Teacher eman = new Teacher("Eman", 201, "teacher", "yawr", "A");
        Teacher sara = new Teacher("Sara", 202, "sara", "sara123", "B");
        Teacher ali = new Teacher("Ali", 203, "ali", "ali123", "C");
        Teacher hira = new Teacher("Hira", 204, "hira", "hira123", "D");

        Accountant accountant = new Accountant(
                "Maria", 301, "accountant", "pesahipesa", students);

        // Admin receives both master lists.
        Admin admin = new Admin(
                "Administrator", 401, "admin", "admin123",
                students, users);

        notices.add(new Notice("All", "Welcome to the new semester portal.",
                "Administrator", LocalDate.now().toString()));

        users.add(admin);
        users.add(eman);
        users.add(sara);
        users.add(ali);
        users.add(hira);
        users.add(accountant);

        // UPCASTING: each Student is stored as a Person.
        for (Student student : students) {
            Person person = student;
            users.add(person);
        }

        // Open the window on Swing's own thread.
        SwingUtilities.invokeLater(() -> start(users, students, notices));
    }

    // Uses the saved objects if there are any, else the default ones.
    @SuppressWarnings("unchecked")
    private static void start(ArrayList<Person> users,
                              ArrayList<Student> students,
                              ArrayList<Notice> notices) {
        try {
            Object[] saved = FileManager.load(Object[].class);
            if (saved != null) {
                users = (ArrayList<Person>) saved[0];   // casting
                students = (ArrayList<Student>) saved[1];
                if (saved.length > 2) {
                    notices = (ArrayList<Notice>) saved[2];
                }
            }

            // Clean old saved data: keep the first entry of each assessment type.
            int removedDuplicates = 0;
            for (Student student : students) {
                removedDuplicates += student.removeDuplicateAssessments();
            }

            // Save only when cleanup actually changed the records.
            if (removedDuplicates > 0) {
                FileManager.save(users, students, notices);
            }

            new PortalWindow(users, students, notices);
        } catch (IOException | ClassNotFoundException e) {
            JOptionPane.showMessageDialog(null,
                    "Could not read portal.dat: " + e.getMessage());
        }
    }
}

// GUI: blue theme from the mockups, sidebar menu and a content area.
class PortalWindow extends JFrame {

    static final String[] SECTIONS = {"A", "B", "C", "D"};
    private static final String[] STUDENT_COLUMNS =
            {"ID", "Name", "Roll", "Section", "Type", "Fee (Rs.)", "Fee Status"};

    // Palette from the blue mockups
    private static final Color NAVY = new Color(0x1C2B4F);
    private static final Color NAVY_2 = new Color(0x243A66);
    private static final Color BLUE = new Color(0x3B7DDD);
    private static final Color TEAL = new Color(0x5BA9A4);
    private static final Color DARK_BLUE = new Color(0x1C2B4F);
    private static final Color YELLOW = new Color(0xF6C945);
    private static final Color BG = new Color(0xF4F7FB);
    private static final Color WHITE = Color.WHITE;
    private static final Color CHARCOAL = new Color(0x2B2B2B);
    private static final Color LINE = new Color(0xE1E7F0);
    private static final Color ROW_ALT = new Color(0xFBFCFE);
    private static final Color HIGHLIGHT = new Color(0xEEF4FD);
    private static final Color NAV_TEXT = new Color(0xC9D6EE);
    private static final Color LIGHT_TEXT = new Color(0xDDE9E7);
    private static final Color LINK = new Color(0x9FD3CE);
    private static final Color BUTTON_GREY = new Color(0xE9EEF6);

    private final ArrayList<Person> users;
    private final ArrayList<Student> students;
    private final ArrayList<Notice> notices;
    private final ArrayList<RoundButton> navButtons = new ArrayList<>();
    private JPanel menu;
    private JPanel content;

    PortalWindow(ArrayList<Person> users, ArrayList<Student> students,
                 ArrayList<Notice> notices) {
        super("Student Portal");
        this.users = users;
        this.students = students;
        this.notices = notices;
        UIManager.put("OptionPane.background", WHITE);
        UIManager.put("Panel.background", BG);
        UIManager.put("OptionPane.messageForeground", CHARCOAL);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(960, 700);
        setMinimumSize(new Dimension(960, 700));
        setLocationRelativeTo(null);
        showLogin();
        setVisible(true);
    }

    // ---------- Login ----------
    private void showLogin() {
        JComboBox<String> role = new JComboBox<>(
                new String[]{"Student", "Teacher", "Accountant", "Admin"});
        JTextField username = new JTextField();
        JPasswordField password = new JPasswordField();
        styleInput(role);
        styleInput(username);
        styleInput(password);

        RoundButton login = new RoundButton("Login to Portal", TEAL, WHITE, 6);
        login.setPreferredSize(new Dimension(260, 42));

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(BorderFactory.createEmptyBorder(40, 50, 40, 50));

        form.add(lightLabel("Login", 30, true));
        form.add(Box.createVerticalStrut(18));
        addRow(form, lightLabel("Role", 13, false));
        addRow(form, role);
        form.add(Box.createVerticalStrut(10));
        addRow(form, lightLabel("Username", 13, false));
        addRow(form, username);
        form.add(Box.createVerticalStrut(10));
        addRow(form, lightLabel("Password", 13, false));
        addRow(form, password);

        JLabel forgot = linkLabel("Forgot Password?");
        forgot.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                message("Ask the administrator to reset your password.");
            }
        });
        JPanel forgotRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        forgotRow.setOpaque(false);
        forgotRow.add(forgot);
        forgotRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        forgotRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
        form.add(Box.createVerticalStrut(6));
        form.add(forgotRow);
        form.add(Box.createVerticalStrut(22));
        addRow(form, login);
        form.add(Box.createVerticalStrut(22));

        JLabel register = new JLabel(
                "<html>Don't have an account? <u>Register Now</u></html>");
        register.setForeground(LIGHT_TEXT);
        register.setAlignmentX(Component.LEFT_ALIGNMENT);
        register.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        register.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                message("Accounts are created by the administrator.");
            }
        });
        form.add(register);

        login.addActionListener(e -> {
            String typed = new String(password.getPassword());
            String wanted = (String) role.getSelectedItem();
            for (Person person : users) {
                if (hasRole(person, wanted)
                        && person.getUsername().equals(username.getText().trim())
                        && person.checkPassword(typed)) {
                    showHome(person);
                    return;
                }
            }
            message("Invalid username, password, or selected role!");
        });

        JPanel right = new JPanel(new GridBagLayout());
        right.setBackground(DARK_BLUE);
        right.add(form);

        JPanel root = new JPanel(new GridLayout(1, 2));
        root.add(new LoginArt());
        root.add(right);

        setContentPane(root);
        getRootPane().setDefaultButton(login);
        revalidate();
    }

    private boolean hasRole(Person person, String role) {
        if (role.equals("Student")) return person instanceof Student;
        if (role.equals("Teacher")) return person instanceof Teacher;
        if (role.equals("Accountant")) return person instanceof Accountant;
        return person instanceof Admin;
    }

    // ---------- Main screen (mockups 2 to 6) ----------
    private void showHome(Person user) {
        navButtons.clear();

        menu = new JPanel();
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setBackground(NAVY);
        menu.setBorder(BorderFactory.createEmptyBorder(18, 14, 18, 14));

        JLabel brand = new JLabel("<html><font color='#FFFFFF'><b>Student</b>"
                + "</font> <font color='#F6C945'><b>Portal</b></font></html>");
        brand.setFont(new Font("SansSerif", Font.PLAIN, 16));
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);
        menu.add(brand);
        menu.add(Box.createVerticalStrut(20));

        RoundButton homeBtn = navItem("Home", () -> home(user));
        highlight(homeBtn);
        if (user instanceof Student) studentMenu((Student) user);
        if (user instanceof Teacher) teacherMenu((Teacher) user);
        if (user instanceof Accountant) accountantMenu();
        if (user instanceof Admin) adminMenu((Admin) user);
        navItem("Change Password", () -> {
            String p = JOptionPane.showInputDialog(this, "New password:");
            if (p != null && !p.isEmpty()) {
                user.changePassword(p);
                save();
                message("Password changed.");
            }
        });

        // Scrollable menu list: all items stay reachable even on a small window.
        JScrollPane menuScroll = new JScrollPane(menu);
        menuScroll.setBorder(null);
        menuScroll.getViewport().setBackground(NAVY);
        menuScroll.getVerticalScrollBar().setUnitIncrement(16);

        // Logout stays fixed at the bottom of the sidebar.
        RoundButton logout = new RoundButton("Logout", NAVY_2, WHITE, 8);
        styleNav(logout);
        logout.addActionListener(e -> showLogin());
        JPanel logoutBar = new JPanel(new BorderLayout());
        logoutBar.setBackground(NAVY);
        logoutBar.setBorder(BorderFactory.createEmptyBorder(8, 14, 14, 14));
        logoutBar.add(logout, BorderLayout.CENTER);

        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(NAVY);
        sidebar.setPreferredSize(new Dimension(210, 0));
        sidebar.add(menuScroll, BorderLayout.CENTER);
        sidebar.add(logoutBar, BorderLayout.SOUTH);

        content = new JPanel(new BorderLayout());
        content.setBackground(BG);
        content.setBorder(BorderFactory.createEmptyBorder(22, 24, 22, 24));

        JPanel main = new JPanel(new BorderLayout());
        main.add(sidebar, BorderLayout.WEST);
        main.add(content, BorderLayout.CENTER);
        setContentPane(main);
        home(user);
    }

    private RoundButton navItem(String name, Runnable action) {
        RoundButton b = new RoundButton(name, NAVY, NAV_TEXT, 8);
        styleNav(b);
        b.addActionListener(e -> {
            highlight(b);
            action.run();
        });
        menu.add(b);
        menu.add(Box.createVerticalStrut(4));
        navButtons.add(b);
        return b;
    }

    private void highlight(RoundButton chosen) {
        for (RoundButton b : navButtons) {
            b.setBackground(NAVY);
            b.setForeground(NAV_TEXT);
        }
        chosen.setBackground(BLUE);
        chosen.setForeground(WHITE);
    }

    private void styleNav(RoundButton b) {
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setFont(new Font("SansSerif", Font.PLAIN, 13));
        b.setBorder(BorderFactory.createEmptyBorder(9, 14, 9, 10));
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
    }

    // ---------- Role menus ----------
    private void studentMenu(Student me) {
        navItem("My Profile", () -> table("My Profile",
                new String[]{"Field", "Details"}, new Object[][]{
                        {"Name", me.getName()}, {"ID", me.getId()},
                        {"Roll number", me.getRollNumber()},
                        {"Username", me.getUsername()},
                        {"Section", me.getSection()},
                        {"Semester", me.getSemester()},
                        {"Type", me instanceof ScholarshipStudent
                                ? "Scholarship" : "Regular"},
                        {"Fee status", me.isFeePaid() ? "Paid" : "Unpaid"},
                        {"Attendance", percentText(me)}}));
        navItem("My Courses", () -> {
            ArrayList<Course> myCourses = me.getCourses();
            Object[][] rows = new Object[myCourses.size()][];
            for (int i = 0; i < rows.length; i++) {
                Course c = myCourses.get(i);
                rows[i] = new Object[]{c.courseName, c.creditHours,
                        c instanceof LabCourse ? "Lab" : "Theory"};
            }
            table("My Courses",
                    new String[]{"Course", "Credit Hours", "Type"}, rows);
        });
        navItem("Quiz Marks", () -> marks("Quiz Marks", me, Quiz.class));
        navItem("Midterm Marks", () -> marks("Midterm Marks", me, Midterm.class));
        navItem("Final Marks", () -> marks("Final Marks", me, FinalExam.class));
        navItem("Result Summary", () -> resultSummary(me));
        navItem("My Attendance", () -> myAttendance(me));
        navItem("Notice Board", () -> noticeBoard(me));
        navItem("Fee Details", () -> text("Fee Details",
                "Section: " + me.getSection()
                        + "\nSemester Fee: Rs. " + (long) me.calculateFee()
                        + "\nFee status: " + (me.isFeePaid() ? "Paid" : "Unpaid")));
        printItem("Print Result Slip");
    }

    private void teacherMenu(Teacher teacher) {
        String section = teacher.getSection();
        navItem("My Courses", () -> {
            ArrayList<Object[]> courseRows = new ArrayList<>();
            for (String course : teacher.getAssignedCourses()) {
                courseRows.add(new Object[]{course});
            }
            table("My Assigned Courses", new String[]{"Course"},
                    courseRows.toArray(new Object[0][]));
        });
        navItem("Student List", () -> table(
                "Section " + section + " Students",
                STUDENT_COLUMNS, studentRows(studentsIn(section))));
        navItem("Search Student", () -> searchStudent(teacher));
        navItem("Class Marks", () -> {
            ArrayList<Object[]> rows = new ArrayList<>();
            for (Student st : studentsIn(section)) {
                for (Assessment a : st.assessments) {
                    rows.add(new Object[]{st.getName(), a.courseName, a.title,
                            a.obtainedMarks, a.totalMarks});
                }
            }
            table("Section " + section + " Marks",
                    new String[]{"Student", "Course", "Assessment", "Obtained", "Total"},
                    rows.toArray(new Object[0][]));
        });
        navItem("Add Marks", () -> addMarks(teacher));
        navItem("Mark Attendance", () -> markAttendance(teacher));
        navItem("Attendance Report", () -> attendanceReport(
                "Section " + section + " Attendance", studentsIn(section)));
        navItem("Section Report", () -> reportTable(
                "Section " + section + " Report", studentsIn(section)));
        navItem("Post Notice", () -> postNotice(teacher));
        navItem("Notice Board", () -> noticeBoard(teacher));
        printItem("Print Class Report");
    }

    private void accountantMenu() {
        navItem("Fee Records", () -> table("Fee Records",
                STUDENT_COLUMNS, studentRows(students)));
        navItem("Mark Fee Status", this::markFeeStatus);
        navItem("Outstanding Fees", () -> {
            ArrayList<Student> unpaid = new ArrayList<>();
            for (Student s : students) {
                if (!s.isFeePaid()) unpaid.add(s);
            }
            table("Outstanding Fees", STUDENT_COLUMNS, studentRows(unpaid));
        });
        navItem("Scholarships", () -> {
            ArrayList<Object[]> rows = new ArrayList<>();
            for (Student st : students) {
                if (st instanceof ScholarshipStudent) {
                    // DOWNCASTING
                    ScholarshipStudent scholar = (ScholarshipStudent) st;
                    rows.add(new Object[]{scholar.getName(),
                            scholar.getSection(),
                            (long) scholar.getScholarshipAmount()});
                }
            }
            table("Scholarships",
                    new String[]{"Student", "Section", "Amount (Rs.)"},
                    rows.toArray(new Object[0][]));
        });
        navItem("Fee Summary", () -> {
            Object[][] rows = new Object[SECTIONS.length][];
            for (int i = 0; i < SECTIONS.length; i++) {
                ArrayList<Student> list = studentsIn(SECTIONS[i]);
                double collected = 0;
                int paid = 0;
                for (Student st : list) {
                    if (st.isFeePaid()) {
                        paid++;
                        collected += st.calculateFee();
                    }
                }
                rows[i] = new Object[]{SECTIONS[i], list.size(), paid,
                        list.size() - paid, (long) collected};
            }
            table("Fee Summary", new String[]{"Section", "Students", "Paid",
                    "Unpaid", "Collected (Rs.)"}, rows);
        });
        printItem("Print Fee Report");
    }

    private void adminMenu(Admin admin) {
        navItem("All Users", () -> {

            Object[][] rows = new Object[users.size()][];
            for (int i = 0; i < rows.length; i++) {
                Person u = users.get(i);
                rows[i] = new Object[]{u.getId(), u.getName(),
                        u.getUsername(), u.getClass().getSimpleName(),
                        sectionOf(u)};
            }
            table("All Users", new String[]{"ID", "Name", "Username",
                    "Role", "Section"}, rows);
        });
        navItem("Section Overview", () -> {
            Object[][] rows = new Object[SECTIONS.length][];
            for (int i = 0; i < SECTIONS.length; i++) {
                rows[i] = new Object[]{SECTIONS[i], teacherFor(SECTIONS[i]),
                        studentsIn(SECTIONS[i]).size()};
            }
            table("Section Overview",
                    new String[]{"Section", "Teacher", "Students"}, rows);
        });
        navItem("Search Student", () -> searchStudent(admin));
        navItem("Update Student Profile", this::updateProfile);
        navItem("Assign Student Section", this::assignStudentSection);
        navItem("Assign Teacher Section", this::assignTeacherSection);
        navItem("Assign Course", () -> assignCourse(admin));
        navItem("Full Report", () -> reportTable("Full Report", students));
        navItem("Post Notice", () -> postNotice(admin));
        navItem("Notice Board", () -> noticeBoard(admin));
        navItem("Reset Password", () -> {
            String name = JOptionPane.showInputDialog(this, "Username:");
            if (name == null) return;
            String p = JOptionPane.showInputDialog(this, "New password:");
            if (p == null || p.isEmpty()) return;
            boolean done = admin.resetPassword(name.trim(), p);
            if (done) save();
            message(done ? "Password changed." : "Username not found.");
        });
        navItem("Backup Student", () -> {
            Student st = chooseStudent();
            if (st != null) {
                admin.backupStudent(st);
                save();
                message("Backup created.");
            }
        });
        navItem("View Backup", () -> text("View Backup", admin.viewBackup()));
        printItem("Print User Report");
        navItem("Add Student", this::addStudent);
    }

    private void addStudent() {

        JTextField nameField = new JTextField(15);
        JTextField idField = new JTextField(15);
        JTextField usernameField = new JTextField(15);
        JPasswordField passwordField = new JPasswordField(15);
        JTextField rollField = new JTextField(15);
        JTextField semesterField = new JTextField("3", 15);

        JComboBox<String> sectionBox =
                new JComboBox<>(SECTIONS);

        JComboBox<String> typeBox =
                new JComboBox<>(new String[]{"Regular", "Scholarship"});

        JCheckBox feePaidBox = new JCheckBox("Fee Paid");

        Object[] fields = {
                "Student Name:", nameField,
                "Student ID:", idField,
                "Username:", usernameField,
                "Password:", passwordField,
                "Roll Number:", rollField,
                "Section:", sectionBox,
                "Semester:", semesterField,
                "Student Type:", typeBox,
                "Fee Status:", feePaidBox
        };

        int answer = JOptionPane.showConfirmDialog(
                this,
                fields,
                "Add New Student",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (answer != JOptionPane.OK_OPTION) {
            return;
        }

        String name = nameField.getText().trim();
        String idText = idField.getText().trim();
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        String roll = rollField.getText().trim();
        String section = (String) sectionBox.getSelectedItem();
        String type = (String) typeBox.getSelectedItem();

        // Check empty fields
        if (name.isEmpty() || idText.isEmpty()
                || username.isEmpty() || password.isEmpty()
                || roll.isEmpty() || semesterField.getText().trim().isEmpty()) {
            message("Please fill in all fields.");
            return;
        }

        int id;
        int semester;

        try {
            id = Integer.parseInt(idText);
            semester = Integer.parseInt(semesterField.getText().trim());

            if (id <= 0 || semester <= 0) {
                message("ID and semester must be positive numbers.");
                return;
            }

        } catch (NumberFormatException e) {
            message("Student ID and semester must be numbers.");
            return;
        }

        // Prevent duplicate IDs and usernames
        for (Person p : users) {
            if (p.getId() == id) {
                message("This ID is already being used.");
                return;
            }

            if (p.getUsername().equalsIgnoreCase(username)) {
                message("This username is already taken.");
                return;
            }
        }

        // Prevent duplicate roll numbers in the same section
        for (Student s : students) {
            if (s.getSection().equals(section)
                    && s.getRollNumber().equalsIgnoreCase(roll)) {
                message("This roll number already exists in Section "
                        + section + ".");
                return;
            }
        }

        // Create the correct student object
        Student newStudent;

        if (type.equals("Scholarship")) {
            newStudent = new ScholarshipStudent(
                    name, id, username, password);
        } else {
            newStudent = new RegularStudent(
                    name, id, username, password);
        }

        // Set the student's information
        newStudent.setSection(section);
        newStudent.setRollNumber(roll);
        newStudent.setSemester(semester);
        newStudent.setFeePaid(feePaidBox.isSelected());

        // Give the new student every course already assigned to this section.
        // Course type and credit hours are copied from an existing student
        // whenever possible, so the new student's list matches the section.
        copySectionCoursesToStudent(newStudent, section);

        // Add student to both master lists
        students.add(newStudent);
        users.add(newStudent);

        // Save everything in portal.dat
        save();

        message("Student registered successfully!\n\n"
                + "Name: " + name
                + "\nUsername: " + username
                + "\nSection: " + section);
    }


    // ---------- Section helpers (access control lives here) ----------
    // Returns only the students of one section. Teachers use this,
    // so they can never reach another section's records.
    private ArrayList<Student> studentsIn(String section) {
        ArrayList<Student> list = new ArrayList<>();
        for (Student s : students) {
            if (section.equals(s.getSection())) list.add(s);
        }
        return list;
    }

    private String sectionOf(Person p) {
        if (p instanceof Student) return ((Student) p).getSection();
        if (p instanceof Teacher) return ((Teacher) p).getSection();
        return "-";
    }

    private String teacherFor(String section) {
        for (Person p : users) {
            if (p instanceof Teacher
                    && section.equals(((Teacher) p).getSection())) {
                return p.getName();
            }
        }
        return "Unassigned";
    }
    // Throws an exception if the section already has a teacher,
// or if the teacher already teaches another section.
    private void checkAssignment(Teacher chosen, String section)
            throws AssignmentException {
        for (Person p : users) {
            if (p instanceof Teacher && p != chosen
                    && ((Teacher) p).teaches(section)) {
                throw new AssignmentException("Section " + section
                        + " is already assigned to " + p.getName() + ".");
            }
        }
        if (!chosen.getSections().isEmpty()
                && !chosen.teaches(section)) {
            throw new AssignmentException(chosen.getName()
                    + " already teaches Section " + chosen.sectionList()
                    + ". One teacher can teach only one section.");
        }
    }

    private void assignStudentSection() {
        if (students.isEmpty()) return;
        JComboBox<String> who = new JComboBox<>();
        for (Student s : students) {
            who.addItem(s.getName() + " (Section " + s.getSection() + ")");
        }
        JComboBox<String> sec = new JComboBox<>(SECTIONS);
        Object[] fields = {"Student:", who, "New section:", sec};
        int answer = JOptionPane.showConfirmDialog(this, fields,
                "Assign Student Section", JOptionPane.OK_CANCEL_OPTION);
        if (answer == JOptionPane.OK_OPTION) {
            students.get(who.getSelectedIndex())
                    .setSection((String) sec.getSelectedItem());
            save();
            message("Student section updated.");
        }
    }

    private void assignTeacherSection() {
        ArrayList<Teacher> teachers = new ArrayList<>();
        for (Person p : users) {
            if (p instanceof Teacher) teachers.add((Teacher) p);
        }
        if (teachers.isEmpty()) {
            message("No teachers found.");
            return;
        }

        JComboBox<String> who = new JComboBox<>();
        for (Teacher t : teachers) {
            who.addItem(t.getName() + " (Section "
                    + (t.sectionList().isEmpty() ? "none" : t.sectionList()) + ")");
        }
        JComboBox<String> sec = new JComboBox<>(SECTIONS);
        Object[] fields = {"Teacher:", who, "Section:", sec};
        int answer = JOptionPane.showConfirmDialog(this, fields,
                "Assign Teacher Section", JOptionPane.OK_CANCEL_OPTION);
        if (answer != JOptionPane.OK_OPTION) return;

        Teacher chosen = teachers.get(who.getSelectedIndex());
        String section = (String) sec.getSelectedItem();
        try {
            checkAssignment(chosen, section);
        } catch (AssignmentException ex) {
            message("Error: " + ex.getMessage());
            return;
        }
        ArrayList<String> one = new ArrayList<>();
        one.add(section);
        chosen.setSections(one);
        save();
        message("Teacher assigned to Section " + section + ".");
    }
    // Admin edits a student's name, roll number, semester and section.
    private void updateProfile() {
        if (students.isEmpty()) return;
        JComboBox<String> who = new JComboBox<>();
        for (Student s : students) {
            who.addItem(s.getName() + " (ID " + s.getId() + ")");
        }
        JTextField name = new JTextField(16);
        JTextField roll = new JTextField(16);
        JTextField semester = new JTextField(16);
        JComboBox<String> sec = new JComboBox<>(SECTIONS);

        // Fill the fields with the selected student's current details.
        Runnable fill = () -> {
            Student s = students.get(who.getSelectedIndex());
            name.setText(s.getName());
            roll.setText(s.getRollNumber());
            semester.setText(String.valueOf(s.getSemester()));
            sec.setSelectedItem(s.getSection());
        };
        fill.run();
        who.addActionListener(e -> fill.run());

        Object[] fields = {"Student:", who, "Name:", name,
                "Roll number:", roll, "Semester (1-8):", semester,
                "Section:", sec};
        int answer = JOptionPane.showConfirmDialog(this, fields,
                "Update Student Profile", JOptionPane.OK_CANCEL_OPTION);
        if (answer != JOptionPane.OK_OPTION) return;

        try {
            int sem = Integer.parseInt(semester.getText().trim());
            if (sem < 1 || sem > 8 || name.getText().trim().isEmpty()) {
                message("Enter a name and a semester between 1 and 8.");
                return;
            }
            Student s = students.get(who.getSelectedIndex());
            s.setName(name.getText().trim());
            s.setRollNumber(roll.getText().trim());
            s.setSemester(sem);
            s.setSection((String) sec.getSelectedItem());
            save();
            message("Profile updated.");
        } catch (NumberFormatException ex) {
            message("Semester must be a number.");
        }
    }

    // Teachers search only their section. Admin searches everyone.
    private void searchStudent(Person user) {
        String typed = JOptionPane.showInputDialog(this,
                "Enter student ID, name or roll number:");
        if (typed == null || typed.trim().isEmpty()) return;
        String key = typed.trim().toLowerCase();

        ArrayList<Student> pool = user instanceof Teacher
                ? studentsIn(((Teacher) user).getSection()) : students;
        ArrayList<Student> hits = new ArrayList<>();
        for (Student s : pool) {
            if (String.valueOf(s.getId()).equals(key)
                    || s.getName().toLowerCase().contains(key)
                    || s.getRollNumber().toLowerCase().equals(key)) {
                hits.add(s);
            }
        }
        if (hits.isEmpty()) {
            message("No student found.");
        } else if (hits.size() == 1) {
            text("Student Profile", profileText(hits.get(0)));
        } else {
            table("Search Results", STUDENT_COLUMNS, studentRows(hits));
        }
    }

    private String profileText(Student s) {
        String text = "Name: " + s.getName()
                + "\nStudent ID: " + s.getId()
                + "\nRoll number: " + s.getRollNumber()
                + "\nSection: " + s.getSection()
                + "\nSemester: " + s.getSemester()
                + "\nType: " + (s instanceof ScholarshipStudent
                ? "Scholarship" : "Regular")
                + "\nFee status: " + (s.isFeePaid() ? "Paid" : "Unpaid")
                + "\nAttendance: " + percentText(s)
                + "\n\nCOURSES\n" + s.courseList()
                + "\nMARKS\n";
        for (Assessment a : s.assessments) {
            text += (a.courseName == null || a.courseName.isEmpty()
                    ? "Course not specified" : a.courseName)
                    + " - " + a.details() + "\n";
        }
        if (s.assessments.isEmpty()) text += "No marks added yet.\n";
        return text;
    }

    // ---------- Attendance ----------
    private void markAttendance(Teacher teacher) {
        ArrayList<Student> mine = studentsIn(teacher.getSection());
        if (mine.isEmpty()) {
            message("No students in Section " + teacher.getSection() + " yet.");
            return;
        }
        JComboBox<String> who = new JComboBox<>();
        for (Student s : mine) who.addItem(s.getName());
        JComboBox<String> status = new JComboBox<>(new String[]{"Present", "Absent"});
        JTextField date = new JTextField(LocalDate.now().toString(), 12);
        Object[] fields = {"Student:", who, "Status:", status,
                "Date (YYYY-MM-DD):", date};
        int answer = JOptionPane.showConfirmDialog(this, fields,
                "Mark Attendance", JOptionPane.OK_CANCEL_OPTION);
        if (answer != JOptionPane.OK_OPTION) return;

        String day = date.getText().trim();
        if (day.isEmpty()) {
            message("Enter a date.");
            return;
        }
        mine.get(who.getSelectedIndex())
                .addAttendance(new AttendanceRecord(day, status.getSelectedIndex() == 0));
        save();
        message("Attendance saved.");
    }

    private void attendanceReport(String heading, ArrayList<Student> list) {
        Object[][] rows = new Object[list.size()][];
        for (int i = 0; i < rows.length; i++) {
            Student s = list.get(i);
            int present = 0;
            for (AttendanceRecord r : s.attendance) {
                if (r.isPresent()) present++;
            }
            rows[i] = new Object[]{s.getName(), s.getRollNumber(), present,
                    s.attendance.size() - present, percentText(s)};
        }
        table(heading, new String[]{"Student", "Roll", "Present", "Absent",
                "Attendance"}, rows);
    }

    private void myAttendance(Student me) {
        Object[][] rows = new Object[me.attendance.size()][];
        for (int i = 0; i < rows.length; i++) {
            AttendanceRecord r = me.attendance.get(i);
            rows[i] = new Object[]{r.getDate(),
                    r.isPresent() ? "Present" : "Absent"};
        }
        JLabel summary = bold("Attendance: " + percentText(me), 16);
        JPanel body = new JPanel(new BorderLayout(0, 16));
        body.setOpaque(false);
        body.add(summary, BorderLayout.NORTH);
        body.add(tableComp(new String[]{"Date", "Status"}, rows), BorderLayout.CENTER);
        page("My Attendance", body);
    }

    private String percentText(Student s) {
        double p = s.attendancePercent();
        return p < 0 ? "No records yet" : String.format("%.1f%%", p);
    }

    // ---------- Fees ----------
    private void markFeeStatus() {
        if (students.isEmpty()) return;
        JComboBox<String> who = new JComboBox<>();
        for (Student s : students) {
            who.addItem(s.getName() + " (Section " + s.getSection() + ")");
        }
        JComboBox<String> status = new JComboBox<>(new String[]{"Paid", "Unpaid"});
        Object[] fields = {"Student:", who, "Fee status:", status};
        int answer = JOptionPane.showConfirmDialog(this, fields,
                "Mark Fee Status", JOptionPane.OK_CANCEL_OPTION);
        if (answer == JOptionPane.OK_OPTION) {
            students.get(who.getSelectedIndex())
                    .setFeePaid(status.getSelectedIndex() == 0);
            save();
            message("Fee status updated.");
        }
    }

    // ---------- Courses (admin-only assignment) ----------
    // Admin assigns a course to a teacher; students in that teacher's section
    // receive the same course in their course list.
    private void assignCourse(Admin admin) {
        JComboBox<String> sectionChoice = new JComboBox<>(SECTIONS);
        int answer = JOptionPane.showConfirmDialog(this,
                new Object[]{"Choose section:", sectionChoice},
                "Assign Course", JOptionPane.OK_CANCEL_OPTION);
        if (answer != JOptionPane.OK_OPTION) return;

        String section = (String) sectionChoice.getSelectedItem();
        ArrayList<Teacher> sectionTeachers = new ArrayList<>();
        for (Person person : users) {
            if (person instanceof Teacher && ((Teacher) person).teaches(section)) {
                sectionTeachers.add((Teacher) person);
            }
        }
        if (sectionTeachers.isEmpty()) {
            message("No teacher is assigned to Section " + section + ". Assign a teacher first.");
            return;
        }

        JComboBox<Teacher> teacherChoice = new JComboBox<>();
        for (Teacher teacher : sectionTeachers) teacherChoice.addItem(teacher);
        teacherChoice.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                                                          int index, boolean selected, boolean focus) {
                super.getListCellRendererComponent(list, value, index, selected, focus);
                if (value instanceof Teacher) setText(((Teacher) value).getName());
                return this;
            }
        });

        JTextField courseNameField = new JTextField(16);
        JComboBox<String> typeChoice = new JComboBox<>(new String[]{"Theory", "Lab"});
        JTextField creditsField = new JTextField("3", 16);
        Object[] fields = {"Section:", section, "Teacher:", teacherChoice,
                "Course name:", courseNameField, "Course type:", typeChoice,
                "Credit hours:", creditsField};
        int result = JOptionPane.showConfirmDialog(this, fields,
                "Assign Course to Teacher", JOptionPane.OK_CANCEL_OPTION);
        if (result != JOptionPane.OK_OPTION) return;

        String courseName = courseNameField.getText().trim();
        if (courseName.isEmpty()) {
            message("Enter a course name.");
            return;
        }
        int hours;
        try {
            hours = Integer.parseInt(creditsField.getText().trim());
        } catch (NumberFormatException ex) {
            message("Credit hours must be a number.");
            return;
        }
        if (hours <= 0) {
            message("Credit hours must be more than zero.");
            return;
        }

        Teacher selectedTeacher = (Teacher) teacherChoice.getSelectedItem();
        if (selectedTeacher == null) {
            message("Select a teacher.");
            return;
        }

        // Check whether this course is already linked to any teacher in this section.
        for (Teacher existingTeacher : sectionTeachers) {
            if (existingTeacher.teachesCourse(courseName)) {
                // The course is already assigned. Repair any missing student course
                // records instead of creating another assignment.
                Course existingCourse = findCourseInSection(section, courseName);
                if (existingCourse == null) {
                    existingCourse = typeChoice.getSelectedIndex() == 0
                            ? new TheoryCourse(courseName, hours)
                            : new LabCourse(courseName, hours);
                }
                int repaired = 0;
                for (Student student : studentsIn(section)) {
                    if (!student.hasCourse(courseName)
                            && student.addCourse(copyCourse(existingCourse))) {
                        repaired++;
                    }
                }
                if (repaired > 0) save();
                message("Course \"" + courseName + "\" is already assigned to Section "
                        + section + ". No duplicate assignment was created."
                        + (repaired > 0 ? " Missing student course records were repaired." : ""));
                return;
            }
        }

        // Older saved portal.dat files may contain a course in students' course
        // lists even though the teacher's assignedCourses list is empty. Treat
        // that as an existing course record and link it to the selected teacher,
        // rather than incorrectly rejecting it as a duplicate.
        Course existingCourse = findCourseInSection(section, courseName);
        if (existingCourse != null) {
            selectedTeacher.assignCourse(courseName);
            int added = 0;
            for (Student student : studentsIn(section)) {
                if (!student.hasCourse(courseName)
                        && student.addCourse(copyCourse(existingCourse))) {
                    added++;
                }
            }
            save();
            message("Existing course \"" + courseName + "\" was linked to "
                    + selectedTeacher.getName() + " and synchronized with Section "
                    + section + ". Missing student records added: " + added + ".");
            return;
        }

        // This is a genuinely new course for this section.
        Course newCourse = typeChoice.getSelectedIndex() == 0
                ? new TheoryCourse(courseName, hours)
                : new LabCourse(courseName, hours);
        selectedTeacher.assignCourse(courseName);

        int added = 0;
        for (Student student : studentsIn(section)) {
            if (student.addCourse(copyCourse(newCourse))) added++;
        }
        save();
        message(courseName + " assigned to " + selectedTeacher.getName()
                + " and added to " + added + " student(s) in Section " + section + ".");
    }

    // Finds a matching course already stored for any student in a section.
    // This is used to reconcile older saved data with the teacher course list.
    private Course findCourseInSection(String section, String courseName) {
        for (Student student : studentsIn(section)) {
            for (Course course : student.getCourses()) {
                if (course != null && course.courseName != null
                        && course.courseName.trim().equalsIgnoreCase(courseName.trim())) {
                    return course;
                }
            }
        }
        return null;
    }

    // Creates an independent course object for each student's course list.
    private Course copyCourse(Course course) {
        if (course instanceof LabCourse) {
            return new LabCourse(course.courseName, course.creditHours);
        }
        return new TheoryCourse(course.courseName, course.creditHours);
    }

    private boolean hasCourse(Student s, String courseName) {
        return s != null && s.hasCourse(courseName);
    }

    // Copies the courses already assigned to a section into a newly
    // registered student. Existing students provide the original course
    // type and credit-hour details.
    private void copySectionCoursesToStudent(Student newStudent, String section) {
        // First copy the course records already held by students in this
        // section. This also supports older portal.dat files where teacher
        // course assignments were not saved separately.
        for (Student existingStudent : studentsIn(section)) {
            for (Course course : existingStudent.getCourses()) {
                if (course instanceof LabCourse) {
                    newStudent.addCourse(new LabCourse(course.courseName,
                            course.creditHours));
                } else if (course instanceof TheoryCourse) {
                    newStudent.addCourse(new TheoryCourse(course.courseName,
                            course.creditHours));
                }
            }
        }

        ArrayList<Teacher> sectionTeachers = new ArrayList<>();
        for (Person person : users) {
            if (person instanceof Teacher && ((Teacher) person).teaches(section)) {
                sectionTeachers.add((Teacher) person);
            }
        }

        for (Teacher teacher : sectionTeachers) {
            for (String assignedCourseName : teacher.getAssignedCourses()) {
                if (newStudent.hasCourse(assignedCourseName)) continue;

                Course matchingCourse = null;
                for (Student existingStudent : studentsIn(section)) {
                    for (Course course : existingStudent.getCourses()) {
                        if (course.courseName != null
                                && course.courseName.equalsIgnoreCase(assignedCourseName)) {
                            matchingCourse = course;
                            break;
                        }
                    }
                    if (matchingCourse != null) break;
                }

                if (matchingCourse instanceof LabCourse) {
                    newStudent.addCourse(new LabCourse(matchingCourse.courseName,
                            matchingCourse.creditHours));
                } else if (matchingCourse instanceof TheoryCourse) {
                    newStudent.addCourse(new TheoryCourse(matchingCourse.courseName,
                            matchingCourse.creditHours));
                } else {
                    // Fallback for older data where the teacher has a course
                    // name but no existing student record contains its details.
                    newStudent.addCourse(new TheoryCourse(assignedCourseName, 3));
                }
            }
        }
    }

    // ---------- Notices ----------
    private void postNotice(Person user) {
        JComboBox<String> target = new JComboBox<>();
        if (user instanceof Admin) {
            target.addItem("All sections");
            for (String s : SECTIONS) target.addItem("Section " + s);
        } else {
            target.addItem("Section " + ((Teacher) user).getSection());
        }
        JTextArea text = new JTextArea(4, 28);
        text.setLineWrap(true);
        text.setWrapStyleWord(true);
        Object[] fields = {"Send to:", target, "Message:", new JScrollPane(text)};
        int answer = JOptionPane.showConfirmDialog(this, fields,
                "Post Notice", JOptionPane.OK_CANCEL_OPTION);
        if (answer != JOptionPane.OK_OPTION) return;

        String msg = text.getText().trim();
        if (msg.isEmpty()) {
            message("The notice is empty.");
            return;
        }
        int idx = target.getSelectedIndex();
        String code;
        if (user instanceof Admin) {
            code = idx == 0 ? "All" : SECTIONS[idx - 1];
        } else {
            code = ((Teacher) user).getSection();
        }
        notices.add(new Notice(code, msg, user.getName(),
                LocalDate.now().toString()));
        save();
        message("Notice posted.");
    }

    // Admin sees every notice. Teachers and students see All plus their section.
    private void noticeBoard(Person user) {
        String section = user instanceof Student ? ((Student) user).getSection()
                : user instanceof Teacher ? ((Teacher) user).getSection() : null;
        ArrayList<Notice> visible = new ArrayList<>();
        for (Notice n : notices) {
            if (user instanceof Admin || n.visibleTo(section == null ? "" : section)) {
                visible.add(n);
            }
        }
        Object[][] rows = new Object[visible.size()][];
        for (int i = 0; i < rows.length; i++) {
            Notice n = visible.get(i);
            String to = n.getTarget().equals("All") ? "All sections"
                    : "Section " + n.getTarget();
            rows[i] = new Object[]{n.getDate(), to, n.getMessage(), n.getPostedBy()};
        }
        table("Notice Board", new String[]{"Date", "For", "Message", "Posted by"}, rows);
    }

    // ---------- Reports ----------
    private void reportTable(String heading, ArrayList<Student> list) {
        Object[][] rows = new Object[list.size()][];
        for (int i = 0; i < rows.length; i++) {
            Student s = list.get(i);
            rows[i] = new Object[]{s.getId(), s.getName(), s.getRollNumber(),
                    s.getSection(), marksText(s), percentText(s),
                    s.isFeePaid() ? "Paid" : "Unpaid"};
        }
        table(heading, new String[]{"ID", "Name", "Roll", "Section",
                "Marks", "Attendance", "Fee Status"}, rows);
    }

    private String marksText(Student s) {
        double got = 0, total = 0;
        for (Assessment a : s.assessments) {
            got += a.obtainedMarks;
            total += a.totalMarks;
        }
        return got + " / " + total;
    }

    // ---------- Pages ----------
    private void home(Person user) {
        RoundedPanel welcome = new RoundedPanel(WHITE, 12);
        welcome.setLayout(new BoxLayout(welcome, BoxLayout.Y_AXIS));
        welcome.setBorder(BorderFactory.createEmptyBorder(22, 26, 22, 26));

        JLabel name = bold("Welcome, " + user.getName() + "!", 26);
        RoundedPanel badge = pill(roleBadge(user));
        JLabel msg = label(user.dashboard(), 14);
        name.setAlignmentX(Component.LEFT_ALIGNMENT);
        badge.setAlignmentX(Component.LEFT_ALIGNMENT);
        msg.setAlignmentX(Component.LEFT_ALIGNMENT);
        badge.setMaximumSize(badge.getPreferredSize());

        welcome.add(name);
        welcome.add(Box.createVerticalStrut(8));
        welcome.add(badge);
        welcome.add(Box.createVerticalStrut(10));
        welcome.add(msg);

        String[][] stats = statsFor(user);
        JPanel grid = new JPanel(new GridLayout(1, 3, 14, 14));
        grid.setOpaque(false);
        for (String[] s : stats) grid.add(statCard(s[0], s[1]));
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(grid, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 16));
        body.setOpaque(false);
        body.add(welcome, BorderLayout.NORTH);
        body.add(top, BorderLayout.CENTER);
        page("Home", body);
    }

    private String[][] statsFor(Person user) {
        if (user instanceof Student) {
            Student s = (Student) user;
            return new String[][]{
                    {String.valueOf(s.courses.size()), "Registered courses"},
                    {resultPercent(s) + "%", "Overall result"},
                    {percentText(s), "Attendance"}};
        }
        if (user instanceof Teacher) {
            Teacher t = (Teacher) user;
            ArrayList<Student> mine = studentsIn(t.getSection());
            int entries = 0;
            for (Student s : mine) entries += s.assessments.size();
            return new String[][]{
                    {String.valueOf(mine.size()),
                            "Students in Section " + t.getSection()},
                    {String.valueOf(entries), "Assessments entered"},
                    {"Section " + t.getSection(), "Your section"}};
        }
        if (user instanceof Accountant) {
            double fees = 0;
            int unpaid = 0;
            for (Student s : students) {
                if (s.isFeePaid()) fees += s.calculateFee();
                else unpaid++;
            }
            return new String[][]{
                    {String.valueOf(students.size()), "Students (all sections)"},
                    {String.format("Rs. %,.0f", fees), "Collected fees"},
                    {String.valueOf(unpaid), "Unpaid students"}};
        }
        return new String[][]{
                {String.valueOf(users.size()), "User accounts"},
                {String.valueOf(students.size()), "Students"},
                {String.valueOf(SECTIONS.length), "Sections"}};
    }

    private String roleBadge(Person user) {
        if (user instanceof Student) {
            Student s = (Student) user;
            String type = s instanceof ScholarshipStudent
                    ? "Scholarship Student" : "Regular Student";
            return type + " - Section " + s.getSection();
        }
        if (user instanceof Teacher) {
            return "Teacher - Section " + ((Teacher) user).getSection();
        }
        if (user instanceof Accountant) return "Accountant";
        return "Administrator";
    }

    private int resultPercent(Student s) {
        double got = 0, total = 0;
        for (Assessment a : s.assessments) {
            got += a.obtainedMarks;
            total += a.totalMarks;
        }
        return total == 0 ? 0 : (int) Math.round(got * 100 / total);
    }

    private void resultSummary(Student me) {
        double got = 0, total = 0;
        ArrayList<Object[]> rows = new ArrayList<>();
        for (Assessment a : me.assessments) {
            got += a.obtainedMarks;
            total += a.totalMarks;
            rows.add(new Object[]{a.courseName, a.title, a.obtainedMarks, a.totalMarks});
        }

        RoundedPanel card = new RoundedPanel(WHITE, 12);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));
        JLabel summary = bold("Marks obtained: " + got + " / " + total, 16);
        summary.setAlignmentX(Component.LEFT_ALIGNMENT);
        BarPanel bar = new BarPanel(resultPercent(me));
        bar.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(summary);
        card.add(Box.createVerticalStrut(12));
        card.add(bar);

        JPanel body = new JPanel(new BorderLayout(0, 16));
        body.setOpaque(false);
        body.add(card, BorderLayout.NORTH);
        body.add(tableComp(new String[]{"Course", "Assessment", "Obtained", "Total"},
                rows.toArray(new Object[0][])), BorderLayout.CENTER);
        page("Result Summary", body);
    }

    private void page(String heading, JComponent body) {
        content.removeAll();
        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.add(bold(heading, 24), BorderLayout.WEST);
        head.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, LINE),
                BorderFactory.createEmptyBorder(0, 0, 10, 0)));

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.setBorder(BorderFactory.createEmptyBorder(16, 0, 0, 0));
        wrap.add(body, BorderLayout.CENTER);

        content.add(head, BorderLayout.NORTH);
        content.add(wrap, BorderLayout.CENTER);
        content.revalidate();
        content.repaint();
    }

    private void text(String heading, String words) {
        JTextArea area = new JTextArea(words);
        area.setEditable(false);
        area.setFont(new Font("SansSerif", Font.PLAIN, 15));
        area.setForeground(CHARCOAL);
        area.setBackground(WHITE);
        area.setMargin(new Insets(15, 15, 15, 15));
        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(BorderFactory.createLineBorder(LINE));
        page(heading, scroll);
    }

    private void table(String heading, String[] columns, Object[][] rows) {
        page(heading, tableComp(columns, rows));
    }

    // Styled table: navy header, charcoal text, alternating rows.
    private JScrollPane tableComp(String[] columns, Object[][] rows) {
        JTable t = new JTable(rows, columns) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        t.setRowHeight(32);
        t.setForeground(CHARCOAL);
        t.setBackground(WHITE);
        t.setSelectionForeground(CHARCOAL);
        t.setSelectionBackground(HIGHLIGHT);
        t.setGridColor(LINE);
        t.setShowVerticalLines(false);
        t.setIntercellSpacing(new Dimension(0, 1));
        t.setFillsViewportHeight(true);

        DefaultTableCellRenderer cell = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl,
                                                           Object value, boolean selected, boolean focus,
                                                           int row, int col) {
                super.getTableCellRendererComponent(tbl, value, selected,
                        focus, row, col);
                setOpaque(true);
                setForeground(CHARCOAL);
                setBackground(selected ? HIGHLIGHT
                        : (row % 2 == 0 ? WHITE : ROW_ALT));
                setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
                return this;
            }
        };
        t.setDefaultRenderer(Object.class, cell);
        t.setDefaultRenderer(Number.class, cell);

        DefaultTableCellRenderer head = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl,
                                                           Object value, boolean selected, boolean focus,
                                                           int row, int col) {
                super.getTableCellRendererComponent(tbl, value, selected,
                        focus, row, col);
                setOpaque(true);
                setBackground(NAVY);
                setForeground(WHITE);
                setFont(new Font("SansSerif", Font.BOLD, 13));
                setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
                return this;
            }
        };
        t.getTableHeader().setDefaultRenderer(head);
        t.getTableHeader().setPreferredSize(new Dimension(0, 36));

        JScrollPane scroll = new JScrollPane(t);
        scroll.getViewport().setBackground(WHITE);
        scroll.setBorder(BorderFactory.createLineBorder(LINE));
        return scroll;
    }

    // Shows only the assessments of the chosen class.
    private void marks(String heading, Student st,
                       Class<? extends Assessment> type) {
        ArrayList<Object[]> rows = new ArrayList<>();
        for (Assessment a : st.assessments) {
            if (type.isInstance(a)) {
                rows.add(new Object[]{a.courseName, a.title, a.obtainedMarks, a.totalMarks});
            }
        }
        table(heading, new String[]{"Course", "Assessment", "Obtained", "Total"},
                rows.toArray(new Object[0][]));
    }

    private Object[][] studentRows(ArrayList<Student> list) {
        Object[][] rows = new Object[list.size()][];
        for (int i = 0; i < rows.length; i++) {
            Student st = list.get(i);
            rows[i] = new Object[]{st.getId(), st.getName(), st.getRollNumber(),
                    st.getSection(),
                    st instanceof ScholarshipStudent ? "Scholarship" : "Regular",
                    (long) st.calculateFee(),
                    st.isFeePaid() ? "Paid" : "Unpaid"};
        }
        return rows;
    }

    // ---------- Add Marks (course-wise) ----------
    private void addMarks(Teacher teacher) {
        ArrayList<Student> mine = studentsIn(teacher.getSection());
        ArrayList<String> assignedCourses = teacher.getAssignedCourses();
        if (assignedCourses.isEmpty()) {
            message("No courses have been assigned to you yet. Please contact the Admin.");
            return;
        }
        if (mine.isEmpty()) {
            message("No students in Section " + teacher.getSection() + " yet.");
            return;
        }

        JDialog dialog = new JDialog(this, "Add Marks", true);
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(4, 0, 0, 0, BLUE),
                BorderFactory.createEmptyBorder(20, 24, 20, 24)));

        JComboBox<String> courseChoice = new JComboBox<>();
        for (String course : assignedCourses) courseChoice.addItem(course);
        JComboBox<String> who = new JComboBox<>();
        for (Student student : mine) who.addItem(student.getName());
        JComboBox<String> kind = new JComboBox<>(new String[]{
                "Midterm (30)", "Final Exam (50)", "Quiz (10)"});
        JTextField marks = new JTextField();
        styleInput(courseChoice);
        styleInput(who);
        styleInput(kind);
        styleInput(marks);

        JLabel heading = bold("Add Course-wise Marks", 18);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(heading);
        card.add(Box.createVerticalStrut(14));
        addRow(card, label("Course", 13));
        addRow(card, courseChoice);
        card.add(Box.createVerticalStrut(8));
        addRow(card, label("Student", 13));
        addRow(card, who);
        card.add(Box.createVerticalStrut(8));
        addRow(card, label("Assessment", 13));
        addRow(card, kind);

        JLabel assessmentStatus = label("", 12);
        assessmentStatus.setForeground(new Color(0xB54747));
        assessmentStatus.setAlignmentX(Component.LEFT_ALIGNMENT);

        Runnable refreshAssessmentStatus = () -> {
            Student selected = mine.get(who.getSelectedIndex());
            String selectedCourse = (String) courseChoice.getSelectedItem();
            Assessment chosenType = newAssessment(kind.getSelectedIndex());
            boolean alreadyEntered = false;
            for (Assessment existing : selected.assessments) {
                if (existing.getClass().equals(chosenType.getClass())
                        && existing.courseName != null
                        && existing.courseName.equalsIgnoreCase(selectedCourse)) {
                    alreadyEntered = true;
                    break;
                }
            }
            assessmentStatus.setText(alreadyEntered
                    ? chosenType.title + " marks for " + selectedCourse
                    + " are already saved for " + selected.getName() + "."
                    : "No " + chosenType.title + " marks entered for this course yet.");
        };
        who.addActionListener(e -> refreshAssessmentStatus.run());
        courseChoice.addActionListener(e -> refreshAssessmentStatus.run());
        kind.addActionListener(e -> refreshAssessmentStatus.run());
        refreshAssessmentStatus.run();

        card.add(Box.createVerticalStrut(5));
        card.add(assessmentStatus);
        card.add(Box.createVerticalStrut(8));
        addRow(card, label("Obtained marks", 13));
        addRow(card, marks);
        card.add(Box.createVerticalStrut(18));

        RoundButton cancelBtn = new RoundButton("Cancel", BUTTON_GREY, CHARCOAL, 8);
        RoundButton okBtn = new RoundButton("Save Marks", TEAL, WHITE, 8);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setOpaque(false);
        buttons.setAlignmentX(Component.LEFT_ALIGNMENT);
        buttons.add(cancelBtn);
        buttons.add(okBtn);
        card.add(buttons);

        cancelBtn.addActionListener(e -> dialog.dispose());
        okBtn.addActionListener(e -> {
            try {
                String selectedCourse = (String) courseChoice.getSelectedItem();
                Assessment assessment = newAssessment(kind.getSelectedIndex(), selectedCourse);
                double value = Double.parseDouble(marks.getText().trim());
                if (!assessment.setObtainedMarks(value)) {
                    message("Marks must be between 0 and " + assessment.totalMarks);
                    return;
                }
                Student selectedStudent = mine.get(who.getSelectedIndex());
                for (Assessment existing : selectedStudent.assessments) {
                    if (existing.getClass().equals(assessment.getClass())
                            && existing.courseName != null
                            && existing.courseName.equalsIgnoreCase(selectedCourse)) {
                        message(assessment.title + " marks for " + selectedCourse
                                + " have already been entered for "
                                + selectedStudent.getName() + ". You cannot enter them again.");
                        return;
                    }
                }
                selectedStudent.addAssessment(assessment);
                save();
                dialog.dispose();
                message("Marks added successfully for " + selectedCourse + ".");
            } catch (NumberFormatException ex) {
                message("Please enter a valid number for obtained marks.");
            }
        });

        dialog.add(card, BorderLayout.CENTER);
        dialog.pack();
        dialog.setSize(Math.max(dialog.getWidth(), 520),
                Math.max(dialog.getHeight(), 460));
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    // Polymorphism: one Assessment reference, different concrete types.
    private Assessment newAssessment(int kind) {
        return newAssessment(kind, "");
    }

    private Assessment newAssessment(int kind, String courseName) {
        if (kind == 0) return new Midterm(courseName);
        if (kind == 1) return new FinalExam(courseName);
        return new Quiz(courseName);
    }

    // ---------- Helpers ----------
    private RoundedPanel pill(String words) {
        RoundedPanel p = new RoundedPanel(YELLOW, 14);
        p.setLayout(new FlowLayout(FlowLayout.CENTER, 12, 4));
        p.add(label(words, 12, true));
        return p;
    }

    private JPanel statCard(String value, String caption) {
        RoundedPanel card = new RoundedPanel(WHITE, 12);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        JLabel v = bold(value, 24);
        JLabel c = label(caption, 12);
        v.setAlignmentX(Component.LEFT_ALIGNMENT);
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(v);
        card.add(Box.createVerticalStrut(4));
        card.add(c);
        return card;
    }

    // Demo only: nothing is sent to a printer.
    private void printItem(String name) {
        navItem(name, () -> message("Print successful!"));
    }

    private void styleInput(JComponent c) {
        c.setBackground(WHITE);
        c.setForeground(CHARCOAL);
        c.setFont(new Font("SansSerif", Font.PLAIN, 14));
        c.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LINE),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)));
    }

    private void addRow(JPanel p, JComponent c) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        if (c instanceof JTextField || c instanceof JComboBox) {
            c.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        }
        p.add(c);
    }

    private JLabel label(String words, int size) {
        return label(words, size, false);
    }

    private JLabel label(String words, int size, boolean bold) {
        JLabel l = new JLabel(words);
        l.setFont(new Font("SansSerif", bold ? Font.BOLD : Font.PLAIN, size));
        l.setForeground(CHARCOAL);
        return l;
    }

    private JLabel bold(String words, int size) {
        return label(words, size, true);
    }

    private JLabel lightLabel(String words, int size, boolean heading) {
        JLabel l = new JLabel(words);
        l.setFont(new Font("SansSerif", heading ? Font.BOLD : Font.PLAIN, size));
        l.setForeground(heading ? WHITE : LIGHT_TEXT);
        return l;
    }

    private JLabel linkLabel(String words) {
        JLabel l = new JLabel("<html><u>" + words + "</u></html>");
        l.setForeground(LINK);
        l.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return l;
    }

    private void save() {
        try {
            FileManager.save(users, students, notices);
        } catch (IOException e) {
            message("Could not save: " + e.getMessage());
        }
    }

    private void message(String words) {
        JOptionPane.showMessageDialog(this, words);
    }

    private Student chooseStudent() {
        JComboBox<String> box = new JComboBox<>();
        for (Student student : students) box.addItem(student.getName());
        int answer = JOptionPane.showConfirmDialog(this, box,
                "Select student", JOptionPane.OK_CANCEL_OPTION);
        return answer == JOptionPane.OK_OPTION
                ? students.get(box.getSelectedIndex()) : null;
    }
}

// Rounded white (or coloured) card used across the blue theme.
class RoundedPanel extends JPanel {
    private final Color fill;
    private final int radius;

    RoundedPanel(Color fill, int radius) {
        this.fill = fill;
        this.radius = radius;
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(fill);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
        g2.dispose();
        super.paintComponent(g);
    }
}

// Button with rounded corners and a flat colour.
class RoundButton extends JButton {
    private final int radius;

    RoundButton(String text, Color bg, Color fg, int radius) {
        super(text);
        this.radius = radius;
        setBackground(bg);
        setForeground(fg);
        setFont(new Font("SansSerif", Font.BOLD, 13));
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(getBackground());
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
        g2.dispose();
        super.paintComponent(g);
    }
}

// Progress bar with a blue-to-teal gradient, as in the mockup.
class BarPanel extends JPanel {
    private final int percent;

    BarPanel(int percent) {
        this.percent = Math.max(0, Math.min(100, percent));
        setOpaque(false);
        setPreferredSize(new Dimension(400, 22));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight();
        g2.setColor(new Color(0xE9EEF6));
        g2.fillRoundRect(0, 0, w, h, h, h);
        int fill = w * percent / 100;
        if (fill > 0) {
            g2.setPaint(new GradientPaint(0, 0, new Color(0x3B7DDD),
                    fill, 0, new Color(0x5BA9A4)));
            g2.fillRoundRect(0, 0, fill, h, h, h);
        }
        g2.dispose();
    }
}

// Left half of the login screen: your picture, or the illustration if no picture is found.
class LoginArt extends JPanel {

    // Name of the picture file, next to StudentPortal.java
    private static final String PICTURE = "front.jpg";
    private final Image picture;

    LoginArt() {
        File file = new File(PICTURE);
        picture = file.exists() ? new ImageIcon(file.getAbsolutePath()).getImage() : null;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight();

        if (picture != null) {
            // Fill the panel and keep the picture's proportions (crops the edges if needed)
            int iw = picture.getWidth(null), ih = picture.getHeight(null);
            double scale = 0.5 *Math.max((double) w / iw, (double) h / ih);
            int dw = (int) (iw * scale), dh = (int) (ih * scale);
            g2.drawImage(picture, (w - dw) / 2, (h - dh) / 2, dw, dh, null);
        } else {
            drawIllustration(g2, w, h);
        }

        // Logo, top-left
        g2.setColor(new Color(0x3B7DDD));
        g2.setStroke(new BasicStroke(2f));
        g2.drawOval(24, 20, 34, 34);
        g2.fillPolygon(new int[]{33, 25, 41}, new int[]{28, 45, 45}, 3);
        g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
        g2.drawString("STUDENT", 68, 34);
        g2.drawString("PORTAL", 68, 48);

        // Footer
        g2.setColor(new Color(0x2B2B2B));
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        g2.drawString("Student Portal 2026", 24, h - 18);
        g2.dispose();
    }

    private void drawIllustration(Graphics2D g2, int w, int h) {
        int cx = w / 2, cy = h / 2 + 20;
        g2.setColor(new Color(0xF7FAFD));
        g2.fillRect(0, 0, w, h);
        g2.setColor(new Color(0xE4F0EE));
        g2.fillOval(cx - 150, cy - 130, 300, 260);
        g2.setColor(new Color(0x3B7DDD));
        g2.fillRect(cx - 70, cy - 20, 140, 100);
        g2.setColor(new Color(0x1C2B4F));
        g2.fillPolygon(new int[]{cx - 85, cx, cx + 85},
                new int[]{cy - 20, cy - 75, cy - 20}, 3);
        g2.fillRect(cx - 14, cy + 40, 28, 40);
        g2.setColor(Color.WHITE);
        g2.fillRect(cx - 46, cy + 2, 16, 16);
        g2.fillRect(cx + 30, cy + 2, 16, 16);
        g2.setColor(new Color(0xF6C945));
        g2.fillOval(cx + 80, cy - 110, 28, 28);
        g2.setColor(new Color(0x5BA9A4));
        g2.fillRect(cx - 120, cy + 60, 34, 24);
        g2.fillOval(cx + 100, cy + 40, 16, 16);
    }
}
