package com.kap.game;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

public class MainActivity extends Activity {

    private SharedPreferences prefs;
    private LinearLayout root;
    private TextView balance;
    private final Handler handler = new Handler(Looper.getMainLooper());

    private long coins;
    private int clickLevel, autoLevel, character;
    private boolean sound;
    private int[] levels = new int[3];
    private boolean[] voices = new boolean[3];

    private final int[] clickPrices = {
        120, 200, 350, 600, 1000, 1600, 2500, 3800, 5500
    };

    private final int[] voicePrices = {5000, 10000, 15000};

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);

        prefs = getSharedPreferences("kap_v2", MODE_PRIVATE);

        coins = prefs.getLong("coins", 0);
        clickLevel = prefs.getInt("clickLevel", 0);
        autoLevel = prefs.getInt("autoLevel", 0);
        character = prefs.getInt("character", 0);
        sound = prefs.getBoolean("sound", true);

        for (int i = 0; i < 3; i++) {
            levels[i] = prefs.getInt("level" + i, 0);
            voices[i] = prefs.getBoolean("voice" + i, false);
        }

        render();
    }

    private void save() {
        SharedPreferences.Editor e = prefs.edit();
        e.putLong("coins", coins);
        e.putInt("clickLevel", clickLevel);
        e.putInt("autoLevel", autoLevel);
        e.putInt("character", character);
        e.putBoolean("sound", sound);

        for (int i = 0; i < 3; i++) {
            e.putInt("level" + i, levels[i]);
            e.putBoolean("voice" + i, voices[i]);
        }

        e.apply();
    }

    private int dp(int n) {
        return Math.round(n * getResources()
                .getDisplayMetrics().density);
    }

    private GradientDrawable bg(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    private TextView label(String text, int size) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextSize(size);
        t.setTextColor(Color.WHITE);
        t.setGravity(Gravity.CENTER);
        return t;
    }

    private TextView button(String text, int color, Runnable action) {
        TextView t = label(text, 14);
        t.setBackground(bg(color, 14));
        t.setPadding(dp(6), dp(6), dp(6), dp(6));
        t.setOnClickListener(v -> action.run());
        return t;
    }

    private LinearLayout row() {
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.HORIZONTAL);
        r.setGravity(Gravity.CENTER_VERTICAL);
        return r;
    }

    private void add(LinearLayout parent, View child, int w, int h) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
            w < 0 ? w : dp(w),
            h < 0 ? h : dp(h)
        );
        p.setMargins(dp(3), dp(3), dp(3), dp(3));
        parent.addView(child, p);
    }

    private void weighted(LinearLayout parent, View child, int height) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
            0, dp(height), 1f
        );
        p.setMargins(dp(3), dp(3), dp(3), dp(3));
        parent.addView(child, p);
    }

    private void refreshBalance() {
        balance.setText("🪙 " + coins);
    }

    private void render() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(dp(8), dp(12), dp(8), dp(12));
        root.setBackgroundColor(0xFF201638);
        setContentView(root);

        LinearLayout top = row();
        add(root, top, -1, 52);

        add(top, button("⌂", 0xFF6543A0, () -> {}), 48, 44);
        weighted(top, label("👑 КАП", 25), 48);
        add(top, button("⋮", 0xFF6543A0, this::settings), 48, 44);

        balance = label("", 24);
        refreshBalance();
        add(root, balance, -1, 42);

        LinearLayout controls = row();
        controls.setGravity(Gravity.TOP);
        add(root, controls, -1, -2);

        LinearLayout left = new LinearLayout(this);
        left.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            0, -2, 1.8f
        );
        controls.addView(left, lp);

        String clickText = clickLevel >= 9
            ? "👆 Сила клика   MAX"
            : "👆 +" + (clickLevel + 2)
              + "   🪙 " + clickPrices[clickLevel];

        add(left, button(clickText, 0xFF6543A0,
            this::buyClick), -1, 44);

        String autoText = autoLevel >= 10
            ? "⏱ Авто   MAX"
            : "⏱ +" + (autoLevel + 1) + "/с   🪙 "
              + (150 + autoLevel * 50);

        add(left, button(autoText, 0xFF6543A0,
            this::buyAuto), -1, 44);

        String voiceText = voices[character]
            ? (sound ? "🔊" : "🔇")
            : "🔊\n" + voicePrices[character];

        add(controls, button(voiceText, 0xFF8650C4,
            this::voiceAction), 86, 88);

        TextView photo = label(
            "Фото персонажа " + (character + 1)
            + "\n\nНажимай сюда", 21
        );
        photo.setBackground(bg(0xFF40305E, 24));

        LinearLayout.LayoutParams photoParams =
            new LinearLayout.LayoutParams(-1, 0, 1f);
        photoParams.setMargins(dp(12), dp(14), dp(12), dp(14));
        root.addView(photo, photoParams);

        photo.setOnClickListener(v -> {
            coins += 1 + clickLevel;
            refreshBalance();
            save();
        });

        LinearLayout bottom = row();
        bottom.setGravity(Gravity.CENTER);
        add(root, bottom, -1, 64);

        for (int i = 0; i < 3; i++) {
            final int index = i;
            int color = character == i ? 0xFF9B64E5 : 0xFF40305E;
            add(bottom, button("№" + (i + 1), color, () -> {
                character = index;
                save();
                render();
            }), 64, 56);
        }
    }

    private void buyClick() {
        if (clickLevel >= 9) return;
        int price = clickPrices[clickLevel];

        if (coins >= price) {
            coins -= price;
            clickLevel++;
            save();
            render();
        } else {
            message("Не хватает монет");
        }
    }

    private void buyAuto() {
        if (autoLevel >= 10) return;
        int price = 150 + autoLevel * 50;

        if (coins >= price) {
            coins -= price;
            autoLevel++;
            save();
            render();
        } else {
            message("Не хватает монет");
        }
    }

    private void voiceAction() {
        if (!voices[character]) {
            int price = voicePrices[character];

            if (coins < price) {
                message("Не хватает монет");
                return;
            }

            coins -= price;
            voices[character] = true;
        } else {
            sound = !sound;
        }

        save();
        render();
    }

    private void settings() {
        new AlertDialog.Builder(this)
            .setTitle("Настройки")
            .setMultiChoiceItems(
                new String[]{"Звуки"},
                new boolean[]{sound},
                (dialog, which, checked) -> {
                    sound = checked;
                    save();
                })
            .setPositiveButton("Закрыть", (d, w) -> render())
            .show();
    }

    private void message(String text) {
        Toast.makeText(this, text, Toast.LENGTH_SHORT).show();
    }
  private final Runnable tick = new Runnable() {
        @Override
        public void run() {
            if (autoLevel > 0) {
                coins += autoLevel;
                refreshBalance();
                save();
            }
            handler.postDelayed(this, 1000);
        }
    };

    @Override
    protected void onResume() {
        super.onResume();
        handler.removeCallbacks(tick);
        handler.postDelayed(tick, 1000);
    }

    @Override
    protected void onPause() {
        handler.removeCallbacks(tick);
        save();
        super.onPause();
    }
}
