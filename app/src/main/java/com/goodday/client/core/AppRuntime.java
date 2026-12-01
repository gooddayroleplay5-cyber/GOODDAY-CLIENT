package com.goodday.client.core;

import android.content.Context;

import com.goodday.client.config.ClientConfigManager;
import com.goodday.client.content.ContentManager;
import com.goodday.client.data.StorageManager;
import com.goodday.client.network.NetworkManager;
import com.goodday.client.update.UpdateManager;

public final class AppRuntime {

    private final StorageManager storageManager;
    private final NetworkManager networkManager;
    private final ClientConfigManager clientConfigManager;
    private final UpdateManager updateManager;
    private final ContentManager contentManager;

    private boolean initialized = false;
    private boolean closed = false;

    public AppRuntime(Context context) {
        if (context == null) {
            throw new IllegalArgumentException("Context is required");
        }

        Context appContext = context.getApplicationContext();

        storageManager = new StorageManager(appContext);
        networkManager = new NetworkManager();

        clientConfigManager = new ClientConfigManager(networkManager);
        updateManager = new UpdateManager(appContext, networkManager);
        contentManager = new ContentManager(networkManager);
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

    public synchronized ClientConfigManager getClientConfigManager() {
        ensureInitialized();
        return clientConfigManager;
    }

    public synchronized UpdateManager getUpdateManager() {
        ensureInitialized();
        return updateManager;
    }

    public synchronized ContentManager getContentManager() {
        ensureInitialized();
        return contentManager;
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
