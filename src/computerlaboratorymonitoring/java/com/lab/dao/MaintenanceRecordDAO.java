package computerlaboratorymonitoring.java.com.lab.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import computerlaboratorymonitoring.java.com.lab.model.Computer;
import computerlaboratorymonitoring.java.com.lab.model.MaintenanceRecord;
import computerlaboratorymonitoring.java.com.lab.model.User;
import computerlaboratorymonitoring.java.com.lab.util.DatabaseConnection;

/**
* Yo pre! Ito yung DAO para sa maintenance records ng mga PC
* May JOIN queries din to para kunin yung details ng computer at technician
*/
public class MaintenanceRecordDAO {
   
   // Insert new maintenance record pre
   // Auto-generate yung created_at tsaka updated_at
   public void insert(MaintenanceRecord record) {
       String sql = "INSERT INTO maintenance_records (computer_id, technician_id, maintenance_type, " +
                   "description, maintenance_date, cost, status, created_at, updated_at) " +
                   "VALUES (?, ?, ?, ?, ?, ?, ?, NOW(), NOW())";
       
       try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
           
           // Fill up muna natin lahat ng values boss
           stmt.setInt(1, record.getComputerId());
           stmt.setInt(2, record.getTechnicianId());
           stmt.setString(3, record.getMaintenanceType());
           stmt.setString(4, record.getDescription());
           stmt.setDate(5, new java.sql.Date(record.getMaintenanceDate().getTime()));
           stmt.setBigDecimal(6, record.getCost());
           stmt.setString(7, record.getStatus());
           
           int affectedRows = stmt.executeUpdate();
           
           // Kunin yung record ID na na-generate 
           if (affectedRows > 0) {
               try (ResultSet rs = stmt.getGeneratedKeys()) {
                   if (rs.next()) {
                       record.setRecordId(rs.getInt(1));
                   }
               }
           }
       } catch (SQLException e) {
           throw new RuntimeException("Error inserting maintenance record: " + e.getMessage());
       }
   }

   // Hanapin record by ID boss
   // May kasamang computer at technician details na din
   public MaintenanceRecord getById(int id) {
       String sql = "SELECT mr.*, " +
                   "c.hostname, c.ip_address, c.mac_address, c.specifications, c.status as computer_status, " +
                   "u.full_name as technician_name " +
                   "FROM maintenance_records mr " +
                   "LEFT JOIN computers c ON mr.computer_id = c.computer_id " +
                   "LEFT JOIN users u ON mr.technician_id = u.user_id " +
                   "WHERE mr.record_id = ?";
       
       try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)) {
           
           stmt.setInt(1, id);
           
           try (ResultSet rs = stmt.executeQuery()) {
               if (rs.next()) {
                   return extractFromResultSet(rs);
               }
           }
       } catch (SQLException e) {
           throw new RuntimeException("Error retrieving maintenance record: " + e.getMessage());
       }
       return null;
   }

   // Kuha lahat ng records pre, latest maintenance muna
   // Complete details na to with computer and technician info
   public List<MaintenanceRecord> getAll() {
       List<MaintenanceRecord> records = new ArrayList<>();
       String sql = "SELECT mr.*, " +
                   "c.hostname, c.ip_address, c.mac_address, c.specifications, c.status as computer_status, " +
                   "u.full_name as technician_name " +
                   "FROM maintenance_records mr " +
                   "LEFT JOIN computers c ON mr.computer_id = c.computer_id " +
                   "LEFT JOIN users u ON mr.technician_id = u.user_id " +
                   "ORDER BY mr.maintenance_date DESC";
       
       try (Connection conn = DatabaseConnection.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql)) {
           
           while (rs.next()) {
               records.add(extractFromResultSet(rs));
           }
       } catch (SQLException e) {
           throw new RuntimeException("Error retrieving maintenance records: " + e.getMessage());
       }
       return records;
   }

   // Filter by computer ID pre
   // Useful to pag check ng maintenance history ng specific PC
   public List<MaintenanceRecord> getByComputerId(int computerId) {
       List<MaintenanceRecord> records = new ArrayList<>();
       String sql = "SELECT mr.*, " +
                   "c.hostname, c.ip_address, c.mac_address, c.specifications, c.status as computer_status, " +
                   "u.full_name as technician_name " +
                   "FROM maintenance_records mr " +
                   "LEFT JOIN computers c ON mr.computer_id = c.computer_id " +
                   "LEFT JOIN users u ON mr.technician_id = u.user_id " +
                   "WHERE mr.computer_id = ? " +
                   "ORDER BY mr.maintenance_date DESC";
       
       try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)) {
           
           stmt.setInt(1, computerId);
           
           try (ResultSet rs = stmt.executeQuery()) {
               while (rs.next()) {
                   records.add(extractFromResultSet(rs));
               }
           }
       } catch (SQLException e) {
           throw new RuntimeException("Error retrieving maintenance records: " + e.getMessage());
       }
       return records;
   }
   
   // Update record pre
   // Auto-update din yung updated_at timestamp
   public void update(MaintenanceRecord record) {
       String sql = "UPDATE maintenance_records SET " +
                   "computer_id = ?, technician_id = ?, maintenance_type = ?, " +
                   "description = ?, maintenance_date = ?, cost = ?, " +
                   "status = ?, updated_at = NOW() " +
                   "WHERE record_id = ?";
       
       try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)) {
           
           stmt.setInt(1, record.getComputerId());
           stmt.setInt(2, record.getTechnicianId());
           stmt.setString(3, record.getMaintenanceType());
           stmt.setString(4, record.getDescription());
           stmt.setDate(5, new java.sql.Date(record.getMaintenanceDate().getTime()));
           stmt.setBigDecimal(6, record.getCost());
           stmt.setString(7, record.getStatus());
           stmt.setInt(8, record.getRecordId());
           
           // Check kung na-update ba talaga
           int affectedRows = stmt.executeUpdate();
           if (affectedRows == 0) {
               throw new RuntimeException("Updating maintenance record failed, no rows affected.");
           }
       } catch (SQLException e) {
           throw new RuntimeException("Error updating maintenance record: " + e.getMessage());
       }
   }

   // Delete record
   // Ingat lang pre permanent to
   public void delete(int id) {
       String sql = "DELETE FROM maintenance_records WHERE record_id = ?";
       
       try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)) {
           
           stmt.setInt(1, id);
           
           // Check din kung may na-delete ba talaga
           int affectedRows = stmt.executeUpdate();
           if (affectedRows == 0) {
               throw new RuntimeException("Deleting maintenance record failed, no rows affected.");
           }
       } catch (SQLException e) {
           throw new RuntimeException("Error deleting maintenance record: " + e.getMessage());
       }
   }

   // Helper method para ma-extract yung record details from ResultSet
   // Including computer and technician info pre
   private MaintenanceRecord extractFromResultSet(ResultSet rs) throws SQLException {
       MaintenanceRecord record = new MaintenanceRecord();
       record.setRecordId(rs.getInt("record_id"));
       record.setComputerId(rs.getInt("computer_id"));
       record.setTechnicianId(rs.getInt("technician_id"));
       record.setMaintenanceType(rs.getString("maintenance_type"));
       record.setDescription(rs.getString("description"));
       record.setMaintenanceDate(rs.getDate("maintenance_date"));
       record.setCost(rs.getBigDecimal("cost"));
       record.setStatus(rs.getString("status"));
       record.setCreatedAt(rs.getTimestamp("created_at"));
       record.setUpdatedAt(rs.getTimestamp("updated_at"));
       
       // Fill up computer details
       Computer computer = new Computer();
       computer.setComputerId(rs.getInt("computer_id"));
       computer.setHostname(rs.getString("hostname"));
       computer.setIpAddress(rs.getString("ip_address"));
       computer.setMacAddress(rs.getString("mac_address"));
       computer.setSpecifications(rs.getString("specifications"));
       computer.setStatus(rs.getString("computer_status"));
       record.setComputer(computer);
       
       // Tsaka technician details din
       User technician = new User();
       technician.setUserId(rs.getInt("technician_id"));
       technician.setFullName(rs.getString("technician_name"));
       record.setTechnician(technician);
       
       return record;
   }
}