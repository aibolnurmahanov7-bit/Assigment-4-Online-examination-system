import java.util.List;

public class Main {
    public static void main(String[] args) {
        System.out.println("ONLINE EXAMINATION SYSTEM - ASSIGNMENT 3");

        System.out.println("1. Testing database connection:");
        DatabaseConnection.testConnection();

        System.out.println("2. CRUD for users:");

        System.out.println("--- Creating admin ---");
        ExamAdministrator admin = new ExamAdministrator(0, "Professor Jones", "jones@univ.edu", "Computer Science");
        int adminId = UserDAO.createAdmin(admin);

        System.out.println("--- Creating candidates ---");
        Candidate candidate1 = new Candidate(0, "Anna Sidorova", "anna@test.com", "Java");
        Candidate candidate2 = new Candidate(0, "Petr Ivanov", "petr@test.com", "Python");

        UserDAO.createCandidate(candidate1);
        UserDAO.createCandidate(candidate2);

        System.out.println("--- All candidates ---");
        List<User> candidates = UserDAO.getUsersByType("CANDIDATE");
        for (User user : candidates) {
            Candidate c = (Candidate) user;
            System.out.println("  " + c.getId() + ": " + c.getName() + " - " + c.getScore() + " points");
        }

        System.out.println("3. CRUD for exams:");

        System.out.println("--- Creating exam ---");
        Exam javaExam = new Exam(0, "Java Advanced Exam", "Programming");
        int examId = ExamDAO.createExam(javaExam, adminId);

        if (examId > 0) {
            System.out.println("--- Adding questions ---");
            Question q1 = new Question(0,
                    "What is Stream API in Java?",
                    new String[]{"API for data streams", "API for input-output",
                            "API for multithreading", "API for networking"},
                    0, "Java Advanced", 3
            );

            QuestionDAO.addQuestionToExam(q1, examId);
            ExamDAO.updateExamStats(examId);
        }

        System.out.println("--- All exams ---");
        List<Exam> exams = ExamDAO.getAllExams();
        for (Exam exam : exams) {
            System.out.println("  " + exam.getExamId() + ": " + exam.getExamName() +
                    " (questions: " + exam.getTotalQuestions() + ")");
        }

        System.out.println("4. Table relationships:");

        if (!exams.isEmpty() && !candidates.isEmpty()) {
            Exam firstExam = exams.get(0);
            Candidate firstCandidate = (Candidate) candidates.get(0);

            System.out.println("  Exam: " + firstExam.getExamName());
            System.out.println("  Candidate: " + firstCandidate.getName());

            ExamResultDAO.saveExamResult(firstExam.getExamId(), firstCandidate.getId(), 88);
        }

        System.out.println("5. Final statistics:");
        System.out.println("  Total users: " + UserDAO.getUsersByType("CANDIDATE").size() +
                " candidates, " + UserDAO.getUsersByType("ADMIN").size() + " admins");
        System.out.println("  Total exams: " + exams.size());
        System.out.println("  Total questions: " + QuestionDAO.getAllQuestions().size());

        System.out.println("All database operations completed successfully");
    }
}