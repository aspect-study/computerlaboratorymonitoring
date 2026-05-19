package computerlaboratorymonitoring.java.com.lab.model;

public class MaintenanceData {
	
    private String month;
    private int preventiveCount;
    private int correctiveCount;

    public MaintenanceData(String month, int preventiveCount, int correctiveCount) {
        this.month = month;
        this.preventiveCount = preventiveCount;
        this.correctiveCount = correctiveCount;
    }

    public String getMonth() {
        return month;
    }

    public void setMonth(String month) {
        this.month = month;
    }

    public int getPreventiveCount() {
        return preventiveCount;
    }

    public void setPreventiveCount(int preventiveCount) {
        this.preventiveCount = preventiveCount;
    }

    public int getCorrectiveCount() {
        return correctiveCount;
    }

    public void setCorrectiveCount(int correctiveCount) {
        this.correctiveCount = correctiveCount;
    }
    
}
