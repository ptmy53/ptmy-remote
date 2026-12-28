package com.ptmy.remote;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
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
    private GradientDrawable badgeBg;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(Color.parseColor("#0B0D18"));
        getWindow().setNavigationBarColor(Color.parseColor("#0B0D18"));

        int pad = dp(20);
        float d = getResources().getDisplayMetrics().density;

        ScrollView scroll = new ScrollView(this);
        GradientDrawable bg = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{Color.parseColor("#0B0D18"), Color.parseColor("#131A36"), Color.parseColor("#0D1124")});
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
        mark.setTextColor(Color.parseColor("#60A5FA"));
        brandRow.addView(mark);

        LinearLayout titleWrap = new LinearLayout(this);
        titleWrap.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams twLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        twLp.leftMargin = dp(10);
        titleWrap.setLayoutParams(twLp);

        TextView title = new TextView(this);
        title.setText("PTMY Remote");
        title.setTextSize(28);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(Color.WHITE);
        titleWrap.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Android TV / Box köprüsü");
        subtitle.setTextSize(13);
        subtitle.setTextColor(Color.parseColor("#8B93B0"));
        titleWrap.addView(subtitle);
        brandRow.addView(titleWrap);

        statusBadge = new TextView(this);
        statusBadge.setText("HAZIR");
        statusBadge.setTextSize(11);
        statusBadge.setTypeface(Typeface.DEFAULT_BOLD);
        statusBadge.setTextColor(Color.parseColor("#A7F3D0"));
        statusBadge.setPadding(dp(10), dp(6), dp(10), dp(6));
        badgeBg = new GradientDrawable();
        badgeBg.setCornerRadius(dp(20));
        badgeBg.setColor(Color.parseColor("#1F10B981"));
        statusBadge.setBackground(badgeBg);
        brandRow.addView(statusBadge);
        root.addView(brandRow);

        // Status card
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(18), dp(18), dp(18), dp(18));
        card.setBackground(rounded(Color.parseColor("#14FFFFFF"), Color.parseColor("#22FFFFFF"), dp(24)));
        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cardLp.topMargin = dp(22);
        card.setLayoutParams(cardLp);

        TextView cardTitle = new TextView(this);
        cardTitle.setText("Cihaz durumu");
        cardTitle.setTextSize(13);
        cardTitle.setTextColor(Color.parseColor("#8B93B0"));
        card.addView(cardTitle);

        statusAddress = new TextView(this);
        statusAddress.setTextSize(22);
        statusAddress.setTypeface(Typeface.DEFAULT_BOLD);
        statusAddress.setTextColor(Color.WHITE);
        statusAddress.setPadding(0, dp(8), 0, dp(4));
        card.addView(statusAddress);

        TextView hint = new TextView(this);
        hint.setText("Telefondaki PTMY Remote uygulamasına bu adresi girin veya otomatik tarayın.");
        hint.setTextSize(13);
        hint.setTextColor(Color.parseColor("#9CA3AF"));
        card.addView(hint);

        View divider = new View(this);
        LinearLayout.LayoutParams divLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1));
        divLp.topMargin = dp(14);
        divLp.bottomMargin = dp(6);
        divider.setLayoutParams(divLp);
        divider.setBackgroundColor(Color.parseColor("#1FFFFFFF"));
        card.addView(divider);

        statusAccessibility = addRow(card, "Erişilebilirlik servisi", false);
        statusKeyboard = addRow(card, "PTMY Remote klavye", true);
        root.addView(card);

        // Actions
        Button accBtn = new Button(this);
        accBtn.setText("Erişilebilirlik ayarlarını aç");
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

        Button kbBtn = new Button(this);
        kbBtn.setText("Klavye ayarlarını aç");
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

        Button copyBtn = new Button(this);
        copyBtn.setText("Adresi kopyala");
        copyBtn.setAllCaps(false);
        copyBtn.setTextSize(15);
        copyBtn.setTextColor(Color.parseColor("#C7D2FE"));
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
                    Toast.makeText(MainActivity.this, "Kopyalandı: " + addr, Toast.LENGTH_SHORT).show();
                } catch (Throwable ignored) {}
            }
        });
        root.addView(copyBtn);

        // Steps
        TextView steps = new TextView(this);
        steps.setText("Nasıl kullanılır?\n\n"
                + "1. Bu ekranda erişilebilirlik servisini açın.\n"
                + "2. Klavye olarak PTMY Remote'u seçin (metin yazmak için).\n"
                + "3. Box ve iPhone aynı Wi-Fi ağında olsun.\n"
                + "4. iPhone'da PTMY Remote uygulamasını açın; cihazı tarayın ya da yukarıdaki adresi girin.\n\n"
                + "Tüm veriler yalnızca yerel ağınızda kalır; internete hiçbir şey gönderilmez.");
        steps.setTextSize(14);
        steps.setTextColor(Color.parseColor("#9CA3AF"));
        steps.setLineSpacing(dp(4), 1f);
        LinearLayout.LayoutParams stLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        stLp.topMargin = dp(24);
        steps.setLayoutParams(stLp);
        root.addView(steps);

        TextView version = new TextView(this);
        version.setTextSize(12);
        version.setTextColor(Color.parseColor("#6B7280"));
        version.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams vLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        vLp.topMargin = dp(28);
        version.setLayoutParams(vLp);
        try {
            String vn = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
            version.setText("PTMY Remote " + vn + " • Yerel ağ köprüsü");
        } catch (Exception e) {
            version.setText("PTMY Remote");
        }
        root.addView(version);

        setContentView(scroll);
    }

    private TextView addRow(LinearLayout parent, String label, boolean beforeLast) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rLp.topMargin = dp(10);
        row.setLayoutParams(rLp);

        TextView tv = new TextView(this);
        tv.setText(label);
        tv.setTextSize(15);
        tv.setTextColor(Color.parseColor("#D1D5DB"));
        tv.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(tv);

        TextView value = new TextView(this);
        value.setTextSize(14);
        value.setTypeface(Typeface.DEFAULT_BOLD);
        row.addView(value);

        parent.addView(row);
        return value;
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
        statusAccessibility.setText(acc ? "Açık" : "Kapalı");
        statusAccessibility.setTextColor(acc ? Color.parseColor("#34D399") : Color.parseColor("#FBBF24"));

        boolean kb = isKeyboardEnabled();
        statusKeyboard.setText(kb ? "Hazır" : "Seçilmedi");
        statusKeyboard.setTextColor(kb ? Color.parseColor("#34D399") : Color.parseColor("#FBBF24"));

        boolean ready = acc && kb;
        statusBadge.setText(ready ? "HAZIR" : "AYAR GEREK");
        if (badgeBg != null) {
            badgeBg.setColor(ready ? Color.parseColor("#1F10B981") : Color.parseColor("#26F59E0B"));
        }
        statusBadge.setTextColor(ready ? Color.parseColor("#A7F3D0") : Color.parseColor("#FDE68A"));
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
                new int[]{Color.parseColor("#4F46E5"), Color.parseColor("#2563EB")});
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
