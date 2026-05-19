package computerlaboratorymonitoring.java.com.lab.model;

//Helper class for software with installation count
public class SoftwareWithInstallCount {
    private SoftwareInventory software;
    private int installCount;
    
    public SoftwareInventory getSoftware() { return software; }
    public int getInstallCount() { return installCount; }
    
    public void setSoftware(SoftwareInventory software) { this.software = software; }
    public void setInstallCount(int installCount) { this.installCount = installCount; }
}