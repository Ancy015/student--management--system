package project;

import java.util.List;

public class InspectStudents {
    public static void main(String[] args) {
        List<Student> students = FileHandler.loadStudents();
        System.out.println("Loaded: " + students.size());
        if (students.size() > 0) {
            Student s = students.get(0);
            System.out.println("roll=" + s.getRollNumber());
            System.out.println("name=" + s.getName());
            System.out.println("dob=" + s.getDob());
            System.out.println("gender=" + s.getGender());
            System.out.println("address=" + s.getAddress());
            System.out.println("department=" + (s.getDepartment()==null?"":s.getDepartment().name()));
            System.out.println("yearOfStudy=" + s.getYearOfStudy());
            System.out.println("marks=" + s.getMarks());
            System.out.println("phone=" + s.getPhone());
            System.out.println("father=" + s.getFatherName());
            System.out.println("mother=" + s.getMotherName());
            System.out.println("guardian=" + s.getGuardianContact());
            System.out.println("admission=" + s.getAdmissionYear());
            System.out.println("email=" + s.getEmail());
        }
    }
}
