package computerlaboratorymonitoring.java.com.lab.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import computerlaboratorymonitoring.java.com.lab.model.User;
import computerlaboratorymonitoring.java.com.lab.util.DatabaseConnection;

public class UserDAO {
    
	/**
	* Data access layer para sa users
	* Critical to kaya mas strict yung error handling kaysa ibang DAOs
	*/

	// Create new user account
	public void insert(User user) throws SQLException {
	   String sql = "INSERT INTO users (username, password, full_name, role, email, contact_number) " +
	               "VALUES (?, ?, ?, ?, ?, ?)";
	   
	   try (Connection conn = DatabaseConnection.getConnection();
	        // Need RETURN_GENERATED_KEYS para makuha yung bagong user ID
	        PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
	       
	       stmt.setString(1, user.getUsername());    // Username unique dapat
	       stmt.setString(2, user.getPasswordHash()); // Hashed na dapat to!
	       stmt.setString(3, user.getFullName());
	       stmt.setString(4, user.getRole());        // Admin, Staff, etc.
	       stmt.setString(5, user.getEmail());
	       stmt.setString(6, user.getContactNumber());
	       
	       int affectedRows = stmt.executeUpdate();
	       
	       // Double check kung nag-insert talaga
	       if (affectedRows == 0) {
	           throw new SQLException("Creating user failed, no rows affected.");
	       }
	       
	       // Kunin yung generated ID
	       try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
	           if (generatedKeys.next()) {
	               user.setUserId(generatedKeys.getInt(1));
	           } else {
	               throw new SQLException("Creating user failed, no ID obtained.");
	           }
	       }
	   }
	}

	// Check kung existing na yung username
	public boolean isUsernameExists(String username) throws SQLException {
	   String sql = "SELECT COUNT(user_id) FROM users WHERE username = ?";
	   
	   try (Connection conn = DatabaseConnection.getConnection();
	        PreparedStatement stmt = conn.prepareStatement(sql)) {
	       
	       stmt.setString(1, username);
	       
	       try (ResultSet rs = stmt.executeQuery()) {
	           return rs.next() && rs.getInt(1) > 0;
	       }
	   }
	}

	// Get user by ID
	public User getById(int id) throws SQLException {
	   String sql = "SELECT * FROM users WHERE user_id = ?";
	   
	   try (Connection conn = DatabaseConnection.getConnection();
	        PreparedStatement stmt = conn.prepareStatement(sql)) {
	       
	       stmt.setInt(1, id);
	       
	       try (ResultSet rs = stmt.executeQuery()) {
	           if (rs.next()) {
	               return extractUserFromResultSet(rs);
	           }
	       }
	   }
	   return null; // Walang user na ganyang ID
	}

	// Find user by username
	public User getByUsername(String username) throws SQLException {
	   String sql = "SELECT * FROM users WHERE username = ?";
	   
	   try (Connection conn = DatabaseConnection.getConnection();
	        PreparedStatement stmt = conn.prepareStatement(sql)) {
	       
	       stmt.setString(1, username);
	       
	       try (ResultSet rs = stmt.executeQuery()) {
	           if (rs.next()) {
	               return extractUserFromResultSet(rs);
	           }
	       }
	   }
	   return null;
	}

	// Get all users
	public List<User> getAll() throws SQLException {
	   List<User> users = new ArrayList<>();
	   String sql = "SELECT * FROM users";
	   
	   try (Connection conn = DatabaseConnection.getConnection();
	        Statement stmt = conn.createStatement();
	        ResultSet rs = stmt.executeQuery(sql)) {
	       
	       while (rs.next()) {
	           users.add(extractUserFromResultSet(rs));
	       }
	   }
	   return users;
	}

	// Update user details (except password)
	public void update(User user) throws SQLException {
	   String sql = "UPDATE users SET username = ?, full_name = ?, role = ?, " +
	               "email = ?, contact_number = ? WHERE user_id = ?";
	   
	   try (Connection conn = DatabaseConnection.getConnection();
	        PreparedStatement stmt = conn.prepareStatement(sql)) {
	       
	       stmt.setString(1, user.getUsername());
	       stmt.setString(2, user.getFullName());
	       stmt.setString(3, user.getRole());
	       stmt.setString(4, user.getEmail());
	       stmt.setString(5, user.getContactNumber());
	       stmt.setInt(6, user.getUserId());
	       
	       int affectedRows = stmt.executeUpdate();
	       if (affectedRows == 0) {
	           throw new SQLException("Updating user failed, no rows affected.");
	       }
	   }
	}

	// Separate method para sa password update
	public void updatePassword(int userId, String newPasswordHash) throws SQLException {
	   String sql = "UPDATE users SET password = ? WHERE user_id = ?";
	   
	   try (Connection conn = DatabaseConnection.getConnection();
	        PreparedStatement stmt = conn.prepareStatement(sql)) {
	       
	       stmt.setString(1, newPasswordHash);  // Dapat hashed na to!
	       stmt.setInt(2, userId);
	       
	       int affectedRows = stmt.executeUpdate();
	       if (affectedRows == 0) {
	           throw new SQLException("Updating password failed, no rows affected.");
	       }
	   }
	}

	// Delete user account - ingat dito!
	public void delete(int id) throws SQLException {
	   String sql = "DELETE FROM users WHERE user_id = ?";
	   
	   try (Connection conn = DatabaseConnection.getConnection();
	        PreparedStatement stmt = conn.prepareStatement(sql)) {
	       
	       stmt.setInt(1, id);
	       
	       int affectedRows = stmt.executeUpdate();
	       if (affectedRows == 0) {
	           throw new SQLException("Deleting user failed, no rows affected.");
	       }
	   }
	}

	// Check login credentials
	public User validateLogin(String username, String hashedPassword) throws SQLException {
	   String sql = "SELECT * FROM users WHERE username = ? AND password = ?";
	   
	   try (Connection conn = DatabaseConnection.getConnection();
	        PreparedStatement stmt = conn.prepareStatement(sql)) {
	       
	       stmt.setString(1, username);
	       stmt.setString(2, hashedPassword);  // Compare hashed passwords
	       
	       try (ResultSet rs = stmt.executeQuery()) {
	           if (rs.next()) {
	               return extractUserFromResultSet(rs);
	           }
	       }
	   }
	   return null; // Invalid credentials
	}
	
	/**
     * Retrieves all users with the Lab Technician role
     * @return List of technician users
     * @throws SQLException if database access error occurs
     */
    public List<User> getTechnicians() throws SQLException {
        List<User> technicians = new ArrayList<>();
        String sql = "SELECT * FROM users WHERE role = 'Lab Technician'";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                technicians.add(extractUserFromResultSet(rs));
            }
        }
        return technicians;
    }

	// Helper method para sa ResultSet conversion
	private User extractUserFromResultSet(ResultSet rs) throws SQLException {
	   User user = new User();
	   user.setUserId(rs.getInt("user_id"));
	   user.setUsername(rs.getString("username"));
	   user.setPasswordHash(rs.getString("password"));
	   user.setFullName(rs.getString("full_name"));
	   user.setRole(rs.getString("role"));
	   user.setEmail(rs.getString("email"));
	   user.setContactNumber(rs.getString("contact_number"));
	   user.setCreatedAt(rs.getTimestamp("created_at"));
	   user.setUpdatedAt(rs.getTimestamp("updated_at"));
	   return user;
	}
}