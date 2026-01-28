import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {

    public static int createUser(String name, String email, String userType,
                                 String specialization, String department) {
        String sql = "INSERT INTO users (name, email, user_type, specialization, department) " +
                "VALUES (?, ?, ?, ?, ?) RETURNING id";
        int userId = -1;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, name);
            pstmt.setString(2, email);
            pstmt.setString(3, userType.toUpperCase());
            pstmt.setString(4, specialization);
            pstmt.setString(5, department);

            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                userId = rs.getInt(1);
                System.out.println("User created: " + name + " (ID: " + userId + ")");
            }

        } catch (SQLException e) {
            System.err.println("Error creating user: " + e.getMessage());
        }

        return userId;
    }

    public static int createCandidate(Candidate candidate) {
        return createUser(
                candidate.getName(),
                candidate.getEmail(),
                "CANDIDATE",
                candidate.getSpecialization(),
                null
        );
    }

    public static int createAdmin(ExamAdministrator admin) {
        return createUser(
                admin.getName(),
                admin.getEmail(),
                "ADMIN",
                null,
                admin.getDepartment()
        );
    }

    public static User getUserById(int id) {
        String sql = "SELECT * FROM users WHERE id = ?";
        User user = null;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                String userType = rs.getString("user_type");

                if ("CANDIDATE".equals(userType)) {
                    Candidate candidate = new Candidate(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getString("email"),
                            rs.getString("specialization")
                    );
                    candidate.setScore(rs.getInt("score"));
                    user = candidate;

                } else if ("ADMIN".equals(userType)) {
                    ExamAdministrator admin = new ExamAdministrator(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getString("email"),
                            rs.getString("department")
                    );
                    admin.setExamsCreated(rs.getInt("exams_created"));
                    user = admin;
                }
            }

        } catch (SQLException e) {
            System.err.println("Error getting user: " + e.getMessage());
        }

        return user;
    }

    public static List<User> getUsersByType(String userType) {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users WHERE user_type = ? ORDER BY name";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, userType.toUpperCase());
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                if ("CANDIDATE".equals(userType)) {
                    Candidate candidate = new Candidate(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getString("email"),
                            rs.getString("specialization")
                    );
                    candidate.setScore(rs.getInt("score"));
                    users.add(candidate);
                }
            }

        } catch (SQLException e) {
            System.err.println("Error getting users: " + e.getMessage());
        }

        return users;
    }

    public static void updateCandidateScore(int userId, int newScore) {
        String sql = "UPDATE users SET score = ? WHERE id = ? AND user_type = 'CANDIDATE'";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, newScore);
            pstmt.setInt(2, userId);

            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("User ID=" + userId + " score updated: " + newScore);
            }

        } catch (SQLException e) {
            System.err.println("Error updating score: " + e.getMessage());
        }
    }

    public static void incrementExamsCreated(int adminId) {
        String sql = "UPDATE users SET exams_created = exams_created + 1 WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, adminId);
            pstmt.executeUpdate();

        } catch (SQLException e) {
            System.err.println("Error updating counter: " + e.getMessage());
        }
    }

    public static boolean deleteUser(int id) {
        String sql = "DELETE FROM users WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("User ID=" + id + " deleted");
                return true;
            }

        } catch (SQLException e) {
            System.err.println("Error deleting user: " + e.getMessage());
        }

        return false;
    }
}