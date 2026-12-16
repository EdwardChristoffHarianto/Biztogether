package com.example.biztogether;

public class Workspace {
    public final long workspaceId;
    public final String businessName;
    public final String inviteCode;
    public final long createdBy;

    public Workspace(long workspaceId, String businessName, String inviteCode, long createdBy) {
        this.workspaceId = workspaceId;
        this.businessName = businessName;
        this.inviteCode = inviteCode;
        this.createdBy = createdBy;
    }
}
