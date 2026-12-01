package com.goodday.client;

import android.app.Application;

import com.goodday.client.core.AppLogger;
import com.goodday.client.core.AppRuntime;

public final class GooddayApplication extends Application {

    private AppRuntime appRuntime;

    @Override
    public void onCreate() {
        super.onCreate();

        appRuntime = new AppRuntime(this);

        if (appRuntime.initialize()) {
            AppLogger.info("GOODDAY Application initialized");
        } else {
            AppLogger.error("GOODDAY Application initialization failed", null);
        }
    }

    public AppRuntime getAppRuntime() {
        return appRuntime;
    }
}
