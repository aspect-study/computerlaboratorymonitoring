package computerlaboratorymonitoring.java.com.lab.model;

import java.util.Date;

public class ComputerSoftware {
	
    private int computerId;
    private int softwareId;
    private Date installationDate;
    private Date createdAt;

    // Additional fields for joining
    private Computer computer;
    private SoftwareInventory software;

    public ComputerSoftware() {}

    // Getters
    public int getComputerId() { return computerId; }
    public int getSoftwareId() { return softwareId; }
    public Date getInstallationDate() { return installationDate; }
    public Date getCreatedAt() { return createdAt; }
    public Computer getComputer() { return computer; }
    public SoftwareInventory getSoftware() { return software; }

    // Setters
    public void setComputerId(int computerId) { this.computerId = computerId; }
    public void setSoftwareId(int softwareId) { this.softwareId = softwareId; }
    public void setInstallationDate(Date installationDate) { this.installationDate = installationDate; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }
    public void setComputer(Computer computer) { this.computer = computer; }
    public void setSoftware(SoftwareInventory software) { this.software = software; }

    @Override
    public String toString() {
        return "ComputerSoftware{" +
                "computerId=" + computerId +
                ", softwareId=" + softwareId +
                ", installationDate=" + installationDate +
                '}';
    }
}