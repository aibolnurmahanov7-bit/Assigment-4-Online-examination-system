import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class QuestionDAO {

    public static void addQuestion(Question question) {
        String sql = "INSERT INTO questions (text, option1, option2, option3, option4, correct_option, category, difficulty) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            String[] options = question.getOptions();
            pstmt.setString(1, question.getText());
            pstmt.setString(2, options[0]);
            pstmt.setString(3, options[1]);
            pstmt.setString(4, options[2]);
            pstmt.setString(5, options[3]);
            pstmt.setInt(6, question.getCorrectOptionIndex() + 1);
            pstmt.setString(7, question.getCategory());
            pstmt.setInt(8, question.getDifficulty());

            pstmt.executeUpdate();
            System.out.println("Question added");

        } catch (SQLException e) {
            System.err.println("Error adding question: " + e.getMessage());
        }
    }

    public static void addQuestionToExam(Question question, int examId) {
        String sql = "INSERT INTO questions (exam_id, text, option1, option2, option3, option4, " +
                "correct_option, category, difficulty) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            String[] options = question.getOptions();
            pstmt.setInt(1, examId);
            pstmt.setString(2, question.getText());
            pstmt.setString(3, options[0]);
            pstmt.setString(4, options[1]);
            pstmt.setString(5, options[2]);
            pstmt.setString(6, options[3]);
            pstmt.setInt(7, question.getCorrectOptionIndex() + 1);
            pstmt.setString(8, question.getCategory());
            pstmt.setInt(9, question.getDifficulty());

            pstmt.executeUpdate();
            System.out.println("Question added to exam ID=" + examId);

        } catch (SQLException e) {
            System.err.println("Error adding question: " + e.getMessage());
        }
    }

    public static List<Question> getAllQuestions() {
        List<Question> questions = new ArrayList<>();
        String sql = "SELECT * FROM questions ORDER BY id";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                String[] options = {
                        rs.getString("option1"),
                        rs.getString("option2"),
                        rs.getString("option3"),
                        rs.getString("option4")
                };

                Question question = new Question(
                        rs.getInt("id"),
                        rs.getString("text"),
                        options,
                        rs.getInt("correct_option") - 1,
                        rs.getString("category"),
                        rs.getInt("difficulty")
                );
                questions.add(question);
            }

        } catch (SQLException e) {
            System.err.println("Error getting questions: " + e.getMessage());
        }

        return questions;
    }

    public static void deleteQuestion(int id) {
        String sql = "DELETE FROM questions WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("Question ID=" + id + " deleted");
            } else {
                System.out.println("Question with ID=" + id + " not found");
            }

        } catch (SQLException e) {
            System.err.println("Error deleting question: " + e.getMessage());
        }
    }
}