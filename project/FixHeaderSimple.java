package project;
import java.nio.file.*;
import java.util.*;
import java.io.*;

public class FixHeaderSimple {
    public static void main(String[] args) throws Exception {
        Path bak = Paths.get("students.csv.bak");
        Path out = Paths.get("students.csv");
        if (!Files.exists(bak)) {
            System.err.println("Backup students.csv.bak not found.");
            System.exit(1);
        }
        List<String> lines = Files.readAllLines(bak);
        if (lines.size() < 2) {
            System.err.println("No data to infer header from.");
            System.exit(1);
        }
        // For safety and determinism, write a canonical header that matches FileHandler.saveStudents
        String canonical = "roll,name,dob,gender,address,department,year,marks,phone,father,mother,guardian,admission,email";
        // backup current students.csv (if exists)
        if (Files.exists(out)) Files.copy(out, Paths.get("students.csv.prev"), StandardCopyOption.REPLACE_EXISTING);
        try (BufferedWriter bw = Files.newBufferedWriter(out)) {
            bw.write(canonical);
            bw.newLine();
            // copy data rows from the backup file (lines) unchanged
            for (int i = 1; i < lines.size(); i++) bw.write(lines.get(i) + System.lineSeparator());
        }
        System.out.println("Wrote new students.csv with canonical header: " + canonical);
    }

    private static boolean isDate(String s) {
        if (s.matches("\\d{4}-\\d{2}-\\d{2}")) return true;
        if (s.matches("\\d{2}-\\d{2}-\\d{2,4}")) return true;
        return false;
    }
    private static boolean isPhone(String s) { String d = s.replaceAll("\\D", ""); return d.length()>=9 && d.length()<=15; }
    private static boolean isMarks(String s) { try { Double.parseDouble(s); return s.contains("."); } catch(Exception e){return false;} }
    private static boolean isDept(String s) { String t=s.trim(); return !t.isEmpty() && t.equals(t.toUpperCase()) && t.length()<=6 && t.matches("[A-Z0-9]+"); }
    private static boolean isSmallInt(String s) { try { int v=Integer.parseInt(s); return v>=1 && v<=10; } catch(Exception e){return false;} }
    private static boolean looksLikeAddress(String s) { String lower=s.toLowerCase(); return s.matches(".*\\d.*") || lower.contains("street") || lower.contains("road") || lower.contains("lane") || lower.contains("block") || lower.contains("apt") || lower.contains("colony") || lower.contains("court") || lower.contains("avenue"); }
}
