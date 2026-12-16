package com.example.biztogether;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteConstraintException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "biztogether.db";
    private static final int DATABASE_VERSION = 1;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE users (user_id INTEGER PRIMARY KEY AUTOINCREMENT, full_name TEXT NOT NULL, email TEXT NOT NULL UNIQUE COLLATE NOCASE, password TEXT NOT NULL, phone TEXT, is_pro INTEGER NOT NULL DEFAULT 0)");
        db.execSQL("CREATE TABLE workspaces (workspace_id INTEGER PRIMARY KEY AUTOINCREMENT, business_name TEXT NOT NULL, invite_code TEXT NOT NULL UNIQUE COLLATE NOCASE, created_by INTEGER NOT NULL, FOREIGN KEY(created_by) REFERENCES users(user_id))");
        db.execSQL("CREATE TABLE workspace_members (member_id INTEGER PRIMARY KEY AUTOINCREMENT, workspace_id INTEGER NOT NULL, user_id INTEGER, member_name TEXT NOT NULL, phone TEXT, role TEXT NOT NULL, FOREIGN KEY(workspace_id) REFERENCES workspaces(workspace_id) ON DELETE CASCADE, FOREIGN KEY(user_id) REFERENCES users(user_id) ON DELETE SET NULL)");
        db.execSQL("CREATE TABLE transactions (transaction_id INTEGER PRIMARY KEY AUTOINCREMENT, workspace_id INTEGER NOT NULL, type TEXT NOT NULL, category TEXT NOT NULL, title TEXT NOT NULL, amount REAL NOT NULL, status TEXT NOT NULL, receipt_uri TEXT, logged_by TEXT NOT NULL, created_at TEXT NOT NULL, FOREIGN KEY(workspace_id) REFERENCES workspaces(workspace_id) ON DELETE CASCADE)");
        db.execSQL("CREATE TABLE capital (capital_id INTEGER PRIMARY KEY AUTOINCREMENT, workspace_id INTEGER NOT NULL, user_name TEXT NOT NULL, amount REAL NOT NULL, created_at TEXT NOT NULL, FOREIGN KEY(workspace_id) REFERENCES workspaces(workspace_id) ON DELETE CASCADE)");
        db.execSQL("CREATE TABLE tasks (task_id INTEGER PRIMARY KEY AUTOINCREMENT, workspace_id INTEGER NOT NULL, title TEXT NOT NULL, assigned_to TEXT NOT NULL, status TEXT NOT NULL, latitude REAL NOT NULL DEFAULT 0, longitude REAL NOT NULL DEFAULT 0, FOREIGN KEY(workspace_id) REFERENCES workspaces(workspace_id) ON DELETE CASCADE)");
        db.execSQL("CREATE INDEX transactions_workspace_status ON transactions(workspace_id, status)");
        db.execSQL("CREATE INDEX tasks_workspace ON tasks(workspace_id)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
    }

    public void seedDemoDataIfEmpty() {
        SQLiteDatabase db = getWritableDatabase();
        try (Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM users", null)) {
            if (cursor.moveToFirst() && cursor.getInt(0) > 0) {
                return;
            }
        }

        // Keep the first-launch demo rows consistent if a seed insert fails.
        db.beginTransaction();
        try {
            ContentValues userValues = new ContentValues();
            userValues.put("full_name", "Weiji");
            userValues.put("email", "weiji@biz.com");
            userValues.put("password", "Pass1234");
            userValues.put("phone", "0123000001");
            userValues.put("is_pro", 0);
            long userId = db.insertOrThrow("users", null, userValues);

            ContentValues workspaceValues = new ContentValues();
            workspaceValues.put("business_name", "Custom Tee Co.");
            workspaceValues.put("invite_code", "BIZ-TEE-4021");
            workspaceValues.put("created_by", userId);
            long workspaceId = db.insertOrThrow("workspaces", null, workspaceValues);

            addWorkspaceMember(db, workspaceId, userId, "Weiji", "0123000001", "Owner");
            addWorkspaceMember(db, workspaceId, 0, "Friend A", "0123000002", "Finance");
            addWorkspaceMember(db, workspaceId, 0, "Friend B", "0123000003", "Marketing");
            addWorkspaceMember(db, workspaceId, 0, "Friend C", "0123000004", "Operations");

            addTransaction(db, workspaceId, "INCOME", "Product Sale", "T-Shirt Sale", 450, "APPROVED", "Weiji", 0);
            addTransaction(db, workspaceId, "INCOME", "Design Fee", "Design Fee", 200, "APPROVED", "Friend C", 1);
            addTransaction(db, workspaceId, "INCOME", "Product Sale", "Custom Print Order", 4350, "APPROVED", "Friend A", 2);
            addTransaction(db, workspaceId, "EXPENSE", "Packaging", "Packaging Supplies", 120, "APPROVED", "Weiji", 3);
            addTransaction(db, workspaceId, "EXPENSE", "Marketing", "Marketing Materials", 50, "APPROVED", "Friend A", 4);
            addTransaction(db, workspaceId, "EXPENSE", "Transportation", "Delivery Costs", 200, "APPROVED", "Friend B", 5);
            addTransaction(db, workspaceId, "EXPENSE", "Inventory", "Inventory Stock", 1630, "APPROVED", "Weiji", 6);
            addTransaction(db, workspaceId, "EXPENSE", "Equipment", "Equipment Purchase", 800, "PENDING", "Friend A", 7);

            addCapital(db, workspaceId, "Weiji", 500);
            addCapital(db, workspaceId, "Friend A", 300);
            addCapital(db, workspaceId, "Friend B", 200);
            addCapital(db, workspaceId, "Friend C", 500);

            addTask(db, workspaceId, "Purchase materials", "Weiji", "COMPLETED", 0, 0);
            addTask(db, workspaceId, "Manage Instagram", "Friend A", "ONGOING", 0, 0);
            addTask(db, workspaceId, "Handle customer orders", "Friend B", "ONGOING", 0, 0);
            addTask(db, workspaceId, "Manage deliveries", "Friend C", "PENDING", 3.1390, 101.6869);
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    public long createUser(String fullName, String email, String password, String phone) {
        if (isBlank(fullName) || isBlank(email) || isBlank(password)) {
            return -1;
        }
        ContentValues values = new ContentValues();
        values.put("full_name", fullName.trim());
        values.put("email", email.trim().toLowerCase(Locale.ROOT));
        values.put("password", password);
        values.put("phone", phone);
        try {
            return getWritableDatabase().insertOrThrow("users", null, values);
        } catch (SQLiteConstraintException exception) {
            return -1;
        }
    }

    public User getUserByEmail(String email) {
        try (Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT user_id, full_name, email, phone, is_pro FROM users WHERE email = ? COLLATE NOCASE",
                new String[]{email == null ? "" : email.trim()})) {
            return cursor.moveToFirst() ? readUser(cursor) : null;
        }
    }

    public User authenticate(String email, String password) {
        try (Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT user_id, full_name, email, phone, is_pro FROM users WHERE email = ? COLLATE NOCASE AND password = ?",
                new String[]{email == null ? "" : email.trim(), password == null ? "" : password})) {
            return cursor.moveToFirst() ? readUser(cursor) : null;
        }
    }

    public boolean updatePassword(String email, String newPassword) {
        if (isBlank(email) || isBlank(newPassword)) {
            return false;
        }
        ContentValues values = new ContentValues();
        values.put("password", newPassword);
        return getWritableDatabase().update("users", values, "email = ? COLLATE NOCASE",
                new String[]{email.trim()}) > 0;
    }

    public boolean setUserPro(long userId, boolean isPro) {
        ContentValues values = new ContentValues();
        values.put("is_pro", isPro ? 1 : 0);
        return getWritableDatabase().update("users", values, "user_id = ?",
                new String[]{String.valueOf(userId)}) > 0;
    }

    public long createWorkspace(String businessName, String inviteCode, long createdBy) {
        if (isBlank(businessName) || isBlank(inviteCode) || createdBy <= 0) {
            return -1;
        }
        ContentValues values = new ContentValues();
        values.put("business_name", businessName.trim());
        values.put("invite_code", inviteCode.trim().toUpperCase(Locale.ROOT));
        values.put("created_by", createdBy);
        try {
            return getWritableDatabase().insertOrThrow("workspaces", null, values);
        } catch (SQLiteConstraintException exception) {
            return -1;
        }
    }

    public Workspace getWorkspace(long workspaceId) {
        try (Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT workspace_id, business_name, invite_code, created_by FROM workspaces WHERE workspace_id = ?",
                new String[]{String.valueOf(workspaceId)})) {
            return cursor.moveToFirst() ? readWorkspace(cursor) : null;
        }
    }

    public Workspace getWorkspaceByInviteCode(String inviteCode) {
        try (Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT workspace_id, business_name, invite_code, created_by FROM workspaces WHERE invite_code = ? COLLATE NOCASE",
                new String[]{inviteCode == null ? "" : inviteCode.trim()})) {
            return cursor.moveToFirst() ? readWorkspace(cursor) : null;
        }
    }

    public List<Workspace> getWorkspaces() {
        List<Workspace> workspaces = new ArrayList<>();
        try (Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT workspace_id, business_name, invite_code, created_by FROM workspaces ORDER BY workspace_id", null)) {
            while (cursor.moveToNext()) {
                workspaces.add(readWorkspace(cursor));
            }
        }
        return workspaces;
    }

    public boolean addWorkspaceMember(long workspaceId, long userId, String name, String phone, String role) {
        if (workspaceId <= 0 || isBlank(name) || isBlank(role)) {
            return false;
        }
        return addWorkspaceMember(getWritableDatabase(), workspaceId, userId, name, phone, role) > 0;
    }

    public List<WorkspaceMember> getWorkspaceMembers(long workspaceId) {
        List<WorkspaceMember> members = new ArrayList<>();
        try (Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT member_id, workspace_id, user_id, member_name, phone, role FROM workspace_members WHERE workspace_id = ? ORDER BY member_id",
                new String[]{String.valueOf(workspaceId)})) {
            while (cursor.moveToNext()) {
                members.add(readMember(cursor));
            }
        }
        return members;
    }

    public long insertTransaction(long workspaceId, String type, String category, String title, double amount,
                                  String status, String receiptUri, String loggedBy) {
        return insertTransaction(workspaceId, type, category, title, amount, status, receiptUri, loggedBy,
                String.valueOf(System.currentTimeMillis()));
    }

    public long insertTransaction(long workspaceId, String type, String category, String title, double amount,
                                  String status, String receiptUri, String loggedBy, String createdAt) {
        if (workspaceId <= 0 || amount <= 0 || isBlank(title) || isBlank(category) || isBlank(loggedBy)) {
            return -1;
        }
        String normalizedType = type == null ? "" : type.trim().toUpperCase(Locale.ROOT);
        String normalizedStatus = status == null ? "" : status.trim().toUpperCase(Locale.ROOT);
        if (!"INCOME".equals(normalizedType) && !"EXPENSE".equals(normalizedType)) {
            return -1;
        }
        if (!"APPROVED".equals(normalizedStatus) && !"PENDING".equals(normalizedStatus)
                && !"REJECTED".equals(normalizedStatus)) {
            return -1;
        }
        ContentValues values = new ContentValues();
        values.put("workspace_id", workspaceId);
        values.put("type", normalizedType);
        values.put("category", category.trim());
        values.put("title", title.trim());
        values.put("amount", amount);
        values.put("status", normalizedStatus);
        values.put("receipt_uri", receiptUri);
        values.put("logged_by", loggedBy.trim());
        values.put("created_at", isBlank(createdAt) ? String.valueOf(System.currentTimeMillis()) : createdAt);
        return getWritableDatabase().insert("transactions", null, values);
    }

    public List<BusinessTransaction> getTransactions(long workspaceId) {
        return queryTransactions(workspaceId, null);
    }

    public List<BusinessTransaction> getPendingApprovals(long workspaceId) {
        return queryTransactions(workspaceId, "PENDING");
    }

    private List<BusinessTransaction> queryTransactions(long workspaceId, String status) {
        List<BusinessTransaction> transactions = new ArrayList<>();
        String sql = "SELECT transaction_id, workspace_id, type, category, title, amount, status, receipt_uri, logged_by, created_at FROM transactions WHERE workspace_id = ?";
        if (status != null) {
            sql += " AND status = ?";
        }
        sql += " ORDER BY created_at DESC, transaction_id DESC";
        String[] arguments = status == null
                ? new String[]{String.valueOf(workspaceId)}
                : new String[]{String.valueOf(workspaceId), status};
        try (Cursor cursor = getReadableDatabase().rawQuery(sql, arguments)) {
            while (cursor.moveToNext()) {
                transactions.add(readTransaction(cursor));
            }
        }
        return transactions;
    }

    public BusinessTransaction getTransaction(long transactionId) {
        try (Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT transaction_id, workspace_id, type, category, title, amount, status, receipt_uri, logged_by, created_at FROM transactions WHERE transaction_id = ?",
                new String[]{String.valueOf(transactionId)})) {
            return cursor.moveToFirst() ? readTransaction(cursor) : null;
        }
    }

    public boolean updateTransactionStatus(long transactionId, String status) {
        if (isBlank(status)) {
            return false;
        }
        String normalizedStatus = status.trim().toUpperCase(Locale.ROOT);
        if (!"APPROVED".equals(normalizedStatus) && !"PENDING".equals(normalizedStatus)
                && !"REJECTED".equals(normalizedStatus)) {
            return false;
        }
        ContentValues values = new ContentValues();
        values.put("status", normalizedStatus);
        return getWritableDatabase().update("transactions", values, "transaction_id = ?",
                new String[]{String.valueOf(transactionId)}) > 0;
    }

    public boolean updateReceiptUri(long transactionId, String receiptUri) {
        ContentValues values = new ContentValues();
        values.put("receipt_uri", receiptUri);
        return getWritableDatabase().update("transactions", values, "transaction_id = ?",
                new String[]{String.valueOf(transactionId)}) > 0;
    }

    public boolean deleteTransaction(long transactionId) {
        return getWritableDatabase().delete("transactions", "transaction_id = ?",
                new String[]{String.valueOf(transactionId)}) > 0;
    }

    public FinancialSummary getFinancialSummary(long workspaceId) {
        return new FinancialSummary(getTransactionTotal(workspaceId, "INCOME"),
                getTransactionTotal(workspaceId, "EXPENSE"));
    }

    private double getTransactionTotal(long workspaceId, String type) {
        try (Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT COALESCE(SUM(amount), 0) FROM transactions WHERE workspace_id = ? AND type = ? AND status = 'APPROVED'",
                new String[]{String.valueOf(workspaceId), type})) {
            return cursor.moveToFirst() ? cursor.getDouble(0) : 0;
        }
    }

    public long insertCapital(long workspaceId, String userName, double amount) {
        return insertCapital(workspaceId, userName, amount, String.valueOf(System.currentTimeMillis()));
    }

    public long insertCapital(long workspaceId, String userName, double amount, String createdAt) {
        if (workspaceId <= 0 || isBlank(userName) || amount <= 0) {
            return -1;
        }
        ContentValues values = new ContentValues();
        values.put("workspace_id", workspaceId);
        values.put("user_name", userName.trim());
        values.put("amount", amount);
        values.put("created_at", isBlank(createdAt) ? String.valueOf(System.currentTimeMillis()) : createdAt);
        return getWritableDatabase().insert("capital", null, values);
    }

    public List<CapitalEntry> getCapitalEntries(long workspaceId) {
        List<CapitalEntry> entries = new ArrayList<>();
        try (Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT capital_id, workspace_id, user_name, amount, created_at FROM capital WHERE workspace_id = ? ORDER BY capital_id",
                new String[]{String.valueOf(workspaceId)})) {
            while (cursor.moveToNext()) {
                entries.add(new CapitalEntry(cursor.getLong(0), cursor.getLong(1), cursor.getString(2),
                        cursor.getDouble(3), cursor.getString(4)));
            }
        }
        return entries;
    }

    public double getCapitalTotal(long workspaceId) {
        try (Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT COALESCE(SUM(amount), 0) FROM capital WHERE workspace_id = ?",
                new String[]{String.valueOf(workspaceId)})) {
            return cursor.moveToFirst() ? cursor.getDouble(0) : 0;
        }
    }

    public long insertTask(long workspaceId, String title, String assignedTo, String status,
                           double latitude, double longitude) {
        if (workspaceId <= 0 || isBlank(title) || isBlank(assignedTo) || isBlank(status)) {
            return -1;
        }
        String normalizedStatus = status.trim().toUpperCase(Locale.ROOT);
        if (!"PENDING".equals(normalizedStatus) && !"ONGOING".equals(normalizedStatus)
                && !"COMPLETED".equals(normalizedStatus)) {
            return -1;
        }
        ContentValues values = new ContentValues();
        values.put("workspace_id", workspaceId);
        values.put("title", title.trim());
        values.put("assigned_to", assignedTo.trim());
        values.put("status", normalizedStatus);
        values.put("latitude", latitude);
        values.put("longitude", longitude);
        return getWritableDatabase().insert("tasks", null, values);
    }

    public List<BusinessTask> getTasks(long workspaceId) {
        List<BusinessTask> tasks = new ArrayList<>();
        try (Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT task_id, workspace_id, title, assigned_to, status, latitude, longitude FROM tasks WHERE workspace_id = ? ORDER BY task_id",
                new String[]{String.valueOf(workspaceId)})) {
            while (cursor.moveToNext()) {
                tasks.add(new BusinessTask(cursor.getLong(0), cursor.getLong(1), cursor.getString(2),
                        cursor.getString(3), cursor.getString(4), cursor.getDouble(5), cursor.getDouble(6)));
            }
        }
        return tasks;
    }

    public boolean updateTaskStatus(long taskId, String status) {
        if (isBlank(status)) {
            return false;
        }
        String normalizedStatus = status.trim().toUpperCase(Locale.ROOT);
        if (!"PENDING".equals(normalizedStatus) && !"ONGOING".equals(normalizedStatus)
                && !"COMPLETED".equals(normalizedStatus)) {
            return false;
        }
        ContentValues values = new ContentValues();
        values.put("status", normalizedStatus);
        return getWritableDatabase().update("tasks", values, "task_id = ?",
                new String[]{String.valueOf(taskId)}) > 0;
    }

    public boolean updateTaskLocation(long taskId, double latitude, double longitude) {
        ContentValues values = new ContentValues();
        values.put("latitude", latitude);
        values.put("longitude", longitude);
        return getWritableDatabase().update("tasks", values, "task_id = ?",
                new String[]{String.valueOf(taskId)}) > 0;
    }

    public boolean deleteTask(long taskId) {
        return getWritableDatabase().delete("tasks", "task_id = ?",
                new String[]{String.valueOf(taskId)}) > 0;
    }

    private User readUser(Cursor cursor) {
        return new User(cursor.getLong(0), cursor.getString(1), cursor.getString(2), cursor.getString(3),
                cursor.getInt(4) == 1);
    }

    private Workspace readWorkspace(Cursor cursor) {
        return new Workspace(cursor.getLong(0), cursor.getString(1), cursor.getString(2), cursor.getLong(3));
    }

    private WorkspaceMember readMember(Cursor cursor) {
        return new WorkspaceMember(cursor.getLong(0), cursor.getLong(1), cursor.isNull(2) ? -1 : cursor.getLong(2),
                cursor.getString(3), cursor.getString(4), cursor.getString(5));
    }

    private BusinessTransaction readTransaction(Cursor cursor) {
        return new BusinessTransaction(cursor.getLong(0), cursor.getLong(1), cursor.getString(2),
                cursor.getString(3), cursor.getString(4), cursor.getDouble(5), cursor.getString(6),
                cursor.getString(7), cursor.getString(8), cursor.getString(9));
    }

    private long addWorkspaceMember(SQLiteDatabase db, long workspaceId, long userId, String name,
                                    String phone, String role) {
        ContentValues values = new ContentValues();
        values.put("workspace_id", workspaceId);
        if (userId > 0) {
            values.put("user_id", userId);
        } else {
            values.putNull("user_id");
        }
        values.put("member_name", name);
        values.put("phone", phone);
        values.put("role", role);
        return db.insertOrThrow("workspace_members", null, values);
    }

    private void addTransaction(SQLiteDatabase db, long workspaceId, String type, String category, String title,
                                double amount, String status, String loggedBy, int daysAgo) {
        ContentValues values = new ContentValues();
        values.put("workspace_id", workspaceId);
        values.put("type", type);
        values.put("category", category);
        values.put("title", title);
        values.put("amount", amount);
        values.put("status", status);
        values.put("logged_by", loggedBy);
        values.put("created_at", String.valueOf(System.currentTimeMillis() - daysAgo * 86400000L));
        db.insertOrThrow("transactions", null, values);
    }

    private void addCapital(SQLiteDatabase db, long workspaceId, String userName, double amount) {
        ContentValues values = new ContentValues();
        values.put("workspace_id", workspaceId);
        values.put("user_name", userName);
        values.put("amount", amount);
        values.put("created_at", String.valueOf(System.currentTimeMillis()));
        db.insertOrThrow("capital", null, values);
    }

    private void addTask(SQLiteDatabase db, long workspaceId, String title, String assignedTo,
                         String status, double latitude, double longitude) {
        ContentValues values = new ContentValues();
        values.put("workspace_id", workspaceId);
        values.put("title", title);
        values.put("assigned_to", assignedTo);
        values.put("status", status);
        values.put("latitude", latitude);
        values.put("longitude", longitude);
        db.insertOrThrow("tasks", null, values);
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
