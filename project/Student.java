package project;

import java.io.Serializable;

public class Student implements Serializable {
    private String rollNumber;
    private String name;
    private Department department;
    private String email;
    private double marks;
    // additional details
    private String dob;
    private String gender;
    private String phone;
    private String address;
    private String fatherName;
    private String motherName;
    private String guardianContact;
    private String admissionYear;
    private String yearOfStudy;

    public Student(String rollNumber, String name, Department department, String email, double marks) {
        this(rollNumber, name, department, email, marks, "", "", "", "", "", "", "", "", "");
    }

    public Student(String rollNumber, String name, Department department, String email, double marks,
                   String dob, String gender, String phone, String address,
                   String fatherName, String motherName, String guardianContact,
                   String admissionYear, String yearOfStudy) {
        this.rollNumber = rollNumber;
        this.name = name;
        this.department = department;
        this.email = email;
        this.marks = marks;
        this.dob = dob;
        this.gender = gender;
        this.phone = phone;
        this.address = address;
        this.fatherName = fatherName;
        this.motherName = motherName;
        this.guardianContact = guardianContact;
        this.admissionYear = admissionYear;
        this.yearOfStudy = yearOfStudy;
    }

    // Getters and setters
    public String getRollNumber() { return rollNumber; }
    public void setRollNumber(String rollNumber) { this.rollNumber = rollNumber; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Department getDepartment() { return department; }
    public void setDepartment(Department department) { this.department = department; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public double getMarks() { return marks; }
    public void setMarks(double marks) { this.marks = marks; }

    // Helper methods
    public String getGrade() {
        if (marks >= 90) return "A+";
        if (marks >= 80) return "A";
        if (marks >= 70) return "B+";
        if (marks >= 60) return "B";
        if (marks >= 50) return "C";
        return "F";
    }

    // Simple GPA calculation: marks out of 100 -> GPA out of 10 (consistent with original UI usage)
    public double getGPA() {
        return marks / 10.0;
    }

    // new getters/setters for additional fields
    public String getDob() { return dob; }
    public void setDob(String dob) { this.dob = dob; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getFatherName() { return fatherName; }
    public void setFatherName(String fatherName) { this.fatherName = fatherName; }

    public String getMotherName() { return motherName; }
    public void setMotherName(String motherName) { this.motherName = motherName; }

    public String getGuardianContact() { return guardianContact; }
    public void setGuardianContact(String guardianContact) { this.guardianContact = guardianContact; }

    public String getAdmissionYear() { return admissionYear; }
    public void setAdmissionYear(String admissionYear) { this.admissionYear = admissionYear; }

    public String getYearOfStudy() { return yearOfStudy; }
    public void setYearOfStudy(String yearOfStudy) { this.yearOfStudy = yearOfStudy; }

    @Override
    public String toString() {
        return rollNumber + "," + name + "," + department.name() + "," + email + "," + marks;
    }
}
