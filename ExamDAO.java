import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ExamDAO {

    public static int createExam(Exam exam, int createdByUserId) {
        String sql = "INSERT INTO exams (exam_name, category, created_by) VALUES (?, ?, ?) RETURNING id";
        int examId = -1;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, exam.getExamName());
            pstmt.setString(2, exam.getCategory());
            pstmt.setInt(3, createdByUserId);

            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                examId = rs.getInt(1);
                System.out.println("Exam created: " + exam.getExamName() + " (ID: " + examId + ")");
            }

        } catch (SQLException e) {
            System.err.println("Error creating exam: " + e.getMessage());
        }

        return examId;
    }

    public static List<Exam> getAllExams() {
        List<Exam> exams = new ArrayList<>();
        String sql = "SELECT e.*, u.name as creator_name FROM exams e " +
                "LEFT JOIN users u ON e.created_by = u.id " +
                "ORDER BY e.created_at DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Exam exam = new Exam(
                        rs.getInt("id"),
                        rs.getString("exam_name"),
                        rs.getString("category")
                );

                exam.setCreatorName(rs.getString("creator_name"));
                exam.setTotalQuestions(countQuestionsForExam(rs.getInt("id")));

                exams.add(exam);
            }

        } catch (SQLException e) {
            System.err.println("Error getting exams: " + e.getMessage());
        }

        return exams;
    }

    public static Exam getExamById(int id) {
        String sql = "SELECT e.*, u.name as creator_name FROM exams e " +
                "LEFT JOIN users u ON e.created_by = u.id " +
                "WHERE e.id = ?";
        Exam exam = null;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                exam = new Exam(
                        rs.getInt("id"),
                        rs.getString("exam_name"),
                        rs.getString("category")
                );
                exam.setCreatorName(rs.getString("creator_name"));
                exam.setTotalQuestions(countQuestionsForExam(id));
            }

        } catch (SQLException e) {
            System.err.println("Error finding exam: " + e.getMessage());
        }

        return exam;
    }

    public static void updateExamStats(int examId) {
        String sql = "UPDATE exams SET " +
                "total_questions = (SELECT COUNT(*) FROM questions WHERE exam_id = ?), " +
                "average_score = (SELECT AVG(score) FROM exam_results WHERE exam_id = ?) " +
                "WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, examId);
            pstmt.setInt(2, examId);
            pstmt.setInt(3, examId);

            pstmt.executeUpdate();

        } catch (SQLException e) {
            System.err.println("Error updating stats: " + e.getMessage());
        }
    }

    public static boolean deleteExam(int id) {
        String sql = "DELETE FROM exams WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("Exam ID=" + id + " deleted");
                return true;
            }

        } catch (SQLException e) {
            System.err.println("Error deleting exam: " + e.getMessage());
        }

        return false;
    }

    public static List<Exam> getExamsByCategory(String category) {
        List<Exam> exams = new ArrayList<>();
        String sql = "SELECT * FROM exams WHERE category ILIKE ? ORDER BY exam_name";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, "%" + category + "%");
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Exam exam = new Exam(
                        rs.getInt("id"),
                        rs.getString("exam_name"),
                        rs.getString("category")
                );
                exam.setTotalQuestions(countQuestionsForExam(rs.getInt("id")));
                exams.add(exam);
            }

        } catch (SQLException e) {
            System.err.println("Error finding exams: " + e.getMessage());
        }

        return exams;
    }

    private static int countQuestionsForExam(int examId) {
        String sql = "SELECT COUNT(*) FROM questions WHERE exam_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, examId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (SQLException e) {
            System.err.println("Error counting questions: " + e.getMessage());
        }

        return 0;
    }
}