
package com.goodday.client;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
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
    private FrameLayout screen;
    private Handler handler = new Handler(Looper.getMainLooper());
    private TextView loadingStatus;
    private ProgressBar progressBar;
    private boolean loading = false;

    private int dp(float n) {
        return (int) (n * getResources().getDisplayMetrics()
                .density + .5f);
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

    private TextView text(String value, int size,
                          int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) {
            t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        }
        return t;
    }

    private LinearLayout.LayoutParams lp(int w, int h) {
        return new LinearLayout.LayoutParams(w, h);
    }

    private void setupWindow() {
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
    }

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);

        GooddayApplication app =
                (GooddayApplication) getApplication();

        if (app.getAppRuntime() == null
                || !app.getAppRuntime().isInitialized()) {
            Toast.makeText(this,
                    "GOODDAY runtime unavailable",
                    Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        prefs = new AppPreferences(this);
        setupWindow();
        showLogin();
    }

    private FrameLayout createBackground() {
        FrameLayout frame = new FrameLayout(this);

        ImageView background = new ImageView(this);
        background.setImageResource(R.drawable.los_santos_bg);
        background.setScaleType(ImageView.ScaleType.CENTER_CROP);

        frame.addView(background,
                new FrameLayout.LayoutParams(-1, -1));

        View shade = new View(this);
        shade.setBackground(new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{
                        Color.argb(155, 5, 3, 12),
                        Color.argb(110, 10, 5, 18),
                        Color.argb(220, 5, 3, 12)
                }));

        frame.addView(shade,
                new FrameLayout.LayoutParams(-1, -1));

        return frame;
    }

    // LOGIN SCREEN

    private void showLogin() {
        screen = createBackground();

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
                new LinearLayout.LayoutParams(0, -1, .46f));

        ImageView logo = new ImageView(this);
        logo.setImageResource(R.drawable.gdrp_logo);
        logo.setScaleType(ImageView.ScaleType.FIT_START);
        brand.addView(logo, lp(-1, dp(105)));

        TextView welcome = text(
                "Welcome Back", 29, WHITE, true);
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
                new LinearLayout.LayoutParams(0, -1, .54f));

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

        TextView apiStatus = text(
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

        TextView connect = text(
                "ENTER CLIENT  →", 13, WHITE, true);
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

            startLoading(playerName);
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
        slogan.setGravity(
                Gravity.RIGHT | Gravity.CENTER_VERTICAL);

        footer.addView(slogan,
                new LinearLayout.LayoutParams(0, -2, 1.5f));

        setContentView(screen);
    }

    // LOADING SCREEN

    private void startLoading(String playerName) {
        if (loading) return;
        loading = true;

        screen = createBackground();

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER);
        box.setPadding(dp(35), dp(20), dp(35), dp(20));

        FrameLayout.LayoutParams boxLp =
                new FrameLayout.LayoutParams(
                        -1, -1, Gravity.CENTER);

        screen.addView(box, boxLp);

        ImageView logo = new ImageView(this);
        logo.setImageResource(R.drawable.gdrp_logo);
        logo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        box.addView(logo, lp(dp(190), dp(100)));

        TextView title = text(
                "GOODDAY ROLEPLAY", 23, WHITE, true);
        title.setGravity(Gravity.CENTER);
        title.setLetterSpacing(.12f);

        LinearLayout.LayoutParams titleLp = lp(-1, -2);
        titleLp.topMargin = dp(15);
        box.addView(title, titleLp);

        TextView subtitle = text(
                "PREPARING YOUR EXPERIENCE",
                9, PINK, true);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setLetterSpacing(.15f);

        LinearLayout.LayoutParams subLp = lp(-1, -2);
        subLp.topMargin = dp(7);
        box.addView(subtitle, subLp);

        progressBar = new ProgressBar(
                this, null,
                android.R.attr.progressBarStyleHorizontal);

        progressBar.setMax(100);
        progressBar.setProgress(0);
        progressBar.setProgressTintList(
                android.content.res.ColorStateList.valueOf(PINK));
        progressBar.setProgressBackgroundTintList(
                android.content.res.ColorStateList.valueOf(
                        Color.rgb(55, 43, 65)));

        LinearLayout.LayoutParams progressLp =
                lp(dp(280), dp(6));
        progressLp.topMargin = dp(24);
        box.addView(progressBar, progressLp);

        loadingStatus = text(
                "Initializing client...",
                9, MUTED, false);
        loadingStatus.setGravity(Gravity.CENTER);

        LinearLayout.LayoutParams statusLp = lp(-1, -2);
        statusLp.topMargin = dp(12);
        box.addView(loadingStatus, statusLp);

        setContentView(screen);

        String[] messages = {
                "Initializing client...",
                "Preparing character data...",
                "Loading Los Santos...",
                "Almost ready..."
        };

        final int[] progress = {0};
        final int[] messageIndex = {0};

        Runnable loadingTask = new Runnable() {
            @Override
            public void run() {
                if (isFinishing() || !loading) return;

                progress[0] += 5;

                if (progress[0] > 100) {
                    progress[0] = 100;
                }

                progressBar.setProgress(progress[0]);

                int index = Math.min(
                        messageIndex[0],
                        messages.length - 1);

                loadingStatus.setText(messages[index]);

                if (progress[0] % 25 == 0
                        && messageIndex[0] < messages.length - 1) {
                    messageIndex[0]++;
                }

                if (progress[0] >= 100) {
                    loading = false;
                    showCharacterSelection(playerName);
                } else {
                    handler.postDelayed(this, 100);
                }
            }
        };

        handler.postDelayed(loadingTask, 100);
    }

    // CHARACTER SELECTION

    private void showCharacterSelection(String playerName) {
        screen = createBackground();

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(22), dp(13), dp(22), dp(13));

        screen.addView(page,
                new FrameLayout.LayoutParams(-1, -1));

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        page.addView(header, lp(-1, dp(55)));

        LinearLayout titleBox = new LinearLayout(this);
        titleBox.setOrientation(LinearLayout.VERTICAL);

        header.addView(titleBox,
                new LinearLayout.LayoutParams(0, -2, 1));

        titleBox.addView(text(
                "CHARACTER SELECTION", 19, WHITE, true));

        titleBox.addView(text(
                "SELECT YOUR CHARACTER TO ENTER THE CITY",
                8, PINK, true));

        TextView logout = text(
                "LOG OUT", 9, MUTED, true);
        logout.setGravity(Gravity.CENTER);
        logout.setPadding(dp(15), dp(9), dp(15), dp(9));
        logout.setBackground(shape(PANEL, 8,
                Color.rgb(83, 61, 103)));
        header.addView(logout);
        logout.setOnClickListener(v -> {
            loading = false;
            showLogin();
        });

        View separator = new View(this);
        separator.setBackgroundColor(
                Color.rgb(87, 58, 103));
        page.addView(separator, lp(-1, dp(1)));

        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.HORIZONTAL);
        body.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout.LayoutParams bodyLp =
                new LinearLayout.LayoutParams(-1, 0, 1);
        bodyLp.topMargin = dp(12);
        bodyLp.bottomMargin = dp(10);
        page.addView(body, bodyLp);

        // LEFT: CHARACTER SLOTS

        LinearLayout left = new LinearLayout(this);
        left.setOrientation(LinearLayout.VERTICAL);
        left.setPadding(dp(12), dp(12), dp(12), dp(12));
        left.setBackground(shape(PANEL, 13,
                Color.rgb(83, 61, 103)));

        body.addView(left,
                new LinearLayout.LayoutParams(
                        dp(190), -1));

        left.addView(text(
                "YOUR CHARACTERS", 10, WHITE, true));

        TextView selected = text(
                "01  •  " + playerName,
                10, WHITE, true);
        selected.setPadding(dp(10), dp(14), dp(8), dp(14));
        selected.setBackground(gradient(8));

        LinearLayout.LayoutParams selectedLp = lp(-1, -2);
        selectedLp.topMargin = dp(15);
        left.addView(selected, selectedLp);

        TextView empty2 = text(
                "+  EMPTY SLOT", 9, MUTED, true);
        empty2.setPadding(dp(10), dp(14), dp(8), dp(14));
        empty2.setBackground(shape(FIELD, 8,
                Color.rgb(65, 52, 78)));

        LinearLayout.LayoutParams empty2Lp = lp(-1, -2);
        empty2Lp.topMargin = dp(8);
        left.addView(empty2, empty2Lp);

        TextView empty3 = text(
                "+  EMPTY SLOT", 9, MUTED, true);
        empty3.setPadding(dp(10), dp(14), dp(8), dp(14));
        empty3.setBackground(shape(FIELD, 8,
                Color.rgb(65, 52, 78)));

        LinearLayout.LayoutParams empty3Lp = lp(-1, -2);
        empty3Lp.topMargin = dp(8);
        left.addView(empty3, empty3Lp);

        View leftSpace = new View(this);
        left.addView(leftSpace,
                new LinearLayout.LayoutParams(1, 0, 1));

        left.addView(text(
                "CHARACTER SLOTS: 1 / 3",
                8, MUTED, true));

        // RIGHT: CHARACTER DETAILS

        LinearLayout right = new LinearLayout(this);
        right.setOrientation(LinearLayout.VERTICAL);
        right.setPadding(dp(22), dp(15), dp(22), dp(15));
        right.setBackground(shape(
                Color.argb(225, 13, 10, 21),
                13, Color.rgb(83, 61, 103)));

        LinearLayout.LayoutParams rightLp =
                new LinearLayout.LayoutParams(0, -1, 1);
        rightLp.leftMargin = dp(12);
        body.addView(right, rightLp);

        TextView welcome = text(
                "WELCOME TO LOS SANTOS",
                9, PINK, true);
        welcome.setLetterSpacing(.14f);
        right.addView(welcome);

        TextView characterName = text(
                playerName, 27, WHITE, true);

        LinearLayout.LayoutParams nameLp = lp(-1, -2);
        nameLp.topMargin = dp(9);
        right.addView(characterName, nameLp);

        TextView member = text(
                "GOODDAY ROLEPLAY CHARACTER",
                9, MUTED, true);

        LinearLayout.LayoutParams memberLp = lp(-1, -2);
        memberLp.topMargin = dp(4);
        right.addView(member, memberLp);

        View divider = new View(this);
        divider.setBackgroundColor(
                Color.rgb(73, 53, 87));

        LinearLayout.LayoutParams dividerLp = lp(-1, dp(1));
        dividerLp.topMargin = dp(14);
        dividerLp.bottomMargin = dp(14);
        right.addView(divider, dividerLp);

        TextView info = text(
                "CHARACTER INFORMATION",
                9, PINK, true);
        right.addView(info);

        addInfo(right, "LEVEL", "1");
        addInfo(right, "CASH", "$0");
        addInfo(right, "OCCUPATION", "Unemployed");
        addInfo(right, "FACTION", "None");

        View rightSpace = new View(this);
        right.addView(rightSpace,
                new LinearLayout.LayoutParams(1, 0, 1));

        TextView play = text(
                "PLAY  →", 13, WHITE, true);
        play.setGravity(Gravity.CENTER);
        play.setBackground(gradient(10));

        LinearLayout.LayoutParams playLp = lp(-1, dp(45));
        playLp.topMargin = dp(12);
        right.addView(play, playLp);

        play.setOnClickListener(v -> {
            Toast.makeText(this,
                    "Game integration is not available yet.",
                    Toast.LENGTH_LONG).show();
            openHub("HOME");
        });

        TextView disclaimer = text(
                "CHARACTER DATA IS CURRENTLY A LOCAL PREVIEW",
                8, MUTED, true);
        disclaimer.setGravity(Gravity.CENTER);

        LinearLayout.LayoutParams disclaimerLp = lp(-1, dp(24));
        page.addView(disclaimer, disclaimerLp);

        setContentView(screen);
    }

    private void addInfo(LinearLayout parent,
                         String label, String value) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(8), 0, dp(8));

        LinearLayout.LayoutParams rowLp = lp(-1, -2);
        rowLp.topMargin = dp(3);
        parent.addView(row, rowLp);

        TextView left = text(label, 9, MUTED, true);
        row.addView(left,
                new LinearLayout.LayoutParams(0, -2, 1));

        TextView right = text(value, 10, WHITE, true);
        right.setGravity(Gravity.RIGHT);
        row.addView(right);
    }

    // BOTTOM MENU

    private void addMenu(LinearLayout parent,
                         String icon, String title, String page) {
        LinearLayout tile = new LinearLayout(this);
        tile.setOrientation(LinearLayout.VERTICAL);
        tile.setGravity(Gravity.CENTER);
        tile.setBackground(shape(
                Color.argb(235, 18, 13, 27),
                10, Color.rgb(83, 43, 106)));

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

    private void openHub(String page) {
        Intent intent = new Intent(this, HubActivity.class);
        intent.putExtra("page", page);
        startActivity(intent);

        overridePendingTransition(
                android.R.anim.fade_in,
                android.R.anim.fade_out);
    }

    private void openDiscord() {
        try {
            startActivity(new Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://discord.gg/W2zBQ7CUJ")));
        } catch (Exception e) {
            Toast.makeText(this,
                    "Unable to open Discord",
                    Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }
}
