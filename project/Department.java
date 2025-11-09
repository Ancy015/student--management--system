package project;

public enum Department {
    CSE("Computer Science and Engineering"),
    ECE("Electronics and Communication Engineering"),
    MECH("Mechanical Engineering"),
    CIVIL("Civil Engineering"),
    IT("Information Technology"),
    AIDS("Artificial Intelligence and Data Science"),
    AIML("Artificial Intelligence and Machine Learning"),
    CSBS("Computer Science and Business Systems"),
    BME("Biomedical Engineering"),
    CHEM("Chemical Engineering"),
    AUTO("Automobile Engineering"),
    AGRI("Agricultural Engineering"),
    ICE("Instrumentation and Control Engineering"),
    MTL("Metallurgical Engineering"),
    PROD("Production Engineering"),
    IND("Industrial Engineering"),
    MCT("Mechatronics Engineering"),
    PETRO("Petroleum Engineering"),
    MINING("Mining Engineering"),
    TEXTILE("Textile Engineering"),
    MARINE("Marine Engineering"),
    AERO("Aeronautical Engineering"),
    ASTRO("Aerospace Engineering"),
    ENV("Environmental Engineering"),
    BIO("Biotechnology Engineering"),
    ROBOTICS("Robotics and Automation"),
    DATA("Data Science and Engineering"),
    CYBER("Cyber Security"),
    IOT("Internet of Things"),
    FOOD("Food Technology"),
    OTHER("Other");

    private final String displayName;

    Department(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() { return displayName; }

    @Override
    public String toString() {
        return displayName;
    }
}
