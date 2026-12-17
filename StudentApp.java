import java.sql.*;
import java.util.InputMismatchException;
import java.util.Scanner;

public class StudentApp {
    private static final Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        while (true) {
            System.out.println("\n=== Student Management & Analytics System ===");
            System.out.println("1. Add Student");
            System.out.println("2. View All Students");
            System.out.println("3. Update Student Marks");
            System.out.println("4. Delete Student");
            System.out.println("5. Department Analytics (AVG / MAX)");
            System.out.println("6. Exit");
            System.out.print("Choose an option (1-6): ");

            int choice;
            try {
                choice = sc.nextInt();
                sc.nextLine();
            } catch (InputMismatchException e) {
                System.out.println("Please enter a valid number.");
                sc.nextLine();
                continue;
            }

            switch (choice) {
                case 1 -> addStudent();
                case 2 -> viewAllStudents();
                case 3 -> updateMarks();
                case 4 -> deleteStudent();
                case 5 -> showAnalytics();
                case 6 -> {
                    System.out.println("Exiting. Good luck with your interviews!");
                    return;
                }
                default -> System.out.println("Invalid option. Choose 1 to 6.");
            }
        }
    }

    private static void addStudent() {
        try {
            System.out.print("Enter Name: ");
            String name = sc.nextLine();
            System.out.print("Enter Department: ");
            String dept = sc.nextLine();
            System.out.print("Enter Marks: ");
            double marks = sc.nextDouble();
            sc.nextLine();

            String sql = "INSERT INTO students (name, department, marks) VALUES (?, ?, ?)";
            try (Connection conn = DBConnection.getConnection();
                    PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, name);
                ps.setString(2, dept);
                ps.setDouble(3, marks);
                ps.executeUpdate();
                System.out.println("Student added successfully!");
            }
        } catch (InputMismatchException e) {
            System.out.println("Invalid marks entered. Please use numbers.");
            sc.nextLine();
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    private static void viewAllStudents() {
        String sql = "SELECT * FROM students";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            System.out.printf("\n%-5s %-20s %-15s %-10s%n", "ID", "Name", "Department", "Marks");
            System.out.println("----------------------------------------------------");
            while (rs.next()) {
                System.out.printf("%-5d %-20s %-15s %-10.2f%n",
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("department"),
                        rs.getDouble("marks"));
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    private static void updateMarks() {
        try {
            System.out.print("Enter Student ID to update: ");
            int id = sc.nextInt();
            System.out.print("Enter New Marks: ");
            double marks = sc.nextDouble();
            sc.nextLine();

            String sql = "UPDATE students SET marks = ? WHERE id = ?";
            try (Connection conn = DBConnection.getConnection();
                    PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setDouble(1, marks);
                ps.setInt(2, id);
                int rows = ps.executeUpdate();
                System.out.println(rows > 0 ? "Marks updated!" : "Student ID not found.");
            }
        } catch (InputMismatchException e) {
            System.out.println("Invalid input. Please enter numbers only.");
            sc.nextLine();
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    private static void deleteStudent() {
        try {
            System.out.print("Enter Student ID to delete: ");
            int id = sc.nextInt();
            sc.nextLine();

            String sql = "DELETE FROM students WHERE id = ?";
            try (Connection conn = DBConnection.getConnection();
                    PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, id);
                int rows = ps.executeUpdate();
                System.out.println(rows > 0 ? "Student deleted!" : "Student ID not found.");
            }
        } catch (InputMismatchException e) {
            System.out.println("Invalid ID. Enter a number.");
            sc.nextLine();
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    private static void showAnalytics() {
        String sql = "SELECT department, COUNT(*) AS total, AVG(marks) AS avg_marks, MAX(marks) AS top_mark "
                + "FROM students GROUP BY department";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            System.out.printf("\n%-15s %-8s %-12s %-10s%n", "Department", "Count", "Avg Marks", "Top Mark");
            System.out.println("------------------------------------------------");
            while (rs.next()) {
                System.out.printf("%-15s %-8d %-12.2f %-10.2f%n",
                        rs.getString("department"),
                        rs.getInt("total"),
                        rs.getDouble("avg_marks"),
                        rs.getDouble("top_mark"));
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }
}
