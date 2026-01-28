import java.sql.*;

public class ExamResultDAO {

    public static void saveExamResult(int examId, int userId, int score) {
        String sql = "INSERT INTO exam_results (exam_id, user_id, score) VALUES (?, ?, ?) " +
                "ON CONFLICT (exam_id, user_id) DO UPDATE SET score = EXCLUDED.score";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, examId);
            pstmt.setInt(2, userId);
            pstmt.setInt(3, score);

            pstmt.executeUpdate();
            System.out.println("Exam result saved: user " + userId + ", exam " + examId + ", score: " + score);

            updateUserTotalScore(userId);

        } catch (SQLException e) {
            System.err.println("Error saving result: " + e.getMessage());
        }
    }

    public static void getExamResults(int examId) {
        String sql = "SELECT u.name, er.score, er.completed_at " +
                "FROM exam_results er " +
                "JOIN users u ON er.user_id = u.id " +
                "WHERE er.exam_id = ? " +
                "ORDER BY er.score DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, examId);
            ResultSet rs = pstmt.executeQuery();

            System.out.println("Exam results ID=" + examId + ":");
            while (rs.next()) {
                System.out.println("  " + rs.getString("name") + ": " +
                        rs.getInt("score") + " points (" +
                        rs.getTimestamp("completed_at") + ")");
            }

        } catch (SQLException e) {
            System.err.println("Error getting results: " + e.getMessage());
        }
    }

    private static void updateUserTotalScore(int userId) {
        String sql = "UPDATE users SET score = (" +
                "SELECT AVG(score) FROM exam_results WHERE user_id = ?" +
                ") WHERE id = ? AND user_type = 'CANDIDATE'";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            pstmt.setInt(2, userId);
            pstmt.executeUpdate();

        } catch (SQLException e) {
            System.err.println("Error updating total score: " + e.getMessage());
        }
    }
}