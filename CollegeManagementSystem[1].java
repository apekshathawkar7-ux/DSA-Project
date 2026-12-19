import java.io.*;
import java.util.*;

/**
 * College Management System
 * Problem Statement PS No. 58
 * Data Structures used: LinkedList, Stack, Queue, Graph (adjacency list)
 */
public class CollegeManagementSystem {
    private static final String DATA_FILE = "college_data.txt";

    private final LinkedList<Student> students = new LinkedList<>();
    private final LinkedList<Faculty> facultyMembers = new LinkedList<>();
    private final LinkedList<Course> courses = new LinkedList<>();

    // Stack stores inverse operations so the latest record addition can be undone.
    private final Stack<UndoAction> undoStack = new Stack<>();

    // Queue follows FIFO order for service requests.
    private final Queue<ServiceRequest> serviceQueue = new LinkedList<>();

    // Graph: each course ID is a vertex; linked list stores connected course IDs.
    private final Map<String, LinkedList<String>> courseGraph = new LinkedHashMap<>();

    private final Scanner sc = new Scanner(System.in);

    static class Student {
        String id, name;
        Student(String id, String name) { this.id = id; this.name = name; }
    }

    static class Faculty {
        String id, name;
        Faculty(String id, String name) { this.id = id; this.name = name; }
    }

    static class Course {
        String id, name;
        Course(String id, String name) { this.id = id; this.name = name; }
    }

    static class ServiceRequest {
        String request;
        ServiceRequest(String request) { this.request = request; }
    }

    static class UndoAction {
        String description;
        Runnable action;
        UndoAction(String description, Runnable action) {
            this.description = description;
            this.action = action;
        }
    }

    public static void main(String[] args) {
        CollegeManagementSystem system = new CollegeManagementSystem();
        system.loadData();
        system.run();
    }

    private void run() {
        System.out.println("=== COLLEGE MANAGEMENT SYSTEM ===");
        boolean running = true;
        while (running) {
            printMenu();
            String choice = readLine("Enter choice: ");
            switch (choice) {
                case "1": addStudent(); break;
                case "2": addFaculty(); break;
                case "3": addCourse(); break;
                case "4": searchFaculty(); break;
                case "5": addServiceRequest(); break;
                case "6": processNextRequest(); break;
                case "7": displayStudents(); break;
                case "8": linkCourses(); break;
                case "9": displayCourseGraph(); break;
                case "10": undoLastOperation(); break;
                case "0":
                    saveData();
                    System.out.println("Data saved. Exiting College Management System.");
                    running = false;
                    break;
                default:
                    System.out.println("Invalid choice. Please enter a number from 0 to 10.");
            }
        }
    }

    private void printMenu() {
        System.out.println();
        System.out.println("1. Add Student");
        System.out.println("2. Add Faculty");
        System.out.println("3. Add Course");
        System.out.println("4. Search Faculty");
        System.out.println("5. Add Service Request");
        System.out.println("6. Process Next Service Request");
        System.out.println("7. Display Students");
        System.out.println("8. Link Courses");
        System.out.println("9. Display Course Relationships");
        System.out.println("10. Undo Last Record Operation");
        System.out.println("0. Save and Exit");
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim();
    }

    private boolean validText(String value) {
        return value != null && !value.isEmpty() && !value.contains("|");
    }

    private boolean idExists(String id) {
        for (Student s : students) if (s.id.equalsIgnoreCase(id)) return true;
        for (Faculty f : facultyMembers) if (f.id.equalsIgnoreCase(id)) return true;
        for (Course c : courses) if (c.id.equalsIgnoreCase(id)) return true;
        return false;
    }

    private void addStudent() {
        String id = readLine("Enter student ID: ");
        String name = readLine("Enter student name: ");
        if (!validText(id) || !validText(name)) {
            System.out.println("Invalid input. ID and name cannot be empty or contain '|'.");
            return;
        }
        if (idExists(id)) {
            System.out.println("ID " + id + " already exists.");
            return;
        }
        Student student = new Student(id, name);
        students.add(student);
        undoStack.push(new UndoAction("Add student " + name, () -> removeStudentById(id)));
        saveData();
        System.out.println("Student added. ID: " + id + " | " + name);
    }

    private void addFaculty() {
        String id = readLine("Enter faculty ID: ");
        String name = readLine("Enter faculty name: ");
        if (!validText(id) || !validText(name)) {
            System.out.println("Invalid input. ID and name cannot be empty or contain '|'.");
            return;
        }
        if (idExists(id)) {
            System.out.println("ID " + id + " already exists.");
            return;
        }
        Faculty faculty = new Faculty(id, name);
        facultyMembers.add(faculty);
        undoStack.push(new UndoAction("Add faculty " + name, () -> removeFacultyById(id)));
        saveData();
        System.out.println("Faculty added. ID: " + id + " | " + name);
    }

    private void addCourse() {
        String id = readLine("Enter course ID: ");
        String name = readLine("Enter course name: ");
        if (!validText(id) || !validText(name)) {
            System.out.println("Invalid input. ID and name cannot be empty or contain '|'.");
            return;
        }
        if (idExists(id)) {
            System.out.println("ID " + id + " already exists.");
            return;
        }
        Course course = new Course(id, name);
        courses.add(course);
        courseGraph.putIfAbsent(id, new LinkedList<>());
        undoStack.push(new UndoAction("Add course " + name, () -> {
            courses.removeIf(c -> c.id.equalsIgnoreCase(id));
            courseGraph.remove(id);
            for (LinkedList<String> neighbours : courseGraph.values()) neighbours.remove(id);
        }));
        saveData();
        System.out.println("Course added. ID: " + id + " | " + name);
    }

    private void searchFaculty() {
        String id = readLine("Enter faculty ID to search: ");
        for (Faculty f : facultyMembers) {
            if (f.id.equalsIgnoreCase(id)) {
                System.out.println("Faculty found. ID: " + f.id + " | " + f.name);
                return;
            }
        }
        System.out.println("Faculty " + id + " not found.");
    }

    private void addServiceRequest() {
        String request = readLine("Enter service request: ");
        if (!validText(request)) {
            System.out.println("Invalid service request.");
            return;
        }
        serviceQueue.offer(new ServiceRequest(request));
        System.out.println("Service request added to queue.");
    }

    private void processNextRequest() {
        if (serviceQueue.isEmpty()) {
            System.out.println("No pending service requests.");
            return;
        }
        ServiceRequest request = serviceQueue.poll();
        System.out.println("Processed service request: " + request.request);
    }

    private void displayStudents() {
        System.out.println("Student List:");
        if (students.isEmpty()) {
            System.out.println("No students found.");
            return;
        }
        for (Student s : students) System.out.println(s.id + " | " + s.name);
    }

    private void linkCourses() {
        String first = readLine("Enter first course ID: ");
        String second = readLine("Enter second course ID: ");
        if (first.equalsIgnoreCase(second) || !hasCourse(first) || !hasCourse(second)) {
            System.out.println("Invalid course relationship. Both course IDs must exist and be different.");
            return;
        }
        courseGraph.get(first).add(second);
        courseGraph.get(second).add(first);
        saveData();
        System.out.println("Course relationship added: " + first + " <-> " + second);
    }

    private boolean hasCourse(String id) {
        for (Course c : courses) if (c.id.equalsIgnoreCase(id)) return true;
        return false;
    }

    private void displayCourseGraph() {
        System.out.println("Course Relationships (Adjacency List):");
        if (courseGraph.isEmpty()) {
            System.out.println("No courses available.");
            return;
        }
        for (Map.Entry<String, LinkedList<String>> entry : courseGraph.entrySet()) {
            System.out.println(entry.getKey() + " -> " + entry.getValue());
        }
    }

    private void undoLastOperation() {
        if (undoStack.isEmpty()) {
            System.out.println("Nothing to undo.");
            return;
        }
        UndoAction last = undoStack.pop();
        last.action.run();
        saveData();
        System.out.println("Last operation undone: " + last.description);
    }

    private void removeStudentById(String id) {
        students.removeIf(s -> s.id.equalsIgnoreCase(id));
    }

    private void removeFacultyById(String id) {
        facultyMembers.removeIf(f -> f.id.equalsIgnoreCase(id));
    }

    private void loadData() {
        File file = new File(DATA_FILE);
        if (!file.exists()) return;
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|", -1);
                if (parts.length < 3) continue;
                switch (parts[0]) {
                    case "S":
                        students.add(new Student(parts[1], parts[2]));
                        break;
                    case "F":
                        facultyMembers.add(new Faculty(parts[1], parts[2]));
                        break;
                    case "C":
                        courses.add(new Course(parts[1], parts[2]));
                        courseGraph.putIfAbsent(parts[1], new LinkedList<>());
                        break;
                    case "G":
                        courseGraph.putIfAbsent(parts[1], new LinkedList<>());
                        courseGraph.putIfAbsent(parts[2], new LinkedList<>());
                        if (!courseGraph.get(parts[1]).contains(parts[2]))
                            courseGraph.get(parts[1]).add(parts[2]);
                        break;
                    default:
                        // Ignore unknown or malformed record types.
                }
            }
            System.out.println("Saved records loaded from " + DATA_FILE + ".");
        } catch (IOException e) {
            System.out.println("Could not load data: " + e.getMessage());
        }
    }

    private void saveData() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(DATA_FILE))) {
            for (Student s : students) writer.println("S|" + s.id + "|" + s.name);
            for (Faculty f : facultyMembers) writer.println("F|" + f.id + "|" + f.name);
            for (Course c : courses) writer.println("C|" + c.id + "|" + c.name);
            for (Map.Entry<String, LinkedList<String>> entry : courseGraph.entrySet()) {
                for (String neighbour : entry.getValue()) {
                    // Save each undirected edge only once.
                    if (entry.getKey().compareTo(neighbour) < 0)
                        writer.println("G|" + entry.getKey() + "|" + neighbour);
                }
            }
        } catch (IOException e) {
            System.out.println("Could not save data: " + e.getMessage());
        }
    }
}
