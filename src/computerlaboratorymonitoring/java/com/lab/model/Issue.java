package computerlaboratorymonitoring.java.com.lab.model;

import java.util.Date;

public class Issue {
	
    private int issueId;
    private int computerId;
    private int reportedBy;
    private int assignedTo;
    private String issueType;
    private String description;
    private String priority;
    private String status;
    private Date reportedDate;
    private Date resolvedDate;
    private String resolutionNotes;
    private Date createdAt;
    private Date updatedAt;

    // Additional fields for joining
    private Computer computer;
    private User reporter;
    private User assignee;

    public Issue() {}

    // Getters
    public int getIssueId() { return issueId; }
    public int getComputerId() { return computerId; }
    public int getReportedBy() { return reportedBy; }
    public int getAssignedTo() { return assignedTo; }
    public String getIssueType() { return issueType; }
    public String getDescription() { return description; }
    public String getPriority() { return priority; }
    public String getStatus() { return status; }
    public Date getReportedDate() { return reportedDate; }
    public Date getResolvedDate() { return resolvedDate; }
    public String getResolutionNotes() { return resolutionNotes; }
    public Date getCreatedAt() { return createdAt; }
    public Date getUpdatedAt() { return updatedAt; }
    public Computer getComputer() { return computer; }
    public User getReporter() { return reporter; }
    public User getAssignee() { return assignee; }

    // Setters
    public void setIssueId(int issueId) { this.issueId = issueId; }
    public void setComputerId(int computerId) { this.computerId = computerId; }
    public void setReportedBy(int reportedBy) { this.reportedBy = reportedBy; }
    public void setAssignedTo(int assignedTo) { this.assignedTo = assignedTo; }
    public void setIssueType(String issueType) { this.issueType = issueType; }
    public void setDescription(String description) { this.description = description; }
    public void setPriority(String priority) { this.priority = priority; }
    public void setStatus(String status) { this.status = status; }
    public void setReportedDate(Date reportedDate) { this.reportedDate = reportedDate; }
    public void setResolvedDate(Date resolvedDate) { this.resolvedDate = resolvedDate; }
    public void setResolutionNotes(String resolutionNotes) { this.resolutionNotes = resolutionNotes; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }
    public void setUpdatedAt(Date updatedAt) { this.updatedAt = updatedAt; }
    public void setComputer(Computer computer) { this.computer = computer; }
    public void setReporter(User reporter) { this.reporter = reporter; }
    public void setAssignee(User assignee) { this.assignee = assignee; }

    @Override
    public String toString() {
        return "Issue{" +
                "issueId=" + issueId +
                ", issueType='" + issueType + '\'' +
                ", priority='" + priority + '\'' +
                ", status='" + status + '\'' +
                ", reportedDate=" + reportedDate +
                '}';
    }
}