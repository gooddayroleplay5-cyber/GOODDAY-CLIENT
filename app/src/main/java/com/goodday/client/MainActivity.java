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
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import com.goodday.client.config.ClientConfigManager;
import com.goodday.client.core.ApiConfig;

public class MainActivity extends Activity {

    private com.goodday.client.core.AppRuntime appRuntime;

    private final int WHITE = Color.rgb(247, 245, 250);
    private final int PINK = Color.rgb(235, 45, 137);
    private final int MUTED = Color.rgb(166, 160, 178);
    private final int PANEL = Color.argb(232, 16, 13, 23);
    private final int FIELD = Color.rgb(31, 26, 40);

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private GradientDrawable shape(int color, int radius, int strokeColor) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));
        if (strokeColor != Color.TRANSPARENT) {
            drawable.setStroke(dp(1), strokeColor);
        }
        return drawable;
    }

    private TextView makeText(String value, int size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        view.setFontFeatureSettings("kern");
        if (bold) {
            view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        }
        return view;
    }

    private TextView makeButton(String value, boolean primary) {
        TextView button = makeText(value, 11, WHITE, true);
        button.setGravity(Gravity.CENTER);
        button.setLetterSpacing(0.06f);
        button.setPadding(dp(12), dp(13), dp(12), dp(13));
        button.setBackground(shape(
                primary ? PINK : Color.rgb(39, 32, 49),
                9,
                primary ? Color.rgb(255, 105, 177) : Color.rgb(75, 62, 88)
        ));
        return button;
    }

    private LinearLayout.LayoutParams params(int width, int height) {
        return new LinearLayout.LayoutParams(width, height);
    }

    private void animateIn(View view, long delay) {
        view.setAlpha(0f);
        view.setTranslationY(dp(12));
        ObjectAnimator alpha = ObjectAnimator.ofFloat(view, View.ALPHA, 0f, 1f);
        ObjectAnimator move = ObjectAnimator.ofFloat(view, View.TRANSLATION_Y, dp(12), 0f);
        AnimatorSet set = new AnimatorSet();
        set.playTogether(alpha, move);
        set.setDuration(480);
        set.setStartDelay(delay);
        set.setInterpolator(new AccelerateDecelerateInterpolator());
        set.start();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        GooddayApplication application =
                (GooddayApplication) getApplication();

        appRuntime = application.getAppRuntime();

        if (appRuntime == null || !appRuntime.isInitialized()) {
            Toast.makeText(
                    this,
                    "GOODDAY runtime is unavailable",
                    Toast.LENGTH_LONG
            ).show();
            finish();
            return;
        }

        getWindow().setStatusBarColor(Color.BLACK);
        getWindow().setNavigationBarColor(Color.BLACK);
        getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN
        );
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
        );

        FrameLayout screen = new FrameLayout(this);

        ImageView background = new ImageView(this);
        background.setImageResource(R.drawable.los_santos_bg);
        background.setScaleType(ImageView.ScaleType.CENTER_CROP);
        screen.addView(background, new FrameLayout.LayoutParams(-1, -1));

        View shade = new View(this);
        shade.setBackground(new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[] {
                        Color.argb(190, 5, 4, 10),
                        Color.argb(145, 8, 5, 15),
                        Color.argb(205, 5, 4, 10)
                }
        ));
        screen.addView(shade, new FrameLayout.LayoutParams(-1, -1));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.HORIZONTAL);
        root.setGravity(Gravity.CENTER_VERTICAL);
        root.setPadding(dp(30), dp(18), dp(30), dp(18));
        screen.addView(root, new FrameLayout.LayoutParams(-1, -1));

        // LEFT: BRAND IDENTITY
        LinearLayout left = new LinearLayout(this);
        left.setOrientation(LinearLayout.VERTICAL);
        left.setGravity(Gravity.CENTER);
        left.setPadding(dp(8), dp(4), dp(22), dp(4));
        root.addView(left, new LinearLayout.LayoutParams(0, -1, 0.44f));

        TextView eyebrow = makeText("WELCOME TO", 10, MUTED, true);
        eyebrow.setGravity(Gravity.CENTER);
        eyebrow.setLetterSpacing(0.22f);
        left.addView(eyebrow);

        ImageView logo = new ImageView(this);
        logo.setImageResource(R.drawable.gdrp_logo);
        logo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        logo.setAdjustViewBounds(true);
        LinearLayout.LayoutParams logoParams = params(-1, dp(142));
        logoParams.topMargin = dp(7);
        left.addView(logo, logoParams);

        TextView brand = makeText("GOODDAY ROLEPLAY", 15, WHITE, true);
        brand.setGravity(Gravity.CENTER);
        brand.setLetterSpacing(0.10f);
        LinearLayout.LayoutParams brandParams = params(-1, -2);
        brandParams.topMargin = dp(8);
        left.addView(brand, brandParams);

        TextView tagline = makeText("YOUR CITY. YOUR STORY.", 9, PINK, true);
        tagline.setGravity(Gravity.CENTER);
        tagline.setLetterSpacing(0.18f);
        LinearLayout.LayoutParams taglineParams = params(-1, -2);
        taglineParams.topMargin = dp(9);
        left.addView(tagline, taglineParams);

        // RIGHT: CLIENT PANEL
        LinearLayout right = new LinearLayout(this);
        right.setOrientation(LinearLayout.VERTICAL);
        right.setGravity(Gravity.CENTER_VERTICAL);
        right.setPadding(dp(12), dp(3), dp(4), dp(3));
        root.addView(right, new LinearLayout.LayoutParams(0, -1, 0.56f));

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(20), dp(16), dp(20), dp(16));
        card.setBackground(shape(PANEL, 15, Color.rgb(91, 49, 83)));
        right.addView(card, params(-1, -2));

        LinearLayout topLine = new LinearLayout(this);
        topLine.setOrientation(LinearLayout.HORIZONTAL);
        topLine.setGravity(Gravity.CENTER_VERTICAL);
        card.addView(topLine, params(-1, -2));

        TextView section = makeText("SERVER ACCESS", 10, PINK, true);
        section.setLetterSpacing(0.16f);
        topLine.addView(section, new LinearLayout.LayoutParams(0, -2, 1f));

        TextView status = makeText("●  API NOT CONFIGURED", 8, MUTED, true);
        status.setGravity(Gravity.CENTER);
        status.setPadding(dp(9), dp(6), dp(9), dp(6));
        status.setBackground(shape(Color.rgb(38, 31, 44), 20, Color.rgb(83, 65, 91)));
        topLine.addView(status);

        TextView serverName = makeText("GOODDAY ROLEPLAY", 21, WHITE, true);
        LinearLayout.LayoutParams nameParams = params(-1, -2);
        nameParams.topMargin = dp(10);
        card.addView(serverName, nameParams);

        TextView description = makeText(
                "San Andreas Multiplayer Experience",
                10, MUTED, false
        );
        LinearLayout.LayoutParams descParams = params(-1, -2);
        descParams.topMargin = dp(4);
        card.addView(description, descParams);

        TextView announcement = makeText("", 10, WHITE, false);
        announcement.setPadding(dp(11), dp(9), dp(11), dp(9));
        announcement.setBackground(shape(
                Color.rgb(38, 31, 44), 8, Color.rgb(83, 65, 91)
        ));
        announcement.setVisibility(View.GONE);
        LinearLayout.LayoutParams announcementParams = params(-1, -2);
        announcementParams.topMargin = dp(10);
        card.addView(announcement, announcementParams);

        View divider = new View(this);
        divider.setBackgroundColor(Color.rgb(62, 49, 69));
        LinearLayout.LayoutParams dividerParams = params(-1, dp(1));
        dividerParams.topMargin = dp(13);
        dividerParams.bottomMargin = dp(12);
        card.addView(divider, dividerParams);

        TextView nicknameLabel = makeText("PLAYER NICKNAME", 9, WHITE, true);
        nicknameLabel.setLetterSpacing(0.12f);
        card.addView(nicknameLabel);

        EditText nickname = new EditText(this);
        nickname.setSingleLine(true);
        nickname.setTextSize(13);
        nickname.setTextColor(WHITE);
        nickname.setHintTextColor(MUTED);
        nickname.setHint("Example_Name");
        nickname.setSelectAllOnFocus(false);
        nickname.setPadding(dp(13), dp(8), dp(13), dp(8));
        nickname.setBackground(shape(FIELD, 8, Color.rgb(74, 61, 83)));

        com.goodday.client.data.AppPreferences appPreferences =
                new com.goodday.client.data.AppPreferences(this);

        SharedPreferences legacyPreferences =
                getSharedPreferences("goodday_settings", MODE_PRIVATE);

        String savedNickname = appPreferences.getNickname();

        // Migrate nickname from the previous storage system.
        if (savedNickname.isEmpty()) {
            savedNickname = legacyPreferences.getString("nickname", "");

            if (!savedNickname.isEmpty()) {
                appPreferences.saveNickname(savedNickname);
            }
        }

        nickname.setText(savedNickname);

        LinearLayout.LayoutParams inputParams = params(-1, dp(43));
        inputParams.topMargin = dp(7);
        card.addView(nickname, inputParams);

        TextView connect = makeButton("CONNECT TO SERVER", true);
        LinearLayout.LayoutParams connectParams = params(-1, -2);
        connectParams.topMargin = dp(11);
        card.addView(connect, connectParams);

        connect.setOnClickListener(view -> {
            String playerName = nickname.getText().toString().trim();

            if (!playerName.matches("[A-Za-z0-9_]{3,24}")) {
                nickname.setError("Use 3–24 characters: letters, numbers or underscore");
                nickname.requestFocus();
                return;
            }

            appPreferences.saveNickname(playerName);

            new AlertDialog.Builder(this)
                    .setTitle("GOODDAY ROLEPLAY")
                    .setMessage(
                            "Nickname saved: " + playerName
                                    + "\n\nMultiplayer connection is not available yet. "
                                    + "This launcher is still under development."
                    )
                    .setPositiveButton("UNDERSTOOD", null)
                    .show();
        });

        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams actionsParams = params(-1, -2);
        actionsParams.topMargin = dp(9);
        right.addView(actions, actionsParams);

        TextView discord = makeButton("DISCORD COMMUNITY", false);
        actions.addView(discord, new LinearLayout.LayoutParams(0, -2, 1f));

        TextView settings = makeButton("SETTINGS", false);
        LinearLayout.LayoutParams settingsParams =
                new LinearLayout.LayoutParams(0, -2, 0.58f);
        settingsParams.leftMargin = dp(8);
        actions.addView(settings, settingsParams);

        discord.setOnClickListener(view -> {
            try {
                startActivity(new Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse("https://discord.gg/W2zBQ7CUJ")
                ));
            } catch (Exception exception) {
                Toast.makeText(
                        this,
                        "Unable to open Discord",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });

        settings.setOnClickListener(view ->
                new AlertDialog.Builder(this)
                        .setTitle("CLIENT SETTINGS")
                        .setMessage(
                                "GOODDAY CLIENT\n"
                                        + "Premium Edition\n"
                                        + "Version 1.0\n\n"
                                        + "Display: Landscape\n"
                                        + "Multiplayer: Not integrated"
                        )
                        .setPositiveButton("CLOSE", null)
                        .show()
        );

        TextView footer = makeText(
                "GOODDAY ROLEPLAY  •  PREMIUM CLIENT",
                8, MUTED, false
        );
        footer.setGravity(Gravity.CENTER);
        footer.setLetterSpacing(0.08f);
        LinearLayout.LayoutParams footerParams = params(-1, -2);
        footerParams.topMargin = dp(11);
        right.addView(footer, footerParams);

        setContentView(screen);

        animateIn(left, 80);
        animateIn(card, 180);
        animateIn(actions, 260);

        // Load live configuration from GOODDAY API.
        if (!ApiConfig.isConfigured()) {
            status.setText("●  API NOT CONFIGURED");
            status.setTextColor(MUTED);
        } else {
            status.setText("●  CONNECTING");
            status.setTextColor(Color.rgb(255, 195, 90));

            appRuntime.getClientConfigManager().fetch(
                    new ClientConfigManager.ConfigCallback() {
                @Override
                public void onSuccess(ClientConfigManager.ClientConfig config) {
                    if (isFinishing() || isDestroyed()) return;

                    serverName.setText(config.appName);

                    if (config.maintenanceMode) {
                        status.setText("●  MAINTENANCE");
                        status.setTextColor(Color.rgb(255, 195, 90));
                        description.setText(
                                config.maintenanceMessage.isEmpty()
                                        ? "Server is currently under maintenance"
                                        : config.maintenanceMessage
                        );
                    } else {
                        status.setText("●  API ONLINE");
                        status.setTextColor(Color.rgb(100, 220, 145));
                        description.setText(
                                "Server configuration loaded • Multiplayer not integrated"
                        );
                    }

                    if (config.announcementEnabled
                            && !config.announcementMessage.trim().isEmpty()) {
                        String title = config.announcementTitle.trim();
                        String message = config.announcementMessage.trim();

                        announcement.setText(
                                title.isEmpty() ? message : title + "\n" + message
                        );
                        announcement.setVisibility(View.VISIBLE);
                    }

                    if (!config.maintenanceMode
                            && config.announcementEnabled) {
                        announcement.setBackground(shape(
                                Color.rgb(38, 31, 44), 8,
                                Color.rgb(83, 65, 91)
                        ));
                    }
                }

                @Override
                public void onError(String error) {
                    if (isFinishing() || isDestroyed()) return;

                    status.setText("●  API OFFLINE");
                    status.setTextColor(Color.rgb(255, 125, 125));
                    description.setText("Unable to load server configuration");
                    android.util.Log.w(
                            "GOODDAY_API",
                            error != null ? error : "Unknown API error"
                    );
                }
            });
        }
    }
    @Override
    protected void onDestroy() {
        super.onDestroy();
    }
}
