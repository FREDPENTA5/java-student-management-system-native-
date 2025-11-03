import java.sql.*;
import javax.swing.JOptionPane;

public class AuthManager {
    private dbConnect db;
    private String currentUser;
    private String currentRole;
    
    public AuthManager() {
        db = new dbConnect();
    }
    
    public boolean authenticate(String username, String password) {
        Connection conn = null;
        try {
            conn = db.getConnection();
            String sql = "SELECT * FROM users WHERE username = ? AND password = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                currentUser = username;
                currentRole = rs.getString("role");
                return true;
            } else {
                JOptionPane.showMessageDialog(null, "Invalid username or password!", 
                    "Login Failed", JOptionPane.ERROR_MESSAGE);
                return false;
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Database error: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        } finally {
            db.closeConnection(conn);
        }
    }
    
    public String getCurrentUser() {
        return currentUser;
    }
    
    public String getCurrentRole() {
        return currentRole;
    }
    
    public boolean isAdmin() {
        return "admin".equals(currentRole);
    }
    
    public void logout() {
        currentUser = null;
        currentRole = null;
    }
}


