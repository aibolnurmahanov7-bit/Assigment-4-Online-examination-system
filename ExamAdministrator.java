public class ExamAdministrator extends User {
    private String department;
    private int examsCreated;

    public ExamAdministrator(int id, String name, String email, String department) {
        super(id, name, email);
        this.department = department;
        this.examsCreated = 0;
    }

    @Override
    public String getRole() {
        return "Exam Administrator";
    }

    public String getDepartment() { return department; }
    public int getExamsCreated() { return examsCreated; }

    public void setDepartment(String department) { this.department = department; }
    public void setExamsCreated(int examsCreated) { this.examsCreated = examsCreated; }

    public void incrementExamsCreated() { examsCreated++; }

    @Override
    public String toString() {
        return super.toString() + ", department='" + department + "', examsCreated=" + examsCreated + "}";
    }
}