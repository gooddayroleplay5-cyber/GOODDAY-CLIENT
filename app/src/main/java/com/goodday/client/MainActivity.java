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

import com.goodday.client.config.ClientConfigManager;
import com.goodday.client.core.ApiConfig;
import com.goodday.client.core.AppRuntime;
import com.goodday.client.data.AppPreferences;

public class MainActivity extends Activity {

    private final int WHITE = Color.rgb(248, 246, 252);
    private final int MUTED = Color.rgb(177, 163, 190);
    private final int PINK = Color.rgb(235, 38, 171);
    private final int PURPLE = Color.rgb(123, 34, 210);
    private final int PANEL = Color.argb(238, 12, 8, 20);
    private final int FIELD = Color.rgb(25, 17, 35);

    private AppRuntime appRuntime;
    private AppPreferences prefs;
    private TextView apiStatus, serverDescription, serverName;

    private int dp(float n) {
        return (int)(n * getResources().getDisplayMetrics().density + .5f);
    }

    private GradientDrawable shape(int color, int radius, int stroke) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        if (stroke != Color.TRANSPARENT) d.setStroke(dp(1), stroke);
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
        t.setIncludeFontPadding(true);
        return t;
    }

    private LinearLayout.LayoutParams lp(int w, int h) {
        return new LinearLayout.LayoutParams(w, h);
    }

    private TextView actionTile(String icon, String title, String subtitle) {
        TextView t = text(icon + "   " + title + "\n       " + subtitle, 10, WHITE, true);
        t.setGravity(Gravity.CENTER_VERTICAL);
        t.setPadding(dp(13), dp(7), dp(8), dp(7));
        t.setBackground(shape(Color.argb(225, 17, 10, 27), 11,
                Color.rgb(113, 38, 139)));
        return t;
    }

    private void openInfo(String title, String message) {
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("CLOSE", null)
                .show();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        GooddayApplication app = (GooddayApplication) getApplication();
        appRuntime = app.getAppRuntime();

        if (appRuntime == null || !appRuntime.isInitialized()) {
            Toast.makeText(this, "GOODDAY runtime is unavailable",
                    Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        prefs = new AppPreferences(this);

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

        ImageView bg = new ImageView(this);
        bg.setImageResource(R.drawable.los_santos_bg);
        bg.setScaleType(ImageView.ScaleType.CENTER_CROP);
        screen.addView(bg, new FrameLayout.LayoutParams(-1, -1));

        View shade = new View(this);
        shade.setBackground(new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{
                        Color.argb(125, 5, 2, 13),
                        Color.argb(75, 12, 3, 20),
                        Color.argb(175, 5, 2, 13)
                }));
        screen.addView(shade, new FrameLayout.LayoutParams(-1, -1));

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(24), dp(12), dp(24), dp(10));
        screen.addView(page, new FrameLayout.LayoutParams(-1, -1));

        // TOP CONTENT
        LinearLayout main = new LinearLayout(this);
        main.setOrientation(LinearLayout.HORIZONTAL);
        main.setGravity(Gravity.CENTER_VERTICAL);
        page.addView(main, new LinearLayout.LayoutParams(-1, 0, 1f));

        // LEFT BRAND AREA
        LinearLayout left = new LinearLayout(this);
        left.setOrientation(LinearLayout.VERTICAL);
        left.setGravity(Gravity.CENTER_VERTICAL);
        left.setPadding(dp(8), dp(5), dp(20), dp(5));
        main.addView(left, new LinearLayout.LayoutParams(0, -1, 0.47f));

        ImageView logo = new ImageView(this);
        logo.setImageResource(R.drawable.gdrp_logo);
        logo.setScaleType(ImageView.ScaleType.FIT_START);
        LinearLayout.LayoutParams logoLp = lp(-1, dp(135));
        left.addView(logo, logoLp);

        TextView welcome = text("Welcome Back",  thirty(), WHITE, true);
        welcome.setTypeface(Typeface.create("sans-serif", Typeface.BOLD_ITALIC));
        LinearLayout.LayoutParams welcomeLp = lp(-1, -2);
        welcomeLp.topMargin = dp(12);
        left.addView(welcome, welcomeLp);

        TextView accent = text("YOUR STORY CONTINUES HERE", 10, PINK, true);
        accent.setLetterSpacing(0.16f);
        LinearLayout.LayoutParams accentLp = lp(-1, -2);
        accentLp.topMargin = dp(8);
        left.addView(accent, accentLp);

        TextView intro = text(
                "Masuk ke kota dan lanjutkan cerita karaktermu.",
                11, WHITE, false);
        intro.setMaxWidth(dp(310));
        LinearLayout.LayoutParams introLp = lp(-1, -2);
        introLp.topMargin = dp(8);
        left.addView(intro, introLp);

        View line = new View(this);
        line.setBackground(gradient(4));
        LinearLayout.LayoutParams lineLp = lp(dp(95), dp(3));
        lineLp.topMargin = dp(15);
        left.addView(line, lineLp);

        // RIGHT LOGIN PANEL
        LinearLayout right = new LinearLayout(this);
        right.setOrientation(LinearLayout.VERTICAL);
        right.setGravity(Gravity.CENTER);
        right.setPadding(dp(8), dp(4), dp(4), dp(4));
        main.addView(right, new LinearLayout.LayoutParams(0, -1, 0.53f));

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(19), dp(16), dp(19), dp(15));
        card.setBackground(shape(PANEL, 19, Color.rgb(139, 34, 177)));
        right.addView(card, lp(-1, -2));

        LinearLayout heading = new LinearLayout(this);
        heading.setGravity(Gravity.CENTER_VERTICAL);
        heading.setOrientation(LinearLayout.HORIZONTAL);
        card.addView(heading, lp(-1, -2));

        TextView person = text("●", 19, PURPLE, true);
        heading.addView(person);

        TextView loginTitle = text("  CHARACTER LOGIN", 12, WHITE, true);
        loginTitle.setLetterSpacing(0.13f);
        heading.addView(loginTitle);

        View headingLine = new View(this);
        headingLine.setBackgroundColor(Color.rgb(83, 42, 100));
        LinearLayout.LayoutParams headingLineLp =
                new LinearLayout.LayoutParams(0, dp(1), 1f);
        headingLineLp.leftMargin = dp(10);
        heading.addView(headingLine, headingLineLp);

        apiStatus = text("● CLIENT READY", 8, MUTED, true);
        apiStatus.setPadding(0, dp(9), 0, dp(4));
        card.addView(apiStatus);

        serverName = text("GOODDAY ROLEPLAY", 18, WHITE, true);
        card.addView(serverName);

        serverDescription = text(
                "LOS SANTOS  •  SAN ANDREAS", 9, MUTED, false);
        LinearLayout.LayoutParams descLp = lp(-1, -2);
        descLp.topMargin = dp(3);
        card.addView(serverDescription, descLp);

        View separator = new View(this);
        separator.setBackgroundColor(Color.rgb(73, 42, 88));
        LinearLayout.LayoutParams sepLp = lp(-1, dp(1));
        sepLp.topMargin = dp(13);
        sepLp.bottomMargin = dp(12);
        card.addView(separator, sepLp);

        TextView nameLabel = text("NAMA KARAKTER", 9, WHITE, true);
        nameLabel.setLetterSpacing(0.1f);
        card.addView(nameLabel);

        EditText nickname = new EditText(this);
        nickname.setSingleLine(true);
        nickname.setTextSize(12);
        nickname.setTextColor(WHITE);
        nickname.setHintTextColor(MUTED);
        nickname.setHint("Firstname_Lastname");
        nickname.setPadding(dp(13), 0, dp(13), 0);
        nickname.setBackground(shape(FIELD, 10, Color.rgb(91, 54, 110)));
        nickname.setText(prefs.getNickname());
        LinearLayout.LayoutParams nameInputLp = lp(-1, dp(42));
        nameInputLp.topMargin = dp(6);
        card.addView(nickname, nameInputLp);

        TextView passLabel = text("PASSWORD AKUN", 9, WHITE, true);
        passLabel.setLetterSpacing(0.1f);
        LinearLayout.LayoutParams passLabelLp = lp(-1, -2);
        passLabelLp.topMargin = dp(11);
        card.addView(passLabel, passLabelLp);

        EditText password = new EditText(this);
        password.setSingleLine(true);
        password.setTextSize(12);
        password.setTextColor(WHITE);
        password.setHintTextColor(MUTED);
        password.setHint("Masukkan password akun");
        password.setInputType(InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        password.setPadding(dp(13), 0, dp(13), 0);
        password.setBackground(shape(FIELD, 10, Color.rgb(91, 54, 110)));
        LinearLayout.LayoutParams passInputLp = lp(-1, dp(42));
        passInputLp.topMargin = dp(6);
        card.addView(password, passInputLp);

        TextView connect = text("»   CONNECT", 15, WHITE, true);
        connect.setGravity(Gravity.CENTER);
        connect.setLetterSpacing(0.08f);
        connect.setBackground(gradient(11));
        LinearLayout.LayoutParams connectLp = lp(-1, dp(48));
        connectLp.topMargin = dp(13);
        card.addView(connect, connectLp);

        TextView loginNote = text(
                "Login akun game GOODDAY ROLEPLAY", 9, MUTED, false);
        loginNote.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams noteLp = lp(-1, -2);
        noteLp.topMargin = dp(9);
        card.addView(loginNote, noteLp);

        connect.setOnClickListener(v -> {
            String playerName = nickname.getText().toString().trim();
            String pass = password.getText().toString();

            if (!playerName.matches("[A-Za-z0-9_]{3,24}")) {
                nickname.setError("Nama karakter 3–24 karakter");
                nickname.requestFocus();
                return;
            }
            if (pass.trim().isEmpty()) {
                password.setError("Masukkan password akun");
                password.requestFocus();
                return;
            }

            prefs.saveNickname(playerName);
            openInfo("MULTIPLAYER NOT CONNECTED",
                    "Nama karakter berhasil disimpan.\n\n"
                    + "Login multiplayer belum tersedia karena "
                    + "autentikasi server dan integrasi SA-MP "
                    + "belum dipasang.\n\n"
                    + "Password tidak disimpan atau dikirim.");
            password.setText("");
        });

        // BOTTOM ACTION TILES
        LinearLayout bottom = new LinearLayout(this);
        bottom.setOrientation(LinearLayout.HORIZONTAL);
        bottom.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams bottomLp = lp(-1, dp(66));
        bottomLp.topMargin = dp(8);
        page.addView(bottom, bottomLp);

        TextView download = actionTile("⇩", "DOWNLOAD", "Update & Client Files");
        TextView store = actionTile("🛒", "STORE", "Donasi & Benefit");
        TextView settings = actionTile("⚙", "SETTINGS", "Pengaturan Client");

        LinearLayout.LayoutParams tile1 =
                new LinearLayout.LayoutParams(0, -1, 1f);
        tile1.rightMargin = dp(7);
        bottom.addView(download, tile1);

        LinearLayout.LayoutParams tile2 =
                new LinearLayout.LayoutParams(0, -1, 1f);
        tile2.rightMargin = dp(7);
        bottom.addView(store, tile2);

        bottom.addView(settings,
                new LinearLayout.LayoutParams(0, -1, 1f));

        download.setOnClickListener(v -> openInfo("DOWNLOAD",
                "GOODDAY CLIENT FILES\n\n"
                + "Halaman download update dan file tambahan "
                + "akan tersedia setelah server file resmi disiapkan."));

        store.setOnClickListener(v -> openInfo("GOODDAY STORE",
                "DONATION STORE\n\n"
                + "VIP, kendaraan, skin, dan benefit donasi "
                + "akan ditampilkan setelah katalog dan sistem "
                + "pembayaran resmi tersedia."));

        settings.setOnClickListener(v -> showSettings());

        // FOOTER
        LinearLayout footer = new LinearLayout(this);
        footer.setGravity(Gravity.CENTER_VERTICAL);
        footer.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams footerLp = lp(-1, dp(27));
        footerLp.topMargin = dp(5);
        page.addView(footer, footerLp);

        TextView discord = text("◉  JOIN OUR DISCORD", 9, PINK, true);
        footer.addView(discord,
                new LinearLayout.LayoutParams(0, -2, 1f));
        discord.setOnClickListener(v -> openDiscord());

        TextView slogan = text(
                "GOODDAY ROLEPLAY  •  YOUR STORY STARTS HERE",
                8, MUTED, true);
        slogan.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        footer.addView(slogan,
                new LinearLayout.LayoutParams(0, -2, 1.5f));

        setContentView(screen);
        loadApiConfig();
    }

    private int thirty() {
        return 30;
    }

    private void showSettings() {
        String[] graphics = {"Low", "Medium", "High"};
        String current = prefs.getGraphics();
        int selected = 1;
        for (int i = 0; i < graphics.length; i++) {
            if (graphics[i].equalsIgnoreCase(current)) selected = i;
        }

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(dp(20), dp(10), dp(20), dp(5));

        TextView label = text("GRAPHICS QUALITY", 10, WHITE, true);
        layout.addView(label);

        Spinner spinner = new Spinner(this);
        spinner.setAdapter(new ArrayAdapter<String>(this,
                android.R.layout.simple_spinner_dropdown_item, graphics));
        spinner.setSelection(selected);
        layout.addView(spinner);

        new AlertDialog.Builder(this)
                .setTitle("CLIENT SETTINGS")
                .setView(layout)
                .setPositiveButton("SAVE", (d, w) -> {
                    prefs.saveGraphics(
                            spinner.getSelectedItem().toString().toLowerCase());
                    Toast.makeText(this, "Settings saved",
                            Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("CANCEL", null)
                .show();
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

    private void loadApiConfig() {
        if (!ApiConfig.isConfigured()) {
            apiStatus.setText("● API NOT CONFIGURED");
            return;
        }

        apiStatus.setText("● CONNECTING TO API");
        appRuntime.getClientConfigManager().fetch(
                new ClientConfigManager.ConfigCallback() {
            @Override
            public void onSuccess(ClientConfigManager.ClientConfig config) {
                if (isFinishing() || isDestroyed()) return;
                serverName.setText(config.appName);
                if (config.maintenanceMode) {
                    apiStatus.setText("● MAINTENANCE");
                    serverDescription.setText(
                            config.maintenanceMessage.isEmpty()
                            ? "Server maintenance"
                            : config.maintenanceMessage);
                } else {
                    apiStatus.setText("● API ONLINE");
                    serverDescription.setText(
                            "LOS SANTOS  •  SAN ANDREAS");
                }
            }

            @Override
            public void onError(String error) {
                if (isFinishing() || isDestroyed()) return;
                apiStatus.setText("● API OFFLINE");
                android.util.Log.w("GOODDAY_API",
                        error != null ? error : "Unknown API error");
            }
        });
    }
}
