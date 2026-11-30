package com.goodday.client;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.*;
import android.net.Uri;

public class MainActivity extends Activity {

    final int WHITE = Color.WHITE;
    final int PINK = Color.rgb(255, 35, 145);
    final int MUTED = Color.rgb(190, 185, 200);
    final int DARK = Color.rgb(18, 14, 25);

    int dp(float value) {
        return (int)(value * getResources().getDisplayMetrics().density);
    }

    GradientDrawable panel(int color, int radius, int stroke) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        if (stroke > 0) d.setStroke(dp(1), PINK);
        return d;
    }

    TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    TextView button(String value, int color, boolean outline) {
        TextView b = text(value, 12, WHITE, true);
        b.setGravity(Gravity.CENTER);
        b.setPadding(dp(12), dp(13), dp(12), dp(13));
        b.setBackground(panel(color, 10, outline ? 1 : 0));
        return b;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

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

        ImageView bg = new ImageView(this);
        bg.setImageResource(R.drawable.los_santos_bg);
        bg.setScaleType(ImageView.ScaleType.CENTER_CROP);
        screen.addView(bg, new FrameLayout.LayoutParams(-1, -1));

        View shade = new View(this);
        shade.setBackgroundColor(Color.argb(155, 5, 3, 12));
        screen.addView(shade, new FrameLayout.LayoutParams(-1, -1));

        LinearLayout main = new LinearLayout(this);
        main.setOrientation(LinearLayout.HORIZONTAL);
        main.setGravity(Gravity.CENTER_VERTICAL);
        main.setPadding(dp(28), dp(15), dp(28), dp(15));

        screen.addView(main, new FrameLayout.LayoutParams(-1, -1));

        // LEFT SIDE - BRANDING

        LinearLayout left = new LinearLayout(this);
        left.setOrientation(LinearLayout.VERTICAL);
        left.setGravity(Gravity.CENTER);
        left.setPadding(dp(8), dp(5), dp(18), dp(5));

        main.addView(left, new LinearLayout.LayoutParams(
            0, -1, 0.43f
        ));

        TextView brand = text("GOODDAY ROLEPLAY", 12, PINK, true);
        brand.setGravity(Gravity.CENTER);
        left.addView(brand);

        ImageView logo = new ImageView(this);
        logo.setImageResource(R.drawable.gdrp_logo);
        logo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        logo.setAdjustViewBounds(true);

        LinearLayout.LayoutParams logoParams =
            new LinearLayout.LayoutParams(-1, dp(145));
        logoParams.topMargin = dp(8);
        left.addView(logo, logoParams);

        TextView edition = text(
            "SAN ANDREAS MULTIPLAYER",
            10, WHITE, true
        );
        edition.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams editionParams =
            new LinearLayout.LayoutParams(-1, -2);
        editionParams.topMargin = dp(5);
        left.addView(edition, editionParams);

        TextView motto = text(
            "TOGETHER WE GROW STRONGER",
            9, PINK, true
        );
        motto.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams mottoParams =
            new LinearLayout.LayoutParams(-1, -2);
        mottoParams.topMargin = dp(17);
        left.addView(motto, mottoParams);

        // RIGHT SIDE - SERVER PANEL

        LinearLayout right = new LinearLayout(this);
        right.setOrientation(LinearLayout.VERTICAL);
        right.setGravity(Gravity.CENTER_VERTICAL);
        right.setPadding(dp(12), dp(5), dp(5), dp(5));

        main.addView(right, new LinearLayout.LayoutParams(
            0, -1, 0.57f
        ));

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(19), dp(15), dp(19), dp(15));
        card.setBackground(panel(Color.argb(225, 15, 12, 23), 15, 1));

        right.addView(card, new LinearLayout.LayoutParams(-1, -2));

        TextView section = text(
            "SERVER INFORMATION", 10, PINK, true
        );
        card.addView(section);

        TextView server = text(
            "GOODDAY ROLEPLAY", 20, WHITE, true
        );
        LinearLayout.LayoutParams serverParams =
            new LinearLayout.LayoutParams(-1, -2);
        serverParams.topMargin = dp(8);
        card.addView(server, serverParams);

        TextView address = text(
            "SERVER ADDRESS  •  NOT CONFIGURED",
            10, MUTED, false
        );
        LinearLayout.LayoutParams addressParams =
            new LinearLayout.LayoutParams(-1, -2);
        addressParams.topMargin = dp(5);
        card.addView(address, addressParams);

        TextView nickTitle = text(
            "PLAYER NICKNAME", 10, WHITE, true
        );
        LinearLayout.LayoutParams nickTitleParams =
            new LinearLayout.LayoutParams(-1, -2);
        nickTitleParams.topMargin = dp(15);
        card.addView(nickTitle, nickTitleParams);

        EditText nickname = new EditText(this);
        nickname.setSingleLine(true);
        nickname.setTextSize(13);
        nickname.setTextColor(WHITE);
        nickname.setHintTextColor(MUTED);
        nickname.setHint("Enter_Your_Name");
        nickname.setPadding(dp(13), dp(9), dp(13), dp(9));
        nickname.setBackground(panel(Color.rgb(32, 26, 39), 8, 0));

        SharedPreferences prefs =
            getSharedPreferences("goodday_settings", MODE_PRIVATE);

        nickname.setText(prefs.getString("nickname", ""));

        LinearLayout.LayoutParams inputParams =
            new LinearLayout.LayoutParams(-1, dp(43));
        inputParams.topMargin = dp(7);
        card.addView(nickname, inputParams);

        TextView connect = button(PINK == 0 ? "" :
            "CONNECT TO SERVER", PINK, false);

        LinearLayout.LayoutParams connectParams =
            new LinearLayout.LayoutParams(-1, -2);
        connectParams.topMargin = dp(12);
        card.addView(connect, connectParams);

        connect.setOnClickListener(v -> {
            String name = nickname.getText().toString().trim();

            if (name.isEmpty()) {
                nickname.setError("Enter your nickname");
                nickname.requestFocus();
                return;
            }

            prefs.edit().putString("nickname", name).apply();

            new AlertDialog.Builder(this)
                .setTitle("GOODDAY ROLEPLAY")
                .setMessage("Nickname saved: " + name
                    + "\n\nSA-MP multiplayer client is not integrated yet.")
                .setPositiveButton("OK", null)
                .show();
        });

        LinearLayout bottom = new LinearLayout(this);
        bottom.setOrientation(LinearLayout.HORIZONTAL);

        LinearLayout.LayoutParams bottomParams =
            new LinearLayout.LayoutParams(-1, -2);
        bottomParams.topMargin = dp(10);
        right.addView(bottom, bottomParams);

        TextView discord = button(
            "DISCORD COMMUNITY", Color.rgb(45, 35, 55), true
        );

        bottom.addView(discord, new LinearLayout.LayoutParams(
            0, -2, 1
        ));

        TextView settings = button(
            "SETTINGS", Color.rgb(45, 35, 55), true
        );

        LinearLayout.LayoutParams settingsParams =
            new LinearLayout.LayoutParams(0, -2, 0.65f);
        settingsParams.leftMargin = dp(8);
        bottom.addView(settings, settingsParams);

        discord.setOnClickListener(v -> {
            try {
                startActivity(new Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://discord.gg/W2zBQ7CUJ")
                ));
            } catch (Exception e) {
                Toast.makeText(this,
                    "Unable to open Discord",
                    Toast.LENGTH_SHORT).show();
            }
        });

        settings.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                .setTitle("CLIENT SETTINGS")
                .setMessage("GOODDAY CLIENT\nVersion 1.0\n\nLandscape Mode: ON")
                .setPositiveButton("CLOSE", null)
                .show();
        });

        TextView footer = text(
            "GOODDAY ROLEPLAY  •  YOUR CITY, YOUR STORY",
            9, MUTED, false
        );
        footer.setGravity(Gravity.CENTER);

        LinearLayout.LayoutParams footerParams =
            new LinearLayout.LayoutParams(-1, -2);
        footerParams.topMargin = dp(12);
        right.addView(footer, footerParams);

        setContentView(screen);
    }
}
