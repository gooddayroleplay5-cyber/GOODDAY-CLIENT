package com.goodday.client.update;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Build;

import com.goodday.client.core.ApiConfig;
import com.goodday.client.core.AppConfig;
import com.goodday.client.core.AppLogger;
import com.goodday.client.network.NetworkManager;

import org.json.JSONException;
import org.json.JSONObject;

import java.net.URL;
import java.util.Locale;
import java.util.regex.Pattern;

public final class UpdateManager {

    public interface UpdateCallback {
        void onResult(UpdateStatus status, UpdateInfo info);
        void onError(String message);
    }

    private static final Pattern SHA256_PATTERN =
            Pattern.compile("^[a-fA-F0-9]{64}$");

    private final NetworkManager networkManager;
    private final Context appContext;

    public UpdateManager(Context context, NetworkManager networkManager) {
        if (context == null) {
            throw new IllegalArgumentException("Context is required");
        }

        if (networkManager == null) {
            throw new IllegalArgumentException("NetworkManager is required");
        }

        this.appContext = context.getApplicationContext();
        this.networkManager = networkManager;
    }

    public void checkForUpdate(UpdateCallback callback) {
        if (callback == null) {
            throw new IllegalArgumentException("Callback is required");
        }

        if (!AppConfig.UPDATE_SYSTEM_ENABLED) {
            callback.onResult(UpdateStatus.DISABLED, null);
            return;
        }

        if (!ApiConfig.isConfigured()) {
            callback.onResult(UpdateStatus.NOT_CONFIGURED, null);
            return;
        }

        callback.onResult(UpdateStatus.CHECKING, null);

        final String address;

        try {
            address = ApiConfig.buildUrl("/client/update");
        } catch (Exception exception) {
            AppLogger.error("Invalid update API configuration", exception);
            callback.onError("Invalid update API configuration");
            return;
        }

        networkManager.get(address, new NetworkManager.NetworkCallback() {
            @Override
            public void onSuccess(int statusCode, String response) {
                if (statusCode != 200) {
                    callback.onError("Update server returned HTTP " + statusCode);
                    return;
                }

                try {
                    UpdateInfo info = parseUpdateInfo(response);
                    long currentVersion = getCurrentVersionCode();

                    if (info.getVersionCode() > currentVersion) {
                        callback.onResult(UpdateStatus.UPDATE_AVAILABLE, info);
                    } else {
                        callback.onResult(UpdateStatus.UP_TO_DATE, info);
                    }

                } catch (Exception exception) {
                    AppLogger.error("Update check failed", exception);
                    callback.onError("Unable to verify update information");
                }
            }

            @Override
            public void onError(String error) {
                AppLogger.error("Update network error: " + error, null);
                callback.onError(
                        error != null ? error : "Update check failed"
                );
            }
        });
    }

    private long getCurrentVersionCode()
            throws PackageManager.NameNotFoundException {

        PackageInfo packageInfo = appContext.getPackageManager()
                .getPackageInfo(appContext.getPackageName(), 0);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            return packageInfo.getLongVersionCode();
        }

        return packageInfo.versionCode;
    }

    private UpdateInfo parseUpdateInfo(String response) throws Exception {
        if (response == null || response.trim().isEmpty()) {
            throw new JSONException("Empty update response");
        }

        JSONObject json = new JSONObject(response);

        String version = json.getString("version").trim();
        int versionCode = json.getInt("versionCode");
        String downloadUrl = json.getString("downloadUrl").trim();
        String sha256 = json.getString("sha256").trim();
        long fileSize = json.getLong("fileSize");
        boolean mandatory = json.getBoolean("mandatory");
        String releaseNotes = json.optString("releaseNotes", "");

        if (version.isEmpty() || version.length() > 32) {
            throw new JSONException("Invalid version");
        }

        if (versionCode <= 0) {
            throw new JSONException("Invalid version code");
        }

        URL url = new URL(downloadUrl);

        if (!"https".equalsIgnoreCase(url.getProtocol())) {
            throw new SecurityException("HTTPS required");
        }

        if (url.getHost() == null || url.getHost().trim().isEmpty()) {
            throw new JSONException("Invalid download host");
        }

        if (!SHA256_PATTERN.matcher(sha256).matches()) {
            throw new JSONException("Invalid SHA-256");
        }

        if (fileSize <= 0 || fileSize > 300L * 1024L * 1024L) {
            throw new JSONException("Invalid update file size");
        }

        if (releaseNotes.length() > 4000) {
            throw new JSONException("Release notes too long");
        }

        return new UpdateInfo(
                version,
                versionCode,
                downloadUrl,
                sha256.toLowerCase(Locale.ROOT),
                fileSize,
                mandatory,
                releaseNotes
        );
    }
}
