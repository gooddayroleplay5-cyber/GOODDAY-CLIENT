package com.goodday.client.config;

import com.goodday.client.core.ApiConfig;
import com.goodday.client.core.AppLogger;
import com.goodday.client.network.NetworkManager;

import org.json.JSONObject;

public final class ClientConfigManager {

    public interface ConfigCallback {
        void onSuccess(ClientConfig config);
        void onError(String error);
    }

    public static final class ClientConfig {
        public final String appName;
        public final String packageName;
        public final String latestVersion;
        public final String minimumVersion;
        public final boolean maintenanceMode;
        public final boolean multiplayerEnabled;
        public final boolean updateEnabled;
        public final boolean contentEnabled;

        private ClientConfig(JSONObject json) {
            appName = json.optString("appName", "GOODDAY ROLEPLAY");
            packageName = json.optString("packageName", "");
            latestVersion = json.optString("latestVersion", "1.0");
            minimumVersion = json.optString("minimumVersion", "1.0");
            maintenanceMode = json.optBoolean("maintenanceMode", false);
            multiplayerEnabled = json.optBoolean("multiplayerEnabled", false);
            updateEnabled = json.optBoolean("updateEnabled", false);
            contentEnabled = json.optBoolean("contentEnabled", false);
        }
    }

    private final NetworkManager networkManager;

    public ClientConfigManager(NetworkManager networkManager) {
        if (networkManager == null) {
            throw new IllegalArgumentException("NetworkManager is required");
        }

        this.networkManager = networkManager;
    }

    public void fetch(ConfigCallback callback) {
        if (callback == null) {
            throw new IllegalArgumentException("Callback is required");
        }

        final String url;

        try {
            url = ApiConfig.buildUrl(ApiConfig.CONFIG_ENDPOINT);
        } catch (Exception exception) {
            callback.onError("GOODDAY API is not configured");
            return;
        }

        networkManager.get(url, new NetworkManager.NetworkCallback() {
            @Override
            public void onSuccess(int statusCode, String response) {
                if (statusCode != 200) {
                    callback.onError("Server returned HTTP " + statusCode);
                    return;
                }

                try {
                    JSONObject json = new JSONObject(response);

                    if (!json.optBoolean("success", false)) {
                        callback.onError("Server rejected configuration");
                        return;
                    }

                    ClientConfig config = new ClientConfig(json);
                    callback.onSuccess(config);

                    AppLogger.info("GOODDAY client configuration loaded");

                } catch (Exception exception) {
                    AppLogger.error("Failed to parse client configuration", exception);
                    callback.onError("Invalid server configuration");
                }
            }

            @Override
            public void onError(String error) {
                callback.onError(error);
            }
        });
    }
}
