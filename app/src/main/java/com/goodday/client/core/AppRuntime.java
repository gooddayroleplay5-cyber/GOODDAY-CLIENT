package com.goodday.client.core;

import android.content.Context;

import com.goodday.client.data.StorageManager;
import com.goodday.client.network.NetworkManager;

public final class AppRuntime {

    private final StorageManager storageManager;
    private final NetworkManager networkManager;

    private boolean initialized = false;
    private boolean closed = false;

    public AppRuntime(Context context) {
        Context appContext = context.getApplicationContext();
        storageManager = new StorageManager(appContext);
        networkManager = new NetworkManager();
    }

    public synchronized boolean initialize() {
        if (closed) {
            AppLogger.error("Runtime is already closed", null);
            return false;
        }

        if (initialized) {
            return true;
        }

        initialized = storageManager.initialize();

        if (initialized) {
            AppLogger.info("GOODDAY runtime initialized");
        }

        return initialized;
    }

    public synchronized StorageManager getStorageManager() {
        ensureInitialized();
        return storageManager;
    }

    public synchronized NetworkManager getNetworkManager() {
        ensureInitialized();
        return networkManager;
    }

    private void ensureInitialized() {
        if (!initialized || closed) {
            throw new IllegalStateException(
                    "GOODDAY runtime is not available"
            );
        }
    }

    public synchronized boolean isInitialized() {
        return initialized && !closed;
    }

    public synchronized void shutdown() {
        if (closed) {
            return;
        }

        closed = true;
        initialized = false;
        networkManager.shutdown();

        AppLogger.info("GOODDAY runtime shutdown");
    }
}
