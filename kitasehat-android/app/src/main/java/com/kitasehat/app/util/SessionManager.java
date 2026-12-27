package com.kitasehat.app.util;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {
    private static final String PREF_NAME = "kitasehat_session";
    private static final String KEY_TOKEN = "auth_token";
    private static final String KEY_PERAN = "user_peran";
    private static final String KEY_POSYANDU = "id_posyandu";

    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        prefs = context.getApplicationContext()
                .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void saveSession(String token, String peran, Integer idPosyandu) {
        SharedPreferences.Editor e = prefs.edit()
                .putString(KEY_TOKEN, token)
                .putString(KEY_PERAN, peran);
        if (idPosyandu != null)
            e.putInt(KEY_POSYANDU, idPosyandu);
        else
            e.remove(KEY_POSYANDU);
        e.apply();
    }

    public Integer getIdPosyandu() {
        return prefs.contains(KEY_POSYANDU) ? prefs.getInt(KEY_POSYANDU, 0) : null;
    }

    public String getToken() {
        return prefs.getString(KEY_TOKEN, null);
    }

    public String getPeran() {
        return prefs.getString(KEY_PERAN, null);
    }

    public boolean isLoggedIn() {
        String t = getToken();
        return t != null && !t.isEmpty();
    }

    public void clear() {
        prefs.edit().clear().apply();
    }
}