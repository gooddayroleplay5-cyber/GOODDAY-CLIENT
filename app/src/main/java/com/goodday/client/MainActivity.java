package com.goodday.client;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.widget.*;

import com.goodday.client.config.ClientConfigManager;
import com.goodday.client.core.ApiConfig;
import com.goodday.client.core.AppRuntime;
import com.goodday.client.data.AppPreferences;

public class MainActivity extends Activity {

    private AppRuntime appRuntime;

    private final int WHITE = Color.rgb(248, 246, 252);
    private final int PINK = Color.rgb(224, 55, 151);
    private final int PURPLE = Color.rgb(119, 73, 190);
    private final int MUTED = Color.rgb(163, 155, 178);
    private final int PANEL = Color.argb(238, 15, 12, 23);
    private final int FIELD = Color.rgb(30, 25, 40);

    private int dp(float value) {
        return (int) (value * getResources()
                .getDisplayMetrics().density + 0.5f);
    }

    private GradientDrawable shape(int color, int radius, int strokeColor) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        if (strokeColor != Color.TRANSPARENT) {
            d.setStroke(dp(1), strokeColor);
        }
        return d;
    }

    private GradientDrawable gradient(int radius) {
        GradientDrawable d = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{PURPLE, PINK});
        d.setCornerRadius(dp(radius));
        return d;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setFontFeatureSettings("kern");
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    private TextView button(String value, boolean primary) {
        TextView t = text(value, 11, WHITE, true);
        t.setGravity(Gravity.CENTER);
        t.setLetterSpacing(0.07f);
        t.setPadding(dp(14), dp(13), dp(14), dp(13));
        t.setBackground(primary ? gradient(10)
                : shape(Color.rgb(35, 29, 46), 10,
                Color.rgb(75, 58, 91)));
        return t;
    }

    private LinearLayout.LayoutParams lp(int w, int h) {
        return new LinearLayout.LayoutParams(w, h);
    }

    private void animate(View view, long delay) {
        view.setAlpha(0f);
        view.setTranslationY(dp(14));
        ObjectAnimator a = ObjectAnimator.ofFloat(view, View.ALPHA, 0f, 1f);
        ObjectAnimator y = ObjectAnimator.ofFloat(
                view, View.TRANSLATION_Y, dp(14), 0f);
        AnimatorSet set = new AnimatorSet();
        set.playTogether(a, y);
        set.setDuration(500);
        set.setStartDelay(delay);
        set.setInterpolator(new AccelerateDecelerateInterpolator());
        set.start();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        GooddayApplication application = (GooddayApplication) getApplication();
        appRuntime = application.getAppRuntime();

        if (appRuntime == null || !appRuntime.isInitialized()) {
            Toast.makeText(this, "GOODDAY runtime is unavailable",
                    Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        getWindow().setStatusBarColor(Color.BLACK);
        getWindow().setNavigationBarColor(Color.BLACK);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);

        FrameLayout screen = new FrameLayout(this);

        ImageView background = new ImageView(this);
        background.setImageResource(R.drawable.los_santos_bg);
        background.setScaleType(ImageView.ScaleType.CENTER_CROP);
        screen.addView(background, new FrameLayout.LayoutParams(-1, -1));

        View overlay = new View(this);
        overlay.setBackground(new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{
                    Color.argb(205, 5, 4, 12),
                    Color.argb(155, 13, 7, 22),
                    Color.argb(220, 5, 4, 12)
                }));
        screen.addView(overlay, new FrameLayout.LayoutParams(-1, -1));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.HORIZONTAL);
        root.setGravity(Gravity.CENTER_VERTICAL);
        root.setPadding(dp(34), dp(20), dp(34), dp(20));
        screen.addView(root, new FrameLayout.LayoutParams(-1, -1));

        // BRAND AREA
        LinearLayout left = new LinearLayout(this);
        left.setOrientation(LinearLayout.VERTICAL);
        left.setGravity(Gravity.CENTER);
        left.setPadding(dp(8), dp(5), dp(25), dp(5));
        root.addView(left, new LinearLayout.LayoutParams(0, -1, 0.43f));

        TextView eyebrow = text("WELCOME TO", 10, MUTED, true);
        eyebrow.setGravity(Gravity.CENTER);
        eyebrow.setLetterSpacing(0.25f);
        left.addView(eyebrow);

        ImageView logo = new ImageView(this);
        logo.setImageResource(R.drawable.gdrp_logo);
        logo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        logo.setAdjustViewBounds(true);
        LinearLayout.LayoutParams logoParams = lp(-1, dp(150));
        logoParams.topMargin = dp(10);
        left.addView(logo, logoParams);

        TextView brand = text("GOODDAY ROLEPLAY", 16, WHITE, true);
        brand.setGravity(Gravity.CENTER);
        brand.setLetterSpacing(0.12f);
        LinearLayout.LayoutParams brandParams = lp(-1, -2);
        brandParams.topMargin = dp(12);
        left.addView(brand, brandParams);

        TextView tagline = text("YOUR CITY. YOUR STORY.", 9, PINK, true);
        tagline.setGravity(Gravity.CENTER);
        tagline.setLetterSpacing(0.20f);
        LinearLayout.LayoutParams tagParams = lp(-1, -2);
        tagParams.topMargin = dp(9);
        left.addView(tagline, tagParams);

        View accent = new View(this);
        accent.setBackground(gradient(5));
        LinearLayout.LayoutParams accentParams = lp(dp(70), dp(3));
        accentParams.gravity = Gravity.CENTER;
        accentParams.topMargin = dp(18);
        left.addView(accent, accentParams);

        TextView edition = text(
                "PREMIUM ROLEPLAY EXPERIENCE", 8, MUTED, false);
        edition.setGravity(Gravity.CENTER);
        edition.setLetterSpacing(0.12f);
        LinearLayout.LayoutParams editionParams = lp(-1, -2);
        editionParams.topMargin = dp(12);
        left.addView(edition, editionParams);

        // SERVER ACCESS AREA
        LinearLayout right = new LinearLayout(this);
        right.setOrientation(LinearLayout.VERTICAL);
        right.setGravity(Gravity.CENTER_VERTICAL);
        right.setPadding(dp(12), dp(4), dp(4), dp(4));
        root.addView(right, new LinearLayout.LayoutParams(0, -1, 0.57f));

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(22), dp(18), dp(22), dp(18));
        card.setBackground(shape(PANEL, 16, Color.rgb(91, 54, 105)));
        right.addView(card, lp(-1, -2));

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        card.addView(header, lp(-1, -2));

        TextView section = text("SERVER ACCESS", 10, PINK, true);
        section.setLetterSpacing(0.18f);
        header.addView(section, new LinearLayout.LayoutParams(0, -2, 1f));

        TextView status = text("●  API NOT CONFIGURED", 8, MUTED, true);
        status.setGravity(Gravity.CENTER);
        status.setPadding(dp(10), dp(7), dp(10), dp(7));
        status.setBackground(shape(Color.rgb(37, 29, 46), 20,
                Color.rgb(87, 64, 101)));
        header.addView(status);

        TextView serverName = text("GOODDAY ROLEPLAY", 22, WHITE, true);
        LinearLayout.LayoutParams nameParams = lp(-1, -2);
        nameParams.topMargin = dp(13);
        card.addView(serverName, nameParams);

        TextView description = text(
                "San Andreas Multiplayer Experience", 10, MUTED, false);
        LinearLayout.LayoutParams descParams = lp(-1, -2);
        descParams.topMargin = dp(5);
        card.addView(description, descParams);

        TextView announcement = text("", 10, WHITE, false);
        announcement.setPadding(dp(12), dp(10), dp(12), dp(10));
        announcement.setBackground(shape(Color.rgb(39, 29, 48), 9,
                Color.rgb(91, 60, 105)));
        announcement.setVisibility(View.GONE);
        LinearLayout.LayoutParams announcementParams = lp(-1, -2);
        announcementParams.topMargin = dp(12);
        card.addView(announcement, announcementParams);

        View divider = new View(this);
        divider.setBackgroundColor(Color.rgb(66, 49, 78));
        LinearLayout.LayoutParams dividerParams = lp(-1, dp(1));
        dividerParams.topMargin = dp(16);
        dividerParams.bottomMargin = dp(15);
        card.addView(divider, dividerParams);

        TextView nicknameLabel = text("PLAYER NICKNAME", 9, WHITE, true);
        nicknameLabel.setLetterSpacing(0.13f);
        card.addView(nicknameLabel);

        EditText nickname = new EditText(this);
        nickname.setSingleLine(true);
        nickname.setTextSize(13);
        nickname.setTextColor(WHITE);
        nickname.setHintTextColor(MUTED);
        nickname.setHint("Example_Name");
        nickname.setPadding(dp(14), dp(9), dp(14), dp(9));
        nickname.setBackground(shape(FIELD, 9, Color.rgb(80, 63, 95)));

        AppPreferences preferences = new AppPreferences(this);
        SharedPreferences legacy = getSharedPreferences(
                "goodday_settings", MODE_PRIVATE);

        String savedNickname = preferences.getNickname();
        if (savedNickname.isEmpty()) {
            savedNickname = legacy.getString("nickname", "");
            if (!savedNickname.isEmpty()) {
                preferences.saveNickname(savedNickname);
            }
        }
        nickname.setText(savedNickname);

        LinearLayout.LayoutParams inputParams = lp(-1, dp(45));
        inputParams.topMargin = dp(8);
        card.addView(nickname, inputParams);

        TextView connect = button("CONNECT TO SERVER", true);
        LinearLayout.LayoutParams connectParams = lp(-1, -2);
        connectParams.topMargin = dp(12);
        card.addView(connect, connectParams);

        connect.setOnClickListener(v -> {
            String playerName = nickname.getText().toString().trim();
            if (!playerName.matches("[A-Za-z0-9_]{3,24}")) {
                nickname.setError(
                        "Use 3–24 characters: letters, numbers or underscore");
                nickname.requestFocus();
                return;
            }

            preferences.saveNickname(playerName);
            new AlertDialog.Builder(this)
                    .setTitle("GOODDAY ROLEPLAY")
                    .setMessage("Nickname saved: " + playerName
                            + "\n\nMultiplayer connection is not available yet. "
                            + "This launcher is still under development.")
                    .setPositiveButton("UNDERSTOOD", null)
                    .show();
        });

        // ACTION BUTTONS
        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams actionsParams = lp(-1, -2);
        actionsParams.topMargin = dp(11);
        right.addView(actions, actionsParams);

        TextView discord = button("DISCORD COMMUNITY", false);
        actions.addView(discord,
                new LinearLayout.LayoutParams(0, -2, 1f));

        TextView settings = button("SETTINGS", false);
        LinearLayout.LayoutParams settingsParams =
                new LinearLayout.LayoutParams(0, -2, 0.58f);
        settingsParams.leftMargin = dp(8);
        actions.addView(settings, settingsParams);

        discord.setOnClickListener(v -> {
            try {
                startActivity(new Intent(Intent.ACTION_VIEW,
                        Uri.parse("https://discord.gg/W2zBQ7CUJ")));
            } catch (Exception e) {
                Toast.makeText(this, "Unable to open Discord",
                        Toast.LENGTH_SHORT).show();
            }
        });

        settings.setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setTitle("CLIENT SETTINGS")
                        .setMessage("GOODDAY CLIENT\nPremium Edition\nVersion 1.0"
                                + "\n\nDisplay: Landscape"
                                + "\nMultiplayer: Not integrated")
                        .setPositiveButton("CLOSE", null)
                        .show());

        TextView footer = text(
                "GOODDAY ROLEPLAY  •  PREMIUM CLIENT", 8, MUTED, false);
        footer.setGravity(Gravity.CENTER);
        footer.setLetterSpacing(0.10f);
        LinearLayout.LayoutParams footerParams = lp(-1, -2);
        footerParams.topMargin = dp(12);
        right.addView(footer, footerParams);

        setContentView(screen);
        animate(left, 80);
        animate(card, 170);
        animate(actions, 250);

        // LIVE API CONFIGURATION
        if (!ApiConfig.isConfigured()) {
            status.setText("●  API NOT CONFIGURED");
            status.setTextColor(MUTED);
        } else {
            status.setText("●  CONNECTING");
            status.setTextColor(Color.rgb(255, 195, 90));

            appRuntime.getClientConfigManager().fetch(
                    new ClientConfigManager.ConfigCallback() {
                @Override
                public void onSuccess(
                        ClientConfigManager.ClientConfig config) {
                    if (isFinishing() || isDestroyed()) return;

                    serverName.setText(config.appName);
                    if (config.maintenanceMode) {
                        status.setText("●  MAINTENANCE");
                        status.setTextColor(Color.rgb(255, 195, 90));
                        description.setText(
                                config.maintenanceMessage.isEmpty()
                                ? "Server is currently under maintenance"
                                : config.maintenanceMessage);
                    } else {
                        status.setText("●  API ONLINE");
                        status.setTextColor(Color.rgb(100, 220, 145));
                        description.setText(
                                "Server configuration loaded"
                                + " • Multiplayer not integrated");
                    }

                    if (config.announcementEnabled
                            && !config.announcementMessage.trim().isEmpty()) {
                        String title = config.announcementTitle.trim();
                        String message = config.announcementMessage.trim();
                        announcement.setText(title.isEmpty()
                                ? message : title + "\n" + message);
                        announcement.setVisibility(View.VISIBLE);
                    }
                }

                @Override
                public void onError(String error) {
                    if (isFinishing() || isDestroyed()) return;
                    status.setText("●  API OFFLINE");
                    status.setTextColor(Color.rgb(255, 125, 125));
                    description.setText(
                            "Unable to load server configuration");
                    android.util.Log.w("GOODDAY_API",
                            error != null ? error : "Unknown API error");
                }
            });
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
    }
}
