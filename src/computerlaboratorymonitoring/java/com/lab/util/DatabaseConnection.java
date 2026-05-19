package computerlaboratorymonitoring.java.com.lab.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
* Pre ito yung singleton connection natin sa MySQL database
* Port 3307 pede din Port 3306 ha, depende sa setup ng database, 
* wag kalimutan icheck kung gumagana connection
* Baka magkaron ng issue
*/
public class DatabaseConnection {
   
   // Currently naka-local lang to sa 3307
   private static final String URL =
           "jdbc:mysql://localhost:3307/"
           + "computer_lab_monitoring?"
           + "allowPublicKeyRetrieval=true&"
           + "serverTimezone=UTC&useSSL=false";

   private static final String USERNAME = "root";  
   private static final String PASSWORD = "root";  
   
   // Single connection instance lang dapat
   private static Connection connection = null;

   // Get or create connection
   // Automatic na mag-rereconnect kung closed na
   public static Connection getConnection() {
       try {
           if (connection == null || connection.isClosed()) {
               // Load MySQL driver muna
               Class.forName("com.mysql.cj.jdbc.Driver");
               
               // Create new connection
               connection = DriverManager.getConnection(URL, USERNAME, PASSWORD);
           }
       } catch (SQLException | ClassNotFoundException e) {
           // Pag may error, print stack trace muna
           e.printStackTrace();
       }
       return connection;
   }
}