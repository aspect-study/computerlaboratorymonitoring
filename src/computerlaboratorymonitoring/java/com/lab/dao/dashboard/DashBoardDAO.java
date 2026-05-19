package computerlaboratorymonitoring.java.com.lab.dao.dashboard;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import computerlaboratorymonitoring.java.com.lab.util.DatabaseConnection;

public class DashBoardDAO {

	/**
	* Yung metrics class natin para sa dashboard
	* Simple lang to - container ng numbers na ipapakita sa UI
	*/
	public static class DashboardMetrics {
	   public int totalLaboratories;  // Total count ng labs
	   public int totalComputers;     // Total count ng PCs
	   public int activeUsers;        // Ilang users ang currently active
	   public int pendingIssues;      // Ilang issues ang di pa tapos
	}

	/**
	* Main method para kunin lahat ng dashboard metrics
	* Medyo maraming queries pero straightforward lang naman
	*/
	public static DashboardMetrics getDashboardMetrics() {
	   DashboardMetrics metrics = new DashboardMetrics();

	   try (Connection conn = DatabaseConnection.getConnection()) {
	       // Count muna total labs natin
	       try (Statement stmt = conn.createStatement();
	               ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM laboratories")) {
	           if (rs.next()) {
	               metrics.totalLaboratories = rs.getInt(1);
	           }
	       }

	       // Tapos bilang naman ng computers
	       try (Statement stmt = conn.createStatement();
	               ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM computers")) {
	           if (rs.next()) {
	               metrics.totalComputers = rs.getInt(1);
	           }
	       }

	       // Check kung ilang active users
	       // Active = nag-login in the last 24 hours
	       String activeUsersQuery = 
	               "SELECT COUNT(DISTINCT user_id) FROM usage_logs " +
	                       "WHERE login_time >= NOW() - INTERVAL 24 HOUR";
	       try (Statement stmt = conn.createStatement();
	               ResultSet rs = stmt.executeQuery(activeUsersQuery)) {
	           if (rs.next()) {
	               metrics.activeUsers = rs.getInt(1);
	           }
	       }

	       // Lastly, check pending issues
	       // Either 'Open' or 'In Progress' status
	       String pendingIssuesQuery = 
	               "SELECT COUNT(*) FROM issues " +
	                       "WHERE status IN ('Open', 'In Progress')";
	       try (Statement stmt = conn.createStatement();
	               ResultSet rs = stmt.executeQuery(pendingIssuesQuery)) {
	           if (rs.next()) {
	               metrics.pendingIssues = rs.getInt(1);
	           }
	       }

	   } catch (SQLException e) {
	       // Pag may error! Print na lang muna natin
	       System.err.println("Error fetching dashboard metrics: " + e.getMessage());
	       e.printStackTrace();
	   }

	   return metrics;
	}

	/**
	* Para sa activity feed sa dashboard
	* Kinukuha lahat ng activities tapos sort by date
	*/
	public static List<String> getRecentActivities() {
	   List<String> activities = new ArrayList<>();
	   
	   try (Connection conn = DatabaseConnection.getConnection()) {
	       // Kunin lahat ng activity types
	       activities.addAll(getLoginActivities(conn));      // Login/logout events
	       activities.addAll(getMaintenanceActivities(conn)); // Maintenance records  
	       activities.addAll(getIssueActivities(conn));      // Issue reports
	       activities.addAll(getUpdateActivities(conn));      // Status updates
	       
	       // Kuha lang latest 20, para di masyadong mahaba
	       return activities.stream()
	           .limit(20)
	           .collect(Collectors.toList());
	       
	   } catch (SQLException e) {
	       e.printStackTrace();
	       return new ArrayList<>(); // Return empty list na lang kung may error
	   }
	}

	/**
	* Helper method para sa login/logout activities
	* Format: "[LOGIN] User {username} logged in/out from computer {hostname} for {purpose}"
	*/
	private static List<String> getLoginActivities(Connection conn) throws SQLException {
	   List<String> activities = new ArrayList<>();
	   // Medyo complex yung CONCAT pero para maganda formatting ng message
	   String sql = """
	       SELECT 
	           CONCAT('[LOGIN] User ', u.username, ' ', 
	               CASE 
	                   WHEN l.logout_time IS NULL THEN 'logged in to'
	                   ELSE 'logged out from'
	               END,
	               ' computer ', c.hostname, 
	               CASE 
	                   WHEN l.purpose IS NOT NULL THEN CONCAT(' for ', l.purpose)
	                   ELSE ''
	               END
	           ) as description
	       FROM usage_logs l
	       JOIN computers c ON l.computer_id = c.computer_id
	       JOIN users u ON l.user_id = u.user_id
	       WHERE l.login_time >= DATE_SUB(NOW(), INTERVAL 7 DAY)
	       ORDER BY l.login_time DESC
	   """;
	   
	   try (PreparedStatement stmt = conn.prepareStatement(sql)) {
	       ResultSet rs = stmt.executeQuery();
	       while (rs.next()) {
	           activities.add(rs.getString("description"));
	       }
	   }
	   return activities;
	}

	/**
	* Para sa maintenance activities naman
	* Format: "[MAINTENANCE] {type} - {description} on computer {hostname} by technician {username}"
	*/
	private static List<String> getMaintenanceActivities(Connection conn) throws SQLException {
	   List<String> activities = new ArrayList<>();
	   String sql = """
	       SELECT 
	           CONCAT('[MAINTENANCE] ', m.maintenance_type, ' - ', 
	               m.description, ' on computer ', c.hostname,
	               ' by technician ', u.username) as description
	       FROM maintenance_records m
	       JOIN computers c ON m.computer_id = c.computer_id
	       JOIN users u ON m.technician_id = u.user_id
	       WHERE m.created_at >= DATE_SUB(NOW(), INTERVAL 7 DAY)
	       ORDER BY m.created_at DESC
	   """;
	   
	   try (PreparedStatement stmt = conn.prepareStatement(sql)) {
	       ResultSet rs = stmt.executeQuery();
	       while (rs.next()) {
	           activities.add(rs.getString("description"));
	       }
	   }
	   return activities;
	}

	/**
	* Para sa mga issue reports
	* Format: "[ISSUE] {type} - {description} reported for computer {hostname} by {username} ({status})"
	*/
	private static List<String> getIssueActivities(Connection conn) throws SQLException {
	   List<String> activities = new ArrayList<>();
	   String sql = """
	       SELECT 
	           CONCAT('[ISSUE] ', i.issue_type, ' - ', 
	               i.description, ' reported for computer ', c.hostname,
	               ' by ', u.username,
	               CASE 
	                   WHEN i.status = 'Resolved' THEN ' (Resolved)'
	                   ELSE CONCAT(' (', i.status, ')')
	               END) as description
	       FROM issues i
	       JOIN computers c ON i.computer_id = c.computer_id
	       JOIN users u ON i.reported_by = u.user_id
	       WHERE i.created_at >= DATE_SUB(NOW(), INTERVAL 7 DAY)
	       ORDER BY i.created_at DESC
	   """;
	   
	   try (PreparedStatement stmt = conn.prepareStatement(sql)) {
	       ResultSet rs = stmt.executeQuery();
	       while (rs.next()) {
	           activities.add(rs.getString("description"));
	       }
	   }
	   return activities;
	}

	/**
	* Last activity type - computer status updates
	* Format: "[UPDATE] Computer {hostname} status updated to {status}"
	*/
	private static List<String> getUpdateActivities(Connection conn) throws SQLException {
	   List<String> activities = new ArrayList<>();
	   // Simple lang to compared sa iba
	   String sql = """
	       SELECT 
	           CONCAT('[UPDATE] Computer ', hostname, ' status updated to ', status) as description
	       FROM computers
	       WHERE updated_at >= DATE_SUB(NOW(), INTERVAL 7 DAY)
	       AND updated_at != created_at
	       ORDER BY updated_at DESC
	   """;
	   
	   try (PreparedStatement stmt = conn.prepareStatement(sql)) {
	       ResultSet rs = stmt.executeQuery();
	       while (rs.next()) {
	           activities.add(rs.getString("description"));
	       }
	   }
	   return activities;
	}
}

