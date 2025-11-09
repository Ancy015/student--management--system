package project;

import java.nio.file.*;
import java.util.*;

public class RepairCsv {
    public static void main(String[] args) throws Exception {
        Path src = Paths.get("students.csv");
        Path bak = Paths.get("students.csv.repair.bak");
        if (!Files.exists(src)) { System.err.println("students.csv not found"); System.exit(1); }
        Files.copy(src, bak, StandardCopyOption.REPLACE_EXISTING);
        List<String> lines = Files.readAllLines(src);
        if (lines.size() < 2) { System.err.println("No data to repair"); System.exit(1); }
        List<Student> students = new ArrayList<>();
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line.trim().isEmpty()) continue;
            String[] t = line.split(",", -1);
            // map based on observed current layout (fallbacks used)
            String roll = t.length>0 ? t[0] : "";
            String name = t.length>1 ? t[1] : "";
            String dob = t.length>2 ? t[2] : "";
            String gender = t.length>3 ? t[3] : "";
            String year = t.length>4 ? t[4] : "";
            String maybeExtra = t.length>5 ? t[5] : "";
            String phone = t.length>6 ? t[6] : "";
            String marksS = t.length>7 ? t[7] : "";
            String dept = t.length>8 ? t[8] : "";
            String father = t.length>9 ? t[9] : "";
            String mother = t.length>10 ? t[10] : "";
            String admission = t.length>11 ? t[11] : "";
            String email = t.length>12 ? t[12] : "";
            String address = t.length>13 ? t[13] : "";
            double marks = 0; try { if (!marksS.isEmpty()) marks = Double.parseDouble(marksS); } catch(Exception e){}
            Department department = Department.OTHER;
            try { if (!dept.isEmpty()) department = Department.valueOf(dept); } catch(Exception e) { department = Department.OTHER; }
            Student s = new Student(roll, name, department, email, marks, dob, gender, phone, address, father, mother, "", admission, year);
            students.add(s);
        }
        // save normalized file (this will overwrite students.csv)
        FileHandler.saveStudents(students);
        System.out.println("Rewrote students.csv with " + students.size() + " normalized entries (backup at " + bak.toAbsolutePath() + ")");
    }
}
