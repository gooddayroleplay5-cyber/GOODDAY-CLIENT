package com.goodday.client.network;

import android.os.Handler;
import android.os.Looper;

import com.goodday.client.core.AppConstants;
import com.goodday.client.core.AppConfig;
import com.goodday.client.core.AppLogger;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class NetworkManager {

    public interface NetworkCallback {
        void onSuccess(int statusCode, String response);
        void onError(String error);
    }

    private final ExecutorService executor =
            Executors.newFixedThreadPool(2);

    private final Handler mainHandler =
            new Handler(Looper.getMainLooper());

    private volatile boolean closed = false;

    public void get(String address, NetworkCallback callback) {
        if (callback == null) {
            throw new IllegalArgumentException("Callback is required");
        }

        if (closed) {
            deliverError(callback, "Network manager is closed");
            return;
        }

        executor.execute(() -> performGet(address, callback));
    }

    private void performGet(String address, NetworkCallback callback) {
        HttpURLConnection connection = null;

        try {
            if (address == null || address.trim().isEmpty()) {
                throw new IllegalArgumentException("URL is empty");
            }

            URL url = new URL(address);

            if (AppConfig.REQUIRE_HTTPS
                    && !"https".equalsIgnoreCase(url.getProtocol())) {
                throw new SecurityException("HTTPS connection required");
            }

            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(AppConstants.CONNECTION_TIMEOUT);
            connection.setReadTimeout(AppConstants.READ_TIMEOUT);
            connection.setInstanceFollowRedirects(false);
            connection.setUseCaches(false);
            connection.setRequestProperty("Accept", "application/json");

            int statusCode = connection.getResponseCode();

            InputStream stream = statusCode >= 200 && statusCode < 400
                    ? connection.getInputStream()
                    : connection.getErrorStream();

            String response = readLimited(stream);

            deliverSuccess(callback, statusCode, response);

        } catch (Exception exception) {
            AppLogger.error("Network request failed", exception);

            String message = exception.getMessage();

            deliverError(
                    callback,
                    message != null ? message : "Network request failed"
            );

        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private String readLimited(InputStream stream) throws Exception {
        if (stream == null) {
            return "";
        }

        try (InputStream input = stream;
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {

            byte[] buffer = new byte[4096];
            int total = 0;
            int count;

            while ((count = input.read(buffer)) != -1) {
                total += count;

                if (total > AppConstants.MAX_RESPONSE_BYTES) {
                    throw new IllegalStateException(
                            "Server response exceeds size limit"
                    );
                }

                output.write(buffer, 0, count);
            }

            return new String(
                    output.toByteArray(),
                    StandardCharsets.UTF_8
            );
        }
    }

    private void deliverSuccess(
            NetworkCallback callback,
            int statusCode,
            String response
    ) {
        mainHandler.post(() ->
                callback.onSuccess(statusCode, response)
        );
    }

    private void deliverError(
            NetworkCallback callback,
            String error
    ) {
        mainHandler.post(() ->
                callback.onError(error)
        );
    }

    public void shutdown() {
        closed = true;
        executor.shutdownNow();
    }
}
