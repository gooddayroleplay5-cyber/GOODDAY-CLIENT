package com.goodday.client.core;

public final class AppConfig {

    private AppConfig() {}

    public static final boolean DEBUG_MODE = true;

    // These features remain disabled until their real systems exist.
    public static final boolean MULTIPLAYER_ENABLED = false;
    public static final boolean UPDATE_SYSTEM_ENABLED = false;
    public static final boolean CONTENT_MANAGER_ENABLED = false;
    public static final boolean GAME_INTEGRATION_ENABLED = false;

    public static final boolean REQUIRE_HTTPS = true;

    public static final String DEFAULT_LANGUAGE = "id";
    public static final String DEFAULT_GRAPHICS = "medium";
}
