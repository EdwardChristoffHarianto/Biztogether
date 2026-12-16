package com.example.biztogether;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {
    private static final String PREFERENCES = "biztogether_session";
    private static final String USER_ID = "user_id";
    private static final String USER_NAME = "user_name";
    private static final String EMAIL = "email";
    private static final String IS_PRO = "is_pro";
    private static final String ACTIVE_WORKSPACE_ID = "active_workspace_id";

    private final SharedPreferences preferences;

    public SessionManager(Context context) {
        preferences = context.getApplicationContext().getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
    }

    public void saveSession(User user, long workspaceId) {
        preferences.edit()
                .putLong(USER_ID, user.userId)
                .putString(USER_NAME, user.fullName)
                .putString(EMAIL, user.email)
                .putBoolean(IS_PRO, user.isPro)
                .putLong(ACTIVE_WORKSPACE_ID, workspaceId)
                .apply();
    }

    public boolean isSignedIn() {
        return preferences.getLong(USER_ID, -1) > 0;
    }

    public long getUserId() {
        return preferences.getLong(USER_ID, -1);
    }

    public String getUserName() {
        return preferences.getString(USER_NAME, "");
    }

    public String getEmail() {
        return preferences.getString(EMAIL, "");
    }

    public boolean isPro() {
        return preferences.getBoolean(IS_PRO, false);
    }

    public void setPro(boolean isPro) {
        preferences.edit().putBoolean(IS_PRO, isPro).apply();
    }

    public long getActiveWorkspaceId() {
        return preferences.getLong(ACTIVE_WORKSPACE_ID, -1);
    }

    public void setActiveWorkspaceId(long workspaceId) {
        preferences.edit().putLong(ACTIVE_WORKSPACE_ID, workspaceId).apply();
    }

    public void clearSession() {
        preferences.edit().clear().apply();
    }
}
