package computerlaboratorymonitoring.java.com.lab.model;

import java.util.Date;

public class SoftwareInventory {
	
    private int softwareId;
    private String softwareName;
    private String version;
    private String licenseKey;
    private Date licenseExpiry;
    private Date createdAt;
    private Date updatedAt;

    public SoftwareInventory() {}

    // Getters
    public int getSoftwareId() { return softwareId; }
    public String getSoftwareName() { return softwareName; }
    public String getVersion() { return version; }
    public String getLicenseKey() { return licenseKey; }
    public Date getLicenseExpiry() { return licenseExpiry; }
    public Date getCreatedAt() { return createdAt; }
    public Date getUpdatedAt() { return updatedAt; }

    // Setters
    public void setSoftwareId(int softwareId) { this.softwareId = softwareId; }
    public void setSoftwareName(String softwareName) { this.softwareName = softwareName; }
    public void setVersion(String version) { this.version = version; }
    public void setLicenseKey(String licenseKey) { this.licenseKey = licenseKey; }
    public void setLicenseExpiry(Date licenseExpiry) { this.licenseExpiry = licenseExpiry; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }
    public void setUpdatedAt(Date updatedAt) { this.updatedAt = updatedAt; }

    @Override
    public String toString() {
        return "SoftwareInventory{" +
                "softwareId=" + softwareId +
                ", softwareName='" + softwareName + '\'' +
                ", version='" + version + '\'' +
                '}';
    }
}
