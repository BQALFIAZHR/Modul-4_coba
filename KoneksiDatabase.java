import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.sql.Timestamp;

public class KoneksiDatabase {

    private static final String DB_URL = "jdbc:mysql://localhost:3306/typing_dash";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "";

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
       
            throw new RuntimeException("Gagal memuat MySQL JDBC Driver", e);
        }
    }


    public static Connection getConnection() throws SQLException {
       
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
    }

  

    public int loginUser(String username, String password) {
        String sql = "SELECT user_id FROM users WHERE username = ? AND password = ?";
      
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("user_id");
                } else {
                    return -1;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error saat login: " + e.getMessage());
            return -1;
        }
    }

    public boolean registerUser(String username, String password) {
        String checkSql = "SELECT user_id FROM users WHERE username = ?";
      
        try (Connection conn = getConnection();
             PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
            
            checkStmt.setString(1, username);
            try (ResultSet rs = checkStmt.executeQuery()) {
                if (rs.next()) {
                    System.out.println("Registrasi gagal: Username duplikat.");
                    return false;
                }
            }
            
            String insertSql = "INSERT INTO users (username, password) VALUES (?, ?)";
            try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                insertStmt.setString(1, username);
                insertStmt.setString(2, password);
                
                int rowsAffected = insertStmt.executeUpdate();
                return rowsAffected > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error saat registrasi: " + e.getMessage());
            return false;
        }
    }

    public List<String> getSoal() {
        List<String> daftarSoal = new ArrayList<>();
        String sql = "SELECT data FROM soal";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                daftarSoal.add(rs.getString("data"));
            }
        } catch (SQLException e) {
            System.err.println("Error saat mengambil soal: " + e.getMessage());
        }
        return daftarSoal;
    }

    public boolean saveScore(int userId, double wpm, double accuracy) {
        String sql = "INSERT INTO scores (user_id, wpm, accuracy, timestamp) VALUES (?, ?, ?, NOW())";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, userId);
            pstmt.setDouble(2, wpm);
            pstmt.setDouble(3, accuracy);
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error saat menyimpan skor: " + e.getMessage());
            return false;
        }
    }

    public List<Object[]> getLeaderboard() {
        List<Object[]> leaderboardData = new ArrayList<>();
        String sql = "SELECT u.username, s.wpm, s.accuracy, s.timestamp " +
                     "FROM scores s " +
                     "JOIN users u ON s.user_id = u.user_id " +
                     "ORDER BY s.wpm DESC " +
                     "LIMIT 10";
                     
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                String username = rs.getString("username");
                double wpm = rs.getDouble("wpm");
                double accuracy = rs.getDouble("accuracy");
                Timestamp timestamp = rs.getTimestamp("timestamp");
                
                leaderboardData.add(new Object[]{username, wpm, accuracy, timestamp});
            }
        } catch (SQLException e) {
            System.err.println("Error saat mengambil data leaderboard: " + e.getMessage());
        }
        return leaderboardData;
    }
}