package com.goodday.client.data;

import android.content.Context;

import com.goodday.client.core.AppConstants;
import com.goodday.client.core.AppLogger;

import java.io.File;

public final class StorageManager {

    private final File rootDirectory;
    private final File contentDirectory;
    private final File updateDirectory;
    private final File cacheDirectory;

    public StorageManager(Context context) {
        Context appContext = context.getApplicationContext();

        File externalDirectory = appContext.getExternalFilesDir(null);

        File baseDirectory = externalDirectory != null
                ? externalDirectory
                : appContext.getFilesDir();

        rootDirectory = new File(baseDirectory, AppConstants.APP_FOLDER);
        contentDirectory = new File(rootDirectory, AppConstants.CONTENT_FOLDER);
        updateDirectory = new File(rootDirectory, AppConstants.UPDATE_FOLDER);
        cacheDirectory = new File(rootDirectory, AppConstants.CACHE_FOLDER);
    }

    public boolean initialize() {
        boolean success = createDirectory(rootDirectory)
                && createDirectory(contentDirectory)
                && createDirectory(updateDirectory)
                && createDirectory(cacheDirectory);

        if (!success) {
            AppLogger.error("Storage initialization failed", null);
        }

        return success;
    }

    private boolean createDirectory(File directory) {
        return (directory.exists() && directory.isDirectory())
                || directory.mkdirs();
    }

    public File getRootDirectory() {
        return rootDirectory;
    }

    public File getContentDirectory() {
        return contentDirectory;
    }

    public File getUpdateDirectory() {
        return updateDirectory;
    }

    public File getCacheDirectory() {
        return cacheDirectory;
    }
}
