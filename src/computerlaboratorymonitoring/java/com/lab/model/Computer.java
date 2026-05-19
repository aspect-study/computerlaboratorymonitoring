package computerlaboratorymonitoring.java.com.lab.model;

import java.util.Date;

public class Computer {
	
    private int computerId;
    private int labId;
    private String hostname;
    private String ipAddress;
    private String macAddress;
    private String specifications;
    private String status;
    private Date purchaseDate;
    private Date warrantyExpiry;
    private Date createdAt;
    private Date updatedAt;

    // Additional field for joining with Laboratory
    private Laboratory laboratory;

    public Computer() {}

    // Getters
    public int getComputerId() { return computerId; }
    public int getLabId() { return labId; }
    public String getHostname() { return hostname; }
    public String getIpAddress() { return ipAddress; }
    public String getMacAddress() { return macAddress; }
    public String getSpecifications() { return specifications; }
    public String getStatus() { return status; }
    public Date getPurchaseDate() { return purchaseDate; }
    public Date getWarrantyExpiry() { return warrantyExpiry; }
    public Date getCreatedAt() { return createdAt; }
    public Date getUpdatedAt() { return updatedAt; }
    public Laboratory getLaboratory() { return laboratory; }

    // Setters
    public void setComputerId(int computerId) { this.computerId = computerId; }
    public void setLabId(int labId) { this.labId = labId; }
    public void setHostname(String hostname) { this.hostname = hostname; }
    public void setIpAddress(String ipAddress) { this.ipAddress = ipAddress; }
    public void setMacAddress(String macAddress) { this.macAddress = macAddress; }
    public void setSpecifications(String specifications) { this.specifications = specifications; }
    public void setStatus(String status) { this.status = status; }
    public void setPurchaseDate(Date purchaseDate) { this.purchaseDate = purchaseDate; }
    public void setWarrantyExpiry(Date warrantyExpiry) { this.warrantyExpiry = warrantyExpiry; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }
    public void setUpdatedAt(Date updatedAt) { this.updatedAt = updatedAt; }
    public void setLaboratory(Laboratory laboratory) { this.laboratory = laboratory; }
    
    @Override
    public String toString() {
        return hostname + " - " + ipAddress + " [" + status + "]";
    }
}
