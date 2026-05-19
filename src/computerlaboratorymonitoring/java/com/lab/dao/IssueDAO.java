package computerlaboratorymonitoring.java.com.lab.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import computerlaboratorymonitoring.java.com.lab.model.Issue;
import computerlaboratorymonitoring.java.com.lab.util.DatabaseConnection;

/**
 * Pre ganito boss - handles lahat ng database operations para sa IT issues
 * Para sa insert, update, delete, tsaka retrieve ng data sa issues table
 */
public class IssueDAO {
    
    // Pare, dito ilalagay yung bagong issue sa database
    // Yung values na need ilagay ay naka-indicate sa comment sa taas
    public void insert(Issue issue) throws SQLException {
        String sql = "INSERT INTO issues (computer_id, reported_by, assigned_to, issue_type, " +
                    "description, priority, status, reported_date, resolution_notes) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            // Boss pag may error dito, check mo muna kung tama yung values
            stmt.setInt(1, issue.getComputerId());
            stmt.setInt(2, issue.getReportedBy());
            stmt.setInt(3, issue.getAssignedTo());
            stmt.setString(4, issue.getIssueType());
            stmt.setString(5, issue.getDescription());
            stmt.setString(6, issue.getPriority());
            stmt.setString(7, issue.getStatus());
            stmt.setTimestamp(8, new Timestamp(issue.getReportedDate().getTime()));
            stmt.setString(9, issue.getResolutionNotes());
            
            stmt.executeUpdate();
        }
    }

    // Gets issue by ID pre, returns null kung walang nakita
    public Issue getById(int id) throws SQLException {
        String sql = "SELECT * FROM issues WHERE issue_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return extractFromResultSet(rs);
                }
            }
        }
        return null;
    }

    // Kuha lahat ng issues, latest muna lalabas 
    // Sorted by reported_date DESC para latest first
    public List<Issue> getAll() throws SQLException {
        List<Issue> issues = new ArrayList<>();
        String sql = "SELECT * FROM issues ORDER BY reported_date DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                issues.add(extractFromResultSet(rs));
            }
        }
        return issues;
    }

    // Pag may changes sa issue pre, dito i-update
    // Check muna kung existing yung issue_id bago mag-update
    public void update(Issue issue) throws SQLException {
        String sql = "UPDATE issues SET computer_id = ?, assigned_to = ?, issue_type = ?, " +
                    "description = ?, priority = ?, status = ?, resolved_date = ?, " +
                    "resolution_notes = ? WHERE issue_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, issue.getComputerId());
            stmt.setInt(2, issue.getAssignedTo());
            stmt.setString(3, issue.getIssueType());
            stmt.setString(4, issue.getDescription());
            stmt.setString(5, issue.getPriority());
            stmt.setString(6, issue.getStatus());
            // Null check muna tayo dito pre para iwas NPE
            stmt.setTimestamp(7, issue.getResolvedDate() != null ? 
                new Timestamp(issue.getResolvedDate().getTime()) : null);
            stmt.setString(8, issue.getResolutionNotes());
            stmt.setInt(9, issue.getIssueId());
            
            stmt.executeUpdate();
        }
    }

    // Delete issue by ID
    // Ingat lang pre, di na marecover to pag na-delete
    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM issues WHERE issue_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }

    // Helper method para di paulit-ulit yung code
    // Extract values from ResultSet to Issue object
    private Issue extractFromResultSet(ResultSet rs) throws SQLException {
        Issue issue = new Issue();
        issue.setIssueId(rs.getInt("issue_id"));
        issue.setComputerId(rs.getInt("computer_id"));
        issue.setReportedBy(rs.getInt("reported_by"));
        issue.setAssignedTo(rs.getInt("assigned_to"));
        issue.setIssueType(rs.getString("issue_type"));
        issue.setDescription(rs.getString("description"));
        issue.setPriority(rs.getString("priority"));
        issue.setStatus(rs.getString("status"));
        issue.setReportedDate(rs.getTimestamp("reported_date"));
        issue.setResolvedDate(rs.getTimestamp("resolved_date"));
        issue.setResolutionNotes(rs.getString("resolution_notes"));
        issue.setCreatedAt(rs.getTimestamp("created_at"));
        issue.setUpdatedAt(rs.getTimestamp("updated_at"));
        return issue;
    }
}