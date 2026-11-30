package com.goodday.client;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.animation.ObjectAnimator;
import android.animation.AnimatorSet;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

public class SplashActivity extends Activity {

    private final Handler handler = new Handler(Looper.getMainLooper());

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private GradientDrawable rounded(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    private TextView makeText(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setGravity(Gravity.CENTER);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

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

        FrameLayout root = new FrameLayout(this);

        ImageView bg = new ImageView(this);
        bg.setImageResource(R.drawable.los_santos_bg);
        bg.setScaleType(ImageView.ScaleType.CENTER_CROP);
        root.addView(bg, new FrameLayout.LayoutParams(-1, -1));

        View overlay = new View(this);
        overlay.setBackground(new GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            new int[] {
                Color.argb(205, 5, 4, 10),
                Color.argb(175, 10, 6, 16),
                Color.argb(225, 4, 3, 8)
            }
        ));
        root.addView(overlay, new FrameLayout.LayoutParams(-1, -1));

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setGravity(Gravity.CENTER);
        content.setPadding(dp(24), dp(12), dp(24), dp(12));
        root.addView(content, new FrameLayout.LayoutParams(-1, -1));

        ImageView logo = new ImageView(this);
        logo.setImageResource(R.drawable.gdrp_logo);
        logo.setScaleType(ImageView.ScaleType.FIT_CENTER);

        LinearLayout.LayoutParams logoParams =
            new LinearLayout.LayoutParams(dp(145), dp(145));
        content.addView(logo, logoParams);

        TextView title = makeText(
            "GOODDAY ROLEPLAY", 20, Color.WHITE, true
        );
        title.setLetterSpacing(0.14f);

        LinearLayout.LayoutParams titleParams =
            new LinearLayout.LayoutParams(-1, -2);
        titleParams.topMargin = dp(8);
        content.addView(title, titleParams);

        TextView slogan = makeText(
            "YOUR CITY. YOUR STORY.",
            9, Color.rgb(235, 45, 137), true
        );
        slogan.setLetterSpacing(0.20f);

        LinearLayout.LayoutParams sloganParams =
            new LinearLayout.LayoutParams(-1, -2);
        sloganParams.topMargin = dp(8);
        content.addView(slogan, sloganParams);

        View space = new View(this);
        content.addView(space, new LinearLayout.LayoutParams(1, dp(25)));

        TextView loading = makeText(
            "INITIALIZING CLIENT",
            8, Color.rgb(180, 172, 190), true
        );
        loading.setLetterSpacing(0.16f);
        content.addView(loading);

        FrameLayout track = new FrameLayout(this);
        track.setBackground(rounded(
            Color.argb(90, 190, 180, 200), 10
        ));

        LinearLayout.LayoutParams trackParams =
            new LinearLayout.LayoutParams(dp(180), dp(4));
        trackParams.topMargin = dp(10);
        content.addView(track, trackParams);

        View progress = new View(this);
        progress.setBackground(rounded(
            Color.rgb(235, 45, 137), 10
        ));

        FrameLayout.LayoutParams progressParams =
            new FrameLayout.LayoutParams(-1, -1, Gravity.LEFT);
        track.addView(progress, progressParams);

        TextView version = makeText(
            "GOODDAY CLIENT  •  VERSION 1.0",
            8, Color.rgb(130, 123, 142), false
        );

        FrameLayout.LayoutParams versionParams =
            new FrameLayout.LayoutParams(
                -1, -2, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL
            );
        versionParams.bottomMargin = dp(18);
        root.addView(version, versionParams);

        setContentView(root);

        logo.setAlpha(0f);
        logo.setScaleX(0.82f);
        logo.setScaleY(0.82f);
        title.setAlpha(0f);
        title.setTranslationY(dp(12));
        slogan.setAlpha(0f);
        slogan.setTranslationY(dp(8));
        loading.setAlpha(0f);

        AnimatorSet logoIntro = new AnimatorSet();
        logoIntro.playTogether(
            ObjectAnimator.ofFloat(logo, "alpha", 0f, 1f),
            ObjectAnimator.ofFloat(logo, "scaleX", 0.82f, 1f),
            ObjectAnimator.ofFloat(logo, "scaleY", 0.82f, 1f)
        );
        logoIntro.setDuration(1300);
        logoIntro.setInterpolator(new AccelerateDecelerateInterpolator());
        logoIntro.start();

        title.animate()
            .alpha(1f)
            .translationY(0f)
            .setStartDelay(700)
            .setDuration(1000)
            .setInterpolator(new AccelerateDecelerateInterpolator())
            .start();

        slogan.animate()
            .alpha(1f)
            .translationY(0f)
            .setStartDelay(1250)
            .setDuration(1000)
            .setInterpolator(new AccelerateDecelerateInterpolator())
            .start();

        loading.animate()
            .alpha(1f)
            .setStartDelay(1900)
            .setDuration(900)
            .start();

        progress.setScaleX(0f);
        progress.setPivotX(0f);
        ObjectAnimator bar = ObjectAnimator.ofFloat(
            progress, "scaleX", 0f, 1f
        );
        bar.setDuration(5000);
        bar.setInterpolator(new AccelerateDecelerateInterpolator());
        bar.start();

        handler.postDelayed(() -> {
            startActivity(new Intent(this, MainActivity.class));
            overridePendingTransition(
                android.R.anim.fade_in,
                android.R.anim.fade_out
            );
            finish();
        }, 5500);
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }
}
