
package com.goodday.client.content;

public final class ContentItem {

    private final String id;
    private final String title;
    private final ContentType type;
    private final String version;
    private final String downloadUrl;
    private final String sha256;
    private final long fileSize;
    private final boolean required;
    private final String targetPath;

    public ContentItem(
            String id,
            String title,
            ContentType type,
            String version,
            String downloadUrl,
            String sha256,
            long fileSize,
            boolean required,
            String targetPath) {

        this.id = id;
        this.title = title;
        this.type = type;
        this.version = version;
        this.downloadUrl = downloadUrl;
        this.sha256 = sha256;
        this.fileSize = fileSize;
        this.required = required;
        this.targetPath = targetPath;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public ContentType getType() {
        return type;
    }

    public String getVersion() {
        return version;
    }

    public String getDownloadUrl() {
        return downloadUrl;
    }

    public String getSha256() {
        return sha256;
    }

    public long getFileSize() {
        return fileSize;
    }

    public boolean isRequired() {
        return required;
    }

    public String getTargetPath() {
        return targetPath;
    }
}
