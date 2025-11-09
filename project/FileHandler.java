package project;
import java.io.*;
import java.nio.file.*;
import java.util.*;

public class FileHandler {
    private static final String FILE_NAME = "students.csv";
    private static final Path FILE_PATH = Paths.get(FILE_NAME);

    // Ensure file exists (create with header)
    private static void ensureFile() {
        try {
            if (!Files.exists(FILE_PATH)) {
                Files.createFile(FILE_PATH);
                // write header
                try (BufferedWriter bw = Files.newBufferedWriter(FILE_PATH)) {
                    // canonical header (matches UI view order): address then department then year then marks etc.
                    bw.write("roll,name,dob,gender,address,department,year,marks,phone,father,mother,guardian,admission,email");
                    bw.newLine();
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Unable to create data file: " + e.getMessage(), e);
        }
    }

    public static synchronized List<Student> loadStudents() {
        ensureFile();
        List<Student> list = new ArrayList<>();
        try (BufferedReader br = Files.newBufferedReader(FILE_PATH)) {
            String header = br.readLine(); // header
            if (header == null) return list;
            String[] headerCols = header.split(",", -1);
            Map<String,Integer> idx = new HashMap<>();
            for (int i = 0; i < headerCols.length; i++) {
                idx.put(headerCols[i].trim().toLowerCase(), i);
            }

            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(",", -1);
                if (parts.length < 5) continue; // not enough data

                // If the header claims a column (e.g. "email") at an index but the data there
                // doesn't look like that type (no '@'), we likely have a misaligned header.
                // In that case, try to infer canonical positions from the row values.
                boolean headerMismatch = false;
                if (headerCols.length > 4) {
                    String h4 = headerCols[4].trim().toLowerCase();
                    if ((h4.contains("email") || h4.contains("e-mail")) && !parts[4].contains("@")) {
                        headerMismatch = true;
                    }
                }
                // do not reassign 'parts' (used below in lambda); work with a separate array
                String[] usedParts = parts;
                if (headerMismatch) {
                    usedParts = inferCanonicalParts(parts);
                    // construct student directly from inferred canonical positions
                    String roll = usedParts.length > 0 ? usedParts[0] : "";
                    String name = usedParts.length > 1 ? usedParts[1] : "";
                    String dob = usedParts.length > 2 ? usedParts[2] : "";
                    String gender = usedParts.length > 3 ? usedParts[3] : "";
                    String address = usedParts.length > 4 ? usedParts[4] : "";
                    String deptStr = usedParts.length > 5 ? usedParts[5] : "";
                    Department dept;
                    try { dept = deptStr.isEmpty() ? Department.OTHER : Department.valueOf(deptStr); } catch (Exception ex) { dept = Department.OTHER; }
                    String yearOfStudy = usedParts.length > 6 ? usedParts[6] : "";
                    double marks = 0; try { if (usedParts.length > 7 && !usedParts[7].isEmpty()) marks = Double.parseDouble(usedParts[7]); } catch (NumberFormatException ignored) {}
                    String phone = usedParts.length > 8 ? usedParts[8] : "";
                    String father = usedParts.length > 9 ? usedParts[9] : "";
                    String mother = usedParts.length > 10 ? usedParts[10] : "";
                    String guardian = usedParts.length > 11 ? usedParts[11] : "";
                    String admission = usedParts.length > 12 ? usedParts[12] : "";
                    String email = usedParts.length > 13 ? usedParts[13] : "";
                    Student s = new Student(roll, name, dept, email, marks, dob, gender, phone, address, father, mother, guardian, admission, yearOfStudy);
                    list.add(s);
                    continue;
                }

                // quick support for legacy 5-column format
                if (parts.length == 5 && (idx.isEmpty() || (!idx.containsKey("dob") && !idx.containsKey("email")))) {
                    // old format: roll,name,department,email,marks
                    String roll = parts[0];
                    String name = parts[1];
                    Department dept;
                    try { dept = Department.valueOf(parts[2]); } catch (Exception ex) { dept = Department.OTHER; }
                    String email = parts[3];
                    double marks = 0; try { marks = Double.parseDouble(parts[4]); } catch (NumberFormatException ignored) {}
                    Student s = new Student(roll, name, dept, email, marks);
                    list.add(s);
                    continue;
                }

                // helper to fetch value by column name (case-insensitive); returns empty string if not present
                java.util.function.Function<String,String> get = (String key) -> {
                    Integer i = idx.get(key);
                    if (i == null || i < 0 || i >= parts.length) return "";
                    return parts[i];
                };

                String roll = get.apply("roll");
                String name = get.apply("name");
                String dob = get.apply("dob");
                String gender = get.apply("gender");
                String email = get.apply("email");
                String phone = get.apply("phone");
                String address = get.apply("address");
                String deptStr = get.apply("department").isEmpty() ? get.apply("dept") : get.apply("department");
                Department dept;
                try { dept = deptStr.isEmpty() ? Department.OTHER : Department.valueOf(deptStr); } catch (Exception ex) { dept = Department.OTHER; }
                String yearOfStudy = get.apply("year");
                double marks = 0; try { String m = get.apply("marks"); if (!m.isEmpty()) marks = Double.parseDouble(m); } catch (NumberFormatException ignored) {}
                String father = get.apply("father");
                String mother = get.apply("mother");
                String guardian = get.apply("guardian");
                String admission = get.apply("admission");

                Student s = new Student(roll, name, dept, email, marks, dob, gender, phone, address, father, mother, guardian, admission, yearOfStudy);
                list.add(s);
            }
        } catch (IOException e) {
            throw new RuntimeException("Unable to read students file: " + e.getMessage(), e);
        }
        return list;
    }

    public static synchronized void saveStudents(List<Student> students) {
        ensureFile();
        try (BufferedWriter bw = Files.newBufferedWriter(FILE_PATH, StandardOpenOption.TRUNCATE_EXISTING)) {
            // write canonical header that matches the UI's view columns
            bw.write("roll,name,dob,gender,address,department,year,marks,phone,father,mother,guardian,admission,email");
            bw.newLine();
            for (Student s : students) {
                // escape commas in fields by replacing with semicolon
                String name = safe(s.getName());
                String dob = safe(s.getDob());
                String gender = safe(s.getGender());
                String address = safe(s.getAddress());
                String dept = s.getDepartment() == null ? Department.OTHER.name() : s.getDepartment().name();
                String year = safe(s.getYearOfStudy());
                String marks = String.valueOf(s.getMarks());
                String phone = safe(s.getPhone());
                String father = safe(s.getFatherName());
                String mother = safe(s.getMotherName());
                String guardian = safe(s.getGuardianContact());
                String admission = safe(s.getAdmissionYear());
                String email = safe(s.getEmail());

                bw.write(String.join(",",
                        s.getRollNumber(), name, dob, gender, address, dept, year, marks, phone, father, mother, guardian, admission, email));
                bw.newLine();
            }
        } catch (IOException e) {
            throw new RuntimeException("Unable to save students: " + e.getMessage(), e);
        }
    }

    // small helper to sanitize fields (avoid embedded commas)
    private static String safe(String v) { if (v == null) return ""; return v.replace(",", ";"); }

    public static synchronized void addStudent(Student student) {
        List<Student> students = loadStudents();
        students.add(student);
        saveStudents(students);
    }

    public static synchronized boolean rollNumberExists(String rollNumber) {
        List<Student> students = loadStudents();
        for (Student s : students) {
            if (s.getRollNumber().equalsIgnoreCase(rollNumber)) return true;
        }
        return false;
    }

    // Try to infer canonical column positions from a single CSV row when the header is wrong.
    private static String[] inferCanonicalParts(String[] parts) {
        // canonical order: roll,name,dob,gender,address,department,year,marks,phone,father,mother,guardian,admission,email
        String[] out = new String[14];
        Arrays.fill(out, "");
        // basic positions
        if (parts.length > 0) out[0] = parts[0];
        if (parts.length > 1) out[1] = parts[1];
        if (parts.length > 2) out[2] = parts[2];
        if (parts.length > 3) out[3] = parts[3];

        List<String> nameLike = new ArrayList<>();
        for (int i = 4; i < parts.length; i++) {
            String t = parts[i].trim();
            if (t.isEmpty()) continue;
            if (t.contains("@") && out[13].isEmpty()) { out[13] = t; continue; }
            if (isDate(t) && out[12].isEmpty()) { out[12] = t; continue; }
            if (isPhone(t) && out[8].isEmpty()) { out[8] = t; continue; }
            if (isMarks(t) && out[7].isEmpty()) { out[7] = t; continue; }
            if (isDept(t) && out[5].isEmpty()) { out[5] = t; continue; }
            if (isSmallInt(t) && out[6].isEmpty()) { out[6] = t; continue; }
            if (looksLikeAddress(t) && out[4].isEmpty()) { out[4] = t; continue; }
            // fallback: collect for father/mother/guardian
            nameLike.add(t);
        }

    // assign name-like tokens to father/mother/guardian in order (indices 9,10,11)
    if (nameLike.size() > 0 && out[9].isEmpty()) out[9] = nameLike.remove(0);
    if (nameLike.size() > 0 && out[10].isEmpty()) out[10] = nameLike.remove(0);
    if (nameLike.size() > 0 && out[11].isEmpty()) out[11] = nameLike.remove(0);

        return out;
    }

    private static boolean isDate(String s) {
        if (s.matches("\\d{4}-\\d{2}-\\d{2}")) return true; // yyyy-mm-dd
        if (s.matches("\\d{2}-\\d{2}-\\d{2,4}")) return true; // dd-mm-yy or dd-mm-yyyy
        return false;
    }

    private static boolean isPhone(String s) {
        String digits = s.replaceAll("\\D", "");
        return digits.length() >= 9 && digits.length() <= 15;
    }

    private static boolean isMarks(String s) {
        try { Double.parseDouble(s); return s.contains("."); } catch (Exception e) { return false; }
    }

    private static boolean isDept(String s) {
        String t = s.trim();
        if (t.isEmpty()) return false;
        if (t.equals(t.toUpperCase()) && t.length() <= 6 && t.matches("[A-Z0-9]+")) return true;
        return false;
    }

    private static boolean isSmallInt(String s) {
        try { int v = Integer.parseInt(s); return v >= 1 && v <= 10; } catch (Exception e) { return false; }
    }

    private static boolean looksLikeAddress(String s) {
        String lower = s.toLowerCase();
        return s.matches(".*\\d.*") || lower.contains("street") || lower.contains("road") || lower.contains("lane") || lower.contains("block") || lower.contains("apt") || lower.contains("colony") || lower.contains("court") || lower.contains("avenue");
    }
}
