package com.example.biztogether;

public class CapitalEntry {
    public final long capitalId;
    public final long workspaceId;
    public final String userName;
    public final double amount;
    public final String createdAt;

    public CapitalEntry(long capitalId, long workspaceId, String userName, double amount, String createdAt) {
        this.capitalId = capitalId;
        this.workspaceId = workspaceId;
        this.userName = userName;
        this.amount = amount;
        this.createdAt = createdAt;
    }
}
