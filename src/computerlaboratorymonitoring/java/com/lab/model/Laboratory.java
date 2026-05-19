package computerlaboratorymonitoring.java.com.lab.model;

import java.util.Date;

public class Laboratory {
	
    private int labId;
    private String labName;
    private String location;
    private int capacity;
    private Date createdAt;
    private Date updatedAt;

    public Laboratory() {}

    public Laboratory(int labId, String labName, String location, int capacity) {
        this.labId = labId;
        this.labName = labName;
        this.location = location;
        this.capacity = capacity;
    }

    // Getters
    public int getLabId() { return labId; }
    public String getLabName() { return labName; }
    public String getLocation() { return location; }
    public int getCapacity() { return capacity; }
    public Date getCreatedAt() { return createdAt; }
    public Date getUpdatedAt() { return updatedAt; }

    // Setters
    public void setLabId(int labId) { this.labId = labId; }
    public void setLabName(String labName) { this.labName = labName; }
    public void setLocation(String location) { this.location = location; }
    public void setCapacity(int capacity) { this.capacity = capacity; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }
    public void setUpdatedAt(Date updatedAt) { this.updatedAt = updatedAt; }

//    @Override
//    public String toString() {
//        return "Laboratory{" +
//                "labId=" + labId +
//                ", labName='" + labName + '\'' +
//                ", location='" + location + '\'' +
//                ", capacity=" + capacity +
//                '}';
//    }
    
    @Override
    public String toString() {
        return labName;
    }
}
