package com.goodday.client;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.*;

import com.goodday.client.core.ApiConfig;
import com.goodday.client.data.AppPreferences;

public class MainActivity extends Activity {

    private final int WHITE = Color.rgb(248, 246, 252);
    private final int MUTED = Color.rgb(174, 163, 190);
    private final int PINK = Color.rgb(224, 43, 166);
    private final int PURPLE = Color.rgb(116, 48, 194);
    private final int PANEL = Color.argb(240, 13, 10, 21);
    private final int FIELD = Color.rgb(27, 21, 36);

    private AppPreferences prefs;
    private TextView apiStatus;

    private int dp(float n) {
        return (int)(n * getResources().getDisplayMetrics().density + .5f);
    }

    private GradientDrawable shape(int color, int radius, int stroke) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        if (stroke != 0) d.setStroke(dp(1), stroke);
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
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    private LinearLayout.LayoutParams lp(int w, int h) {
        return new LinearLayout.LayoutParams(w, h);
    }

    private void openHub(String page) {
        Intent intent = new Intent(this, HubActivity.class);
        intent.putExtra("page", page);
        startActivity(intent);
        overridePendingTransition(android.R.anim.fade_in,
                android.R.anim.fade_out);
    }

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);

        GooddayApplication app =
                (GooddayApplication)getApplication();

        if (app.getAppRuntime() == null
                || !app.getAppRuntime().isInitialized()) {
            Toast.makeText(this, "GOODDAY runtime unavailable",
                    Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        prefs = new AppPreferences(this);

        getWindow().setStatusBarColor(Color.BLACK);
        getWindow().setNavigationBarColor(Color.BLACK);
        getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_FULLSCREEN,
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
        screen.addView(background,
                new FrameLayout.LayoutParams(-1, -1));

        View shade = new View(this);
        shade.setBackground(new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{
                        Color.argb(145, 5, 3, 12),
                        Color.argb(105, 10, 5, 18),
                        Color.argb(210, 5, 3, 12)
                }));
        screen.addView(shade,
                new FrameLayout.LayoutParams(-1, -1));

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(22), dp(12), dp(22), dp(10));
        screen.addView(page,
                new FrameLayout.LayoutParams(-1, -1));

        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        page.addView(top,
                new LinearLayout.LayoutParams(-1, 0, 1));

        LinearLayout brand = new LinearLayout(this);
        brand.setOrientation(LinearLayout.VERTICAL);
        brand.setGravity(Gravity.CENTER_VERTICAL);
        brand.setPadding(dp(8), 0, dp(17), 0);
        top.addView(brand,
                new LinearLayout.LayoutParams(0, -1, 0.46f));

        ImageView logo = new ImageView(this);
        logo.setImageResource(R.drawable.gdrp_logo);
        logo.setScaleType(ImageView.ScaleType.FIT_START);
        brand.addView(logo, lp(-1, dp(105)));

        TextView welcome = text("Welcome Back", 29, WHITE, true);
        welcome.setTypeface(Typeface.create(
                "sans-serif", Typeface.BOLD_ITALIC));
        LinearLayout.LayoutParams wp = lp(-1, -2);
        wp.topMargin = dp(10);
        brand.addView(welcome, wp);

        TextView tagline = text(
                "YOUR STORY. YOUR CITY.", 10, PINK, true);
        tagline.setLetterSpacing(.16f);
        LinearLayout.LayoutParams tp = lp(-1, -2);
        tp.topMargin = dp(7);
        brand.addView(tagline, tp);

        TextView intro = text(
                "Enter the world of GOODDAY ROLEPLAY.",
                11, WHITE, false);
        LinearLayout.LayoutParams ip = lp(-1, -2);
        ip.topMargin = dp(9);
        brand.addView(intro, ip);

        View divider = new View(this);
        divider.setBackground(gradient(5));
        LinearLayout.LayoutParams dp1 = lp(dp(82), dp(3));
        dp1.topMargin = dp(17);
        brand.addView(divider, dp1);

        LinearLayout right = new LinearLayout(this);
        right.setOrientation(LinearLayout.VERTICAL);
        right.setGravity(Gravity.CENTER);
        right.setPadding(dp(6), dp(4), dp(4), dp(4));
        top.addView(right,
                new LinearLayout.LayoutParams(0, -1, 0.54f));

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(19), dp(15), dp(19), dp(14));
        card.setBackground(shape(PANEL, 17,
                Color.rgb(105, 43, 135)));
        right.addView(card, lp(-1, -2));

        LinearLayout heading = new LinearLayout(this);
        heading.setGravity(Gravity.CENTER_VERTICAL);
        card.addView(heading, lp(-1, -2));

        TextView headingTitle = text(
                "CHARACTER LOGIN", 12, WHITE, true);
        headingTitle.setLetterSpacing(.12f);
        heading.addView(headingTitle);

        View line = new View(this);
        line.setBackgroundColor(Color.rgb(82, 59, 97));
        LinearLayout.LayoutParams lineLp =
                new LinearLayout.LayoutParams(0, dp(1), 1);
        lineLp.leftMargin = dp(10);
        heading.addView(line, lineLp);

        apiStatus = text(
                ApiConfig.isConfigured()
                        ? "● API CONFIGURED"
                        : "● LOCAL CLIENT MODE",
                8, MUTED, true);
        LinearLayout.LayoutParams statusLp = lp(-1, -2);
        statusLp.topMargin = dp(10);
        card.addView(apiStatus, statusLp);

        TextView server = text(
                "GOODDAY ROLEPLAY", 18, WHITE, true);
        LinearLayout.LayoutParams serverLp = lp(-1, -2);
        serverLp.topMargin = dp(4);
        card.addView(server, serverLp);

        TextView location = text(
                "LOS SANTOS  •  SAN ANDREAS",
                8, MUTED, false);
        LinearLayout.LayoutParams locLp = lp(-1, -2);
        locLp.topMargin = dp(3);
        card.addView(location, locLp);

        View separator = new View(this);
        separator.setBackgroundColor(Color.rgb(73, 53, 87));
        LinearLayout.LayoutParams sepLp = lp(-1, dp(1));
        sepLp.topMargin = dp(12);
        sepLp.bottomMargin = dp(10);
        card.addView(separator, sepLp);

        TextView nameLabel = text(
                "CHARACTER NAME", 9, WHITE, true);
        card.addView(nameLabel);

        EditText nickname = new EditText(this);
        nickname.setSingleLine(true);
        nickname.setTextSize(12);
        nickname.setTextColor(WHITE);
        nickname.setHintTextColor(MUTED);
        nickname.setHint("Firstname_Lastname");
        nickname.setPadding(dp(12), 0, dp(12), 0);
        nickname.setBackground(shape(FIELD, 9,
                Color.rgb(83, 61, 103)));
        nickname.setText(prefs.getNickname());

        LinearLayout.LayoutParams nameLp = lp(-1, dp(40));
        nameLp.topMargin = dp(5);
        card.addView(nickname, nameLp);

        TextView passLabel = text(
                "ACCOUNT PASSWORD", 9, WHITE, true);
        LinearLayout.LayoutParams passLabelLp = lp(-1, -2);
        passLabelLp.topMargin = dp(9);
        card.addView(passLabel, passLabelLp);

        EditText password = new EditText(this);
        password.setSingleLine(true);
        password.setTextSize(12);
        password.setTextColor(WHITE);
        password.setHintTextColor(MUTED);
        password.setHint("Enter your account password");
        password.setInputType(
                InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        password.setPadding(dp(12), 0, dp(12), 0);
        password.setBackground(shape(FIELD, 9,
                Color.rgb(83, 61, 103)));

        LinearLayout.LayoutParams passLp = lp(-1, dp(40));
        passLp.topMargin = dp(5);
        card.addView(password, passLp);

        TextView connect = text("ENTER CLIENT  →", 13, WHITE, true);
        connect.setGravity(Gravity.CENTER);
        connect.setLetterSpacing(.08f);
        connect.setBackground(gradient(10));
        LinearLayout.LayoutParams connectLp = lp(-1, dp(43));
        connectLp.topMargin = dp(12);
        card.addView(connect, connectLp);

        TextView note = text(
                "Multiplayer authentication is not available yet.",
                8, MUTED, false);
        note.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams noteLp = lp(-1, -2);
        noteLp.topMargin = dp(7);
        card.addView(note, noteLp);

        connect.setOnClickListener(v -> {
            String playerName =
                    nickname.getText().toString().trim();
            String pass = password.getText().toString();

            if (!playerName.matches("[A-Za-z0-9_]{3,24}")) {
                nickname.setError(
                        "Use 3–24 letters, numbers or underscore");
                nickname.requestFocus();
                return;
            }

            if (pass.trim().isEmpty()) {
                password.setError("Enter your password");
                password.requestFocus();
                return;
            }

            prefs.saveNickname(playerName);
            password.setText("");

            new AlertDialog.Builder(this)
                    .setTitle("CLIENT PREVIEW")
                    .setMessage(
                            "Welcome, " + playerName + ".\n\n"
                            + "Your nickname has been saved locally. "
                            + "Multiplayer login is not connected yet. "
                            + "Your password was not saved or sent.")
                    .setPositiveButton("CONTINUE",
                            (dialog, which) -> openHub("HOME"))
                    .setNegativeButton("CLOSE", null)
                    .show();
        });

        LinearLayout bottom = new LinearLayout(this);
        bottom.setOrientation(LinearLayout.HORIZONTAL);
        bottom.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams bottomLp = lp(-1, dp(57));
        bottomLp.topMargin = dp(7);
        page.addView(bottom, bottomLp);

        addMenu(bottom, "↓", "DOWNLOAD CENTER", "DOWNLOADS");
        addMenu(bottom, "◇", "GOODDAY STORE", "STORE");
        addMenu(bottom, "⚙", "SETTINGS", "SETTINGS");

        LinearLayout footer = new LinearLayout(this);
        footer.setGravity(Gravity.CENTER_VERTICAL);
        page.addView(footer, lp(-1, dp(23)));

        TextView discord = text(
                "◉  JOIN OUR DISCORD", 9, PINK, true);
        footer.addView(discord,
                new LinearLayout.LayoutParams(0, -2, 1));
        discord.setOnClickListener(v -> openDiscord());

        TextView slogan = text(
                "GOODDAY ROLEPLAY  •  VERSION 1.0",
                8, MUTED, true);
        slogan.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        footer.addView(slogan,
                new LinearLayout.LayoutParams(0, -2, 1.5f));

        setContentView(screen);
    }

    private void addMenu(LinearLayout parent, String icon,
                         String title, String page) {
        LinearLayout tile = new LinearLayout(this);
        tile.setOrientation(LinearLayout.VERTICAL);
        tile.setGravity(Gravity.CENTER);
        tile.setBackground(shape(
                Color.argb(235, 18, 13, 27), 10,
                Color.rgb(83, 43, 106)));

        TextView symbol = text(icon, 15, PINK, true);
        symbol.setGravity(Gravity.CENTER);
        tile.addView(symbol);

        TextView label = text(title, 8, WHITE, true);
        label.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams labelLp = lp(-1, -2);
        labelLp.topMargin = dp(3);
        tile.addView(label, labelLp);

        LinearLayout.LayoutParams p =
                new LinearLayout.LayoutParams(0, -1, 1);
        p.rightMargin = dp(7);
        parent.addView(tile, p);
        tile.setOnClickListener(v -> openHub(page));
    }

    private void openDiscord() {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://discord.gg/W2zBQ7CUJ")));
        } catch (Exception e) {
            Toast.makeText(this, "Unable to open Discord",
                    Toast.LENGTH_SHORT).show();
        }
    }
}
