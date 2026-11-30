package com.goodday.client.core;

import android.util.Log;

public final class AppLogger {

    private static final String TAG = "GOODDAY_CLIENT";

    private AppLogger() {}

    public static void info(String message) {
        if (AppConfig.DEBUG_MODE) {
            Log.i(TAG, message);
        }
    }

    public static void error(String message, Throwable error) {
        if (AppConfig.DEBUG_MODE) {
            Log.e(TAG, message, error);
        }
    }
}
