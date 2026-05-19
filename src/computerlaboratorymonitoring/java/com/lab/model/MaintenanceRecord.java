package computerlaboratorymonitoring.java.com.lab.model;

import java.math.BigDecimal;
import java.util.Date;

public class MaintenanceRecord {
	
    private int recordId;
    private int computerId;
    private int technicianId;
    private String maintenanceType;
    private String description;
    private Date maintenanceDate;
    private BigDecimal cost;
    private String status;
    private Date createdAt;
    private Date updatedAt;

    // Additional fields for joining
    private Computer computer;
    private User technician;

    public MaintenanceRecord() {}

    // Getters
    public int getRecordId() { return recordId; }
    public int getComputerId() { return computerId; }
    public int getTechnicianId() { return technicianId; }
    public String getMaintenanceType() { return maintenanceType; }
    public String getDescription() { return description; }
    public Date getMaintenanceDate() { return maintenanceDate; }
    public BigDecimal getCost() { return cost; }
    public String getStatus() { return status; }
    public Date getCreatedAt() { return createdAt; }
    public Date getUpdatedAt() { return updatedAt; }
    public Computer getComputer() { return computer; }
    public User getTechnician() { return technician; }

    // Setters
    public void setRecordId(int recordId) { this.recordId = recordId; }
    public void setComputerId(int computerId) { this.computerId = computerId; }
    public void setTechnicianId(int technicianId) { this.technicianId = technicianId; }
    public void setMaintenanceType(String maintenanceType) { this.maintenanceType = maintenanceType; }
    public void setDescription(String description) { this.description = description; }
    public void setMaintenanceDate(Date maintenanceDate) { this.maintenanceDate = maintenanceDate; }
    public void setCost(BigDecimal cost) { this.cost = cost; }
    public void setStatus(String status) { this.status = status; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }
    public void setUpdatedAt(Date updatedAt) { this.updatedAt = updatedAt; }
    public void setComputer(Computer computer) { this.computer = computer; }
    public void setTechnician(User technician) { this.technician = technician; }

    @Override
    public String toString() {
        return "MaintenanceRecord{" +
                "recordId=" + recordId +
                ", maintenanceType='" + maintenanceType + '\'' +
                ", maintenanceDate=" + maintenanceDate +
                ", status='" + status + '\'' +
                '}';
    }
}
