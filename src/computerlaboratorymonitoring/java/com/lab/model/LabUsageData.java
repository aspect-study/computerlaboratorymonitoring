package computerlaboratorymonitoring.java.com.lab.model;

public class LabUsageData {
	
    private String labName;
    private int totalHours;

    public LabUsageData(String labName, int totalHours) {
        this.labName = labName;
        this.totalHours = totalHours;
    }

    public String getLabName() {
        return labName;
    }

    public void setLabName(String labName) {
        this.labName = labName;
    }

    public int getTotalHours() {
        return totalHours;
    }

    public void setTotalHours(int totalHours) {
        this.totalHours = totalHours;
    }
    
}