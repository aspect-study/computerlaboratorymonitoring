package computerlaboratorymonitoring.java.com.lab.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import computerlaboratorymonitoring.java.com.lab.model.UsageLog;
import computerlaboratorymonitoring.java.com.lab.util.DatabaseConnection;

public class UsageLogDAO {
    
	/**
	* Data access para sa usage logs
	* Para ma-track kung sino gumagamit ng computers at kailan
	*/

	// Add new usage log entry
	public void insert(UsageLog log) {
	   // Simple insert query, logout_time wala muna since nag-login pa lang
	   String sql = "INSERT INTO usage_logs (computer_id, user_id, login_time, purpose) " +
	               "VALUES (?, ?, ?, ?)";
	   
	   try (Connection conn = DatabaseConnection.getConnection();
	        PreparedStatement stmt = conn.prepareStatement(sql)) {
	       
	       stmt.setInt(1, log.getComputerId());
	       stmt.setInt(2, log.getUserId());
	       stmt.setTimestamp(3, new Timestamp(log.getLoginTime().getTime())); // Current time
	       stmt.setString(4, log.getPurpose());  // Para saan gagamitin
	       
	       stmt.executeUpdate();
	   } catch (SQLException e) {
	       e.printStackTrace();
	   }
	}

	// Update logout time kapag natapos na gumamit
	public void updateLogoutTime(int logId, Date logoutTime) {
	   String sql = "UPDATE usage_logs SET logout_time = ? WHERE log_id = ?";
	   
	   try (Connection conn = DatabaseConnection.getConnection();
	        PreparedStatement stmt = conn.prepareStatement(sql)) {
	       
	       stmt.setTimestamp(1, new Timestamp(logoutTime.getTime()));
	       stmt.setInt(2, logId);
	       
	       stmt.executeUpdate();
	   } catch (SQLException e) {
	       e.printStackTrace();
	   }
	}

	// Get specific log entry
	public UsageLog getById(int id) {
	   String sql = "SELECT * FROM usage_logs WHERE log_id = ?";
	   
	   try (Connection conn = DatabaseConnection.getConnection();
	        PreparedStatement stmt = conn.prepareStatement(sql)) {
	       
	       stmt.setInt(1, id);
	       
	       try (ResultSet rs = stmt.executeQuery()) {
	           if (rs.next()) {
	               return extractFromResultSet(rs);
	           }
	       }
	   } catch (SQLException e) {
	       e.printStackTrace();
	   }
	   return null;
	}

	// Get all usage logs
	public List<UsageLog> getAll() {
	   List<UsageLog> logs = new ArrayList<>();
	   String sql = "SELECT * FROM usage_logs";
	   
	   try (Connection conn = DatabaseConnection.getConnection();
	        Statement stmt = conn.createStatement();
	        ResultSet rs = stmt.executeQuery(sql)) {
	       
	       while (rs.next()) {
	           logs.add(extractFromResultSet(rs));
	       }
	   } catch (SQLException e) {
	       e.printStackTrace();
	   }
	   return logs;
	}

	// Get logs ng specific computer
	public List<UsageLog> getByComputerId(int computerId) {
	   List<UsageLog> logs = new ArrayList<>();
	   String sql = "SELECT * FROM usage_logs WHERE computer_id = ?";
	   
	   try (Connection conn = DatabaseConnection.getConnection();
	        PreparedStatement stmt = conn.prepareStatement(sql)) {
	       
	       stmt.setInt(1, computerId);
	       
	       try (ResultSet rs = stmt.executeQuery()) {
	           while (rs.next()) {
	               logs.add(extractFromResultSet(rs));
	           }
	       }
	   } catch (SQLException e) {
	       e.printStackTrace();
	   }
	   return logs;
	}

	// Get usage history ng specific user
	public List<UsageLog> getByUserId(int userId) {
	   List<UsageLog> logs = new ArrayList<>();
	   String sql = "SELECT * FROM usage_logs WHERE user_id = ?";
	   
	   try (Connection conn = DatabaseConnection.getConnection();
	        PreparedStatement stmt = conn.prepareStatement(sql)) {
	       
	       stmt.setInt(1, userId);
	       
	       try (ResultSet rs = stmt.executeQuery()) {
	           while (rs.next()) {
	               logs.add(extractFromResultSet(rs));
	           }
	       }
	   } catch (SQLException e) {
	       e.printStackTrace();
	   }
	   return logs;
	}

	// Get currently active users (walang logout time)
	public List<UsageLog> getCurrentlyActive() {
	   List<UsageLog> logs = new ArrayList<>();
	   // Kung null yung logout_time, ibig sabihin active pa
	   String sql = "SELECT * FROM usage_logs WHERE logout_time IS NULL";
	   
	   try (Connection conn = DatabaseConnection.getConnection();
	        Statement stmt = conn.createStatement();
	        ResultSet rs = stmt.executeQuery(sql)) {
	       
	       while (rs.next()) {
	           logs.add(extractFromResultSet(rs));
	       }
	   } catch (SQLException e) {
	       e.printStackTrace();
	   }
	   return logs;
	}

	// Helper method para sa ResultSet conversion
	private UsageLog extractFromResultSet(ResultSet rs) throws SQLException {
	   UsageLog log = new UsageLog();
	   log.setLogId(rs.getInt("log_id"));
	   log.setComputerId(rs.getInt("computer_id"));
	   log.setUserId(rs.getInt("user_id"));
	   log.setLoginTime(rs.getTimestamp("login_time"));
	   log.setLogoutTime(rs.getTimestamp("logout_time"));
	   log.setPurpose(rs.getString("purpose"));
	   log.setCreatedAt(rs.getTimestamp("created_at"));
	   return log;
	}
}
