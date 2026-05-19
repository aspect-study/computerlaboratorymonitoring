package computerlaboratorymonitoring.java.com.lab.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import computerlaboratorymonitoring.java.com.lab.model.Laboratory;
import computerlaboratorymonitoring.java.com.lab.util.DatabaseConnection;

public class LaboratoryDAO {

	/**
	* Data access layer para sa laboratories table
	* Dito yung basic CRUD operations para sa computer labs
	*/

	// Add new lab record
	public void insert(Laboratory lab) {
	   // Basic insert query with required fields lang
	   String sql = "INSERT INTO laboratories (lab_name, location, capacity) VALUES (?, ?, ?)";

	   try (Connection conn = DatabaseConnection.getConnection();
	        PreparedStatement stmt = conn.prepareStatement(sql)) {

	       stmt.setString(1, lab.getLabName());
	       stmt.setString(2, lab.getLocation());
	       stmt.setInt(3, lab.getCapacity());  // Ilan PCs kaya ng lab

	       stmt.executeUpdate();
	   } catch (SQLException e) {
	       e.printStackTrace(); // Log error muna natin
	   }
	}

	// Get single lab by ID
	public Laboratory getById(int id) {
	   String sql = "SELECT * FROM laboratories WHERE lab_id = ?";

	   try (Connection conn = DatabaseConnection.getConnection();
	        PreparedStatement stmt = conn.prepareStatement(sql)) {

	       stmt.setInt(1, id);

	       try (ResultSet rs = stmt.executeQuery()) {
	           if (rs.next()) {
	               // Convert ResultSet row to Laboratory object
	               Laboratory lab = new Laboratory();
	               lab.setLabId(rs.getInt("lab_id"));
	               lab.setLabName(rs.getString("lab_name")); 
	               lab.setLocation(rs.getString("location"));
	               lab.setCapacity(rs.getInt("capacity"));
	               return lab;
	           }
	       }
	   } catch (SQLException e) {
	       e.printStackTrace();
	   }
	   return null; // Walang lab na nakita
	}

	// Fetch lahat ng labs 
	public List<Laboratory> getAll() {
	   List<Laboratory> labs = new ArrayList<>();
	   String sql = "SELECT * FROM laboratories";

	   try (Connection conn = DatabaseConnection.getConnection();
	        Statement stmt = conn.createStatement();
	        ResultSet rs = stmt.executeQuery(sql)) {

	       while (rs.next()) {
	           // Convert each row to Laboratory object
	           Laboratory lab = new Laboratory();
	           lab.setLabId(rs.getInt("lab_id"));
	           lab.setLabName(rs.getString("lab_name"));
	           lab.setLocation(rs.getString("location")); 
	           lab.setCapacity(rs.getInt("capacity"));
	           labs.add(lab);
	       }
	   } catch (SQLException e) {
	       e.printStackTrace();
	   }
	   return labs;
	}

	// Update existing lab details
	public void update(Laboratory lab) {
	   // Update query - pwede i-update lahat except lab_id
	   String sql = "UPDATE laboratories SET lab_name = ?, location = ?, capacity = ? WHERE lab_id = ?";

	   try (Connection conn = DatabaseConnection.getConnection();
	        PreparedStatement stmt = conn.prepareStatement(sql)) {

	       stmt.setString(1, lab.getLabName());
	       stmt.setString(2, lab.getLocation());
	       stmt.setInt(3, lab.getCapacity());
	       stmt.setInt(4, lab.getLabId());  // WHERE clause

	       stmt.executeUpdate();
	   } catch (SQLException e) {
	       e.printStackTrace();
	   }
	}

	// Delete lab record
	public void delete(int id) {
	   // Careful sa pag-delete ah! Make sure walang dependent records
	   String sql = "DELETE FROM laboratories WHERE lab_id = ?";

	   try (Connection conn = DatabaseConnection.getConnection();
	        PreparedStatement stmt = conn.prepareStatement(sql)) {

	       stmt.setInt(1, id);
	       stmt.executeUpdate();
	   } catch (SQLException e) {
	       e.printStackTrace();
	   }
	}
    
}
