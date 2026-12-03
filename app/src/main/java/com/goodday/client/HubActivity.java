
package com.goodday.client;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.*;

import com.goodday.client.data.AppPreferences;

import java.util.ArrayDeque;
import java.util.Deque;

public class HubActivity extends Activity {

    private final int BG = Color.rgb(10, 9, 15);
    private final int PANEL = Color.rgb(19, 17, 27);
    private final int PANEL2 = Color.rgb(27, 23, 37);
    private final int WHITE = Color.rgb(246, 243, 250);
    private final int MUTED = Color.rgb(157, 148, 171);
    private final int ACCENT = Color.rgb(208, 48, 169);
    private final int PURPLE = Color.rgb(120, 58, 205);

    private LinearLayout root, sidebar, content, navItems;
    private AppPreferences prefs;
    private String currentPage = "HOME";
    private final Deque<String> pageHistory = new ArrayDeque<>();

    private int dp(float n) {
        return (int) (n * getResources().getDisplayMetrics().density + .5f);
    }

    private GradientDrawable bg(int color, int radius, int stroke) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        if (stroke != 0) d.setStroke(dp(1), stroke);
        return d;
    }

    private GradientDrawable accentBg(int radius) {
        GradientDrawable d = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{PURPLE, ACCENT});
        d.setCornerRadius(dp(radius));
        return d;
    }

    private TextView txt(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    private LinearLayout vertical() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    private LinearLayout horizontal() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }

    private LinearLayout.LayoutParams lp(int w, int h) {
        return new LinearLayout.LayoutParams(w, h);
    }

    private void addSpace(LinearLayout parent, int height) {
        parent.addView(new View(this), lp(1, dp(height)));
    }

    private void addLabel(LinearLayout parent, String value) {
        TextView t = txt(value, 9, MUTED, true);
        t.setLetterSpacing(.13f);
        LinearLayout.LayoutParams p = lp(-1, -2);
        p.topMargin = dp(15);
        p.bottomMargin = dp(7);
        parent.addView(t, p);
    }

    private void addCard(LinearLayout parent, String title,
                         String description, String tag) {
        LinearLayout card = vertical();
        card.setPadding(dp(15), dp(13), dp(15), dp(13));
        card.setBackground(bg(PANEL2, 13, Color.rgb(51, 39, 65)));

        card.addView(txt(title, 14, WHITE, true));

        TextView desc = txt(description, 10, MUTED, false);
        LinearLayout.LayoutParams d = lp(-1, -2);
        d.topMargin = dp(5);
        card.addView(desc, d);

        if (tag != null && !tag.isEmpty()) {
            TextView status = txt(tag, 8, ACCENT, true);
            LinearLayout.LayoutParams s = lp(-1, -2);
            s.topMargin = dp(9);
            card.addView(status, s);
        }

        LinearLayout.LayoutParams p = lp(-1, -2);
        p.bottomMargin = dp(9);
        parent.addView(card, p);
    }

    private TextView button(String value) {
        TextView b = txt(value, 10, WHITE, true);
        b.setGravity(Gravity.CENTER);
        b.setPadding(dp(12), dp(11), dp(12), dp(11));
        b.setBackground(accentBg(10));
        return b;
    }

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);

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

        buildLayout();

        String target = getIntent().getStringExtra("page");
        showPage(target == null ? "HOME" : target);
    }

    private void buildLayout() {
        root = vertical();
        root.setBackgroundColor(BG);

        LinearLayout header = horizontal();
        header.setPadding(dp(14), dp(8), dp(20), dp(8));
        header.setBackgroundColor(Color.rgb(14, 12, 20));
        root.addView(header, lp(-1, dp(58)));

        TextView back = txt("‹", 32, WHITE, false);
        back.setGravity(Gravity.CENTER);
        header.addView(back, lp(dp(42), -1));
        back.setOnClickListener(v -> handleBack());

        LinearLayout brand = vertical();
        header.addView(brand, new LinearLayout.LayoutParams(0, -2, 1));

        TextView logo = txt("GOODDAY ROLEPLAY", 15, WHITE, true);
        logo.setLetterSpacing(.08f);
        brand.addView(logo);

        brand.addView(txt("PREMIUM CLIENT EXPERIENCE", 8, ACCENT, true));

        TextView version = txt("CLIENT  •  VERSION 1.0", 8, MUTED, true);
        header.addView(version);

        View line = new View(this);
        line.setBackgroundColor(Color.rgb(49, 38, 59));
        root.addView(line, lp(-1, dp(1)));

        LinearLayout body = horizontal();
        root.addView(body, new LinearLayout.LayoutParams(-1, 0, 1));

        sidebar = vertical();
        sidebar.setPadding(dp(10), dp(13), dp(10), dp(10));
        sidebar.setBackgroundColor(Color.rgb(14, 12, 20));
        body.addView(sidebar, lp(dp(145), -1));

        TextView menuTitle = txt("MAIN MENU", 8, MUTED, true);
        menuTitle.setPadding(dp(7), dp(4), 0, dp(12));
        sidebar.addView(menuTitle);

        navItems = vertical();
        sidebar.addView(navItems, lp(-1, -2));

        View sideSpace = new View(this);
        sidebar.addView(sideSpace, new LinearLayout.LayoutParams(1, 0, 1));

        TextView discord = txt("◉  DISCORD", 9, ACCENT, true);
        discord.setPadding(dp(7), dp(12), 0, dp(8));
        sidebar.addView(discord);
        discord.setOnClickListener(v -> openDiscord());

        FrameLayout contentHost = new FrameLayout(this);
        contentHost.setBackgroundColor(BG);
        body.addView(contentHost, new LinearLayout.LayoutParams(0, -1, 1));

        ImageView watermark = new ImageView(this);
        watermark.setImageResource(R.drawable.gdrp_logo);
        watermark.setScaleType(ImageView.ScaleType.FIT_CENTER);
        watermark.setAlpha(0.055f);

        FrameLayout.LayoutParams wp = new FrameLayout.LayoutParams(
                dp(260), dp(260), Gravity.CENTER);
        contentHost.addView(watermark, wp);

        content = vertical();
        content.setPadding(dp(19), dp(16), dp(19), dp(12));

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setClipToPadding(false);
        scroll.addView(content);

        contentHost.addView(scroll, new FrameLayout.LayoutParams(-1, -1));

        TextView footer = txt(
                "GOODDAY ROLEPLAY  •  YOUR CITY. YOUR STORY.",
                8, MUTED, true);
        footer.setGravity(Gravity.CENTER);
        footer.setBackgroundColor(Color.rgb(14, 12, 20));
        root.addView(footer, lp(-1, dp(25)));

        setContentView(root);
    }

    private void navigateTo(String page) {
        if (page == null || page.equals(currentPage)) return;

        pageHistory.push(currentPage);
        showPage(page);
    }

    private void handleBack() {
        if (!pageHistory.isEmpty()) {
            showPage(pageHistory.pop());
        } else if (!"HOME".equals(currentPage)) {
            showPage("HOME");
        } else {
            confirmExit();
        }
    }

    private void confirmExit() {
        new AlertDialog.Builder(this)
                .setTitle("Exit GOODDAY CLIENT?")
                .setMessage("Are you sure you want to leave the client?")
                .setNegativeButton("CANCEL", (dialog, which) -> dialog.dismiss())
                .setPositiveButton("EXIT", (dialog, which) -> finish())
                .show();
    }

    private void showPage(String page) {
        String[] names = {
                "HOME", "PROFILE", "INVENTORY",
                "STORE", "DOWNLOADS", "SETTINGS"
        };

        boolean valid = false;
        for (String name : names) {
            if (name.equals(page)) valid = true;
        }
        if (!valid) page = "HOME";

        currentPage = page;
        content.removeAllViews();
        navItems.removeAllViews();

        String[] icons = {"⌂", "◎", "▦", "◇", "↓", "⚙"};

        for (int i = 0; i < names.length; i++) {
            final String selected = names[i];
            boolean active = selected.equals(page);

            TextView item = txt(
                    icons[i] + "   " + selected,
                    10,
                    active ? WHITE : MUTED,
                    true);

            item.setPadding(dp(9), dp(12), dp(5), dp(12));
            item.setBackground(active
                    ? accentBg(8)
                    : bg(Color.TRANSPARENT, 8, 0));

            LinearLayout.LayoutParams p = lp(-1, -2);
            p.bottomMargin = dp(3);
            navItems.addView(item, p);

            item.setOnClickListener(v -> navigateTo(selected));
        }

        switch (page) {
            case "HOME":
                pageHome();
                break;
            case "PROFILE":
                pageProfile();
                break;
            case "INVENTORY":
                pageInventory();
                break;
            case "STORE":
                pageStore();
                break;
            case "DOWNLOADS":
                pageDownloads();
                break;
            case "SETTINGS":
                pageSettings();
                break;
        }
    }

    private void pageTitle(String title, String subtitle) {
        TextView t = txt(title, 23, WHITE, true);
        content.addView(t);

        TextView s = txt(subtitle, 10, MUTED, false);
        LinearLayout.LayoutParams p = lp(-1, -2);
        p.topMargin = dp(4);
        p.bottomMargin = dp(17);
        content.addView(s, p);
    }

    private void pageHome() {
        pageTitle("Welcome to GOODDAY",
                "Your next roleplay chapter starts here.");

        LinearLayout hero = vertical();
        hero.setPadding(dp(22), dp(20), dp(22), dp(20));
        hero.setBackground(accentBg(16));
        content.addView(hero, lp(-1, -2));

        hero.addView(txt("GOODDAY ROLEPLAY", 21, WHITE, true));
        addSpace(hero, 7);
        hero.addView(txt("LOS SANTOS  •  SAN ANDREAS",
                9, Color.WHITE, true));
        addSpace(hero, 15);
        hero.addView(txt("A world built around your story.",
                12, Color.WHITE, false));
        addSpace(hero, 14);

        TextView status = txt(
                "MULTIPLAYER NOT CONNECTED", 9, Color.WHITE, true);
        status.setPadding(dp(10), dp(8), dp(10), dp(8));
        status.setBackground(bg(Color.argb(50, 0, 0, 0), 8, 0));
        hero.addView(status, lp(-2, -2));

        addLabel(content, "EXPLORE YOUR CLIENT");

        LinearLayout row = horizontal();
        content.addView(row, lp(-1, -2));

        String[] titles = {"PROFILE", "INVENTORY", "STORE"};
        String[] descriptions = {
                "Character overview",
                "Your item collection",
                "VIP and benefits"
        };

        for (int i = 0; i < titles.length; i++) {
            final String target = titles[i];

            LinearLayout card = vertical();
            card.setPadding(dp(11), dp(13), dp(7), dp(13));
            card.setBackground(bg(PANEL2, 11,
                    Color.rgb(54, 42, 66)));

            card.addView(txt(titles[i], 10, WHITE, true));

            TextView desc = txt(descriptions[i], 8, MUTED, false);
            LinearLayout.LayoutParams d = lp(-1, -2);
            d.topMargin = dp(6);
            card.addView(desc, d);

            LinearLayout.LayoutParams p =
                    new LinearLayout.LayoutParams(0, -2, 1);
            if (i != 2) p.rightMargin = dp(7);

            row.addView(card, p);
            card.setOnClickListener(v -> navigateTo(target));
        }

        addLabel(content, "CLIENT STATUS");

        addCard(content, "Application ready",
                "GOODDAY CLIENT interface is running.",
                "● LOCAL CLIENT");

        addCard(content, "Game connection",
                "SA-MP multiplayer integration is not enabled yet.",
                "● NOT CONNECTED");
    }

    private void pageProfile() {
        pageTitle("Character Profile",
                "Your character information.");

        String nickname = prefs.getNickname();
        if (nickname == null || nickname.trim().isEmpty()) {
            nickname = "Guest_Player";
        }

        LinearLayout card = vertical();
        card.setPadding(dp(20), dp(18), dp(20), dp(18));
        card.setBackground(bg(PANEL2, 15,
                Color.rgb(65, 43, 83)));
        content.addView(card, lp(-1, -2));

        card.addView(txt("CHARACTER", 8, ACCENT, true));
        addSpace(card, 8);
        card.addView(txt(nickname, 23, WHITE, true));
        addSpace(card, 5);
        card.addView(txt("GOODDAY ROLEPLAY MEMBER",
                9, MUTED, true));

        addLabel(content, "CHARACTER OVERVIEW");

        addCard(content, "Level  1",
                "Preview value • server data unavailable.", "");

        addCard(content, "Cash  $0",
                "Preview value • server data unavailable.", "");

        addCard(content, "Occupation  Unemployed",
                "Your job will appear after game integration.", "");

        addCard(content, "Faction  None",
                "Faction information is not connected.", "");
    }

    private void pageInventory() {
        pageTitle("Inventory",
                "Character items and equipment.");

        addCard(content, "INVENTORY PREVIEW",
                "Your game inventory will appear here after server integration.",
                "● GAME DATA NOT CONNECTED");

        addLabel(content, "ITEM SLOTS");

        LinearLayout grid = vertical();
        content.addView(grid, lp(-1, -2));

        for (int r = 0; r < 3; r++) {
            LinearLayout row = horizontal();
            LinearLayout.LayoutParams rp = lp(-1, dp(62));
            rp.bottomMargin = dp(7);
            grid.addView(row, rp);

            for (int c = 0; c < 5; c++) {
                TextView slot = txt("＋", 17, MUTED, false);
                slot.setGravity(Gravity.CENTER);
                slot.setBackground(bg(PANEL2, 9,
                        Color.rgb(53, 44, 65)));

                LinearLayout.LayoutParams sp =
                        new LinearLayout.LayoutParams(0, -1, 1);

                if (c < 4) sp.rightMargin = dp(7);
                row.addView(slot, sp);
            }
        }

        addSpace(content, 6);
        content.addView(txt("15 empty preview slots", 9, MUTED, false));
    }

    private void pageStore() {
        pageTitle("GOODDAY Store",
                "Discover items and character benefits.");

        addCard(content, "VIP MEMBERSHIP",
                "Exclusive membership benefits and perks.",
                "COMING SOON  •  PURCHASE DISABLED");

        addCard(content, "VEHICLE COLLECTION",
                "Vehicle benefits for your roleplay character.",
                "COMING SOON  •  PURCHASE DISABLED");

        addCard(content, "CHARACTER SKINS",
                "Customize your character appearance.",
                "COMING SOON  •  PURCHASE DISABLED");

        addCard(content, "DONATION BENEFITS",
                "Support GOODDAY ROLEPLAY development.",
                "OFFICIAL PAYMENT SYSTEM NOT AVAILABLE");

        TextView note = txt(
                "No payment is processed in this preview. "
                        + "Official catalog and payment integration are not ready.",
                9, MUTED, false);
        content.addView(note);
    }

    private void pageDownloads() {
        pageTitle("Download Center",
                "Client files, resources and updates.");

        addCard(content, "GOODDAY CLIENT",
                "Installed application • Version 1.0",
                "● CURRENT LOCAL BUILD");

        addCard(content, "CLIENT UPDATE",
                "Automatic update service is not enabled.",
                "● UPDATE SYSTEM DISABLED");

        addCard(content, "GAME FILES",
                "Additional game assets will be listed here when available.",
                "● CONTENT MANAGER DISABLED");

        addCard(content, "DOWNLOAD STATUS",
                "No files are currently available for download.",
                "WAITING FOR OFFICIAL FILE SERVER");

        TextView note = txt(
                "Download Center is currently an interface preview. "
                        + "No file is downloaded from this page.",
                9, MUTED, false);
        content.addView(note);
    }

    private void pageSettings() {
        pageTitle("Client Settings",
                "Customize your local application preferences.");

        addLabel(content, "GRAPHICS QUALITY");

        Spinner graphics = new Spinner(this);
        String[] qualities = {"Low", "Medium", "High"};

        graphics.setAdapter(new ArrayAdapter<String>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                qualities));

        String currentGraphics = prefs.getGraphics();
        int graphicsIndex = 1;

        for (int i = 0; i < qualities.length; i++) {
            if (qualities[i].equalsIgnoreCase(currentGraphics)) {
                graphicsIndex = i;
            }
        }

        graphics.setSelection(graphicsIndex);
        graphics.setBackground(bg(PANEL2, 8,
                Color.rgb(70, 54, 85)));
        content.addView(graphics, lp(-1, dp(45)));

        addLabel(content, "LANGUAGE");

        Spinner language = new Spinner(this);
        String[] languages = {"Indonesia", "English"};

        language.setAdapter(new ArrayAdapter<String>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                languages));

        language.setSelection(
                "en".equalsIgnoreCase(prefs.getLanguage()) ? 1 : 0);

        language.setBackground(bg(PANEL2, 8,
                Color.rgb(70, 54, 85)));
        content.addView(language, lp(-1, dp(45)));

        android.content.SharedPreferences local =
                getSharedPreferences(
                        "goodday_ui_preferences", MODE_PRIVATE);

        addLabel(content, "CLIENT PREFERENCES");

        CheckBox audio = new CheckBox(this);
        audio.setText("Audio preference enabled");
        audio.setTextColor(WHITE);
        audio.setTextSize(10);
        audio.setButtonTintList(
                android.content.res.ColorStateList.valueOf(ACCENT));
        audio.setChecked(local.getBoolean("audio_enabled", true));
        content.addView(audio);

        CheckBox notifications = new CheckBox(this);
        notifications.setText("Notification preference enabled");
        notifications.setTextColor(WHITE);
        notifications.setTextSize(10);
        notifications.setButtonTintList(
                android.content.res.ColorStateList.valueOf(ACCENT));
        notifications.setChecked(
                local.getBoolean("notifications_enabled", true));
        content.addView(notifications);

        addSpace(content, 12);

        TextView save = button("SAVE SETTINGS");
        content.addView(save, lp(-1, dp(43)));

        save.setOnClickListener(v -> {
            prefs.saveGraphics(
                    graphics.getSelectedItem().toString().toLowerCase());

            prefs.saveLanguage(
                    language.getSelectedItemPosition() == 1
                            ? "en" : "id");

            local.edit()
                    .putBoolean("audio_enabled", audio.isChecked())
                    .putBoolean("notifications_enabled",
                            notifications.isChecked())
                    .apply();

            Toast.makeText(this,
                    "Settings saved locally",
                    Toast.LENGTH_SHORT).show();
        });

        addLabel(content, "APPLICATION");

        addCard(content, "GOODDAY CLIENT 1.0",
                "Premium roleplay client interface.",
                "BUILD PREVIEW");

        addCard(content, "GAME INTEGRATION",
                "SA-MP game engine is not integrated yet.",
                "● DISABLED");
    }

    private void openDiscord() {
        try {
            startActivity(new Intent(
                    Intent.ACTION_VIEW,
                    android.net.Uri.parse(
                            "https://discord.gg/W2zBQ7CUJ")));
        } catch (Exception e) {
            Toast.makeText(this,
                    "Unable to open Discord",
                    Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onBackPressed() {
        handleBack();
    }
}
