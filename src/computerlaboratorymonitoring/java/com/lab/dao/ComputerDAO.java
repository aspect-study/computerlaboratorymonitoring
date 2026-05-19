package computerlaboratorymonitoring.java.com.lab.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import computerlaboratorymonitoring.java.com.lab.model.Computer;
import computerlaboratorymonitoring.java.com.lab.util.DatabaseConnection;

public class ComputerDAO {
    
	/**
	* Pre eto yung basic CRUD operations para sa computers
	* Medyo standard lang naman implementation
	*/

	// Add new computer sa database
	public void insert(Computer computer) {
	   // Basic insert query lang, lahat ng fields required
	   String sql = "INSERT INTO computers (lab_id, hostname, ip_address, mac_address, specifications, status) " +
	               "VALUES (?, ?, ?, ?, ?, ?)";
	   
	   try (Connection conn = DatabaseConnection.getConnection();
	        PreparedStatement stmt = conn.prepareStatement(sql)) {
	       
	       // Set parameters one by one, ayaw natin ng SQL injection no
	       stmt.setInt(1, computer.getLabId());
	       stmt.setString(2, computer.getHostname());
	       stmt.setString(3, computer.getIpAddress());
	       stmt.setString(4, computer.getMacAddress());
	       stmt.setString(5, computer.getSpecifications());
	       stmt.setString(6, computer.getStatus());
	       
	       stmt.executeUpdate();
	   } catch (SQLException e) {
	       // Whoops may error! Print muna natin
	       e.printStackTrace();
	   }
	}

	// Fetch single computer by ID
	public Computer getById(int id) {
	   // Simple select by ID lang
	   String sql = "SELECT * FROM computers WHERE computer_id = ?";
	   
	   try (Connection conn = DatabaseConnection.getConnection();
	        PreparedStatement stmt = conn.prepareStatement(sql)) {
	       
	       stmt.setInt(1, id);
	       
	       try (ResultSet rs = stmt.executeQuery()) {
	           // Check kung may result
	           if (rs.next()) {
	               return extractComputerFromResultSet(rs);
	           }
	       }
	   } catch (SQLException e) {
	       e.printStackTrace();
	   }
	   return null; // Wala atang nakita
	}

	// Kunin lahat ng computers
	public List<Computer> getAll() {
	   List<Computer> computers = new ArrayList<>();
	   // No WHERE clause, kunin lahat!
	   String sql = "SELECT * FROM computers";
	   
	   try (Connection conn = DatabaseConnection.getConnection();
	        Statement stmt = conn.createStatement();
	        ResultSet rs = stmt.executeQuery(sql)) {
	       
	       while (rs.next()) {
	           computers.add(extractComputerFromResultSet(rs));
	       }
	   } catch (SQLException e) {
	       e.printStackTrace();
	   }
	   return computers;
	}

	// Filter computers by lab
	public List<Computer> getComputersByLab(int labId) {
	   List<Computer> computers = new ArrayList<>();
	   // Similar sa getAll() pero may filter by lab_id
	   String sql = "SELECT * FROM computers WHERE lab_id = ?";
	   
	   try (Connection conn = DatabaseConnection.getConnection();
	        PreparedStatement stmt = conn.prepareStatement(sql)) {
	       
	       stmt.setInt(1, labId);
	       
	       try (ResultSet rs = stmt.executeQuery()) {
	           while (rs.next()) {
	               computers.add(extractComputerFromResultSet(rs));
	           }
	       }
	   } catch (SQLException e) {
	       e.printStackTrace();
	   }
	   return computers;
	}

	// Update existing computer details
	public void update(Computer computer) {
	   // Update lahat ng fields except computer_id syempre
	   String sql = "UPDATE computers SET lab_id = ?, hostname = ?, ip_address = ?, " +
	               "mac_address = ?, specifications = ?, status = ? WHERE computer_id = ?";
	   
	   try (Connection conn = DatabaseConnection.getConnection();
	        PreparedStatement stmt = conn.prepareStatement(sql)) {
	       
	       // Same params as insert, plus computer_id sa dulo
	       stmt.setInt(1, computer.getLabId());
	       stmt.setString(2, computer.getHostname());
	       stmt.setString(3, computer.getIpAddress());
	       stmt.setString(4, computer.getMacAddress());
	       stmt.setString(5, computer.getSpecifications());
	       stmt.setString(6, computer.getStatus());
	       stmt.setInt(7, computer.getComputerId());
	       
	       stmt.executeUpdate();
	   } catch (SQLException e) {
	       e.printStackTrace();
	   }
	}

	// Delete computer record
	public void delete(int id) {
	   // Simple delete by ID lang
	   String sql = "DELETE FROM computers WHERE computer_id = ?";
	   
	   try (Connection conn = DatabaseConnection.getConnection();
	        PreparedStatement stmt = conn.prepareStatement(sql)) {
	       
	       stmt.setInt(1, id);
	       stmt.executeUpdate();
	   } catch (SQLException e) {
	       e.printStackTrace();
	   }
	}

	// Helper method para di paulit-ulit yung parsing ng ResultSet
	private Computer extractComputerFromResultSet(ResultSet rs) throws SQLException {
	   Computer computer = new Computer();
	   // Map lahat ng fields from DB to object
	   computer.setComputerId(rs.getInt("computer_id"));
	   computer.setLabId(rs.getInt("lab_id"));
	   computer.setHostname(rs.getString("hostname"));
	   computer.setIpAddress(rs.getString("ip_address"));
	   computer.setMacAddress(rs.getString("mac_address"));
	   computer.setSpecifications(rs.getString("specifications"));
	   computer.setStatus(rs.getString("status"));
	   computer.setPurchaseDate(rs.getDate("purchase_date"));
	   computer.setWarrantyExpiry(rs.getDate("warranty_expiry"));
	   return computer;
	}
}