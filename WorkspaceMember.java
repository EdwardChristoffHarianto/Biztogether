package com.example.biztogether;

public class WorkspaceMember {
    public final long memberId;
    public final long workspaceId;
    public final long userId;
    public final String memberName;
    public final String phone;
    public final String role;

    public WorkspaceMember(long memberId, long workspaceId, long userId, String memberName, String phone, String role) {
        this.memberId = memberId;
        this.workspaceId = workspaceId;
        this.userId = userId;
        this.memberName = memberName;
        this.phone = phone;
        this.role = role;
    }
}
