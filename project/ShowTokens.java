package project;

import java.nio.file.*;
import java.util.*;

public class ShowTokens {
    public static void main(String[] args) throws Exception {
        List<String> lines = Files.readAllLines(Paths.get("students.csv"));
        for (int r = 0; r < Math.min(3, lines.size()); r++) {
            System.out.println("ROW " + r + ":");
            String[] t = lines.get(r).split(",", -1);
            for (int i = 0; i < t.length; i++) {
                String v = t[i];
                System.out.printf("[%02d] '%s' -> %s%n", i, v, guess(v));
            }
            System.out.println();
        }
    }

    private static String guess(String s) {
        if (s.contains("@")) return "email";
        if (s.matches("\\d{4}-\\d{2}-\\d{2}") || s.matches("\\d{2}-\\d{2}-\\d{2,4}")) return "date";
        String d = s.replaceAll("\\D", ""); if (d.length()>=9 && d.length()<=15) return "phone";
        try { Double.parseDouble(s); if (s.contains(".")) return "marks"; } catch(Exception e){}
        if (s.equals(s.toUpperCase()) && s.matches("[A-Z0-9 ]+") && s.length()<=8) return "dept";
        if (s.matches("\\d+")) return "int";
        if (s.trim().isEmpty()) return "empty";
        if (s.matches("[A-Za-z ]+")) return "name-like";
        return "text";
    }
}
