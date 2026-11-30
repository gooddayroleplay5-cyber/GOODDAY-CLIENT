package com.goodday.client;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import android.net.Uri;

public class MainActivity extends Activity {

    int white = Color.WHITE;
    int pink = Color.rgb(255, 45, 145);
    int muted = Color.rgb(195, 190, 202);
    int panel = Color.argb(225, 17, 15, 24);

    int dp(float value) {
        return (int)(value * getResources().getDisplayMetrics().density);
    }

    GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    TextView makeText(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(null, Typeface.BOLD);
        return t;
    }

    TextView makeButton(String value, int color) {
        TextView b = makeText(value, 14, white, true);
        b.setGravity(Gravity.CENTER);
        b.setPadding(dp(12), dp(16), dp(12), dp(16));
        b.setBackground(shape(color, 12));
        return b;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(Color.rgb(12, 8, 16));
        getWindow().setNavigationBarColor(Color.rgb(12, 8, 16));

        FrameLayout frame = new FrameLayout(this);

        ImageView background = new ImageView(this);
        background.setImageResource(R.drawable.los_santos_bg);
        background.setScaleType(ImageView.ScaleType.CENTER_CROP);
        frame.addView(background, new FrameLayout.LayoutParams(-1, -1));

        View shade = new View(this);
        shade.setBackgroundColor(Color.argb(155, 5, 3, 10));
        frame.addView(shade, new FrameLayout.LayoutParams(-1, -1));

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(dp(22), dp(25), dp(22), dp(28));

        scroll.addView(root);
        frame.addView(scroll);
        setContentView(frame);

        TextView top = makeText("GOODDAY ROLEPLAY", 11, pink, true);
        top.setGravity(Gravity.CENTER);
        root.addView(top);

        ImageView logo = new ImageView(this);
        logo.setImageResource(R.drawable.gdrp_logo);
        logo.setAdjustViewBounds(true);
        logo.setScaleType(ImageView.ScaleType.FIT_CENTER);

        LinearLayout.LayoutParams logoParams =
            new LinearLayout.LayoutParams(dp(235), dp(165));
        logoParams.topMargin = dp(8);
        root.addView(logo, logoParams);

        TextView edition = makeText(
            "SAN ANDREAS MULTIPLAYER",
            11, white, true
        );
        edition.setGravity(Gravity.CENTER);

        LinearLayout.LayoutParams ep =
            new LinearLayout.LayoutParams(-1, -2);
        ep.topMargin = dp(5);
        root.addView(edition, ep);

        TextView welcome = makeText(
            "YOUR CITY. YOUR STORY.",
            23, white, true
        );
        welcome.setGravity(Gravity.CENTER);

        LinearLayout.LayoutParams wp =
            new LinearLayout.LayoutParams(-1, -2);
        wp.topMargin = dp(27);
        root.addView(welcome, wp);

        TextView subtitle = makeText(
            "Welcome to the world of GOODDAY ROLEPLAY",
            12, muted, false
        );
        subtitle.setGravity(Gravity.CENTER);

        LinearLayout.LayoutParams subp =
            new LinearLayout.LayoutParams(-1, -2);
        subp.topMargin = dp(7);
        root.addView(subtitle, subp);

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(17), dp(17), dp(17), dp(17));
        card.setBackground(shape(panel, 16));

        LinearLayout.LayoutParams cardParams =
            new LinearLayout.LayoutParams(-1, -2);
        cardParams.topMargin = dp(27);
        root.addView(card, cardParams);

        TextView serverLabel = makeText(
            "SERVER INFORMATION", 11, pink, true
        );
        card.addView(serverLabel);

        TextView serverName = makeText(
            "GOODDAY ROLEPLAY", 19, white, true
        );

        LinearLayout.LayoutParams nameParams =
            new LinearLayout.LayoutParams(-1, -2);
        nameParams.topMargin = dp(12);
        card.addView(serverName, nameParams);

        TextView serverStatus = makeText(
            "SERVER ADDRESS: NOT CONFIGURED",
            11, muted, false
        );

        LinearLayout.LayoutParams statusParams =
            new LinearLayout.LayoutParams(-1, -2);
        statusParams.topMargin = dp(8);
        card.addView(serverStatus, statusParams);

        TextView nickLabel = makeText(
            "PLAYER NICKNAME", 11, white, true
        );

        LinearLayout.LayoutParams nickLabelParams =
            new LinearLayout.LayoutParams(-1, -2);
        nickLabelParams.topMargin = dp(24);
        root.addView(nickLabel, nickLabelParams);

        EditText nickname = new EditText(this);
        nickname.setSingleLine(true);
        nickname.setTextSize(14);
        nickname.setTextColor(white);
        nickname.setHintTextColor(muted);
        nickname.setHint("Enter_Your_Name");
        nickname.setPadding(dp(14), dp(12), dp(14), dp(12));
        nickname.setBackground(shape(panel, 11));

        SharedPreferences prefs =
            getSharedPreferences("goodday_settings", MODE_PRIVATE);

        nickname.setText(prefs.getString("nickname", ""));

        LinearLayout.LayoutParams inputParams =
            new LinearLayout.LayoutParams(-1, -2);
        inputParams.topMargin = dp(9);
        root.addView(nickname, inputParams);

        TextView connect = makeButton(
            "CONNECT TO SERVER", pink
        );

        LinearLayout.LayoutParams connectParams =
            new LinearLayout.LayoutParams(-1, -2);
        connectParams.topMargin = dp(19);
        root.addView(connect, connectParams);

        connect.setOnClickListener(v -> {
            String name = nickname.getText().toString().trim();

            if (name.isEmpty()) {
                nickname.setError("Nickname wajib diisi");
                nickname.requestFocus();
                return;
            }

            prefs.edit().putString("nickname", name).apply();

            Toast.makeText(
                this,
                "Nickname saved. SA-MP game client belum terintegrasi.",
                Toast.LENGTH_LONG
            ).show();
        });

        TextView discord = makeButton(
            "DISCORD COMMUNITY", Color.rgb(38, 30, 46)
        );

        LinearLayout.LayoutParams discordParams =
            new LinearLayout.LayoutParams(-1, -2);
        discordParams.topMargin = dp(11);
        root.addView(discord, discordParams);

        discord.setOnClickListener(v -> {
            try {
                Intent intent = new Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://discord.gg/W2zBQ7CUJ")
                );
                startActivity(intent);
            } catch (Exception e) {
                Toast.makeText(this, "Discord tidak dapat dibuka", Toast.LENGTH_SHORT).show();
            }
        });

        TextView settings = makeText(
            "SETTINGS  •  CLIENT VERSION 1.0",
            11, muted, true
        );
        settings.setGravity(Gravity.CENTER);

        LinearLayout.LayoutParams settingsParams =
            new LinearLayout.LayoutParams(-1, -2);
        settingsParams.topMargin = dp(23);
        root.addView(settings, settingsParams);

        TextView footer = makeText(
            "TOGETHER WE GROW STRONGER",
            10, pink, true
        );
        footer.setGravity(Gravity.CENTER);

        LinearLayout.LayoutParams footerParams =
            new LinearLayout.LayoutParams(-1, -2);
        footerParams.topMargin = dp(12);
        root.addView(footer, footerParams);
    }
}
