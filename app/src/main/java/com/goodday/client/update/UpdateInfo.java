package com.goodday.client.update;

public final class UpdateInfo {
    private final String version;
    private final int versionCode;
    private final String downloadUrl;
    private final String sha256;
    private final long fileSize;
    private final boolean mandatory;
    private final String releaseNotes;

    public UpdateInfo(
            String version,
            int versionCode,
            String downloadUrl,
            String sha256,
            long fileSize,
            boolean mandatory,
            String releaseNotes
    ) {
        this.version = version;
        this.versionCode = versionCode;
        this.downloadUrl = downloadUrl;
        this.sha256 = sha256;
        this.fileSize = fileSize;
        this.mandatory = mandatory;
        this.releaseNotes = releaseNotes;
    }

    public String getVersion() { return version; }
    public int getVersionCode() { return versionCode; }
    public String getDownloadUrl() { return downloadUrl; }
    public String getSha256() { return sha256; }
    public long getFileSize() { return fileSize; }
    public boolean isMandatory() { return mandatory; }
    public String getReleaseNotes() { return releaseNotes; }
}
