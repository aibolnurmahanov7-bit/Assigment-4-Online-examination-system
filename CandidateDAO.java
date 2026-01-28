import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CandidateDAO {

    public static void addCandidate(Candidate candidate) {
        String sql = "INSERT INTO candidates (name, email, specialization, score) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, candidate.getName());
            pstmt.setString(2, candidate.getEmail());
            pstmt.setString(3, candidate.getSpecialization());
            pstmt.setInt(4, candidate.getScore());

            pstmt.executeUpdate();
            System.out.println("Candidate added: " + candidate.getName());

        } catch (SQLException e) {
            System.err.println("Error adding candidate: " + e.getMessage());
        }
    }

    public static List<Candidate> getAllCandidates() {
        List<Candidate> candidates = new ArrayList<>();
        String sql = "SELECT * FROM candidates ORDER BY id";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Candidate candidate = new Candidate(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("specialization")
                );
                candidate.setScore(rs.getInt("score"));
                candidates.add(candidate);
            }

        } catch (SQLException e) {
            System.err.println("Error getting candidates: " + e.getMessage());
        }

        return candidates;
    }

    public static Candidate getCandidateById(int id) {
        String sql = "SELECT * FROM candidates WHERE id = ?";
        Candidate candidate = null;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                candidate = new Candidate(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("specialization")
                );
                candidate.setScore(rs.getInt("score"));
            }

        } catch (SQLException e) {
            System.err.println("Error finding candidate: " + e.getMessage());
        }

        return candidate;
    }

    public static void updateCandidateScore(int id, int newScore) {
        String sql = "UPDATE candidates SET score = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, newScore);
            pstmt.setInt(2, id);

            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Candidate ID=" + id + " score updated: " + newScore);
            } else {
                System.out.println("Candidate with ID=" + id + " not found");
            }

        } catch (SQLException e) {
            System.err.println("Error updating score: " + e.getMessage());
        }
    }

    public static void deleteCandidate(int id) {
        String sql = "DELETE FROM candidates WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);

            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Candidate ID=" + id + " deleted");
            } else {
                System.out.println("Candidate with ID=" + id + " not found");
            }

        } catch (SQLException e) {
            System.err.println("Error deleting candidate: " + e.getMessage());
        }
    }

    public static List<Candidate> findCandidatesBySpecialization(String specialization) {
        List<Candidate> candidates = new ArrayList<>();
        String sql = "SELECT * FROM candidates WHERE specialization ILIKE ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, "%" + specialization + "%");
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Candidate candidate = new Candidate(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("specialization")
                );
                candidate.setScore(rs.getInt("score"));
                candidates.add(candidate);
            }

        } catch (SQLException e) {
            System.err.println("Error searching: " + e.getMessage());
        }

        return candidates;
    }
}