package project;

import java.util.List;
import java.nio.file.*;

public class Migration {
    public static void main(String[] args) {
        try {
            Path src = Paths.get("students.csv");
            Path bak = Paths.get("students.csv.bak");
            if (Files.exists(src)) {
                Files.copy(src, bak, StandardCopyOption.REPLACE_EXISTING);
                System.out.println("Backup created: " + bak.toAbsolutePath());
            } else {
                System.out.println("No students.csv found to backup.");
            }
            List<Student> students = FileHandler.loadStudents();
            FileHandler.saveStudents(students);
            System.out.println("Rewrote students.csv with " + students.size() + " entries.");
        } catch (Exception e) {
            System.err.println("Migration failed: " + e.getMessage());
            e.printStackTrace(System.err);
            System.exit(2);
        }
    }
}
