
import java.util.*;

// -------------------- Base Abstract Class -------------------- //
abstract class Person {

    protected int id;
    protected String name;
    protected String email;

    public Person(int id, String name, String email) {
        this.id = id;
        this.name = name;
        this.email = email;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public abstract void displayInfo();
}

// -------------------- Student Class (Dynamic subjects, no HashMap) -------------------- //
class Student extends Person {

    private final ArrayList<String> subjects = new ArrayList<>();
    private final ArrayList<ArrayList<Double>> grades = new ArrayList<>();
    private final ArrayList<Integer> totalSessions = new ArrayList<>();
    private final ArrayList<Integer> attendedSessions = new ArrayList<>();

    public Student(int id, String name, String email) {
        super(id, name, email);
    }

    public void addSubjectIfAbsent(String subject) {
        int idx = findSubjectIndex(subject);
        if (idx == -1) {
            subjects.add(subject);
            grades.add(new ArrayList<>());
            totalSessions.add(0);
            attendedSessions.add(0);
        }
    }

    public void addGrade(String subject, double mark) {
        addSubjectIfAbsent(subject);
        int index = findSubjectIndex(subject);
        grades.get(index).add(mark);
    }

    public void markAttendance(String subject, boolean present) {
        addSubjectIfAbsent(subject);
        int index = findSubjectIndex(subject);
        totalSessions.set(index, totalSessions.get(index) + 1);
        if (present) {
            attendedSessions.set(index, attendedSessions.get(index) + 1);
        }
    }

    private int findSubjectIndex(String subject) {
        for (int i = 0; i < subjects.size(); i++) {
            if (subjects.get(i).equalsIgnoreCase(subject)) {
                return i;
            }
        }
        return -1;
    }

    public double averageFor(String subject) {
        int index = findSubjectIndex(subject);
        if (index == -1) {
            return 0.0;
        }
        ArrayList<Double> g = grades.get(index);
        if (g.isEmpty()) {
            return 0.0;
        }
        double sum = 0.0;
        for (double v : g) {
            sum += v;
        }
        return sum / g.size();
    }

    public double overallAverage() {
        double total = 0.0;
        int counted = 0;
        for (int i = 0; i < subjects.size(); i++) {
            ArrayList<Double> g = grades.get(i);
            if (!g.isEmpty()) {
                double sum = 0.0;
                for (double v : g) {
                    sum += v;
                }
                total += (sum / g.size());
                counted++;
            }
        }
        return counted == 0 ? 0.0 : total / counted;
    }

    public double attendancePercent(String subject) {
        int index = findSubjectIndex(subject);
        if (index == -1) {
            return 0.0;
        }
        int total = totalSessions.get(index);
        int attended = attendedSessions.get(index);
        if (total == 0) {
            return 0.0;
        }
        return (attended * 100.0) / total;
    }

    @Override
    public void displayInfo() {
        System.out.println("Student: " + name + " (ID: " + id + ")");
        System.out.printf("Overall Average: %.2f%n", overallAverage());
        if (subjects.isEmpty()) {
            System.out.println("  No subjects yet.");
            return;
        }
        for (int i = 0; i < subjects.size(); i++) {
            String sub = subjects.get(i);
            double avg = averageFor(sub);
            double att = attendancePercent(sub);
            System.out.printf("  %s -> Avg: %.2f, Attendance: %.1f%%%n", sub, avg, att);
        }
    }
}

// -------------------- Teacher Class -------------------- //
class Teacher extends Person {

    private final String subject;

    public Teacher(int id, String name, String email, String subject) {
        super(id, name, email);
        this.subject = subject;
    }

    public String getSubject() {
        return subject;
    }

    @Override
    public void displayInfo() {
        System.out.println("Teacher: " + name + " (ID: " + id + "), Subject: " + subject);
    }
}

// -------------------- Course Class -------------------- //
class Course {

    private final int id;
    private final String name;
    private final int credits;
    private final Teacher teacher;

    public Course(int id, String name, int credits, Teacher teacher) {
        this.id = id;
        this.name = name;
        this.credits = credits;
        this.teacher = teacher;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getCredits() {
        return credits;
    }

    public Teacher getTeacher() {
        return teacher;
    }

    public String getDetails() {
        return String.format("Course: %s (ID: %d, Credits: %d, Teacher: %s)",
                name, id, credits, teacher.getName());
    }
}

// -------------------- Enrollment Class -------------------- //
class Enrollment {

    private final Student student;
    private final Course course;

    public Enrollment(Student student, Course course) {
        this.student = student;
        this.course = course;
        // Ensure student starts tracking this course for grades/attendance
        this.student.addSubjectIfAbsent(course.getName());
    }

    public Student getStudent() {
        return student;
    }

    public Course getCourse() {
        return course;
    }

    public void addGrade(double mark) {
        student.addGrade(course.getName(), mark);
    }

    public void markAttendance(boolean present) {
        student.markAttendance(course.getName(), present);
    }
}

// -------------------- Main Class -------------------- //
public class Main {

    private static final Scanner sc = new Scanner(System.in);
    private static final ArrayList<Student> students = new ArrayList<>();
    private static final ArrayList<Teacher> teachers = new ArrayList<>();
    private static final ArrayList<Course> courses = new ArrayList<>();
    private static final ArrayList<Enrollment> enrollments = new ArrayList<>();

    // Hardcoded admin credentials
    private static final String ADMIN_USER = "admin";
    private static final String ADMIN_PASS = "1234";

    public static void main(String[] args) {
        Teacher t1 = new Teacher(1, "Dr. Smith", "smith@mail.com", "Math");
        teachers.add(t1);
        Course c1 = new Course(101, "Mathematics", 4, t1);
        courses.add(c1);

        while (true) {
            System.out.println("\n===== Student Academic Performance Tracker =====");
            System.out.println("1. Add Student");
            System.out.println("2. Enroll Student in Course");
            System.out.println("3. Add Grade");
            System.out.println("4. Mark Attendance");
            System.out.println("5. View Student Info");
            System.out.println("6. View All Teachers");
            System.out.println("7. View All Courses");
            System.out.println("8. Admin Login");
            System.out.println("9. Exit");
            System.out.print("Enter choice: ");

            int choice = readInt();
            switch (choice) {
                case 1 ->
                    addStudent();
                case 2 ->
                    enrollStudent();
                case 3 ->
                    addGrade();
                case 4 ->
                    markAttendance();
                case 5 ->
                    viewStudentInfo();
                case 6 ->
                    viewAllTeachers();
                case 7 ->
                    viewAllCourses();
                case 8 ->
                    adminLogin();
                case 9 -> {
                    System.out.println("Exiting...");
                    return;
                }
                default ->
                    System.out.println("Invalid choice!");
            }
        }
    }

    // -------------------- Admin Login & Menu -------------------- //
    private static void adminLogin() {
        System.out.print("Enter admin username: ");
        String user = sc.nextLine().trim();
        System.out.print("Enter admin password: ");
        String pass = sc.nextLine().trim();

        if (user.equals(ADMIN_USER) && pass.equals(ADMIN_PASS)) {
            System.out.println("Admin login successful!");
            adminMenu();
        } else {
            System.out.println("Invalid credentials!");
        }
    }

    private static void adminMenu() {
        while (true) {
            System.out.println("\n===== Admin Menu =====");
            System.out.println("1. Add Teacher");
            System.out.println("2. Delete Teacher");
            System.out.println("3. Add Course");
            System.out.println("4. Delete Course");
            System.out.println("5. View All Teachers");
            System.out.println("6. View All Courses");
            System.out.println("7. Logout");
            System.out.print("Enter choice: ");

            int choice = readInt();
            switch (choice) {
                case 1 ->
                    addTeacher();
                case 2 ->
                    deleteTeacher();
                case 3 ->
                    addCourse();
                case 4 ->
                    deleteCourse();
                case 5 ->
                    viewAllTeachers();
                case 6 ->
                    viewAllCourses();
                case 7 -> {
                    System.out.println("Logging out...");
                    return;
                }
                default ->
                    System.out.println("Invalid choice!");
            }
        }
    }

    // -------------------- Core Menus (User) -------------------- //
    private static void addStudent() {
        System.out.print("Enter ID: ");
        int id = readInt();
        if (findStudent(id) != null) {
            System.out.println("A student with this ID already exists!");
            return;
        }
        System.out.print("Enter Name: ");
        String name = sc.nextLine();
        System.out.print("Enter Email: ");
        String email = sc.nextLine();

        Student s = new Student(id, name, email);
        students.add(s);
        System.out.println("Student added successfully!");
    }

    private static void enrollStudent() {
        System.out.print("Enter Student ID: ");
        int sid = readInt();
        System.out.print("Enter Course ID: ");
        int cid = readInt();

        Student s = findStudent(sid);
        Course c = findCourse(cid);
        if (s == null || c == null) {
            System.out.println("Invalid IDs!");
            return;
        }

        for (Enrollment e : enrollments) {
            if (e.getStudent().getId() == sid && e.getCourse().getId() == cid) {
                System.out.println("Student is already enrolled in this course!");
                return;
            }
        }

        enrollments.add(new Enrollment(s, c));
        System.out.println("Enrollment successful!");
    }

    private static void addGrade() {
        System.out.print("Enter Student ID: ");
        int sid = readInt();
        System.out.print("Enter Course ID: ");
        int cid = readInt();
        System.out.print("Enter Grade: ");
        double grade = readDouble();

        for (Enrollment e : enrollments) {
            if (e.getStudent().getId() == sid && e.getCourse().getId() == cid) {
                e.addGrade(grade);
                System.out.println("Grade added!");
                return;
            }
        }
        System.out.println("Enrollment not found!");
    }

    private static void markAttendance() {
        System.out.print("Enter Student ID: ");
        int sid = readInt();
        System.out.print("Enter Course ID: ");
        int cid = readInt();
        System.out.print("Present? (1=Yes, 0=No): ");
        int present = readInt();

        for (Enrollment e : enrollments) {
            if (e.getStudent().getId() == sid && e.getCourse().getId() == cid) {
                e.markAttendance(present == 1);
                System.out.println("Attendance marked!");
                return;
            }
        }
        System.out.println("Enrollment not found!");
    }

    private static void viewStudentInfo() {
        System.out.print("Enter Student ID: ");
        int sid = readInt();
        Student s = findStudent(sid);
        if (s != null) {
            s.displayInfo();
        } else {
            System.out.println("Student not found!");
        }
    }

    private static void viewAllTeachers() {
        if (teachers.isEmpty()) {
            System.out.println("No teachers found!");
            return;
        }
        System.out.println("\n===== All Teachers =====");
        for (Teacher teacher : teachers) {
            teacher.displayInfo();
        }
    }

    private static void viewAllCourses() {
        if (courses.isEmpty()) {
            System.out.println("No courses found!");
            return;
        }
        System.out.println("\n===== All Courses =====");
        for (Course c : courses) {
            System.out.println(c.getDetails());
        }
    }

    // -------------------- Admin Functions -------------------- //
    private static void addTeacher() {
        System.out.print("Enter Teacher ID: ");
        int id = readInt();
        if (findTeacher(id) != null) {
            System.out.println("A teacher with this ID already exists!");
            return;
        }
        System.out.print("Enter Teacher Name: ");
        String name = sc.nextLine();
        System.out.print("Enter Teacher Email: ");
        String email = sc.nextLine();
        System.out.print("Enter Subject: ");
        String subject = sc.nextLine();

        Teacher t = new Teacher(id, name, email, subject);
        teachers.add(t);
        System.out.println("Teacher added successfully!");
    }

    private static void deleteTeacher() {
        System.out.print("Enter Teacher ID to delete: ");
        int id = readInt();
        Teacher toRemove = findTeacher(id);
        if (toRemove == null) {
            System.out.println("Teacher not found!");
            return;
        }

        ArrayList<Integer> removedCourseIds = new ArrayList<>();
        Iterator<Course> it = courses.iterator();
        while (it.hasNext()) {
            Course c = it.next();
            if (c.getTeacher().getId() == id) {
                removedCourseIds.add(c.getId());
                it.remove();
            }
        }

        enrollments.removeIf(e -> removedCourseIds.contains(e.getCourse().getId()));

        teachers.remove(toRemove);
        System.out.println("Teacher deleted! Also removed " + removedCourseIds.size() + " course(s) and related enrollments.");
    }

    private static void addCourse() {
        System.out.print("Enter Course ID: ");
        int id = readInt();
        if (findCourse(id) != null) {
            System.out.println("A course with this ID already exists!");
            return;
        }
        System.out.print("Enter Course Name: ");
        String name = sc.nextLine();
        System.out.print("Enter Credits: ");
        int credits = readInt();
        System.out.print("Enter Teacher ID for this course: ");
        int tid = readInt();

        Teacher t = findTeacher(tid);
        if (t == null) {
            System.out.println("Teacher not found! Please add teacher first.");
            return;
        }

        Course c = new Course(id, name, credits, t);
        courses.add(c);
        System.out.println("Course added successfully!");
    }

    private static void deleteCourse() {
        System.out.print("Enter Course ID to delete: ");
        int id = readInt();
        Course toRemove = findCourse(id);
        if (toRemove == null) {
            System.out.println("Course not found!");
            return;
        }

        enrollments.removeIf(e -> e.getCourse().getId() == id);

        courses.remove(toRemove);
        System.out.println("Course deleted and related enrollments removed!");
    }

    // -------------------- Helpers -------------------- //
    private static Student findStudent(int id) {
        for (Student s : students) {
            if (s.getId() == id) {
                return s;
            }
        }
        return null;
    }

    private static Teacher findTeacher(int id) {
        for (Teacher t : teachers) {
            if (t.getId() == id) {
                return t;
            }
        }
        return null;
    }

    private static Course findCourse(int id) {
        for (Course c : courses) {
            if (c.getId() == id) {
                return c;
            }
        }
        return null;
    }

    private static int readInt() {
        while (true) {
            String line = sc.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.print("Please enter a valid integer: ");
            }
        }
    }

    private static double readDouble() {
        while (true) {
            String line = sc.nextLine().trim();
            try {
                return Double.parseDouble(line);
            } catch (NumberFormatException e) {
                System.out.print("Please enter a valid number: ");
            }
        }
    }
}
