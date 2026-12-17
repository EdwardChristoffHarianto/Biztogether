package com.example.biztogether;

public class BusinessTransaction {
    public final long transactionId;
    public final long workspaceId;
    public final String type;
    public final String category;
    public final String title;
    public final double amount;
    public final String status;
    public final String receiptUri;
    public final String loggedBy;
    public final String createdAt;

    public BusinessTransaction(long transactionId, long workspaceId, String type, String category, String title,
                               double amount, String status, String receiptUri, String loggedBy, String createdAt) {
        this.transactionId = transactionId;
        this.workspaceId = workspaceId;
        this.type = type;
        this.category = category;
        this.title = title;
        this.amount = amount;
        this.status = status;
        this.receiptUri = receiptUri;
        this.loggedBy = loggedBy;
        this.createdAt = createdAt;
    }
}
