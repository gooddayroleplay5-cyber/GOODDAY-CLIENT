package com.goodday.client.content;

import com.goodday.client.core.ApiConfig;
import com.goodday.client.core.AppConfig;
import com.goodday.client.core.AppLogger;
import com.goodday.client.network.NetworkManager;

import org.json.JSONArray;
import org.json.JSONObject;

import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

public final class ContentManager {

    public interface ContentCallback {
        void onStatus(ContentStatus status);
        void onSuccess(List<ContentItem> items);
        void onError(String message);
    }

    private static final Pattern ID_PATTERN =
            Pattern.compile("^[a-zA-Z0-9_-]{1,64}$");

    private static final Pattern SHA256_PATTERN =
            Pattern.compile("^[a-fA-F0-9]{64}$");

    private static final Pattern VERSION_PATTERN =
            Pattern.compile("^\\d+\\.\\d+\\.\\d+$");

    private static final long MAX_FILE_SIZE =
            500L * 1024L * 1024L;

    private final NetworkManager networkManager;

    public ContentManager(NetworkManager networkManager) {
        if (networkManager == null) {
            throw new IllegalArgumentException("NetworkManager is required");
        }
        this.networkManager = networkManager;
    }

    public void fetchCatalog(ContentCallback callback) {
        if (callback == null) {
            throw new IllegalArgumentException("Callback is required");
        }

        if (!AppConfig.CONTENT_MANAGER_ENABLED) {
            callback.onStatus(ContentStatus.DISABLED);
            return;
        }

        if (!ApiConfig.isConfigured()) {
            callback.onStatus(ContentStatus.NOT_CONFIGURED);
            return;
        }

        callback.onStatus(ContentStatus.CHECKING);

        final String address;

        try {
            address = ApiConfig.buildUrl("/client/content");
        } catch (Exception exception) {
            AppLogger.error("Invalid content API configuration", exception);
            callback.onError("Invalid content API configuration");
            return;
        }

        networkManager.get(address, new NetworkManager.NetworkCallback() {
            @Override
            public void onSuccess(int statusCode, String response) {
                if (statusCode != 200) {
                    callback.onError(
                            "Content server returned HTTP " + statusCode
                    );
                    return;
                }

                try {
                    List<ContentItem> items = parseCatalog(response);
                    callback.onStatus(ContentStatus.AVAILABLE);
                    callback.onSuccess(
                            Collections.unmodifiableList(items)
                    );
                } catch (Exception exception) {
                    AppLogger.error(
                            "Content catalog parsing failed",
                            exception
                    );
                    callback.onStatus(ContentStatus.ERROR);
                    callback.onError("Unable to read content catalog");
                }
            }

            @Override
            public void onError(String error) {
                AppLogger.error("Content network error: " + error, null);
                callback.onStatus(ContentStatus.ERROR);
                callback.onError(
                        error != null
                                ? error
                                : "Content catalog request failed"
                );
            }
        });
    }

    private List<ContentItem> parseCatalog(String response)
            throws Exception {

        if (response == null || response.trim().isEmpty()) {
            throw new IllegalArgumentException("Empty catalog response");
        }

        JSONObject root = new JSONObject(response);
        JSONArray array = root.getJSONArray("items");

        if (array.length() > 1000) {
            throw new IllegalArgumentException(
                    "Catalog contains too many items"
            );
        }

        List<ContentItem> items = new ArrayList<>();

        for (int i = 0; i < array.length(); i++) {
            JSONObject json = array.getJSONObject(i);

            String id = json.getString("id").trim();
            String title = json.getString("title").trim();
            ContentType type = ContentType.fromString(
                    json.getString("type")
            );
            String version = json.getString("version").trim();
            String downloadUrl = json.getString("downloadUrl").trim();
            String sha256 = json.getString("sha256").trim();
            long fileSize = json.getLong("fileSize");
            boolean required = json.getBoolean("required");
            String targetPath = json.getString("targetPath").trim();

            validateItem(
                    id,
                    title,
                    version,
                    downloadUrl,
                    sha256,
                    fileSize,
                    targetPath
            );

            items.add(new ContentItem(
                    id,
                    title,
                    type,
                    version,
                    downloadUrl,
                    sha256.toLowerCase(java.util.Locale.ROOT),
                    fileSize,
                    required,
                    targetPath
            ));
        }

        return items;
    }

    private void validateItem(
            String id,
            String title,
            String version,
            String downloadUrl,
            String sha256,
            long fileSize,
            String targetPath) throws Exception {

        if (!ID_PATTERN.matcher(id).matches()) {
            throw new IllegalArgumentException("Invalid content ID");
        }

        if (title.isEmpty() || title.length() > 100) {
            throw new IllegalArgumentException("Invalid content title");
        }

        if (!VERSION_PATTERN.matcher(version).matches()) {
            throw new IllegalArgumentException("Invalid content version");
        }

        if (!isSafeTargetPath(targetPath)) {
            throw new SecurityException("Unsafe content target path");
        }

        boolean hasDownloadMetadata =
                !downloadUrl.isEmpty()
                || !sha256.isEmpty()
                || fileSize > 0;

        if (!hasDownloadMetadata) {
            return;
        }

        if (downloadUrl.isEmpty()
                || sha256.isEmpty()
                || fileSize <= 0
                || fileSize > MAX_FILE_SIZE) {
            throw new IllegalArgumentException(
                    "Incomplete download metadata"
            );
        }

        URL url = new URL(downloadUrl);

        if (!"https".equalsIgnoreCase(url.getProtocol())
                || url.getHost() == null
                || url.getHost().trim().isEmpty()) {
            throw new SecurityException(
                    "Secure HTTPS download URL required"
            );
        }

        if (!SHA256_PATTERN.matcher(sha256).matches()) {
            throw new IllegalArgumentException("Invalid SHA-256");
        }
    }

    private boolean isSafeTargetPath(String path) {
        if (path == null || path.isEmpty() || path.length() > 200) {
            return false;
        }

        if (path.startsWith("/")
                || path.startsWith("\\")
                || path.contains("\\")
                || path.contains(":")) {
            return false;
        }

        String[] parts = path.split("/");

        for (String part : parts) {
            if (part.isEmpty()
                    || ".".equals(part)
                    || "..".equals(part)) {
                return false;
            }
        }

        return true;
    }
}
