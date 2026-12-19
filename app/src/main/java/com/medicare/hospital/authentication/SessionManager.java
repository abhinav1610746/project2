package com.medicare.hospital.authentication;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.medicare.hospital.models.User;
import com.medicare.hospital.utils.Constants;

public class SessionManager {
    private static final String KEY_USER = "current_user_json";
    private static final String KEY_LINKED_ENTITY_ID = "linked_entity_id";
    private final SharedPreferences prefs;
    private final Gson gson = new Gson();

    public SessionManager(Context context) {
        this.prefs = context.getSharedPreferences(Constants.PREFS_SESSION, Context.MODE_PRIVATE);
    }

    public void saveSession(User user, String linkedEntityId) {
        prefs.edit()
                .putString(KEY_USER, gson.toJson(user))
                .putString(KEY_LINKED_ENTITY_ID, linkedEntityId == null ? user.getUid() : linkedEntityId)
                .apply();
    }

    public User getCurrentUser() {
        String json = prefs.getString(KEY_USER, null);
        if (json == null || json.isEmpty()) return null;
        try {
            return gson.fromJson(json, User.class);
        } catch (Exception e) {
            return null;
        }
    }

    public String getLinkedEntityId() {
        User u = getCurrentUser();
        return prefs.getString(KEY_LINKED_ENTITY_ID, u != null ? u.getUid() : "");
    }

    public boolean isLoggedIn() {
        return getCurrentUser() != null;
    }

    public boolean isOnboardingDone() {
        return prefs.getBoolean(Constants.KEY_ONBOARDING_DONE, false);
    }

    public void setOnboardingDone(boolean done) {
        prefs.edit().putBoolean(Constants.KEY_ONBOARDING_DONE, done).apply();
    }

    public void clearSession() {
        boolean onboarding = isOnboardingDone();
        prefs.edit().clear().putBoolean(Constants.KEY_ONBOARDING_DONE, onboarding).apply();
    }
}
