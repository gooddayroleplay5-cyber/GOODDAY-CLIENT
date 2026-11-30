package com.goodday.client.core;

public final class AppConfig {

    private AppConfig() {
    }

    // Application Modes
    public static final boolean DEBUG_MODE = true;
    public static final boolean MULTIPLAYER_ENABLED = false;

    // Feature Availability
    public static final boolean UPDATE_SYSTEM_ENABLED = true;
    public static final boolean CONTENT_MANAGER_ENABLED = true;
    public static final boolean GAME_INTEGRATION_ENABLED = false;

    // Network Configuration
    public static final boolean REQUIRE_HTTPS = true;

    // Default Settings
    public static final String DEFAULT_LANGUAGE = "id";
    public static final String DEFAULT_GRAPHICS = "medium";

}
