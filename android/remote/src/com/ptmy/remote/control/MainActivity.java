package com.ptmy.remote.control;

import android.animation.ObjectAnimator;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class MainActivity extends Activity implements RemoteClient.Listener {

    private static final int COL_TEXT = Color.WHITE;
    private static final int COL_MUTED = Color.parseColor("#99A8BD");
    private static final int COL_CYAN = Color.parseColor("#22D3EE");
    private static final int COL_SUCCESS = Color.parseColor("#34D399");
    private static final int COL_WARNING = Color.parseColor("#FBBF24");
    private static final int COL_GLASS_FILL = Color.argb(24, 255, 255, 255);
    private static final int COL_GLASS_STROKE = Color.argb(40, 255, 255, 255);
    private static final int COL_ACCENT_A = Color.parseColor("#1A80F5");
    private static final int COL_ACCENT_B = Color.parseColor("#0DB89E");

    private RemoteClient client;
    private SharedPreferences prefs;
    private DPadView dpad;

    private TextView subtitleView;
    private TextView statusPillText;
    private View statusDot;
    private TextView footerStatus;

    private boolean connected = false;
    private String deviceName = "";
    private boolean autoConnected = false;

    private AlertDialog settingsDialog;
    private LinearLayout deviceListContainer;
    private TextView scanButton;
    private TextView dialogConnectionStatus;
    private TextView dialogConnectionHost;

    private AlertDialog textDialog;
    private EditText textInput;
    private TextView textDialogStatus;

    private AlertDialog padDialog;

    private VolumeHudView volumeHud;
    private int volumeLevel = 7;
    private final Handler uiHandler = new Handler(Looper.getMainLooper());
    private final Runnable hideHudRunnable = new Runnable() {
        public void run() {
            if (volumeHud != null) volumeHud.hideHud();
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(Color.parseColor("#061225"));
        getWindow().setNavigationBarColor(Color.parseColor("#062B2A"));

        prefs = getSharedPreferences("ptmy_remote", MODE_PRIVATE);
        client = new RemoteClient(this);
        client.setListener(this);

        buildUi();

        String saved = prefs.getString("host", "");
        if (!saved.isEmpty()) client.connect(saved);
        client.scan();
    }

    @Override
    protected void onDestroy() {
        if (client != null) client.shutdown();
        super.onDestroy();
    }

    // ---------------------------------------------------------------- helpers

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private int dp(float v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private void haptic(View v) {
        v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
    }

    private GradientDrawable glassDrawable(int radiusDp) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(COL_GLASS_FILL);
        g.setCornerRadius(dp(radiusDp));
        g.setStroke(Math.max(1, dp(1)), COL_GLASS_STROKE);
        return g;
    }

    private GradientDrawable accentDrawable(int radiusDp) {
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{COL_ACCENT_A, COL_ACCENT_B});
        g.setCornerRadius(dp(radiusDp));
        return g;
    }

    private GradientDrawable circleDrawable(int color) {
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.OVAL);
        g.setColor(color);
        return g;
    }

    private TextView textView(String text, float sp, int color, boolean bold) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(sp);
        tv.setTextColor(color);
        if (bold) tv.setTypeface(Typeface.DEFAULT_BOLD);
        return tv;
    }

    private TextView pillButton(String text, boolean primary, int heightDp) {
        TextView b = textView(text, 15, COL_TEXT, true);
        b.setGravity(Gravity.CENTER);
        b.setPadding(dp(16), 0, dp(16), 0);
        b.setBackground(primary ? accentDrawable(26) : glassDrawable(26));
        b.setClickable(true);
        b.setFocusable(true);
        b.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(heightDp)));
        return b;
    }

    private ImageView imageView(int res, int sizeDp, int tint) {
        ImageView iv = new ImageView(this);
        iv.setImageResource(res);
        iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
        iv.setColorFilter(tint);
        iv.setLayoutParams(new FrameLayout.LayoutParams(dp(sizeDp), dp(sizeDp), Gravity.CENTER));
        return iv;
    }

    private LinearLayout.LayoutParams lp(int w, int h) {
        return new LinearLayout.LayoutParams(w, h);
    }

    // ---------------------------------------------------------------- main UI

    private void buildUi() {
        int screenW = getResources().getDisplayMetrics().widthPixels;
        int screenH = getResources().getDisplayMetrics().heightPixels;

        FrameLayout rootFrame = new FrameLayout(this);
        GradientDrawable bg = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{Color.parseColor("#061225"), Color.parseColor("#0B3A46"), Color.parseColor("#062B2A")});
        rootFrame.setBackground(bg);

        // Decorative animated glows (slow aurora drift)
        View glow1 = glowView(dp(400), Color.argb(56, 34, 211, 238), -dp(140), -dp(120));
        View glow2 = glowView(dp(420), Color.argb(52, 16, 185, 129), screenW - dp(260), screenH - dp(320));
        rootFrame.addView(glow1);
        rootFrame.addView(glow2);
        startGlowDrift(glow1, dp(36), dp(26), 7000L);
        startGlowDrift(glow2, -dp(34), -dp(28), 9000L);

        int dpadSize = Math.min(screenW - dp(48), (int) (screenH * 0.44));
        if (dpadSize < dp(220)) dpadSize = dp(220);

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setGravity(Gravity.CENTER_HORIZONTAL);
        content.setPadding(dp(20), dp(10), dp(20), dp(8));
        content.setLayoutParams(new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        content.addView(buildHeader());

        // D-pad
        dpad = new DPadView(this);
        dpad.setListener(new DPadView.Listener() {
            public void onKey(String key) {
                client.sendKey(key);
            }
        });
        LinearLayout.LayoutParams dpadLp = lp(dpadSize, dpadSize);
        dpadLp.topMargin = dp(8);
        dpad.setLayoutParams(dpadLp);
        content.addView(dpad);

        // Volume rocker
        LinearLayout rocker = buildRocker();
        LinearLayout.LayoutParams rockerLp = lp(dp(272), dp(58));
        rockerLp.topMargin = dp(10);
        rocker.setLayoutParams(rockerLp);
        content.addView(rocker);

        // Quick actions (4)
        LinearLayout quick = new LinearLayout(this);
        quick.setOrientation(LinearLayout.HORIZONTAL);
        quick.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        quick.addView(quickAction(R.drawable.ic_back, "back", false));
        quick.addView(quickAction(R.drawable.ic_home, "home", false));
        quick.addView(quickAction(R.drawable.ic_recents, "recents", false));
        quick.addView(quickAction(R.drawable.ic_menu, "menu", true));
        LinearLayout.LayoutParams quickLp = (LinearLayout.LayoutParams) quick.getLayoutParams();
        quickLp.topMargin = dp(12);
        content.addView(quick);

        // Bottom dock
        LinearLayout dock = new LinearLayout(this);
        dock.setOrientation(LinearLayout.HORIZONTAL);
        dock.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout textBtn = dockButton(R.drawable.ic_keyboard, "text", "text_sub", true, new Runnable() {
            public void run() { showTextDialog(); }
        });
        LinearLayout padBtn = dockButton(R.drawable.ic_touchpad, "touchpad", "touchpad_sub", false, new Runnable() {
            public void run() { showPadDialog(); }
        });
        LinearLayout.LayoutParams leftLp = (LinearLayout.LayoutParams) textBtn.getLayoutParams();
        leftLp.rightMargin = dp(7);
        LinearLayout.LayoutParams rightLp = (LinearLayout.LayoutParams) padBtn.getLayoutParams();
        rightLp.leftMargin = dp(7);
        dock.addView(textBtn);
        dock.addView(padBtn);
        LinearLayout.LayoutParams dockLp = (LinearLayout.LayoutParams) dock.getLayoutParams();
        dockLp.topMargin = dp(12);
        content.addView(dock);

        // Footer
        footerStatus = textView(L.t(this, "status_ready"), 12, COL_MUTED, false);
        footerStatus.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams footLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        footLp.topMargin = dp(8);
        footerStatus.setLayoutParams(footLp);
        content.addView(footerStatus);

        rootFrame.addView(content);

        // Animated volume HUD (slides/fades in when volume keys are pressed)
        volumeHud = new VolumeHudView(this);
        FrameLayout.LayoutParams hudLp = new FrameLayout.LayoutParams(dp(230), dp(58));
        hudLp.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        hudLp.topMargin = dp(70);
        volumeHud.setLayoutParams(hudLp);
        volumeHud.setLabel(L.t(this, "volume"));
        rootFrame.addView(volumeHud);

        setContentView(rootFrame);
    }

    private void startGlowDrift(View v, float dx, float dy, long duration) {
        try {
            ObjectAnimator ax = ObjectAnimator.ofFloat(v, "translationX", 0f, dx);
            ax.setDuration(duration);
            ax.setRepeatCount(ObjectAnimator.INFINITE);
            ax.setRepeatMode(ObjectAnimator.REVERSE);
            ax.start();
            ObjectAnimator ay = ObjectAnimator.ofFloat(v, "translationY", 0f, dy);
            ay.setDuration(duration + 1800L);
            ay.setRepeatCount(ObjectAnimator.INFINITE);
            ay.setRepeatMode(ObjectAnimator.REVERSE);
            ay.start();
        } catch (Throwable ignored) {}
    }

    private void sendKeyWithHud(String key) {
        if ("volume_up".equals(key) || "volume_down".equals(key)) {
            volumeLevel = Math.max(0, Math.min(15, volumeLevel + ("volume_up".equals(key) ? 1 : -1)));
            if (volumeHud != null) {
                volumeHud.setLabel(L.t(this, "volume"));
                volumeHud.showLevel(volumeLevel);
                uiHandler.removeCallbacks(hideHudRunnable);
                uiHandler.postDelayed(hideHudRunnable, 1400);
            }
        }
        client.sendKey(key);
    }

    private View glowView(int size, int centerColor, int x, int y) {
        View v = new View(this);
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.OVAL);
        int transparent = (centerColor & 0x00FFFFFF);
        g.setGradientType(GradientDrawable.RADIAL_GRADIENT);
        g.setGradientRadius(size / 2f);
        g.setColors(new int[]{centerColor, transparent});
        v.setBackground(g);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(size, size);
        lp.leftMargin = x;
        lp.topMargin = y;
        v.setLayoutParams(lp);
        return v;
    }

    private LinearLayout buildHeader() {
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Brand mark: new PTMY Remote app icon
        ImageView mark = new ImageView(this);
        mark.setImageResource(R.mipmap.ic_launcher);
        mark.setScaleType(ImageView.ScaleType.CENTER_CROP);
        mark.setClipToOutline(true);
        mark.setOutlineProvider(new ViewOutlineProvider() {
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), dp(14));
            }
        });
        mark.setLayoutParams(lp(dp(44), dp(44)));
        header.addView(mark);

        // Title + subtitle
        LinearLayout titles = new LinearLayout(this);
        titles.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams tLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tLp.leftMargin = dp(12);
        titles.setLayoutParams(tLp);

        TextView title = textView("PTMY Remote", 20, COL_TEXT, true);
        titles.addView(title);
        subtitleView = textView(L.t(this, "not_connected"), 12, COL_MUTED, false);
        titles.addView(subtitleView);
        header.addView(titles);

        // Status pill
        LinearLayout pill = new LinearLayout(this);
        pill.setOrientation(LinearLayout.HORIZONTAL);
        pill.setGravity(Gravity.CENTER_VERTICAL);
        pill.setBackground(glassDrawable(19));
        pill.setPadding(dp(12), 0, dp(10), 0);
        pill.setLayoutParams(lp(ViewGroup.LayoutParams.WRAP_CONTENT, dp(38)));
        pill.setClickable(true);
        pill.setFocusable(true);
        pill.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                haptic(v);
                showSettings();
            }
        });

        statusDot = new View(this);
        statusDot.setLayoutParams(lp(dp(8), dp(8)));
        statusDot.setBackground(circleDrawable(COL_WARNING));
        pill.addView(statusDot);

        statusPillText = textView(L.t(this, "connect"), 13, COL_TEXT, true);
        LinearLayout.LayoutParams sptLp = lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sptLp.leftMargin = dp(6);
        statusPillText.setLayoutParams(sptLp);
        pill.addView(statusPillText);

        ImageView gear = imageView(R.drawable.ic_settings, 16, Color.argb(180, 255, 255, 255));
        LinearLayout.LayoutParams gearLp = lp(dp(16), dp(16));
        gearLp.leftMargin = dp(6);
        gear.setLayoutParams(gearLp);
        pill.addView(gear);
        header.addView(pill);

        return header;
    }

    private LinearLayout buildRocker() {
        LinearLayout rocker = new LinearLayout(this);
        rocker.setOrientation(LinearLayout.HORIZONTAL);
        rocker.setGravity(Gravity.CENTER_VERTICAL);
        rocker.setBackground(glassDrawable(29));
        addRockerButton(rocker, R.drawable.ic_vol_down, "volume_down");
        rocker.addView(rockerDivider());
        addRockerButton(rocker, R.drawable.ic_vol_mute, "mute");
        rocker.addView(rockerDivider());
        addRockerButton(rocker, R.drawable.ic_vol_up, "volume_up");
        return rocker;
    }

    private View rockerDivider() {
        View v = new View(this);
        LinearLayout.LayoutParams lp = lp(dp(1), dp(24));
        v.setLayoutParams(lp);
        v.setBackgroundColor(Color.argb(30, 255, 255, 255));
        return v;
    }

    private void addRockerButton(LinearLayout parent, int iconRes, final String key) {
        ImageButton b = new ImageButton(this);
        b.setImageResource(iconRes);
        b.setScaleType(ImageView.ScaleType.FIT_CENTER);
        b.setColorFilter(Color.WHITE);
        b.setBackgroundColor(Color.TRANSPARENT);
        b.setPadding(dp(16), dp(16), dp(16), dp(16));
        b.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        b.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                haptic(v);
                sendKeyWithHud(key);
            }
        });
        parent.addView(b);
    }

    private LinearLayout quickAction(int iconRes, final String labelKey, final boolean openSettings) {
        LinearLayout item = new LinearLayout(this);
        item.setOrientation(LinearLayout.VERTICAL);
        item.setGravity(Gravity.CENTER_HORIZONTAL);
        item.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        item.setClickable(true);
        item.setFocusable(true);

        FrameLayout circle = new FrameLayout(this);
        GradientDrawable bg = glassDrawable(28);
        bg.setShape(GradientDrawable.OVAL);
        circle.setBackground(bg);
        circle.setLayoutParams(lp(dp(56), dp(56)));
        circle.addView(imageView(iconRes, 22, Color.WHITE));
        item.addView(circle);

        TextView label = textView(L.t(this, labelKey), 11, COL_MUTED, false);
        LinearLayout.LayoutParams lLp = lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lLp.topMargin = dp(7);
        label.setLayoutParams(lLp);
        item.addView(label);

        item.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                haptic(v);
                if (openSettings) {
                    showSettings();
                } else {
                    client.sendKey(labelKey);
                }
            }
        });
        return item;
    }

    private LinearLayout dockButton(int iconRes, String titleKey, String subKey, final boolean primary, final Runnable action) {
        ShineLayout b = new ShineLayout(this);
        b.setOrientation(LinearLayout.HORIZONTAL);
        b.setGravity(Gravity.CENTER_VERTICAL);
        b.setPadding(dp(12), 0, dp(10), 0);
        b.setLayoutParams(new LinearLayout.LayoutParams(0, dp(76), 1f));
        b.setClickable(true);
        b.setFocusable(true);
        if (primary) {
            b.setBackground(accentDrawable(24));
            b.setShineEnabled(true);
        } else {
            b.setBackground(glassDrawable(24));
        }

        FrameLayout iconWrap = new FrameLayout(this);
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(Color.argb(42, 255, 255, 255));
        iconWrap.setBackground(circle);
        iconWrap.setLayoutParams(lp(dp(42), dp(42)));
        iconWrap.addView(imageView(iconRes, 20, Color.WHITE));
        b.addView(iconWrap);

        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams tLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tLp.leftMargin = dp(10);
        texts.setLayoutParams(tLp);
        texts.addView(textView(L.t(this, titleKey), 15, COL_TEXT, true));
        texts.addView(textView(L.t(this, subKey), 11, Color.argb(190, 255, 255, 255), false));
        b.addView(texts);

        b.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                haptic(v);
                action.run();
            }
        });
        return b;
    }

    // ---------------------------------------------------------------- dialogs

    private void showSettings() {
        ScrollView sv = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(18), dp(20), dp(16));
        sv.addView(root);

        root.addView(textView(L.t(this, "settings_title"), 22, COL_TEXT, true));
        TextView sub = textView(L.t(this, "settings_subtitle"), 12, COL_MUTED, false);
        sub.setPadding(0, dp(2), 0, dp(12));
        root.addView(sub);

        // Connection status card
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setBackground(glassDrawable(20));
        card.setPadding(dp(14), dp(12), dp(14), dp(12));
        card.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        ImageView wifi = new ImageView(this);
        wifi.setImageResource(R.drawable.ic_wifi);
        wifi.setColorFilter(connected ? COL_SUCCESS : COL_WARNING);
        LinearLayout.LayoutParams wLp = lp(dp(24), dp(24));
        wifi.setLayoutParams(wLp);
        card.addView(wifi);

        LinearLayout statusTexts = new LinearLayout(this);
        statusTexts.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams stLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        stLp.leftMargin = dp(12);
        statusTexts.setLayoutParams(stLp);

        dialogConnectionStatus = textView(connected ? L.t(this, "connected") : L.t(this, "not_connected"), 16, COL_TEXT, true);
        dialogConnectionHost = textView(connected ? client.getHost() : L.t(this, "select_device_hint"), 12, COL_MUTED, false);
        statusTexts.addView(dialogConnectionStatus);
        statusTexts.addView(dialogConnectionHost);
        card.addView(statusTexts);
        root.addView(card);

        // Scan button
        scanButton = pillButton(scanningActive ? L.t(this, "scanning") : L.t(this, "scan"), true, 50);
        LinearLayout.LayoutParams scanLp = (LinearLayout.LayoutParams) scanButton.getLayoutParams();
        scanLp.topMargin = dp(12);
        scanButton.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                haptic(v);
                client.scan();
            }
        });
        root.addView(scanButton);

        // Device list
        deviceListContainer = new LinearLayout(this);
        deviceListContainer.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams dlLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dlLp.topMargin = dp(10);
        deviceListContainer.setLayoutParams(dlLp);
        root.addView(deviceListContainer);

        // Manual address
        TextView manualLabel = textView(L.t(this, "manual_address"), 11, COL_MUTED, true);
        manualLabel.setLetterSpacing(0.1f);
        LinearLayout.LayoutParams mlLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        mlLp.topMargin = dp(12);
        manualLabel.setLayoutParams(mlLp);
        root.addView(manualLabel);

        LinearLayout manualRow = new LinearLayout(this);
        manualRow.setOrientation(LinearLayout.HORIZONTAL);
        manualRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams mrLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        mrLp.topMargin = dp(8);
        manualRow.setLayoutParams(mrLp);

        final EditText hostInput = new EditText(this);
        hostInput.setHint("192.168.1.7");
        hostInput.setHintTextColor(Color.argb(140, 153, 168, 189));
        hostInput.setTextColor(COL_TEXT);
        hostInput.setTextSize(15);
        hostInput.setSingleLine(true);
        hostInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        hostInput.setBackground(glassDrawable(14));
        hostInput.setPadding(dp(12), 0, dp(12), 0);
        hostInput.setText(client.getHost().isEmpty() ? "" : client.getHost().replace(":8765", ""));
        LinearLayout.LayoutParams hiLp = new LinearLayout.LayoutParams(0, dp(48), 1f);
        hostInput.setLayoutParams(hiLp);
        manualRow.addView(hostInput);

        TextView connectBtn = pillButton(L.t(this, "connect_btn"), true, 48);
        LinearLayout.LayoutParams cbLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(48));
        cbLp.leftMargin = dp(8);
        connectBtn.setLayoutParams(cbLp);
        connectBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                haptic(v);
                String raw = hostInput.getText().toString();
                String norm = RemoteClient.normalize(raw);
                if (norm.isEmpty()) return;
                deviceName = "";
                autoConnected = true;
                prefs.edit().putString("host", norm).apply();
                client.connect(norm);
            }
        });
        manualRow.addView(connectBtn);
        root.addView(manualRow);

        // Language button
        TextView langBtn = pillButton(L.t(this, "language") + ": " + L.name(L.getLanguage(this)), false, 46);
        LinearLayout.LayoutParams lgLp = (LinearLayout.LayoutParams) langBtn.getLayoutParams();
        lgLp.topMargin = dp(12);
        langBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                haptic(v);
                showLanguageDialog();
            }
        });
        root.addView(langBtn);

        // Info
        TextView infoTitle = textView(L.t(this, "info"), 11, COL_MUTED, true);
        infoTitle.setLetterSpacing(0.1f);
        LinearLayout.LayoutParams itLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        itLp.topMargin = dp(14);
        infoTitle.setLayoutParams(itLp);
        root.addView(infoTitle);
        addInfoRow(root, L.t(this, "info_wifi"));
        addInfoRow(root, L.t(this, "info_accessibility"));
        addInfoRow(root, L.t(this, "info_local"));

        try {
            String vn = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
            TextView ver = textView(L.t(this, "version") + " " + vn, 12, COL_MUTED, false);
            LinearLayout.LayoutParams vLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            vLp.topMargin = dp(8);
            ver.setLayoutParams(vLp);
            root.addView(ver);
        } catch (Exception ignored) {}

        // Existing discovered devices
        for (RemoteClient.Device d : client.getDevices()) addDeviceRow(d);

        settingsDialog = new AlertDialog.Builder(this).setView(sv).create();
        settingsDialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
            public void onDismiss(DialogInterface d) {
                settingsDialog = null;
                deviceListContainer = null;
                scanButton = null;
                dialogConnectionStatus = null;
                dialogConnectionHost = null;
            }
        });
        settingsDialog.show();
    }

    private boolean scanningActive = false;

    private void addInfoRow(LinearLayout parent, String text) {
        TextView tv = textView("•  " + text, 12, COL_MUTED, false);
        tv.setLineSpacing(dp(2), 1f);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(6);
        tv.setLayoutParams(lp);
        parent.addView(tv);
    }

    private void addDeviceRow(final RemoteClient.Device d) {
        if (deviceListContainer == null) return;
        for (int i = 0; i < deviceListContainer.getChildCount(); i++) {
            Object tag = deviceListContainer.getChildAt(i).getTag();
            if (tag instanceof String && tag.equals(d.host)) return;
        }
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setBackground(glassDrawable(16));
        row.setPadding(dp(12), dp(10), dp(12), dp(10));
        LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rLp.topMargin = dp(8);
        row.setLayoutParams(rLp);
        row.setTag(d.host);

        ImageView tvIcon = new ImageView(this);
        tvIcon.setImageResource(R.drawable.ic_tv);
        tvIcon.setColorFilter(COL_CYAN);
        tvIcon.setLayoutParams(lp(dp(22), dp(22)));
        row.addView(tvIcon);

        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams tLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tLp.leftMargin = dp(10);
        texts.setLayoutParams(tLp);
        texts.addView(textView(d.name, 14, COL_TEXT, true));
        texts.addView(textView(d.host, 11, COL_MUTED, false));
        row.addView(texts);

        row.setClickable(true);
        row.setFocusable(true);
        row.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                haptic(v);
                deviceName = d.name;
                autoConnected = true;
                prefs.edit().putString("host", d.host).apply();
                client.connect(d.host);
            }
        });
        deviceListContainer.addView(row);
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
                        if (settingsDialog != null) settingsDialog.dismiss();
                        recreate();
                    }
                })
                .show();
    }

    private void showTextDialog() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(18), dp(20), dp(14));

        root.addView(textView(L.t(this, "text_title"), 20, COL_TEXT, true));
        TextView sub = textView(L.t(this, "text_subtitle"), 12, COL_MUTED, false);
        sub.setPadding(0, dp(2), 0, dp(12));
        root.addView(sub);

        textInput = new EditText(this);
        textInput.setHint(L.t(this, "text_placeholder"));
        textInput.setHintTextColor(Color.argb(140, 153, 168, 189));
        textInput.setTextColor(COL_TEXT);
        textInput.setTextSize(16);
        textInput.setGravity(Gravity.TOP | Gravity.START);
        textInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        textInput.setMinLines(4);
        textInput.setBackground(glassDrawable(18));
        textInput.setPadding(dp(12), dp(10), dp(12), dp(10));
        textInput.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(130)));
        root.addView(textInput);

        LinearLayout row1 = new LinearLayout(this);
        row1.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams r1Lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        r1Lp.topMargin = dp(12);
        row1.setLayoutParams(r1Lp);

        TextView sendBtn = pillButton(L.t(this, "send"), true, 52);
        sendBtn.setLayoutParams(new LinearLayout.LayoutParams(0, dp(52), 1f));
        sendBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                haptic(v);
                if (textDialogStatus != null) textDialogStatus.setText(L.t(MainActivity.this, "sending"));
                client.sendText(textInput.getText().toString());
            }
        });
        row1.addView(sendBtn);

        TextView pasteBtn = pillButton(L.t(this, "paste_send"), false, 52);
        LinearLayout.LayoutParams pbLp = new LinearLayout.LayoutParams(0, dp(52), 1f);
        pbLp.leftMargin = dp(8);
        pasteBtn.setLayoutParams(pbLp);
        pasteBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                haptic(v);
                String clip = readClipboard();
                if (clip == null || clip.isEmpty()) {
                    if (textDialogStatus != null) textDialogStatus.setText(L.t(MainActivity.this, "paste_empty"));
                    return;
                }
                textInput.setText(clip);
                if (textDialogStatus != null) textDialogStatus.setText(L.t(MainActivity.this, "sending"));
                client.sendText(clip);
            }
        });
        row1.addView(pasteBtn);
        root.addView(row1);

        LinearLayout row2 = new LinearLayout(this);
        row2.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams r2Lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        r2Lp.topMargin = dp(8);
        row2.setLayoutParams(r2Lp);

        TextView delBtn = pillButton(L.t(this, "delete"), false, 48);
        delBtn.setLayoutParams(new LinearLayout.LayoutParams(0, dp(48), 1f));
        delBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                haptic(v);
                client.sendKey("backspace");
            }
        });
        row2.addView(delBtn);

        TextView enterBtn = pillButton(L.t(this, "enter"), false, 48);
        LinearLayout.LayoutParams eLp = new LinearLayout.LayoutParams(0, dp(48), 1f);
        eLp.leftMargin = dp(8);
        enterBtn.setLayoutParams(eLp);
        enterBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                haptic(v);
                client.sendKey("enter");
            }
        });
        row2.addView(enterBtn);
        root.addView(row2);

        textDialogStatus = textView("", 12, COL_MUTED, false);
        textDialogStatus.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sLp.topMargin = dp(10);
        textDialogStatus.setLayoutParams(sLp);
        root.addView(textDialogStatus);

        textDialog = new AlertDialog.Builder(this).setView(root).create();
        textDialog.getWindow();
        textDialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
            public void onDismiss(DialogInterface d) {
                textDialog = null;
                textDialogStatus = null;
                textInput = null;
            }
        });
        textDialog.show();
        if (textDialog.getWindow() != null) {
            textDialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
        }
    }

    private void showPadDialog() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(16), dp(18), dp(14));

        root.addView(textView(L.t(this, "touchpad"), 20, COL_TEXT, true));
        TextView sub = textView(L.t(this, "pad_hint"), 12, COL_MUTED, false);
        sub.setPadding(0, dp(2), 0, dp(10));
        root.addView(sub);

        TouchpadView pad = new TouchpadView(this);
        pad.setHint(L.t(this, "pad_drag"));
        pad.setListener(new TouchpadView.Listener() {
            public void onMove(int dx, int dy) {
                client.mouse(dx, dy, false);
            }
            public void onClick() {
                client.mouse(0, 0, true);
                if (footerStatus != null) footerStatus.setText(L.t(MainActivity.this, "tap"));
            }
        });
        root.addView(pad, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(420)));

        padDialog = new AlertDialog.Builder(this).setView(root).create();
        padDialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
            public void onDismiss(DialogInterface d) { padDialog = null; }
        });
        padDialog.show();
    }

    private String readClipboard() {
        try {
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm == null || !cm.hasPrimaryClip()) return null;
            ClipData clip = cm.getPrimaryClip();
            if (clip == null || clip.getItemCount() == 0) return null;
            CharSequence cs = clip.getItemAt(0).coerceToText(this);
            return cs == null ? null : cs.toString();
        } catch (Throwable t) {
            return null;
        }
    }

    // ---------------------------------------------------------------- callbacks

    @Override
    public void onConnection(boolean ok, String host) {
        connected = ok;
        if (ok) {
            autoConnected = true;
            prefs.edit().putString("host", host).apply();
        }
        updateHeader();
        if (footerStatus != null) {
            footerStatus.setText(ok ? L.t(this, "connected_ok") : L.t(this, "cannot_connect"));
        }
        if (dialogConnectionStatus != null) {
            dialogConnectionStatus.setText(ok ? L.t(this, "connected") : L.t(this, "not_connected"));
        }
        if (dialogConnectionHost != null) {
            dialogConnectionHost.setText(ok ? host : L.t(this, "select_device_hint"));
        }
    }

    @Override
    public void onTextResult(boolean ok) {
        String msg = ok ? L.t(this, "sent") : L.t(this, "error");
        if (textDialogStatus != null) textDialogStatus.setText(msg);
        if (footerStatus != null) footerStatus.setText(msg);
    }

    @Override
    public void onKeyResult(String key, boolean ok) {
        if (footerStatus != null) footerStatus.setText(L.t(this, "key_prefix") + ": " + key);
    }

    @Override
    public void onDevice(final RemoteClient.Device device) {
        addDeviceRow(device);
        if (!connected && !autoConnected) {
            autoConnected = true;
            deviceName = device.name;
            client.connect(device.host);
        }
        if (deviceListContainer != null) {
            subtitleView.setText(device.name);
        }
    }

    @Override
    public void onScan(boolean scanning) {
        scanningActive = scanning;
        if (scanButton != null) {
            scanButton.setText(scanning ? L.t(this, "scanning") : L.t(this, "scan"));
        }
    }

    private void updateHeader() {
        if (subtitleView != null) {
            subtitleView.setText(connected ? (deviceName.isEmpty() ? client.getHost() : deviceName) : L.t(this, "not_connected"));
        }
        if (statusPillText != null) {
            statusPillText.setText(connected ? L.t(this, "connected") : L.t(this, "connect"));
        }
        if (statusDot != null) {
            statusDot.setBackground(circleDrawable(connected ? COL_SUCCESS : COL_WARNING));
        }
    }
}
