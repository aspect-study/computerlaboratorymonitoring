package computerlaboratorymonitoring.java.com.lab.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import computerlaboratorymonitoring.java.com.lab.model.SoftwareInventory;
import computerlaboratorymonitoring.java.com.lab.util.DatabaseConnection;

/**
* Pre! Dito natin i-manage yung software licenses and inventory natin
* May unique constraint to sa software_name + version para iwas duplicate
* Need i-track yung expiry dates para di tayo ma-audit hehe
*/
public class SoftwareInventoryDAO {
   
   // Add new software sa inventory pre
   // Auto fill yung created_at tsaka updated_at timestamps
   public void insert(SoftwareInventory software) {
       String sql = "INSERT INTO software_inventory (software_name, version, license_key, " +
                   "license_expiry, created_at, updated_at) VALUES (?, ?, ?, ?, NOW(), NOW())";
       
       try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
           
           // Lagay muna lahat ng details
           stmt.setString(1, software.getSoftwareName());
           stmt.setString(2, software.getVersion());
           stmt.setString(3, software.getLicenseKey());
           stmt.setDate(4, new java.sql.Date(software.getLicenseExpiry().getTime()));
           
           int affectedRows = stmt.executeUpdate();
           
           if (affectedRows > 0) {
               // Kunin yung bagong software_id
               try (ResultSet rs = stmt.getGeneratedKeys()) {
                   if (rs.next()) {
                       software.setSoftwareId(rs.getInt(1));
                   }
               }
               // Kunin din yung timestamps na na-generate
               try (PreparedStatement getTimestamps = conn.prepareStatement(
                       "SELECT created_at, updated_at FROM software_inventory WHERE software_id = ?")) {
                   getTimestamps.setInt(1, software.getSoftwareId());
                   try (ResultSet rs = getTimestamps.executeQuery()) {
                       if (rs.next()) {
                           software.setCreatedAt(rs.getTimestamp("created_at"));
                           software.setUpdatedAt(rs.getTimestamp("updated_at"));
                       }
                   }
               }
           }
       } catch (SQLException e) {
           // Check kung duplicate entry boss
           if (e.getMessage().contains("unique")) {
               throw new RuntimeException("Software with this name and version already exists!");
           }
           throw new RuntimeException("Error inserting software: " + e.getMessage());
       }
   }

   // Update software details
   // Auto-update din yung updated_at timestamp
   public void update(SoftwareInventory software) {
       String sql = "UPDATE software_inventory SET software_name = ?, version = ?, " +
                   "license_key = ?, license_expiry = ?, updated_at = NOW() " +
                   "WHERE software_id = ?";
       
       try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)) {
           
           stmt.setString(1, software.getSoftwareName());
           stmt.setString(2, software.getVersion());
           stmt.setString(3, software.getLicenseKey());
           stmt.setDate(4, new java.sql.Date(software.getLicenseExpiry().getTime()));
           stmt.setInt(5, software.getSoftwareId());
           
           int affectedRows = stmt.executeUpdate();
           
           if (affectedRows > 0) {
               // Kunin yung bagong updated_at timestamp pre
               try (PreparedStatement getTimestamp = conn.prepareStatement(
                       "SELECT updated_at FROM software_inventory WHERE software_id = ?")) {
                   getTimestamp.setInt(1, software.getSoftwareId());
                   try (ResultSet rs = getTimestamp.executeQuery()) {
                       if (rs.next()) {
                           software.setUpdatedAt(rs.getTimestamp("updated_at"));
                       }
                   }
               }
           } else {
               throw new RuntimeException("Software not found!");
           }
       } catch (SQLException e) {
           // Check ulit kung may duplicate
           if (e.getMessage().contains("unique")) {
               throw new RuntimeException("Software with this name and version already exists!");
           }
           throw new RuntimeException("Error updating software: " + e.getMessage());
       }
   }

   // Hanap software by ID
   public SoftwareInventory getById(int id) {
       String sql = "SELECT * FROM software_inventory WHERE software_id = ?";
       
       try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)) {
           
           stmt.setInt(1, id);
           
           try (ResultSet rs = stmt.executeQuery()) {
               if (rs.next()) {
                   return extractFromResultSet(rs);
               }
           }
       } catch (SQLException e) {
           throw new RuntimeException("Error retrieving software: " + e.getMessage());
       }
       return null;
   }

   // Kunin lahat ng software, sorted by name tapos version
   public List<SoftwareInventory> getAll() {
       List<SoftwareInventory> softwareList = new ArrayList<>();
       String sql = "SELECT * FROM software_inventory ORDER BY software_name, version";
       
       try (Connection conn = DatabaseConnection.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql)) {
           
           while (rs.next()) {
               softwareList.add(extractFromResultSet(rs));
           }
       } catch (SQLException e) {
           throw new RuntimeException("Error retrieving software list: " + e.getMessage());
       }
       return softwareList;
   }

   // Delete software record
   // Ingat lang pre baka may dependencies to sa ibang tables
   public void delete(int id) {
       String sql = "DELETE FROM software_inventory WHERE software_id = ?";
       
       try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)) {
           
           stmt.setInt(1, id);
           int affectedRows = stmt.executeUpdate();
           
           if (affectedRows == 0) {
               throw new RuntimeException("Software not found!");
           }
       } catch (SQLException e) {
           throw new RuntimeException("Error deleting software: " + e.getMessage());
       }
   }

   // Helper method para i-convert yung ResultSet to object
   private SoftwareInventory extractFromResultSet(ResultSet rs) throws SQLException {
       SoftwareInventory software = new SoftwareInventory();
       software.setSoftwareId(rs.getInt("software_id"));
       software.setSoftwareName(rs.getString("software_name"));
       software.setVersion(rs.getString("version"));
       software.setLicenseKey(rs.getString("license_key"));
       software.setLicenseExpiry(rs.getDate("license_expiry"));
       software.setCreatedAt(rs.getTimestamp("created_at"));
       software.setUpdatedAt(rs.getTimestamp("updated_at"));
       return software;
   }
}