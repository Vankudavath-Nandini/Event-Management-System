import java.sql.*;
public class MySQLConnection {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/project_1";
        String username = "root";
        String password = "G#4dL8p";
        // Initialize the connection object
        
        // SQL query to get events happening in August 2024
        String query = "SELECT event_name, event_date, event_location " +
        "FROM Events " +
        "WHERE YEAR(event_date) = 2024 AND MONTH(event_date) = 8";
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                // Establish the connection
                Connection con = DriverManager.getConnection(url, username,password);
                Statement sm = con.createStatement();
                ResultSet rs = sm.executeQuery(query);
                System.out.println("Attendees for 'Spring Art Exhibition':");
                 while (rs.next()) {
                String eventName = rs.getString("event_name");
                Timestamp eventDate = rs.getTimestamp("event_date");
                String eventLocation = rs.getString("event_location");
                System.out.println("Event Name: " + eventName);
                System.out.println("Event Date: " + eventDate);
                System.out.println("Event Location: " + eventLocation);
                System.out.println("---------------");
                 }       
            }  
          catch (Exception e) {
            e.printStackTrace();
        }  
    }
}
 
      
            
        
    

