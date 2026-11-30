package com.goodday.client.data;

import android.content.Context;

import com.goodday.client.core.AppConstants;

import java.io.File;

public final class StorageManager {

    private final File rootDirectory;
    private final File contentDirectory;
    private final File updateDirectory;
    private final File cacheDirectory;

    public StorageManager(Context context) {
        Context appContext = context.getApplicationContext();

        File externalDirectory = appContext.getExternalFilesDir(null);

        if (externalDirectory != null) {
            rootDirectory = new File(
                    externalDirectory,
                    AppConstants.APP_FOLDER
            );
        } else {
            rootDirectory = new File(
                    appContext.getFilesDir(),
                    AppConstants.APP_FOLDER
            );
        }

        contentDirectory = new File(
                rootDirectory,
                AppConstants.CONTENT_FOLDER
        );

        updateDirectory = new File(
                rootDirectory,
                AppConstants.UPDATE_FOLDER
        );

        cacheDirectory = new File(
                rootDirectory,
                "cache"
        );
    }

    public boolean initialize() {
        return createDirectory(rootDirectory)
                && createDirectory(contentDirectory)
                && createDirectory(updateDirectory)
                && createDirectory(cacheDirectory);
    }

    private boolean createDirectory(File directory) {
        return directory.exists() || directory.mkdirs();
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
