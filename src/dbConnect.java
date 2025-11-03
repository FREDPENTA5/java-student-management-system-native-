import java.sql.*;

public class dbConnect {
    private static Connection mycon = null;

    public Connection getConnection() throws ClassNotFoundException, SQLException {
        String db = "studata", user = "root", pass = "";
        String url = "jdbc:mysql://localhost:3306/" + db;
        Class.forName("com.mysql.cj.jdbc.Driver");
        Connection conn = DriverManager.getConnection(url, user, pass);
        return conn;
    }
    
    public void closeConnection(Connection conn) {
        try {
            if (conn != null) {
                conn.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
