package com.goodday.client.data;

import android.content.Context;
import android.content.SharedPreferences;

import com.goodday.client.core.AppConstants;

public final class AppPreferences {

    private static final String PREF_NAME = "goodday_preferences";

    private static final String KEY_NICKNAME = "player_nickname";
    private static final String KEY_GRAPHICS = "graphics_quality";
    private static final String KEY_LANGUAGE = "app_language";
    private static final String KEY_TERMS_ACCEPTED = "terms_accepted";

    private final SharedPreferences preferences;

    public AppPreferences(Context context) {
        preferences = context.getApplicationContext()
                .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void saveNickname(String nickname) {
        preferences.edit()
                .putString(KEY_NICKNAME, nickname)
                .apply();
    }

    public String getNickname() {
        return preferences.getString(KEY_NICKNAME, "");
    }

    public void saveGraphics(String graphics) {
        preferences.edit()
                .putString(KEY_GRAPHICS, graphics)
                .apply();
    }

    public String getGraphics() {
        return preferences.getString(KEY_GRAPHICS, "medium");
    }

    public void saveLanguage(String language) {
        preferences.edit()
                .putString(KEY_LANGUAGE, language)
                .apply();
    }

    public String getLanguage() {
        return preferences.getString(KEY_LANGUAGE, "id");
    }

    public void setTermsAccepted(boolean accepted) {
        preferences.edit()
                .putBoolean(KEY_TERMS_ACCEPTED, accepted)
                .apply();
    }

    public boolean areTermsAccepted() {
        return preferences.getBoolean(KEY_TERMS_ACCEPTED, false);
    }

    public void clearPlayerData() {
        preferences.edit()
                .remove(KEY_NICKNAME)
                .apply();
    }
}
