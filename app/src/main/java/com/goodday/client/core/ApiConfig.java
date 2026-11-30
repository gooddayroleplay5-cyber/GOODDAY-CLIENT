package com.goodday.client.core;

public final class ApiConfig {

    private ApiConfig() {}

    // Fill this only after the GOODDAY API server is deployed.
    public static final String BASE_URL = "";

    public static final String HEALTH_ENDPOINT = "/health";
    public static final String CONFIG_ENDPOINT = "/client/config";

    public static boolean isConfigured() {
        return BASE_URL != null
                && !BASE_URL.trim().isEmpty()
                && BASE_URL.startsWith("https://");
    }

    public static String buildUrl(String endpoint) {
        if (!isConfigured()) {
            throw new IllegalStateException("GOODDAY API is not configured");
        }

        if (endpoint == null || !endpoint.startsWith("/")) {
            throw new IllegalArgumentException("Invalid API endpoint");
        }

        return BASE_URL.replaceAll("/+$", "") + endpoint;
    }
}
