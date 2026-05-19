package computerlaboratorymonitoring.java.com.lab.model;

import java.util.Date;

public class UsageLog {
	
    private int logId;
    private int computerId;
    private int userId;
    private Date loginTime;
    private Date logoutTime;
    private String purpose;
    private Date createdAt;

    // Additional fields for joining
    private Computer computer;
    private User user;

    public UsageLog() {}

    // Getters
    public int getLogId() { return logId; }
    public int getComputerId() { return computerId; }
    public int getUserId() { return userId; }
    public Date getLoginTime() { return loginTime; }
    public Date getLogoutTime() { return logoutTime; }
    public String getPurpose() { return purpose; }
    public Date getCreatedAt() { return createdAt; }
    public Computer getComputer() { return computer; }
    public User getUser() { return user; }

    // Setters
    public void setLogId(int logId) { this.logId = logId; }
    public void setComputerId(int computerId) { this.computerId = computerId; }
    public void setUserId(int userId) { this.userId = userId; }
    public void setLoginTime(Date loginTime) { this.loginTime = loginTime; }
    public void setLogoutTime(Date logoutTime) { this.logoutTime = logoutTime; }
    public void setPurpose(String purpose) { this.purpose = purpose; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }
    public void setComputer(Computer computer) { this.computer = computer; }
    public void setUser(User user) { this.user = user; }

    @Override
    public String toString() {
        return "UsageLog{" +
                "logId=" + logId +
                ", loginTime=" + loginTime +
                ", logoutTime=" + logoutTime +
                '}';
    }
}