package computerlaboratorymonitoring.java.com.lab.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import computerlaboratorymonitoring.java.com.lab.model.ComputerSoftware;
import computerlaboratorymonitoring.java.com.lab.util.DatabaseConnection;

public class ComputerSoftwareDAO {
    
	/**
	* Eto yung data layer para sa computer_software table
	* Para ma-track kung anong software naka-install sa bawat PC
	*/

	// Insert new software installation record
	public void insert(ComputerSoftware computerSoftware) {
	   // Simple insert lang sa junction table
	   String sql = "INSERT INTO computer_software (computer_id, software_id, installation_date) " +
	               "VALUES (?, ?, ?)";
	   
	   try (Connection conn = DatabaseConnection.getConnection();
	        PreparedStatement stmt = conn.prepareStatement(sql)) {
	       
	       stmt.setInt(1, computerSoftware.getComputerId());
	       stmt.setInt(2, computerSoftware.getSoftwareId());
	       // Convert java.util.Date to java.sql.Date muna
	       stmt.setDate(3, new java.sql.Date(computerSoftware.getInstallationDate().getTime()));
	       
	       stmt.executeUpdate();
	   } catch (SQLException e) {
	       e.printStackTrace();
	   }
	}

	// Get lahat ng installed software sa isang computer
	public List<ComputerSoftware> getByComputer(int computerId) {
	   List<ComputerSoftware> installations = new ArrayList<>();
	   // Join muna sa software_inventory para makuha name at version
	   String sql = "SELECT cs.*, s.software_name, s.version FROM computer_software cs " +
	               "JOIN software_inventory s ON cs.software_id = s.software_id " +
	               "WHERE cs.computer_id = ?";
	   
	   try (Connection conn = DatabaseConnection.getConnection();
	        PreparedStatement stmt = conn.prepareStatement(sql)) {
	       
	       stmt.setInt(1, computerId);
	       
	       try (ResultSet rs = stmt.executeQuery()) {
	           while (rs.next()) {
	               installations.add(extractFromResultSet(rs));
	           }
	       }
	   } catch (SQLException e) {
	       e.printStackTrace();
	   }
	   return installations;
	}

	// Check naman kung saang computers naka-install yung specific software
	public List<ComputerSoftware> getBySoftware(int softwareId) {
	   List<ComputerSoftware> installations = new ArrayList<>();
	   // Join sa computers para makuha hostname
	   String sql = "SELECT cs.*, c.hostname FROM computer_software cs " +
	               "JOIN computers c ON cs.computer_id = c.computer_id " +
	               "WHERE cs.software_id = ?";
	   
	   try (Connection conn = DatabaseConnection.getConnection();
	        PreparedStatement stmt = conn.prepareStatement(sql)) {
	       
	       stmt.setInt(1, softwareId);
	       
	       try (ResultSet rs = stmt.executeQuery()) {
	           while (rs.next()) {
	               installations.add(extractFromResultSet(rs));
	           }
	       }
	   } catch (SQLException e) {
	       e.printStackTrace();
	   }
	   return installations;
	}

	// Tanggalin yung software sa computer
	public void delete(int computerId, int softwareId) {
	   // Need both IDs kasi composite key sila
	   String sql = "DELETE FROM computer_software WHERE computer_id = ? AND software_id = ?";
	   
	   try (Connection conn = DatabaseConnection.getConnection();
	        PreparedStatement stmt = conn.prepareStatement(sql)) {
	       
	       stmt.setInt(1, computerId);
	       stmt.setInt(2, softwareId);
	       stmt.executeUpdate();
	   } catch (SQLException e) {
	       e.printStackTrace();
	   }
	}

	// Quick check lang kung installed ba yung software sa computer
	public boolean isInstalled(int computerId, int softwareId) {
	   // Count lang instead of fetching data kasi boolean lang naman need natin
	   String sql = "SELECT COUNT(*) FROM computer_software WHERE computer_id = ? AND software_id = ?";
	   
	   try (Connection conn = DatabaseConnection.getConnection();
	        PreparedStatement stmt = conn.prepareStatement(sql)) {
	       
	       stmt.setInt(1, computerId);
	       stmt.setInt(2, softwareId);
	       
	       try (ResultSet rs = stmt.executeQuery()) {
	           if (rs.next()) {
	               return rs.getInt(1) > 0;
	           }
	       }
	   } catch (SQLException e) {
	       e.printStackTrace();
	   }
	   return false; // Default to false kung may error
	}

	// Helper method ulit para sa ResultSet processing
	private ComputerSoftware extractFromResultSet(ResultSet rs) throws SQLException {
	   ComputerSoftware computerSoftware = new ComputerSoftware();
	   computerSoftware.setComputerId(rs.getInt("computer_id"));
	   computerSoftware.setSoftwareId(rs.getInt("software_id"));
	   computerSoftware.setInstallationDate(rs.getDate("installation_date"));
	   computerSoftware.setCreatedAt(rs.getTimestamp("created_at"));
	   return computerSoftware;
	}
}