package hu.taskflow.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Task {
    private final Long id;
    private final Long projectId;
    private String title;
    private String description;
    private String status;
    private String priority;
    private Long assigneeId;
    private LocalDate dueDate;
    private final LocalDateTime createdAt;

    public Task(Long id, Long projectId, String title, String description, String priority, Long assigneeId, LocalDate dueDate) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("A feladat cime kotelezo, es nem lehet ures.");
        }
        this.id = id;
        this.projectId = projectId;
        this.title = title.trim();
        this.description = description;
        this.status = "TO_DO"; // FR-01: uj feladat alapertelmezett statusza mindig TO_DO
        this.priority = (priority == null || priority.isBlank()) ? "MEDIUM" : priority;
        this.assigneeId = assigneeId;
        this.dueDate = dueDate;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public Long getProjectId() { return projectId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getPriority() { return priority; }
    public Long getAssigneeId() { return assigneeId; }
    public void setAssigneeId(Long assigneeId) { this.assigneeId = assigneeId; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
