import java.util.*;

/** CodeAlpha Task 1: Student Grade Tracker
 * Submitted by: Mohammad Afzal Badar | Student ID: CA/DF1/443271
 */
public class StudentGradeTracker {
    private static final Scanner SC = new Scanner(System.in);
    private static final List<Student> students = new ArrayList<>();

    static class Student {
        private final String id, name;
        private final List<Double> scores;
        Student(String id, String name, List<Double> scores) {
            this.id = id; this.name = name; this.scores = new ArrayList<>(scores);
        }
        double average() { return scores.stream().mapToDouble(Double::doubleValue).average().orElse(0); }
        double highest() { return scores.stream().mapToDouble(Double::doubleValue).max().orElse(0); }
        double lowest() { return scores.stream().mapToDouble(Double::doubleValue).min().orElse(0); }
        String getId() { return id; }
        void print() {
            System.out.printf("%-12s %-22s %-25s %8.2f %8.2f %8.2f%n", id, name, scores, average(), highest(), lowest());
        }
    }

    public static void main(String[] args) {
        while (true) {
            System.out.println("\n========== STUDENT GRADE TRACKER ==========");
            System.out.println("1. Add student grades\n2. View all student reports\n3. Search student\n4. Update student grades\n5. Class summary\n0. Exit");
            int choice = readInt("Choose an option: ");
            switch (choice) {
                case 1: addStudent(); break;
                case 2: showAll(); break;
                case 3: searchStudent(); break;
                case 4: updateStudent(); break;
                case 5: classSummary(); break;
                case 0: System.out.println("Thank you for using Student Grade Tracker."); return;
                default: System.out.println("Invalid option. Try again.");
            }
        }
    }

    private static void addStudent() {
        String id = readText("Student ID: ");
        if (find(id) != null) { System.out.println("That ID already exists."); return; }
        String name = readText("Student name: ");
        int count = readInt("Number of subjects: ");
        while (count < 1) { System.out.println("Enter at least one subject."); count = readInt("Number of subjects: "); }
        List<Double> scores = new ArrayList<>();
        for (int i = 1; i <= count; i++) scores.add(readScore("Score for subject " + i + " (0-100): "));
        students.add(new Student(id, name, scores));
        System.out.println("Student added successfully.");
    }

    private static void showAll() {
        if (students.isEmpty()) { System.out.println("No student records yet."); return; }
        printHeader(); students.forEach(Student::print);
    }

    private static void searchStudent() {
        Student s = find(readText("Enter student ID: "));
        if (s == null) System.out.println("Student not found.");
        else { printHeader(); s.print(); }
    }

    private static void updateStudent() {
        Student old = find(readText("Enter student ID to update: "));
        if (old == null) { System.out.println("Student not found."); return; }
        int index = students.indexOf(old);
        System.out.println("Enter replacement scores. Existing number of subjects: " + old.scores.size());
        List<Double> scores = new ArrayList<>();
        for (int i = 1; i <= old.scores.size(); i++) scores.add(readScore("New score for subject " + i + ": "));
        students.set(index, new Student(old.id, old.name, scores));
        System.out.println("Grades updated.");
    }

    private static void classSummary() {
        if (students.isEmpty()) { System.out.println("No records available for summary."); return; }
        double total = students.stream().mapToDouble(Student::average).sum();
        Student top = Collections.max(students, Comparator.comparingDouble(Student::average));
        Student low = Collections.min(students, Comparator.comparingDouble(Student::average));
        System.out.printf("Students: %d%nClass average: %.2f%nHighest student average: %s (%.2f)%nLowest student average: %s (%.2f)%n",
                students.size(), total / students.size(), top.name, top.average(), low.name, low.average());
    }

    private static Student find(String id) {
        return students.stream().filter(s -> s.id.equalsIgnoreCase(id)).findFirst().orElse(null);
    }
    private static void printHeader() {
        System.out.printf("%-12s %-22s %-25s %8s %8s %8s%n", "ID", "NAME", "SUBJECT SCORES", "AVERAGE", "HIGHEST", "LOWEST");
        System.out.println("-".repeat(105));
    }
    private static String readText(String prompt) {
        while (true) { System.out.print(prompt); String s = SC.nextLine().trim(); if (!s.isEmpty()) return s; System.out.println("Value cannot be empty."); }
    }
    private static int readInt(String prompt) {
        while (true) { try { System.out.print(prompt); return Integer.parseInt(SC.nextLine().trim()); }
            catch (NumberFormatException e) { System.out.println("Please enter a whole number."); } }
    }
    private static double readScore(String prompt) {
        while (true) { try { System.out.print(prompt); double v = Double.parseDouble(SC.nextLine().trim());
            if (v >= 0 && v <= 100) return v; } catch (NumberFormatException ignored) { }
            System.out.println("Enter a valid score from 0 to 100."); }
    }
}
