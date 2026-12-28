package com.ptmy.remote;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.provider.Settings;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.util.Collections;

public class MainActivity extends Activity {

    private TextView statusAccessibility;
    private TextView statusKeyboard;
    private TextView statusAddress;
    private TextView statusBadge;
    private TextView titleView;
    private TextView subtitleView;
    private TextView cardTitleView;
    private TextView hintView;
    private TextView accLabel;
    private TextView kbLabel;
    private TextView badge;
    private GradientDrawable badgeBg;
    private Button accBtn;
    private Button kbBtn;
    private Button copyBtn;
    private TextView stepsView;
    private TextView stepsTitle;
    private TextView versionView;
    private TextView languageBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(Color.parseColor("#0B0D18"));
        getWindow().setNavigationBarColor(Color.parseColor("#0B0D18"));
        buildUi();
    }

    private void buildUi() {
        int pad = dp(20);

        ScrollView scroll = new ScrollView(this);
        GradientDrawable bg = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{Color.parseColor("#071225"), Color.parseColor("#0B3A46"), Color.parseColor("#062B2A")});
        scroll.setBackground(bg);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(pad, pad + dp(12), pad, pad + dp(12));
        scroll.addView(root);

        // Brand row
        LinearLayout brandRow = new LinearLayout(this);
        brandRow.setOrientation(LinearLayout.HORIZONTAL);
        brandRow.setGravity(Gravity.CENTER_VERTICAL);

        TextView mark = new TextView(this);
        mark.setText("◉");
        mark.setTextSize(30);
        mark.setTextColor(Color.parseColor("#5EEAD4"));
        brandRow.addView(mark);

        LinearLayout titleWrap = new LinearLayout(this);
        titleWrap.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams twLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        twLp.leftMargin = dp(10);
        titleWrap.setLayoutParams(twLp);

        titleView = new TextView(this);
        titleView.setTextSize(26);
        titleView.setTypeface(Typeface.DEFAULT_BOLD);
        titleView.setTextColor(Color.WHITE);
        titleWrap.addView(titleView);

        subtitleView = new TextView(this);
        subtitleView.setTextSize(13);
        subtitleView.setTextColor(Color.parseColor("#8FA3B8"));
        titleWrap.addView(subtitleView);
        brandRow.addView(titleWrap);

        badge = new TextView(this);
        badge.setTextSize(11);
        badge.setTypeface(Typeface.DEFAULT_BOLD);
        badge.setPadding(dp(10), dp(6), dp(10), dp(6));
        badgeBg = new GradientDrawable();
        badgeBg.setCornerRadius(dp(20));
        badgeBg.setColor(Color.parseColor("#1F10B981"));
        badge.setBackground(badgeBg);
        brandRow.addView(badge);
        root.addView(brandRow);

        // Status card
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(18), dp(18), dp(18), dp(18));
        card.setBackground(rounded(Color.parseColor("#14FFFFFF"), Color.parseColor("#22FFFFFF"), dp(24)));
        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cardLp.topMargin = dp(22);
        card.setLayoutParams(cardLp);

        cardTitleView = new TextView(this);
        cardTitleView.setTextSize(13);
        cardTitleView.setTextColor(Color.parseColor("#8FA3B8"));
        card.addView(cardTitleView);

        statusAddress = new TextView(this);
        statusAddress.setTextSize(22);
        statusAddress.setTypeface(Typeface.DEFAULT_BOLD);
        statusAddress.setTextColor(Color.WHITE);
        statusAddress.setPadding(0, dp(8), 0, dp(4));
        card.addView(statusAddress);

        hintView = new TextView(this);
        hintView.setTextSize(13);
        hintView.setTextColor(Color.parseColor("#9CA3AF"));
        card.addView(hintView);

        View divider = new View(this);
        LinearLayout.LayoutParams divLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1));
        divLp.topMargin = dp(14);
        divLp.bottomMargin = dp(6);
        divider.setLayoutParams(divLp);
        divider.setBackgroundColor(Color.parseColor("#1FFFFFFF"));
        card.addView(divider);

        TextView[] accRow = addRow(card);
        accLabel = accRow[0];
        statusAccessibility = accRow[1];
        TextView[] kbRow = addRow(card);
        kbLabel = kbRow[0];
        statusKeyboard = kbRow[1];
        root.addView(card);

        // Actions
        accBtn = new Button(this);
        accBtn.setAllCaps(false);
        accBtn.setTextSize(16);
        accBtn.setTypeface(Typeface.DEFAULT_BOLD);
        accBtn.setTextColor(Color.WHITE);
        accBtn.setBackground(primaryButton());
        LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(54));
        bLp.topMargin = dp(20);
        accBtn.setLayoutParams(bLp);
        accBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                try { startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)); } catch (Exception ignored) {}
            }
        });
        root.addView(accBtn);

        kbBtn = new Button(this);
        kbBtn.setAllCaps(false);
        kbBtn.setTextSize(16);
        kbBtn.setTypeface(Typeface.DEFAULT_BOLD);
        kbBtn.setTextColor(Color.parseColor("#E5E7EB"));
        kbBtn.setBackground(secondaryButton());
        LinearLayout.LayoutParams kbLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(52));
        kbLp.topMargin = dp(12);
        kbBtn.setLayoutParams(kbLp);
        kbBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                try { startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)); } catch (Exception ignored) {}
            }
        });
        root.addView(kbBtn);

        copyBtn = new Button(this);
        copyBtn.setAllCaps(false);
        copyBtn.setTextSize(15);
        copyBtn.setTextColor(Color.parseColor("#A7F3D0"));
        copyBtn.setBackground(secondaryButton());
        LinearLayout.LayoutParams cpLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(48));
        cpLp.topMargin = dp(12);
        copyBtn.setLayoutParams(cpLp);
        copyBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                String addr = "http://" + localIp() + ":" + RemoteService.HTTP_PORT + "/";
                try {
                    ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                    cm.setPrimaryClip(ClipData.newPlainText("ptmyremote", addr));
                    Toast.makeText(MainActivity.this, L.t(MainActivity.this, "copied") + ": " + addr, Toast.LENGTH_SHORT).show();
                } catch (Throwable ignored) {}
            }
        });
        root.addView(copyBtn);

        languageBtn = new Button(this);
        languageBtn.setAllCaps(false);
        languageBtn.setTextSize(15);
        languageBtn.setTextColor(Color.parseColor("#E5E7EB"));
        languageBtn.setBackground(secondaryButton());
        LinearLayout.LayoutParams lgLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(48));
        lgLp.topMargin = dp(12);
        languageBtn.setLayoutParams(lgLp);
        languageBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { showLanguageDialog(); }
        });
        root.addView(languageBtn);

        // Steps
        stepsTitle = new TextView(this);
        stepsTitle.setTextSize(16);
        stepsTitle.setTypeface(Typeface.DEFAULT_BOLD);
        stepsTitle.setTextColor(Color.WHITE);
        LinearLayout.LayoutParams stTitleLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        stTitleLp.topMargin = dp(24);
        stepsTitle.setLayoutParams(stTitleLp);
        root.addView(stepsTitle);

        stepsView = new TextView(this);
        stepsView.setTextSize(14);
        stepsView.setTextColor(Color.parseColor("#9CA3AF"));
        stepsView.setLineSpacing(dp(4), 1f);
        LinearLayout.LayoutParams stLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        stLp.topMargin = dp(6);
        stepsView.setLayoutParams(stLp);
        root.addView(stepsView);

        versionView = new TextView(this);
        versionView.setTextSize(12);
        versionView.setTextColor(Color.parseColor("#6B7280"));
        versionView.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams vLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        vLp.topMargin = dp(28);
        versionView.setLayoutParams(vLp);
        root.addView(versionView);

        applyLanguage();
        setContentView(scroll);
    }

    private void applyLanguage() {
        titleView.setText(L.t(this, "app_name"));
        subtitleView.setText(L.t(this, "receiver_tagline"));
        cardTitleView.setText(L.t(this, "device_status"));
        hintView.setText(L.t(this, "status_hint"));
        accLabel.setText(L.t(this, "accessibility_service"));
        kbLabel.setText(L.t(this, "remote_keyboard"));
        accBtn.setText(L.t(this, "open_accessibility"));
        kbBtn.setText(L.t(this, "open_keyboard"));
        copyBtn.setText(L.t(this, "copy_address"));
        languageBtn.setText(L.t(this, "language") + ": " + L.name(L.getLanguage(this)));
        stepsTitle.setText(L.t(this, "howto_title"));
        stepsView.setText(L.t(this, "howto_body"));
        try {
            String vn = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
            versionView.setText(String.format(L.t(this, "footer"), vn));
        } catch (Exception e) {
            versionView.setText("PTMY Remote");
        }
        refreshStatus();
    }

    private void showLanguageDialog() {
        final String[] codes = L.CODES;
        String[] labels = new String[codes.length];
        for (int i = 0; i < codes.length; i++) labels[i] = L.name(codes[i]);
        new AlertDialog.Builder(this)
                .setTitle(L.t(this, "language_title"))
                .setItems(labels, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int which) {
                        L.setLanguage(MainActivity.this, codes[which]);
                        applyLanguage();
                    }
                })
                .show();
    }

    private TextView[] addRow(LinearLayout card) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rLp.topMargin = dp(10);
        row.setLayoutParams(rLp);

        TextView label = new TextView(this);
        label.setTextSize(15);
        label.setTextColor(Color.parseColor("#D1D5DB"));
        label.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView value = new TextView(this);
        value.setTextSize(14);
        value.setTypeface(Typeface.DEFAULT_BOLD);

        row.addView(label);
        row.addView(value);
        card.addView(row);
        return new TextView[]{label, value};
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshStatus();
    }

    private void refreshStatus() {
        String ip = localIp();
        statusAddress.setText(ip + ":" + RemoteService.HTTP_PORT);

        boolean acc = isAccessibilityEnabled();
        statusAccessibility.setText(acc ? L.t(this, "state_on") : L.t(this, "state_off"));
        statusAccessibility.setTextColor(acc ? Color.parseColor("#34D399") : Color.parseColor("#FBBF24"));

        boolean kb = isKeyboardEnabled();
        statusKeyboard.setText(kb ? L.t(this, "state_ready") : L.t(this, "state_not_selected"));
        statusKeyboard.setTextColor(kb ? Color.parseColor("#34D399") : Color.parseColor("#FBBF24"));

        boolean ready = acc && kb;
        badge.setText(ready ? L.t(this, "badge_ready") : L.t(this, "badge_setup"));
        if (badgeBg != null) {
            badgeBg.setColor(ready ? Color.parseColor("#1F10B981") : Color.parseColor("#26F59E0B"));
        }
        badge.setTextColor(ready ? Color.parseColor("#A7F3D0") : Color.parseColor("#FDE68A"));
    }

    private boolean isAccessibilityEnabled() {
        try {
            String enabled = Settings.Secure.getString(getContentResolver(), Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
            if (TextUtils.isEmpty(enabled)) return false;
            String pkg = getPackageName();
            return enabled.contains(pkg + "/" + RemoteService.class.getName())
                    || enabled.contains(pkg + "/." + RemoteService.class.getSimpleName())
                    || enabled.toLowerCase().contains("ptmy.remote");
        } catch (Throwable t) {
            return false;
        }
    }

    private boolean isKeyboardEnabled() {
        try {
            String cur = Settings.Secure.getString(getContentResolver(), Settings.Secure.DEFAULT_INPUT_METHOD);
            return cur != null && cur.startsWith(getPackageName());
        } catch (Throwable t) {
            return false;
        }
    }

    private GradientDrawable rounded(int fill, int stroke, int radius) {
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.RECTANGLE);
        g.setCornerRadius(radius);
        g.setColor(fill);
        g.setStroke(Math.max(1, dp(1)), stroke);
        return g;
    }

    private GradientDrawable primaryButton() {
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{Color.parseColor("#0EA5A4"), Color.parseColor("#10B981")});
        g.setCornerRadius(dp(27));
        return g;
    }

    private GradientDrawable secondaryButton() {
        GradientDrawable g = new GradientDrawable();
        g.setColor(Color.parseColor("#14FFFFFF"));
        g.setCornerRadius(dp(26));
        g.setStroke(Math.max(1, dp(1)), Color.parseColor("#2EFFFFFF"));
        return g;
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private String localIp() {
        try {
            for (NetworkInterface nif : Collections.list(NetworkInterface.getNetworkInterfaces())) {
                if (!nif.isUp() || nif.isLoopback()) continue;
                for (InetAddress addr : Collections.list(nif.getInetAddresses())) {
                    if (addr instanceof Inet4Address && addr.isSiteLocalAddress()) {
                        return addr.getHostAddress();
                    }
                }
            }
        } catch (Exception ignored) {
        }
        return "<box-ip>";
    }
}
