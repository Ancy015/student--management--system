# Smart Student Management System

This is a small Java Swing student management GUI split into multiple files:

- `Student.java` - data model for students
- `Department.java` - enum for departments
- `FileHandler.java` - simple CSV-based persistence
- `MainFrame.java` - the Swing GUI (refactored from the single-file you provided)
- `Main.java` - launcher

How to compile and run (Windows PowerShell):

```powershell
cd 'C:\Users\ancya\OneDrive\Documents'
javac project\*.java
java project.Main
```

Notes:
- The app stores student records in `students.csv` in the running directory.
- If `javac`/`java` are not found, install JDK and ensure it's on your PATH.
- This is a lightweight, no-dependency setup using plain CSV storage.
