import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.nio.file.Files;
import java.nio.file.Paths;

public class DBSetup {
    private static final String URL = "jdbc:mysql://localhost:3306/?useSSL=false"; 
    private static final String USER = "root"; 
    private static final String PASSWORD = "87878787"; 

    public static void main(String[] args) {
        try {
            // Load MySQL JDBC Driver
            Class.forName("com.mysql.cj.jdbc.Driver");

            // Connect to MySQL (not to a specific DB yet)
            Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
            Statement stmt = conn.createStatement();

            // Read the SQL file
            String sql = new String(Files.readAllBytes(Paths.get("bankdb.sql")));

            // Split into individual statements and execute
            for (String s : sql.split(";")) {
                if (!s.trim().isEmpty()) {
                    stmt.execute(s);
                }
            }

            System.out.println("Database and tables created successfully!");

            stmt.close();
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}