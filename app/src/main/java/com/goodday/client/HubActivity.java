package com.goodday.client;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.*;
import com.goodday.client.data.AppPreferences;

public class HubActivity extends Activity {

    private final int BG = Color.rgb(9, 7, 15);
    private final int PANEL = Color.rgb(22, 17, 31);
    private final int WHITE = Color.rgb(248, 246, 252);
    private final int MUTED = Color.rgb(157, 147, 173);
    private final int PINK = Color.rgb(224, 55, 151);
    private final int PURPLE = Color.rgb(119, 73, 190);

    private LinearLayout root, content, nav;
    private AppPreferences prefs;
    private String page = "HOME";

    private int dp(float n) {
        return (int)(n * getResources().getDisplayMetrics().density + .5f);
    }

    private GradientDrawable box(int color, int radius, int stroke) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        if (stroke != 0) d.setStroke(dp(1), stroke);
        return d;
    }

    private GradientDrawable accent() {
        GradientDrawable d = new GradientDrawable(
            GradientDrawable.Orientation.LEFT_RIGHT,
            new int[]{PURPLE, PINK});
        d.setCornerRadius(dp(10));
        return d;
    }

    private TextView label(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    private LinearLayout column() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    private LinearLayout row() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }

    private LinearLayout.LayoutParams lp(int w, int h) {
        return new LinearLayout.LayoutParams(w, h);
    }

    private TextView action(String name, boolean selected) {
        TextView t = label(name, 10, WHITE, true);
        t.setGravity(Gravity.CENTER);
        t.setPadding(dp(12), dp(13), dp(12), dp(13));
        t.setBackground(selected ? accent()
            : box(PANEL, 9, Color.rgb(65, 49, 79)));
        return t;
    }

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);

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

        root = column();
        root.setBackgroundColor(BG);
        root.setPadding(dp(24), dp(14), dp(24), dp(12));

        LinearLayout header = row();
        root.addView(header, lp(-1, dp(52)));

        ImageView logo = new ImageView(this);
        logo.setImageResource(R.drawable.gdrp_logo);
        logo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        header.addView(logo, lp(dp(62), dp(48)));

        LinearLayout brand = column();
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(0, -2, 1);
        bp.leftMargin = dp(12);
        header.addView(brand, bp);
        brand.addView(label("GOODDAY ROLEPLAY", 14, WHITE, true));
        brand.addView(label("PREMIUM CLIENT", 8, PINK, true));

        TextView preview = label("CLIENT PREVIEW", 8, PINK, true);
        preview.setPadding(dp(10), dp(8), dp(10), dp(8));
        preview.setBackground(box(PANEL, 20, Color.rgb(85, 48, 103)));
        header.addView(preview);

        View line = new View(this);
        line.setBackgroundColor(Color.rgb(62, 44, 74));
        LinearLayout.LayoutParams lineParams = lp(-1, dp(1));
        lineParams.topMargin = dp(10);
        lineParams.bottomMargin = dp(12);
        root.addView(line, lineParams);

        content = column();
        root.addView(content, new LinearLayout.LayoutParams(-1, 0, 1));

        nav = row();
        nav.setPadding(dp(4), dp(5), dp(4), dp(5));
        nav.setBackground(box(PANEL, 13, Color.rgb(64, 47, 78)));
        LinearLayout.LayoutParams np = lp(-1, dp(54));
        np.topMargin = dp(10);
        root.addView(nav, np);

        setContentView(root);
        showPage("HOME");
    }

    private void showPage(String target) {
        page = target;
        content.removeAllViews();
        nav.removeAllViews();

        TextView title = label(
            target.equals("HOME") ? "WELCOME BACK" : target,
            20, WHITE, true);
        content.addView(title);

        TextView subtitle = label(
            "YOUR CITY. YOUR STORY.", 9, PINK, true);
        LinearLayout.LayoutParams sp = lp(-1, -2);
        sp.topMargin = dp(4);
        content.addView(subtitle, sp);

        View gap = new View(this);
        content.addView(gap, lp(1, dp(15)));

        if (target.equals("HOME")) homePage();
        else if (target.equals("PROFILE")) profilePage();
        else if (target.equals("INVENTORY")) inventoryPage();
        else if (target.equals("SETTINGS")) settingsPage();

        String[] names = {"HOME", "PROFILE", "INVENTORY", "SETTINGS"};
        for (String name : names) {
            TextView b = action(name, page.equals(name));
            LinearLayout.LayoutParams p =
                new LinearLayout.LayoutParams(0, -1, 1);
            p.setMargins(dp(3), 0, dp(3), 0);
            nav.addView(b, p);
            b.setOnClickListener(v -> showPage(name));
        }
    }

    private void card(String heading, String value, String detail) {
        LinearLayout c = column();
        c.setPadding(dp(15), dp(12), dp(15), dp(12));
        c.setBackground(box(PANEL, 12, Color.rgb(66, 48, 81)));

        c.addView(label(heading, 9, MUTED, true));
        TextView v = label(value, 17, WHITE, true);
        LinearLayout.LayoutParams vp = lp(-1, -2);
        vp.topMargin = dp(6);
        c.addView(v, vp);
        TextView d = label(detail, 8, PINK, true);
        LinearLayout.LayoutParams dp1 = lp(-1, -2);
        dp1.topMargin = dp(4);
        c.addView(d, dp1);

        LinearLayout.LayoutParams cp = lp(-1, -2);
        cp.bottomMargin = dp(9);
        content.addView(c, cp);
    }

    private void homePage() {
        LinearLayout hero = column();
        hero.setPadding(dp(20), dp(18), dp(20), dp(18));
        hero.setBackground(accent());

        hero.addView(label("GOODDAY ROLEPLAY", 19, WHITE, true));
        TextView desc = label(
            "Premium roleplay experience", 10, WHITE, false);
        LinearLayout.LayoutParams dp1 = lp(-1, -2);
        dp1.topMargin = dp(5);
        hero.addView(desc, dp1);

        TextView status = label(
            "MULTIPLAYER NOT CONNECTED", 8, WHITE, true);
        LinearLayout.LayoutParams st = lp(-1, -2);
        st.topMargin = dp(16);
        hero.addView(status, st);

        content.addView(hero, lp(-1, -2));

        TextView section = label("QUICK ACCESS", 10, MUTED, true);
        LinearLayout.LayoutParams sec = lp(-1, -2);
        sec.topMargin = dp(15);
        content.addView(section, sec);

        addQuick("PLAYER PROFILE", "View your character preview",
            "PROFILE");
        addQuick("INVENTORY", "Your inventory layout preview",
            "INVENTORY");
        addQuick("CLIENT SETTINGS", "Customize your client",
            "SETTINGS");
    }

    private void addQuick(String name, String detail, String target) {
        LinearLayout c = row();
        c.setPadding(dp(14), dp(12), dp(14), dp(12));
        c.setBackground(box(PANEL, 10, Color.rgb(65, 49, 79)));

        LinearLayout texts = column();
        texts.addView(label(name, 10, WHITE, true));
        TextView d = label(detail, 8, MUTED, false);
        LinearLayout.LayoutParams dlp = lp(-1, -2);
        dlp.topMargin = dp(4);
        texts.addView(d, dlp);
        c.addView(texts, new LinearLayout.LayoutParams(0, -2, 1));

        c.addView(label("›", 24, PINK, true));
        LinearLayout.LayoutParams cp = lp(-1, -2);
        cp.bottomMargin = dp(7);
        content.addView(c, cp);
        c.setOnClickListener(v -> showPage(target));
    }

    private void profilePage() {
        LinearLayout hero = row();
        hero.setPadding(dp(15), dp(15), dp(15), dp(15));
        hero.setBackground(box(PANEL, 12, Color.rgb(83, 51, 99)));

        TextView avatar = label("G", 34, WHITE, true);
        avatar.setGravity(Gravity.CENTER);
        avatar.setBackground(accent());
        hero.addView(avatar, lp(dp(65), dp(65)));

        LinearLayout info = column();
        LinearLayout.LayoutParams ip =
            new LinearLayout.LayoutParams(0, -2, 1);
        ip.leftMargin = dp(14);
        hero.addView(info, ip);

        String nickname = prefs.getNickname();
        if (nickname.isEmpty()) nickname = "Guest_Player";

        info.addView(label(nickname, 17, WHITE, true));
        info.addView(label("CHARACTER PROFILE • PREVIEW",
            8, PINK, true));

        content.addView(hero, lp(-1, -2));

        TextView note = label(
            "These are sample values. Real character data will come from the game server.",
            9, MUTED, false);
        LinearLayout.LayoutParams noteP = lp(-1, -2);
        noteP.topMargin = dp(12);
        content.addView(note, noteP);

        card("LEVEL", "1", "PREVIEW DATA");
        card("CASH", "$0", "PREVIEW DATA");
        card("JOB", "Unemployed", "PREVIEW DATA");
        card("FACTION", "No faction", "PREVIEW DATA");
    }

    private void inventoryPage() {
        content.addView(label("CHARACTER INVENTORY", 11, WHITE, true));

        TextView note = label(
            "Inventory preview • Game data not connected",
            9, MUTED, false);
        LinearLayout.LayoutParams n = lp(-1, -2);
        n.topMargin = dp(6);
        content.addView(note, n);

        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(5);
        LinearLayout.LayoutParams gp = lp(-1, -1);
        gp.topMargin = dp(14);
        content.addView(grid, gp);

        for (int i = 0; i < 20; i++) {
            LinearLayout slot = column();
            slot.setGravity(Gravity.CENTER);
            slot.setBackground(box(PANEL, 9,
                Color.rgb(67, 50, 82)));
            slot.addView(label("＋", 21, MUTED, true));
            slot.addView(label("EMPTY", 7, MUTED, true));

            GridLayout.LayoutParams p = new GridLayout.LayoutParams();
            p.width = 0;
            p.height = dp(65);
            p.columnSpec = GridLayout.spec(i % 5, 1f);
            p.setMargins(dp(3), dp(3), dp(3), dp(3));
            grid.addView(slot, p);
        }
    }

    private void settingsPage() {
        content.addView(label("DISPLAY & LANGUAGE", 10, MUTED, true));

        addSetting("GRAPHICS QUALITY",
            new String[]{"Low", "Medium", "High"},
            prefs.getGraphics(), true);

        addSetting("LANGUAGE",
            new String[]{"id", "en"},
            prefs.getLanguage(), false);

        TextView version = label(
            "GOODDAY CLIENT  •  VERSION 1.0",
            9, MUTED, false);
        LinearLayout.LayoutParams vp = lp(-1, -2);
        vp.topMargin = dp(20);
        content.addView(version, vp);

        TextView disclaimer = label(
            "Some settings are local preferences. Graphics changes will be applied when the game renderer is integrated.",
            9, MUTED, false);
        LinearLayout.LayoutParams dp1 = lp(-1, -2);
        dp1.topMargin = dp(8);
        content.addView(disclaimer, dp1);
    }

    private void addSetting(String heading, String[] options,
                            String current, boolean graphics) {
        LinearLayout c = column();
        c.setPadding(dp(14), dp(12), dp(14), dp(12));
        c.setBackground(box(PANEL, 11, Color.rgb(65, 49, 79)));

        c.addView(label(heading, 9, WHITE, true));

        Spinner spinner = new Spinner(this);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
            this, android.R.layout.simple_spinner_item, options);
        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);

        int selected = 0;
        for (int i = 0; i < options.length; i++) {
            if (options[i].equalsIgnoreCase(current)) selected = i;
        }
        spinner.setSelection(selected);

        LinearLayout.LayoutParams s = lp(-1, dp(45));
        s.topMargin = dp(6);
        c.addView(spinner, s);

        spinner.setOnItemSelectedListener(
            new android.widget.AdapterView.OnItemSelectedListener() {
                public void onNothingSelected(
                    android.widget.AdapterView<?> parent) {}

                public void onItemSelected(
                    android.widget.AdapterView<?> parent,
                    View view, int position, long id) {
                    if (graphics)
                        prefs.saveGraphics(options[position]);
                    else
                        prefs.saveLanguage(options[position]);
                }
            });

        LinearLayout.LayoutParams cp = lp(-1, -2);
        cp.topMargin = dp(10);
        content.addView(c, cp);
    }

    @Override
    public void onBackPressed() {
        if (!page.equals("HOME")) showPage("HOME");
        else super.onBackPressed();
    }
}
