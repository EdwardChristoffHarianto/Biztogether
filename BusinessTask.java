package com.example.biztogether;

public class BusinessTask {
    public final long taskId;
    public final long workspaceId;
    public final String title;
    public final String assignedTo;
    public final String status;
    public final double latitude;
    public final double longitude;

    public BusinessTask(long taskId, long workspaceId, String title, String assignedTo, String status,
                        double latitude, double longitude) {
        this.taskId = taskId;
        this.workspaceId = workspaceId;
        this.title = title;
        this.assignedTo = assignedTo;
        this.status = status;
        this.latitude = latitude;
        this.longitude = longitude;
    }
}
