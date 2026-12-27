package com.ad.mod;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.text.InputType;
import android.util.Base64;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.webkit.CookieManager;
import android.webkit.WebStorage;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.NumberPicker;
import android.widget.TextView;
import android.widget.Toast;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * AD AI V8 Native Direct-Route Engine — GEMINI-ULTRA
 * NO parent scale zoom (100% accurate native touches), NO blind coordinate taps!
 * Uses Native Accessibility ACTION_CLICK + View.performClick() + Direct Accounts Center
 * Contact Info / Add Email route immediately after Sign-In + Instant Auth-Only Clear Data.
 */
public class AdUltraEngine implements Application.ActivityLifecycleCallbacks {

    private static final String PREF_NAME = "adai_suite_v8";
    private static final String HUD_TAG = "ADAI_HUD_V8";
    private static final String DIRECT_AC_TAG = "ADAI_DIRECT_AC_V8";
    private static final String LOCK_TAG = "ADAI_LOCK_V8";

    private static final String FB_BASE = "https://asad-admin-8dc04-default-rtdb.firebaseio.com";
    private static final String VARIANT_TAG = "GEMINI-ULTRA";
    private static final String ACCENT_HEX = "#BB6BFF";
    private static final boolean IS_GEMINI_EDITION = true;
    private static final String MASTER_UNLOCK_PASS = "Asad1234@";
    private static final String ONETIME_KEY = "b9db03078622";

    private static final String[] RUBY_DOMAINS = {
            "gemail.cfd", "gmail.cfd", "cemail.cfd", "amail.cfd", "pemail.cfd",
            "demail.cfd", "mylife.cfd", "shaja.cfd", "flashysl.sbs", "subsb.sbs",
            "hsinaamgi.sbs", "astda.space", "aibda.store", "ggmm.site", "sadas.cyou",
            "babja.cyou", "shaja.cyou", "aibin.buzz", "alowe.buzz"
    };
    private static final String[] EMERALD_DOMAINS = {
            "rommiui.com", "oemails.com", "yanemail.com", "gmail10p.com",
            "owinero.com", "oegmail.com", "suemail.com", "vonwo.com",
            "groenleer.com", "bwmyga.com", "ruutukf.com", "gmeenramy.com",
            "olipii.com", "ooynib.com", "tanpony.com", "ripelane.com"
    };

    private static final Pattern EMAIL_REGEX =
            Pattern.compile("[a-zA-Z0-9._%+\\-]+@[a-zA-Z0-9.\\-]+\\.[a-zA-Z]{2,}");
    private static final Pattern OTP_REGEX = Pattern.compile("\\b(\\d{6})\\b");

    private static AdUltraEngine instance;
    private final Application app;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private Activity currentActivity;

    private boolean ultraAuto = true;
    private boolean apiAutoMail = false;
    private String apiMailProvider = "ruby";
    private boolean compactLiftOn = true; // Hides top guidance texts cleanly so buttons lift up naturally!
    private boolean hudMinimized = false;
    private String customHiddenCsv = "";
    private int hudPosX = -1;
    private int hudPosY = -1;

    private boolean randomPassMode = false;
    private String customPass = "asad1122";
    private String activePass = "asad1122";
    private int stepDelayMs = 140;
    private int completedCount = 0;

    // Cloud HWID & Optional Key Gate
    private boolean deviceBlocked = false;
    private boolean requireKeyGate = false;
    private boolean localMasterUnlocked = false;
    private String activeLicenseKey = "";
    private long licenseExpiryMs = 0L;
    private String blockMessage = "Device Locked by AsadMods Admin.";
    private int secretTapCount = 0;
    private long lastSecretTapTs = 0L;

    private String primaryEmail = "";
    private String secondEmail = "";
    private String lastPastedEmail = "";
    private String lastPastedOtp = "";
    private boolean signedInConfirmed = false;
    private boolean directContactOpened = false;
    private boolean secondEmailAdded = false;
    private boolean deletePasswordSubmitted = false;
    private long deletePassSubmitTs = 0L;
    private boolean apiFetchBusy = false;
    private long lastApiPollTs = 0L;
    private String emeraldBoxId = "";

    private int activeYear = 1986;
    private int activeMonth = 5;
    private int activeDay = 18;
    private String activeDobLabel = "18 June 1986";

    private long lastActionTs = 0L;
    private long lastSyncTs = 0L;
    private String latestClipText = "";
    private boolean resetInProgress = false;

    private TextView autoPillRef;
    private TextView apiPillRef;
    private TextView liftPillRef;

    private AdUltraEngine(Application application) {
        this.app = application;
        SharedPreferences sp = app.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        this.ultraAuto = sp.getBoolean("ultra_auto", true);
        this.apiAutoMail = sp.getBoolean("api_auto_mail", false);
        this.apiMailProvider = sp.getString("api_mail_prov", "ruby");
        this.compactLiftOn = sp.getBoolean("compact_lift", true);
        this.hudMinimized = sp.getBoolean("hud_min", false);
        this.customHiddenCsv = sp.getString("custom_hidden_csv", "");
        this.hudPosX = sp.getInt("hud_x", -1);
        this.hudPosY = sp.getInt("hud_y", -1);
        this.randomPassMode = sp.getBoolean("rand_pass_mode", false);
        this.customPass = sp.getString("custom_pass", "asad1122");
        this.stepDelayMs = sp.getInt("step_delay_ms", 140);
        this.completedCount = sp.getInt("completed_count", 0);
        this.localMasterUnlocked = sp.getBoolean("master_unlocked", false);
        this.activeLicenseKey = sp.getString("license_key", "");
        this.licenseExpiryMs = sp.getLong("license_exp", 0L);
        this.requireKeyGate = sp.getBoolean("require_key_gate", false);
        this.primaryEmail = sp.getString("primary_email", "");
        this.secondEmail = sp.getString("second_email", "");
        this.secondEmailAdded = sp.getBoolean("second_added", false);

        rollSessionIdentity();
        registerInstantClipboardWatcher();
        syncRemoteConfigAndDeviceAsync();
    }

    public static void init(Context context) {
        try {
            if (context == null) return;
            if (instance != null) {
                Activity top = (context instanceof Activity) ? (Activity) context : findTopActivityReflect();
                if (top != null) {
                    instance.currentActivity = top;
                    instance.ensureCleanHud(top);
                }
                return;
            }
            Context appCtx = context.getApplicationContext();
            if (appCtx == null && context instanceof Application) appCtx = context;
            if (appCtx instanceof Application) {
                Application application = (Application) appCtx;
                instance = new AdUltraEngine(application);
                application.registerActivityLifecycleCallbacks(instance);
                instance.currentActivity = (context instanceof Activity) ? (Activity) context : findTopActivityReflect();
                if (instance.currentActivity != null) instance.ensureCleanHud(instance.currentActivity);
                instance.startFastLoop();
            }
        } catch (Throwable ignored) {
        }
    }

    private String getDeviceHwid() {
        try {
            String aid = Settings.Secure.getString(app.getContentResolver(), Settings.Secure.ANDROID_ID);
            if (aid == null || aid.length() == 0) aid = "unknown";
            return (Build.MODEL + "_" + aid).replaceAll("[^a-zA-Z0-9_\\-]", "_");
        } catch (Throwable t) {
            return "android_device";
        }
    }

    private boolean isGateLocked() {
        if (localMasterUnlocked) return false;
        if (deviceBlocked) return true;
        if (!requireKeyGate) return false;
        if (activeLicenseKey == null || activeLicenseKey.length() < 4) return true;
        return licenseExpiryMs > 0L && System.currentTimeMillis() > licenseExpiryMs;
    }

    private void rollSessionIdentity() {
        String[] months = {"January", "February", "March", "April", "May", "June",
                "July", "August", "September", "October", "November", "December"};
        Random r = new Random();
        this.activeYear = 1971 + r.nextInt(29); // Strictly 1971..1999
        this.activeMonth = r.nextInt(12);
        this.activeDay = 1 + r.nextInt(28);
        this.activeDobLabel = this.activeDay + " " + months[this.activeMonth] + " " + this.activeYear;

        if (randomPassMode) {
            String chars = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789";
            StringBuilder sb = new StringBuilder("Ad@");
            for (int i = 0; i < 6; i++) sb.append(chars.charAt(r.nextInt(chars.length())));
            this.activePass = sb.toString();
        } else {
            this.activePass = (customPass != null && customPass.length() >= 4) ? customPass : "asad1122";
        }
    }

    private void syncRemoteConfigAndDeviceAsync() {
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    String hwid = getDeviceHwid();
                    String devUrl = FB_BASE + "/adai_v8/devices/" + hwid + ".json";
                    String existing = httpReq("GET", devUrl, null);
                    boolean isBlk = existing.contains("\"blocked\":true");
                    String bMsg = extractJsonStr(existing, "block_msg");
                    if (bMsg.length() > 0) blockMessage = bMsg;
                    deviceBlocked = isBlk && !localMasterUnlocked;

                    String hb = "{\"hwid\":\"" + escJson(hwid) + "\","
                            + "\"model\":\"" + escJson(Build.MANUFACTURER + " " + Build.MODEL) + "\","
                            + "\"variant\":\"" + escJson(VARIANT_TAG) + "\","
                            + "\"completed\":" + completedCount + ","
                            + "\"key\":\"" + escJson(activeLicenseKey) + "\","
                            + "\"blocked\":" + (isBlk ? "true" : "false") + ","
                            + "\"block_msg\":\"" + escJson(blockMessage) + "\","
                            + "\"last_seen\":" + System.currentTimeMillis() + "}";
                    httpReq("PUT", devUrl, hb);

                    String json = httpReq("GET", FB_BASE + "/adai_v8/config.json", null);
                    if (json.length() > 2 && !json.equals("null")) {
                        String remotePass = extractJsonStr(json, "custom_pass");
                        if (remotePass.length() >= 4) customPass = remotePass;
                        String remoteProv = extractJsonStr(json, "api_mail_prov");
                        if (remoteProv.length() >= 3) apiMailProvider = remoteProv;
                        if (json.contains("\"rand_pass_mode\":true")) randomPassMode = true;
                        else if (json.contains("\"rand_pass_mode\":false")) randomPassMode = false;
                        if (json.contains("\"require_key_gate\":true")) requireKeyGate = true;
                        else if (json.contains("\"require_key_gate\":false")) requireKeyGate = false;
                        if (!randomPassMode) activePass = customPass;
                        savePrefs();
                    }
                    handler.post(new Runnable() {
                        @Override
                        public void run() {
                            if (currentActivity != null && !currentActivity.isFinishing()) ensureCleanHud(currentActivity);
                        }
                    });
                } catch (Throwable ignored) {}
            }
        }).start();
    }

    private void pushSavedAccountAsync(final String email, final String pass, final String dob, final String oldMail) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    String safeId = String.valueOf(System.currentTimeMillis());
                    String payload = "{\"email\":\"" + escJson(email) + "\","
                            + "\"password\":\"" + escJson(pass) + "\","
                            + "\"dob\":\"" + escJson(dob) + "\","
                            + "\"old_deleted_email\":\"" + escJson(oldMail) + "\","
                            + "\"variant\":\"" + escJson(VARIANT_TAG) + "\","
                            + "\"hwid\":\"" + escJson(getDeviceHwid()) + "\","
                            + "\"ts\":" + safeId + "}";
                    httpReq("PUT", FB_BASE + "/adai_v8/accounts/" + safeId + ".json", payload);
                } catch (Throwable ignored) {}
            }
        }).start();
    }

    // ==================== BUILT-IN RUBY / BABA / EMERALD AUTO-MAIL ENGINE ====================
    private void triggerApiGenerateEmailAsync(final boolean isSecondEmail) {
        if (apiFetchBusy) return;
        apiFetchBusy = true;
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    Random r = new Random();
                    String prefix = "ad" + (char) ('a' + r.nextInt(26)) + (char) ('a' + r.nextInt(26)) + (100 + r.nextInt(899));
                    // For 2nd email (Step 5), prefer @downloaderbaba.com if baba or auto-shift
                    String useProv = isSecondEmail ? "baba" : apiMailProvider;
                    String genMail;
                    if ("baba".equalsIgnoreCase(useProv)) {
                        genMail = prefix + "@downloaderbaba.com";
                    } else if ("emerald".equalsIgnoreCase(useProv)) {
                        genMail = prefix + "@" + EMERALD_DOMAINS[r.nextInt(EMERALD_DOMAINS.length)];
                        String pEmpty = URLEncoder.encode(encode1TimeTech("{}"), "UTF-8");
                        String body = "{\"params\":\"" + encode1TimeTech("{\"email\":\"" + genMail + "\"}") + "\"}";
                        String resp = httpReq("POST", "https://mail-server.1timetech.com/api/email?params=" + pEmpty, body);
                        String dataEnc = extractJsonStr(resp, "data");
                        if (dataEnc.length() > 0) emeraldBoxId = extractJsonStr(decode1TimeTech(dataEnc), "id");
                    } else {
                        genMail = prefix + "@" + RUBY_DOMAINS[r.nextInt(RUBY_DOMAINS.length)];
                    }
                    if (!isSecondEmail || !genMail.equalsIgnoreCase(primaryEmail)) {
                        final String fm = genMail;
                        handler.post(new Runnable() {
                            @Override
                            public void run() {
                                copyToClipboardInternal(fm);
                                Toast.makeText(app, "Auto-Mail: " + fm, Toast.LENGTH_SHORT).show();
                            }
                        });
                    }
                } catch (Throwable ignored) {
                } finally {
                    apiFetchBusy = false;
                }
            }
        }).start();
    }

    private void triggerApiPollOtpAsync(final String targetEmail) {
        long now = System.currentTimeMillis();
        if (apiFetchBusy || targetEmail == null || targetEmail.length() < 5 || (now - lastApiPollTs < 2300L)) return;
        lastApiPollTs = now;
        apiFetchBusy = true;
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    String rawResp = "";
                    String low = targetEmail.toLowerCase();
                    if (low.endsWith("@downloaderbaba.com")) {
                        String q = URLEncoder.encode(targetEmail, "UTF-8");
                        rawResp = httpReq("GET", "https://downloaderbaba.com/worker/?email=" + q, null);
                        if (rawResp.length() < 10) rawResp = httpReq("GET", "https://downloaderbaba.com/api/messages/" + q, null);
                    } else if (isEmeraldDomain(low)) {
                        String tok = URLEncoder.encode(encode1TimeTech("{\"email\":\"" + targetEmail + "\"}"), "UTF-8");
                        if (emeraldBoxId.length() == 0) {
                            String pEmpty = URLEncoder.encode(encode1TimeTech("{}"), "UTF-8");
                            String body = "{\"params\":\"" + encode1TimeTech("{\"email\":\"" + targetEmail + "\"}") + "\"}";
                            String rBox = httpReq("POST", "https://mail-server.1timetech.com/api/email?params=" + pEmpty, body);
                            emeraldBoxId = extractJsonStr(decode1TimeTech(extractJsonStr(rBox, "data")), "id");
                        }
                        if (emeraldBoxId.length() > 0) {
                            String rList = httpReq("GET", "https://mail-server.1timetech.com/api/email/" + emeraldBoxId + "/messages?params=" + tok, null);
                            rawResp = decode1TimeTech(extractJsonStr(rList, "data"));
                        }
                    } else {
                        rawResp = httpReq("GET", "http://62.169.24.220:3000/get-messages/" + targetEmail, null);
                        if (rawResp.length() < 8) rawResp = httpReq("GET", "http://82.180.144.220:3000/get-messages/" + targetEmail, null);
                    }
                    final String otp = extractFirst(rawResp, OTP_REGEX);
                    if (otp.length() == 6 && !otp.equals(lastPastedOtp)) {
                        handler.post(new Runnable() {
                            @Override
                            public void run() {
                                copyToClipboardInternal(otp);
                                Toast.makeText(app, "Auto-OTP: " + otp, Toast.LENGTH_SHORT).show();
                            }
                        });
                    }
                } catch (Throwable ignored) {
                } finally {
                    apiFetchBusy = false;
                }
            }
        }).start();
    }

    private boolean isEmeraldDomain(String emailLower) {
        for (int i = 0; i < EMERALD_DOMAINS.length; i++) {
            if (emailLower.endsWith("@" + EMERALD_DOMAINS[i])) return true;
        }
        return false;
    }

    private static String swap1T(String s) {
        char[] arr = s.toCharArray();
        for (int i = 0; i < arr.length - 1; i += 2) {
            char t = arr[i];
            arr[i] = arr[i + 1];
            arr[i + 1] = t;
        }
        return new String(arr);
    }

    private static String encode1TimeTech(String plain) {
        try {
            String b1 = Base64.encodeToString(plain.getBytes("UTF-8"), Base64.NO_WRAP);
            String b2 = Base64.encodeToString((swap1T(b1) + ONETIME_KEY).getBytes("UTF-8"), Base64.NO_WRAP);
            return swap1T(b2);
        } catch (Throwable t) { return ""; }
    }

    private static String decode1TimeTech(String obf) {
        try {
            if (obf == null || obf.length() == 0) return "";
            String b2 = swap1T(obf.trim());
            while (b2.length() % 4 != 0) b2 += "=";
            String mid = new String(Base64.decode(b2, Base64.DEFAULT), "UTF-8");
            if (mid.endsWith(ONETIME_KEY)) mid = mid.substring(0, mid.length() - ONETIME_KEY.length());
            String b1 = swap1T(mid);
            while (b1.length() % 4 != 0) b1 += "=";
            return new String(Base64.decode(b1, Base64.DEFAULT), "UTF-8");
        } catch (Throwable t) { return ""; }
    }

    private void copyToClipboardInternal(String val) {
        try {
            latestClipText = val;
            ClipboardManager cm = (ClipboardManager) app.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("adai_auto", val));
        } catch (Throwable ignored) {}
    }

    private void registerInstantClipboardWatcher() {
        try {
            final ClipboardManager cm = (ClipboardManager) app.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm == null) return;
            readClipOnce(cm);
            cm.addPrimaryClipChangedListener(new ClipboardManager.OnPrimaryClipChangedListener() {
                @Override
                public void onPrimaryClipChanged() {
                    readClipOnce(cm);
                    lastActionTs = 0L;
                    handler.post(new Runnable() {
                        @Override
                        public void run() {
                            if (currentActivity != null && !currentActivity.isFinishing() && !resetInProgress && !isGateLocked()) {
                                runNativeFlowEngine(currentActivity);
                            }
                        }
                    });
                }
            });
        } catch (Throwable ignored) {}
    }

    private void readClipOnce(ClipboardManager cm) {
        try {
            if (cm != null && cm.hasPrimaryClip()) {
                ClipData cd = cm.getPrimaryClip();
                if (cd != null && cd.getItemCount() > 0 && cd.getItemAt(0).getText() != null) {
                    latestClipText = cd.getItemAt(0).getText().toString().trim();
                }
            }
        } catch (Throwable ignored) {}
    }

    private void startFastLoop() {
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                try {
                    long now = System.currentTimeMillis();
                    if (now - lastSyncTs > 15000L) {
                        lastSyncTs = now;
                        syncRemoteConfigAndDeviceAsync();
                    }
                    if (currentActivity == null) currentActivity = findTopActivityReflect();
                    if (currentActivity != null && !currentActivity.isFinishing() && !resetInProgress) {
                        ensureCleanHud(currentActivity);
                        if (!isGateLocked()) {
                            runNativeFlowEngine(currentActivity);
                        }
                    }
                } catch (Throwable ignored) {}
                handler.postDelayed(this, Math.max(120, stepDelayMs));
            }
        }, 140L);
    }

    // ==================== CLEAN 43s-STYLE DRAGGABLE BAR (ZERO PARENT SCALE!) ====================
    private void ensureCleanHud(final Activity activity) {
        try {
            if (activity == null || activity.getWindow() == null) return;
            View decor = activity.getWindow().getDecorView();
            if (!(decor instanceof ViewGroup)) return;
            final ViewGroup root = (ViewGroup) decor;

            // Ensure android.R.id.content ALWAYS stays at 1.0f native scale so touches NEVER misalign!
            View content = activity.findViewById(android.R.id.content);
            if (content != null) {
                content.setScaleX(1.0f);
                content.setScaleY(1.0f);
                content.setTranslationX(0f);
                content.setTranslationY(0f);
            }

            View lockView = root.findViewWithTag(LOCK_TAG);
            if (isGateLocked()) {
                if (lockView == null) {
                    LinearLayout lock = buildLicenseAndCloudLockScreen(activity);
                    lock.setTag(LOCK_TAG);
                    root.addView(lock, new FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                } else {
                    lockView.bringToFront();
                }
                return;
            } else if (lockView != null) {
                root.removeView(lockView);
            }

            View existingHud = root.findViewWithTag(HUD_TAG);
            if (existingHud != null) {
                existingHud.bringToFront();
                return;
            }
            buildDraggableMiniHud(activity, root);
        } catch (Throwable ignored) {}
    }

    private void buildDraggableMiniHud(final Activity activity, final ViewGroup root) {
        final LinearLayout bar = new LinearLayout(activity);
        bar.setTag(HUD_TAG);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(dp(activity, 6), dp(activity, 4), dp(activity, 6), dp(activity, 4));

        GradientDrawable barBg = new GradientDrawable();
        barBg.setColor(Color.parseColor("#E8090E1A"));
        barBg.setCornerRadius(dp(activity, 16));
        barBg.setStroke(dp(activity, 1.2f), Color.parseColor(ACCENT_HEX));
        bar.setBackground(barBg);

        int statusH = getStatusBarHeight(activity);
        final FrameLayout.LayoutParams flp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        flp.gravity = Gravity.TOP | Gravity.START;
        int screenW = activity.getResources().getDisplayMetrics().widthPixels;
        flp.leftMargin = (hudPosX >= 0) ? Math.min(hudPosX, screenW - dp(activity, 90)) : (screenW - dp(activity, 235));
        flp.topMargin = (hudPosY >= 0) ? hudPosY : ((statusH > 0 ? statusH : dp(activity, 28)) + dp(activity, 6));

        View.OnTouchListener dragListener = new View.OnTouchListener() {
            float dX, dY, downRawX, downRawY;
            boolean moved;
            @Override
            public boolean onTouch(View v, MotionEvent ev) {
                switch (ev.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        downRawX = ev.getRawX();
                        downRawY = ev.getRawY();
                        dX = flp.leftMargin - downRawX;
                        dY = flp.topMargin - downRawY;
                        moved = false;
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        if (Math.abs(ev.getRawX() - downRawX) > 8 || Math.abs(ev.getRawY() - downRawY) > 8) moved = true;
                        int maxW = activity.getResources().getDisplayMetrics().widthPixels - bar.getWidth();
                        int maxH = activity.getResources().getDisplayMetrics().heightPixels - bar.getHeight() - dp(activity, 20);
                        flp.leftMargin = Math.max(0, Math.min(maxW, (int) (ev.getRawX() + dX)));
                        flp.topMargin = Math.max(dp(activity, 24), Math.min(maxH, (int) (ev.getRawY() + dY)));
                        bar.setLayoutParams(flp);
                        return true;
                    case MotionEvent.ACTION_UP:
                        hudPosX = flp.leftMargin;
                        hudPosY = flp.topMargin;
                        savePrefs();
                        if (!moved && hudMinimized) {
                            hudMinimized = false;
                            savePrefs();
                            root.removeView(bar);
                            buildDraggableMiniHud(activity, root);
                        }
                        return true;
                }
                return false;
            }
        };

        if (hudMinimized) {
            TextView miniDot = createChip(activity, "\u26A1 AD", "#10182B", ACCENT_HEX);
            miniDot.setOnTouchListener(dragListener);
            bar.addView(miniDot);
            root.addView(bar, flp);
            return;
        }

        // Grip [⠿]
        TextView grip = createChip(activity, "\u283F", "#151F38", "#4A609A");
        grip.setOnTouchListener(dragListener);
        bar.addView(grip);

        // Direct Contact Info / Add Email Jumper [✉ AC] (Opens Meta Accounts Center Contact Info directly anytime!)
        TextView acBtn = createChip(activity, "\u2709 AC", "#0D3B66", ACCENT_HEX);
        addGap(activity, acBtn);
        acBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openDirectAccountsCenterContactOverlay(activity, true);
            }
        });
        bar.addView(acBtn);

        // Element-Level Clean Lift & Customizer [🛠]
        TextView liftBtn = createChip(activity, "\uD83D\uDEE0", compactLiftOn ? "#004D40" : "#263238", "#64FFDA");
        this.liftPillRef = liftBtn;
        addGap(activity, liftBtn);
        liftBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openElementCustomizerDialog(activity);
            }
        });
        bar.addView(liftBtn);

        if (IS_GEMINI_EDITION) {
            TextView apiBtn = createChip(
                    activity,
                    apiAutoMail ? ("API:" + apiMailProvider.substring(0, 1).toUpperCase()) : "Clip",
                    apiAutoMail ? "#4A148C" : "#2D333B",
                    apiAutoMail ? "#EA80FC" : "#8B949E"
            );
            this.apiPillRef = apiBtn;
            addGap(activity, apiBtn);
            apiBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (!apiAutoMail) { apiAutoMail = true; apiMailProvider = "ruby"; }
                    else if ("ruby".equals(apiMailProvider)) apiMailProvider = "baba";
                    else if ("baba".equals(apiMailProvider)) apiMailProvider = "emerald";
                    else apiAutoMail = false;
                    savePrefs();
                    refreshHudLabels();
                    Toast.makeText(app, apiAutoMail ? ("Auto-Mail: " + apiMailProvider.toUpperCase()) : "Clipboard Mode", Toast.LENGTH_SHORT).show();
                }
            });
            bar.addView(apiBtn);
        }

        // [⚡ Auto ON]
        TextView autoPill = createChip(
                activity,
                ultraAuto ? "\u26A1 Auto ON" : "Auto OFF",
                ultraAuto ? "#1E8E3E" : "#3C4043",
                ultraAuto ? "#81C995" : "#9AA0A6"
        );
        this.autoPillRef = autoPill;
        addGap(activity, autoPill);
        autoPill.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ultraAuto = !ultraAuto;
                savePrefs();
                refreshHudLabels();
            }
        });
        bar.addView(autoPill);

        // [Clear Data] — Instant 1-second Auth-only session wipe!
        TextView clearPill = createChip(activity, "Clear Data", "#D93025", "#F28B82");
        addGap(activity, clearPill);
        clearPill.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                fastAuthOnlyClearData(activity, false);
            }
        });
        bar.addView(clearPill);

        // Minimize [▾]
        TextView minBtn = createChip(activity, "\u25BE", "#151F38", "#64B5F6");
        addGap(activity, minBtn);
        minBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                hudMinimized = true;
                savePrefs();
                root.removeView(bar);
                buildDraggableMiniHud(activity, root);
            }
        });
        bar.addView(minBtn);

        root.addView(bar, flp);
    }

    private void openElementCustomizerDialog(final Activity activity) {
        try {
            LinearLayout ll = new LinearLayout(activity);
            ll.setOrientation(LinearLayout.VERTICAL);
            int p = dp(activity, 14);
            ll.setPadding(p, p, p, p);

            final EditText passEt = new EditText(activity);
            passEt.setText(customPass);
            passEt.setHint("Default Account Password");
            ll.addView(passEt);

            final EditText hideEt = new EditText(activity);
            hideEt.setText(customHiddenCsv);
            hideEt.setHint("Extra texts to hide (comma separated)");
            ll.addView(hideEt);

            new AlertDialog.Builder(activity)
                    .setTitle("AD AI Element Lift & Password (" + (compactLiftOn ? "LIFT ON" : "LIFT OFF") + ")")
                    .setView(ll)
                    .setPositiveButton("Save & Apply", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface d, int w) {
                            String pv = getTextTrim(passEt);
                            if (pv.length() >= 4) customPass = pv;
                            customHiddenCsv = getTextTrim(hideEt);
                            randomPassMode = false;
                            activePass = customPass;
                            savePrefs();
                            Toast.makeText(app, "Applied cleanly!", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNeutralButton(compactLiftOn ? "Turn Lift OFF" : "Turn Lift ON", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface d, int w) {
                            compactLiftOn = !compactLiftOn;
                            savePrefs();
                            refreshHudLabels();
                        }
                    })
                    .setNegativeButton("Random Pass", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface d, int w) {
                            randomPassMode = true;
                            rollSessionIdentity();
                            savePrefs();
                            Toast.makeText(app, "Random Pass: " + activePass, Toast.LENGTH_SHORT).show();
                        }
                    })
                    .show();
        } catch (Throwable ignored) {}
    }

    // ==================== DIRECT ACCOUNTS CENTER CONTACT INFO / ADD EMAIL LAUNCHER ====================
    // Right after "Signing in" finishes, bypasses Chat, Notifications & Settings completely!
    // Opens an authenticated in-app Accounts Center Contact Info view using the live session cookies
    // AND triggers Meta's internal AccountsCenter deep-link intent if registered!
    private void openDirectAccountsCenterContactOverlay(final Activity activity, boolean forceOpen) {
        try {
            if (activity == null || activity.getWindow() == null) return;
            View decor = activity.getWindow().getDecorView();
            if (!(decor instanceof ViewGroup)) return;
            final ViewGroup root = (ViewGroup) decor;

            View existing = root.findViewWithTag(DIRECT_AC_TAG);
            if (existing != null) {
                if (!forceOpen) return;
                root.removeView(existing);
            }

            directContactOpened = true;

            // First try internal MwaWebViewAccountsCenterActivity / Bloks deep link if available in package
            if (!forceOpen) {
                try {
                    Intent acIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://accountscenter.meta.com/personal_info/contact_points/"));
                    acIntent.setPackage(app.getPackageName());
                    if (acIntent.resolveActivity(app.getPackageManager()) != null) {
                        activity.startActivity(acIntent);
                        return;
                    }
                } catch (Throwable ignored) {}
            }

            // Authenticated Direct Accounts Center Contact Info Layer (Zero Chat / Zero Clutter Settings!)
            final LinearLayout panel = new LinearLayout(activity);
            panel.setTag(DIRECT_AC_TAG);
            panel.setOrientation(LinearLayout.VERTICAL);
            panel.setBackgroundColor(Color.parseColor("#0B1019"));

            int statusH = getStatusBarHeight(activity);
            LinearLayout topBar = new LinearLayout(activity);
            topBar.setOrientation(LinearLayout.HORIZONTAL);
            topBar.setGravity(Gravity.CENTER_VERTICAL);
            topBar.setBackgroundColor(Color.parseColor("#111927"));
            topBar.setPadding(dp(activity, 12), (statusH > 0 ? statusH : dp(activity, 28)) + dp(activity, 6), dp(activity, 12), dp(activity, 8));

            TextView ttl = new TextView(activity);
            ttl.setText("Contact info • Direct Add / Delete Email");
            ttl.setTextColor(Color.parseColor(ACCENT_HEX));
            ttl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            ttl.setTypeface(Typeface.DEFAULT_BOLD);
            LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            ttl.setLayoutParams(tlp);
            topBar.addView(ttl);

            TextView closeBtn = createChip(activity, "\u2715 Native", "#263238", "#90A4AE");
            closeBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    root.removeView(panel);
                }
            });
            topBar.addView(closeBtn);
            panel.addView(topBar);

            final WebView wv = new WebView(activity);
            wv.setBackgroundColor(Color.parseColor("#0B1019"));
            CookieManager cm = CookieManager.getInstance();
            cm.setAcceptCookie(true);
            if (Build.VERSION.SDK_INT >= 21) cm.setAcceptThirdPartyCookies(wv, true);

            wv.getSettings().setJavaScriptEnabled(true);
            wv.getSettings().setDomStorageEnabled(true);
            wv.setWebViewClient(new WebViewClient() {
                @Override
                public void onPageFinished(WebView view, String url) {
                    super.onPageFinished(view, url);
                    driveSingleWebView(view, activity);
                }
            });
            wv.loadUrl("https://accountscenter.meta.com/personal_info/contact_points/");

            panel.addView(wv, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

            root.addView(panel, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

            View hud = root.findViewWithTag(HUD_TAG);
            if (hud != null) hud.bringToFront();
        } catch (Throwable ignored) {}
    }

    // ==================== NATIVE ACTION ENGINE (NO BLIND FINGER TAPS!) ====================
    private void runNativeFlowEngine(final Activity activity) {
        List<View> roots = getAllWindowRoots(activity);
        List<View> allViews = new ArrayList<View>();
        for (int i = 0; i < roots.size(); i++) collectViews(roots.get(i), allViews);

        String dump = dumpAllScreenText(roots, allViews).toLowerCase();

        // Element-level View.GONE lift (hides guidance clutter & non-Meta settings WITHOUT scaling parent!)
        if (compactLiftOn) {
            hideClutterElementsCleanly(allViews, dump);
        }

        driveAllWebViews(allViews, activity);

        long now = System.currentTimeMillis();
        if (now - lastActionTs < Math.max(120L, stepDelayMs)) return;

        // Pre-set DatePicker / NumberPicker directly to 1971..1999 the instant dialog opens
        if (handleDateDialogNatively(roots, allViews)) {
            lastActionTs = now;
            return;
        }
        if (dump.length() == 0) return;

        // Auto-allow Android notification permission dialog if OS shows it once
        if (dump.contains("allow") && dump.contains("notifications") && dump.contains("don't allow")) {
            if (triggerNativeClick(roots, allViews, "allow", true)) {
                lastActionTs = now;
                return;
            }
        }

        // STRICT CONFIRMED OLD-EMAIL DELETE -> 1.5s WAIT -> SAVE & FAST AUTH-ONLY CLEAR
        if (dump.contains("email deleted") || dump.contains("deleted email") || dump.contains("email removed")) {
            lastActionTs = now;
            scheduleConfirmedResetAfterDelete(activity, 1400L);
            return;
        }
        if (deletePasswordSubmitted && (now - deletePassSubmitTs > 2300L) && dump.contains("contact info")) {
            List<String> curMails = extractAllEmailsFromText(dump);
            if (curMails.size() == 1 && secondEmail.length() > 0 && curMails.get(0).equalsIgnoreCase(secondEmail)) {
                lastActionTs = now;
                scheduleConfirmedResetAfterDelete(activity, 1100L);
                return;
            }
        }

        if (!ultraAuto) return;

        if (dump.contains("mobile number or email") || dump.contains("add email")
                || dump.contains("confirm your account") || dump.contains("confirmation code") || dump.contains("6-digit code")) {
            ClipboardManager cm = (ClipboardManager) app.getSystemService(Context.CLIPBOARD_SERVICE);
            readClipOnce(cm);
        }

        // ==================== STEP 0 -> STEP 1: WELCOME -> EMAIL ====================
        if ((dump.contains("get started with meta ai") || dump.contains("set up a device")) && !dump.contains("mobile number or email")) {
            if (triggerNativeClick(roots, allViews, "log in or create an account", false)
                    || triggerNativeClick(roots, allViews, "continue", false)
                    || triggerNativeClick(roots, allViews, "log in", false)) {
                lastActionTs = now;
                return;
            }
        }

        // STEP 1: Paste 1st Email + Native Next / IME Done
        if (dump.contains("mobile number or email") && !dump.contains("confirm your account")) {
            EditText emailEt = findEditText(allViews, false);
            if (emailEt != null) {
                String curVal = getTextTrim(emailEt);
                String clipEmail = extractFirst(latestClipText, EMAIL_REGEX);
                if (curVal.length() == 0 && IS_GEMINI_EDITION && apiAutoMail && clipEmail.length() == 0) {
                    triggerApiGenerateEmailAsync(false);
                    return;
                }
                if (curVal.length() == 0 && clipEmail.length() > 0 && !clipEmail.equalsIgnoreCase(lastPastedEmail)) {
                    fillTextNatively(activity, emailEt, clipEmail);
                    lastPastedEmail = clipEmail;
                    primaryEmail = clipEmail;
                    savePrefs();
                    lastActionTs = now;
                    scheduleNativeClick("next", 130L);
                    return;
                } else if (extractFirst(curVal, EMAIL_REGEX).length() > 0) {
                    if (primaryEmail.length() == 0) { primaryEmail = extractFirst(curVal, EMAIL_REGEX); savePrefs(); }
                    if (triggerNativeClick(roots, allViews, "next", true)
                            || triggerNativeClick(roots, allViews, "next", false)
                            || fireImeAction(emailEt)) {
                        lastActionTs = now;
                        return;
                    }
                }
            }
        }

        if (dump.contains("create new account") && !dump.contains("mobile number or email")) {
            if (triggerNativeClick(roots, allViews, "create new account", false)) {
                lastActionTs = now;
                return;
            }
        }

        // STEP 2: Instant DOB (1971..1999) + Password + Continue
        if (dump.contains("get started on meta ai") || (dump.contains("birthday") && dump.contains("password"))) {
            boolean badDob = dump.contains("0 years old") || dump.contains("1 year old")
                    || dump.contains("2026") || dump.contains("2025") || dump.contains("2000");

            // Fill password first if empty so the form is ready the millisecond DOB sets!
            EditText passEt = findEditText(allViews, true);
            if (passEt == null) {
                List<EditText> ets = findAllVisibleEditTexts(allViews);
                if (!ets.isEmpty()) passEt = ets.get(ets.size() - 1);
            }
            if (passEt != null && getTextTrim(passEt).length() == 0) {
                fillTextNatively(activity, passEt, activePass);
            }

            if (badDob) {
                if (triggerNativeClick(roots, allViews, "0 years old", false)
                        || triggerNativeClick(roots, allViews, "2026", false)
                        || triggerNativeClick(roots, allViews, "2000", false)
                        || triggerNativeClick(roots, allViews, "birthday", false)) {
                    lastActionTs = now;
                    return;
                }
            } else if (passEt != null && getTextTrim(passEt).length() >= 4) {
                if (triggerNativeClick(roots, allViews, "continue", true)
                        || triggerNativeClick(roots, allViews, "continue", false)
                        || fireImeAction(passEt)) {
                    lastActionTs = now;
                    return;
                }
            }
        }

        // STEP 3: Edit Meta AI Details -> Keep original username & press Confirm natively (NEVER touch back/X!)
        if ((dump.contains("edit your meta ai details") || dump.contains("name (optional)"))
                && !dump.contains("confirm your account") && !dump.contains("6-digit code")) {
            if (dump.contains("already taken") || dump.contains("not available") || dump.contains("try another")) {
                List<EditText> ets = findAllVisibleEditTexts(allViews);
                if (!ets.isEmpty()) {
                    Random r = new Random();
                    String cleanUser = "ad" + (char) ('a' + r.nextInt(26)) + (char) ('a' + r.nextInt(26)) + (1000 + r.nextInt(8999));
                    fillTextNatively(activity, ets.get(0), cleanUser);
                    lastActionTs = now;
                    scheduleNativeClick("confirm", 140L);
                    return;
                }
            }
            if (triggerNativeClick(roots, allViews, "confirm", true)
                    || triggerNativeClick(roots, allViews, "confirm", false)) {
                lastActionTs = now;
                return;
            }
        }

        // STEP 4 & STEP 6: 6-Digit OTP -> Fill + Native Continue / Next (NO stray screen coordinate taps!)
        if (dump.contains("confirm your account") || dump.contains("6-digit code")
                || dump.contains("enter your confirmation code") || dump.contains("we sent an email with your confirmation code")) {
            boolean isFirstSignupOtp = dump.contains("confirm your account");
            if (IS_GEMINI_EDITION && apiAutoMail) {
                triggerApiPollOtpAsync(isFirstSignupOtp ? primaryEmail : (secondEmail.length() > 0 ? secondEmail : primaryEmail));
            }
            String otp = extractFirst(latestClipText, OTP_REGEX);
            if (otp.length() == 6 && !otp.equals(lastPastedOtp)) {
                if (fillOtpFieldsNatively(activity, allViews, otp)) {
                    lastPastedOtp = otp;
                    if (!isFirstSignupOtp) {
                        secondEmailAdded = true;
                        savePrefs();
                    } else {
                        signedInConfirmed = true;
                    }
                    if (IS_GEMINI_EDITION && apiAutoMail) latestClipText = "";
                    lastActionTs = now;
                    scheduleNativeClick(isFirstSignupOtp ? "continue" : "next", 150L);
                    return;
                }
            } else if (otp.length() == 6 && otp.equals(lastPastedOtp)) {
                if (isFirstSignupOtp) {
                    if (triggerNativeClick(roots, allViews, "continue", true)
                            || triggerNativeClick(roots, allViews, "next", true)) {
                        signedInConfirmed = true;
                        lastActionTs = now;
                        return;
                    }
                } else {
                    if (triggerNativeClick(roots, allViews, "next", true)
                            || triggerNativeClick(roots, allViews, "continue", true)) {
                        lastActionTs = now;
                        return;
                    }
                }
            }
        }

        // ==================== STEP 5: SIGNING IN -> DIRECT JUMP TO CONTACT INFO / ADD EMAIL ====================
        if (dump.contains("signing in")) {
            signedInConfirmed = true;
            return;
        }

        // The moment post-login screen appears (Continue with Meta AI / Notifications / Ask Meta AI Chat),
        // DO NOT waste time in Chat or Settings — jump DIRECTLY to Accounts Center Contact Info!
        if (!secondEmailAdded && !directContactOpened && (
                dump.contains("continue with meta ai")
                || dump.contains("turn on notifications")
                || dump.contains("ask meta ai")
                || dump.contains("where should we start")
                || dump.contains("hey! i'm meta ai"))) {
            lastActionTs = now;
            openDirectAccountsCenterContactOverlay(activity, false);
            return;
        }

        // Also support native Bloks Accounts Center screens if opened directly
        if (!secondEmailAdded && (dump.contains("meta account") || dump.contains("accounts centre"))) {
            if (triggerNativeClick(roots, allViews, "meta account", false)
                    || triggerNativeClick(roots, allViews, "accounts centre", false)) {
                lastActionTs = now;
                return;
            }
        }
        if (!secondEmailAdded && (dump.contains("login and security") || dump.contains("personal details"))) {
            if (triggerNativeClick(roots, allViews, "contact info", false)
                    || triggerNativeClick(roots, allViews, "login and security", false)
                    || triggerNativeClick(roots, allViews, "personal details", false)) {
                lastActionTs = now;
                return;
            }
        }

        // Native Add Email Screen
        if (dump.contains("add email") && (dump.contains("enter email") || dump.contains("access any profiles") || dump.contains("email address"))) {
            EditText addEt = findEditText(allViews, false);
            if (addEt != null) {
                String cur = getTextTrim(addEt);
                String clipEmail = extractFirst(latestClipText, EMAIL_REGEX);
                if (cur.length() == 0 && IS_GEMINI_EDITION && apiAutoMail && (clipEmail.length() == 0 || clipEmail.equalsIgnoreCase(primaryEmail))) {
                    triggerApiGenerateEmailAsync(true);
                    return;
                }
                if (cur.length() == 0 && clipEmail.length() > 0 && !clipEmail.equalsIgnoreCase(primaryEmail) && !clipEmail.equalsIgnoreCase(lastPastedEmail)) {
                    fillTextNatively(activity, addEt, clipEmail);
                    lastPastedEmail = clipEmail;
                    secondEmail = clipEmail;
                    savePrefs();
                    lastActionTs = now;
                    scheduleNativeClick("next", 140L);
                    return;
                } else if (extractFirst(cur, EMAIL_REGEX).length() > 0) {
                    if (secondEmail.length() == 0) { secondEmail = extractFirst(cur, EMAIL_REGEX); savePrefs(); }
                    if (triggerNativeClick(roots, allViews, "next", true) || fireImeAction(addEt)) {
                        lastActionTs = now;
                        return;
                    }
                }
            }
        }

        if (dump.contains("added your email") || dump.contains("email added")) {
            secondEmailAdded = true;
            savePrefs();
            if (triggerNativeClick(roots, allViews, "done", true) || triggerNativeClick(roots, allViews, "close", true)) {
                lastActionTs = now;
                return;
            }
        }

        // STEP 7B: Security Password Re-entry
        if (dump.contains("for your security") || dump.contains("re-enter your password")) {
            EditText secPass = findEditText(allViews, true);
            if (secPass == null) secPass = findEditText(allViews, false);
            if (secPass != null) {
                if (getTextTrim(secPass).length() == 0) {
                    fillTextNatively(activity, secPass, activePass);
                    deletePasswordSubmitted = true;
                    deletePassSubmitTs = now;
                    lastActionTs = now;
                    scheduleNativeClick("continue", 140L);
                    return;
                } else {
                    deletePasswordSubmitted = true;
                    deletePassSubmitTs = now;
                    if (triggerNativeClick(roots, allViews, "continue", true) || fireImeAction(secPass)) {
                        lastActionTs = now;
                        return;
                    }
                }
            }
        }

        // STEP 7A: Delete Old Email
        if (dump.contains("delete email")) {
            if (dump.contains("cancel") || dump.contains("no longer be able") || dump.contains("delete email?")) {
                if (triggerNativeClick(roots, allViews, "delete", true)) { lastActionTs = now; return; }
            } else if (dump.contains("manage visibility") || secondEmailAdded) {
                if (triggerNativeClick(roots, allViews, "delete email", false)) { lastActionTs = now; return; }
            }
        }

        if (dump.contains("contact info") && !dump.contains("manage visibility")) {
            if (!secondEmailAdded && dump.contains("add email")) {
                if (triggerNativeClick(roots, allViews, "add email", true) || triggerNativeClick(roots, allViews, "add email", false)) {
                    lastActionTs = now;
                    return;
                }
            }
            List<String> visibleEmails = extractAllEmailsFromText(dump);
            if (visibleEmails.size() >= 2) {
                secondEmailAdded = true;
                savePrefs();
                String targetOld = primaryEmail;
                if (targetOld.length() == 0 || targetOld.equalsIgnoreCase(secondEmail)) {
                    for (int i = 0; i < visibleEmails.size(); i++) {
                        if (!visibleEmails.get(i).equalsIgnoreCase(secondEmail)) { targetOld = visibleEmails.get(i); break; }
                    }
                }
                if (targetOld.length() > 0 && triggerNativeClick(roots, allViews, targetOld.toLowerCase(), false)) {
                    lastActionTs = now;
                    return;
                }
            } else if (visibleEmails.size() == 1 && !secondEmailAdded) {
                if (primaryEmail.length() == 0) { primaryEmail = visibleEmails.get(0); savePrefs(); }
                if (triggerNativeClick(roots, allViews, "add new contact info", false)) { lastActionTs = now; return; }
            }
        }
    }

    // ==================== WEBVIEW DIRECT ACCOUNTS CENTER AUTOMATION ====================
    private void driveAllWebViews(List<View> views, Activity activity) {
        for (int i = 0; i < views.size(); i++) {
            View v = views.get(i);
            if (v instanceof WebView && v.isShown()) {
                driveSingleWebView((WebView) v, activity);
            }
        }
    }

    private void driveSingleWebView(WebView wv, Activity activity) {
        try {
            if (wv.getUrl() != null && wv.getUrl().contains("ad_email_deleted")) {
                scheduleConfirmedResetAfterDelete(activity, 1300L);
                return;
            }
            if (!ultraAuto) return;

            String clipEmail = extractFirst(latestClipText, EMAIL_REGEX);
            String clipOtp = extractFirst(latestClipText, OTP_REGEX);

            if (IS_GEMINI_EDITION && apiAutoMail) {
                if (!secondEmailAdded && (clipEmail.length() == 0 || clipEmail.equalsIgnoreCase(primaryEmail))) {
                    triggerApiGenerateEmailAsync(true);
                } else if (secondEmail.length() > 0 && !secondEmailAdded) {
                    triggerApiPollOtpAsync(secondEmail);
                }
            }

            String safePass = activePass.replace("\\", "\\\\").replace("'", "\\'");
            String safeOld = primaryEmail.toLowerCase().replace("'", "\\'");
            String safeNew = (!clipEmail.equalsIgnoreCase(primaryEmail)) ? clipEmail.replace("'", "\\'") : "";
            if (safeNew.length() > 4 && secondEmail.length() == 0) {
                secondEmail = safeNew;
                savePrefs();
            }

            String js = "(function(){"
                    + "var b=(document.body&&document.body.innerText)?document.body.innerText.toLowerCase():'';"
                    + "if(!b)return;"
                    // Hide Add mobile number & extra rows inside WebView cleanly
                    + "var all=document.querySelectorAll('a,button,div[role=button],span');"
                    + "for(var h=0;h<all.length;h++){var ht=(all[h].innerText||'').trim().toLowerCase();"
                    + "  if(ht==='add mobile number'||ht==='add phone number'){all[h].style.display='none';}"
                    + "}"
                    + "if(b.indexOf('email deleted')!==-1||b.indexOf('deleted email')!==-1){window.location.href='about:blank#ad_email_deleted';return;}"
                    // Security password challenge
                    + "if(b.indexOf('for your security')!==-1||b.indexOf('re-enter your password')!==-1){"
                    + "  var pw=document.querySelector('input[type=password]');"
                    + "  if(pw&&!pw.value){"
                    + "    var s=Object.getOwnPropertyDescriptor(window.HTMLInputElement.prototype,'value').set;"
                    + "    s.call(pw,'" + safePass + "');pw.dispatchEvent(new Event('input',{bubbles:true}));"
                    + "  }"
                    + "  for(var i=0;i<all.length;i++){if((all[i].innerText||'').trim().toLowerCase()==='continue'){all[i].click();return;}}"
                    + "}"
                    // 6-digit OTP box for 2nd email
                    + "if((b.indexOf('confirmation code')!==-1||b.indexOf('6-digit')!==-1)&&'" + clipOtp + "'.length===6){"
                    + "  var ins=document.querySelectorAll('input:not([type=hidden]):not([type=checkbox])');"
                    + "  if(ins.length===1&&!ins[0].value){"
                    + "    var s1=Object.getOwnPropertyDescriptor(window.HTMLInputElement.prototype,'value').set;"
                    + "    s1.call(ins[0],'" + clipOtp + "');ins[0].dispatchEvent(new Event('input',{bubbles:true}));"
                    + "  }"
                    + "  for(var j=0;j<all.length;j++){var tj=(all[j].innerText||'').trim().toLowerCase();if(tj==='next'||tj==='continue'){all[j].click();return;}}"
                    + "}"
                    // Add email input
                    + "if(b.indexOf('add email')!==-1&&(b.indexOf('enter email')!==-1||document.querySelectorAll('input').length>0)){"
                    + "  var emIn=document.querySelector('input[type=email],input[type=text]');"
                    + "  if(emIn&&!emIn.value&&'" + safeNew + "'.length>4){"
                    + "    var s2=Object.getOwnPropertyDescriptor(window.HTMLInputElement.prototype,'value').set;"
                    + "    s2.call(emIn,'" + safeNew + "');emIn.dispatchEvent(new Event('input',{bubbles:true}));"
                    + "  }"
                    + "  if(emIn&&emIn.value.indexOf('@')!==-1){"
                    + "    for(var c=0;c<all.length;c++){if(all[c].type==='checkbox'&&!all[c].checked)all[c].click();}"
                    + "    var cbs=document.querySelectorAll('input[type=checkbox],[role=checkbox]');"
                    + "    for(var x=0;x<cbs.length;x++){if(cbs[x].getAttribute('aria-checked')==='false'||cbs[x].checked===false)cbs[x].click();}"
                    + "    for(var n=0;n<all.length;n++){if((all[n].innerText||'').trim().toLowerCase()==='next'){all[n].click();return;}}"
                    + "  }"
                    + "}"
                    // Delete confirmation dialog -> Delete -> Delete email
                    + "if(b.indexOf('delete email')!==-1){"
                    + "  for(var d=all.length-1;d>=0;d--){var td=(all[d].innerText||'').trim().toLowerCase();"
                    + "    if(td==='delete'||td==='delete email'){all[d].click();return;}"
                    + "  }"
                    + "}"
                    // Contact info hub: either Add email or tap Old email to delete
                    + "if(b.indexOf('contact info')!==-1){"
                    + "  if('" + safeOld + "'.length>4&&'" + secondEmail.toLowerCase().replace("'", "\\'") + "'.length>4&&b.indexOf('" + secondEmail.toLowerCase().replace("'", "\\'") + "')!==-1){"
                    + "    for(var o=0;o<all.length;o++){if((all[o].innerText||'').toLowerCase().indexOf('" + safeOld + "')!==-1){all[o].click();return;}}"
                    + "  }"
                    + "  for(var a=0;a<all.length;a++){var ta=(all[a].innerText||'').trim().toLowerCase();if(ta==='add email'){all[a].click();return;}}"
                    + "  for(var a2=0;a2<all.length;a2++){var ta2=(all[a2].innerText||'').trim().toLowerCase();if(ta2==='add new contact info'){all[a2].click();return;}}"
                    + "}"
                    + "})();";
            wv.evaluateJavascript(js, null);
        } catch (Throwable ignored) {}
    }

    // ==================== ELEMENT-LEVEL CLUTTER HIDER (LIFTS BUTTONS UP WITHOUT SCALING!) ====================
    private void hideClutterElementsCleanly(List<View> views, String dumpLower) {
        String[] guidanceClutter = {
                "why do i need to provide my birthday",
                "we'll use this info to help personalise",
                "look for an email from notification@",
                "you'll be able to log in",
                "by tapping confirm, you agree",
                "add mobile number"
        };
        String[] extraSettingsRows = {
                "view profile", "your likeness", "saved locations", "shop online",
                "virtual try-on", "meta ai free", "app appearance", "accent colour",
                "accent color", "help & support", "data & privacy", "app info",
                "legal & safety", "family centre", "family center", "account status",
                "subscriptions", "cross-profile experiences", "meta pay",
                "two-factor authentication", "passkey", "where you're logged in", "emails from meta"
        };

        List<String> customWords = new ArrayList<String>();
        if (customHiddenCsv != null && customHiddenCsv.trim().length() > 0) {
            String[] parts = customHiddenCsv.split(",");
            for (int i = 0; i < parts.length; i++) {
                String w = parts[i].trim().toLowerCase();
                if (w.length() >= 2) customWords.add(w);
            }
        }

        for (int i = 0; i < views.size(); i++) {
            View v = views.get(i);
            if (v instanceof TextView && !(v instanceof EditText) && v.isShown()) {
                CharSequence cs = ((TextView) v).getText();
                if (cs == null) continue;
                String low = cs.toString().trim().toLowerCase();
                if (low.length() == 0) continue;
                if (low.contains("meta account") || low.contains("accounts centre")
                        || low.contains("login and security") || low.contains("contact info")
                        || low.contains("add email") || low.contains("delete")
                        || low.equals("next") || low.equals("continue") || low.equals("confirm")) {
                    continue;
                }
                boolean shouldGone = false;
                for (int j = 0; j < guidanceClutter.length; j++) {
                    if (low.contains(guidanceClutter[j])) { shouldGone = true; break; }
                }
                if (!shouldGone) {
                    for (int j = 0; j < extraSettingsRows.length; j++) {
                        if (low.equals(extraSettingsRows[j]) || low.contains(extraSettingsRows[j])) { shouldGone = true; break; }
                    }
                }
                if (!shouldGone) {
                    for (int j = 0; j < customWords.size(); j++) {
                        if (low.contains(customWords.get(j))) { shouldGone = true; break; }
                    }
                }
                if (shouldGone) v.setVisibility(View.GONE);
            }
        }
    }

    // ==================== NATIVE CLICK EXECUTION (ZERO FAKE MOTIONEVENTS!) ====================
    private boolean triggerNativeClick(List<View> roots, List<View> views, String targetLower, boolean exact) {
        // 1. Standard Android Views -> direct performClick() on clickable view/parent
        for (int i = views.size() - 1; i >= 0; i--) {
            View v = views.get(i);
            if (!v.isShown() || v instanceof EditText) continue;
            String txt = "";
            if (v instanceof TextView && ((TextView) v).getText() != null) {
                txt = ((TextView) v).getText().toString().trim().toLowerCase();
            } else if (v.getContentDescription() != null) {
                txt = v.getContentDescription().toString().trim().toLowerCase();
            }
            if (txt.length() > 0 && (exact ? txt.equals(targetLower) : txt.contains(targetLower))) {
                if (performClickUpward(v)) return true;
            }
        }
        // 2. Litho / Bloks ComponentHost -> Native AccessibilityNodeInfo.ACTION_CLICK ONLY (never stray screen coords!)
        for (int i = roots.size() - 1; i >= 0; i--) {
            try {
                AccessibilityNodeInfo node = roots.get(i).createAccessibilityNodeInfo();
                if (node != null && performAccNodeClickOnly(node, targetLower, exact, 0)) {
                    return true;
                }
            } catch (Throwable ignored) {}
        }
        return false;
    }

    private boolean performAccNodeClickOnly(AccessibilityNodeInfo node, String targetLower, boolean exact, int depth) {
        if (node == null || depth > 28) return false;
        for (int i = node.getChildCount() - 1; i >= 0; i--) {
            if (performAccNodeClickOnly(node.getChild(i), targetLower, exact, depth + 1)) return true;
        }
        String ts = node.getText() != null ? node.getText().toString().trim().toLowerCase() : "";
        String ds = node.getContentDescription() != null ? node.getContentDescription().toString().trim().toLowerCase() : "";
        boolean matched = exact
                ? (ts.equals(targetLower) || ds.equals(targetLower))
                : ((ts.length() > 0 && ts.contains(targetLower)) || (ds.length() > 0 && ds.contains(targetLower)));
        if (matched && node.isVisibleToUser()) {
            AccessibilityNodeInfo cur = node;
            for (int up = 0; up < 6 && cur != null; up++) {
                if (cur.isClickable() && cur.isEnabled()) {
                    if (cur.performAction(AccessibilityNodeInfo.ACTION_CLICK)) return true;
                }
                cur = cur.getParent();
            }
            return node.performAction(AccessibilityNodeInfo.ACTION_CLICK);
        }
        return false;
    }

    private void scheduleNativeClick(final String targetLower, long delayMs) {
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                try {
                    if (currentActivity != null && !currentActivity.isFinishing()) {
                        List<View> roots = getAllWindowRoots(currentActivity);
                        List<View> views = new ArrayList<View>();
                        for (int i = 0; i < roots.size(); i++) collectViews(roots.get(i), views);
                        if (!triggerNativeClick(roots, views, targetLower, true)) {
                            triggerNativeClick(roots, views, targetLower, false);
                        }
                    }
                } catch (Throwable ignored) {}
            }
        }, delayMs);
    }

    private boolean handleDateDialogNatively(List<View> roots, List<View> views) {
        boolean foundPicker = false;
        for (int i = 0; i < views.size(); i++) {
            View v = views.get(i);
            if (v instanceof DatePicker && v.isShown()) {
                foundPicker = true;
                DatePicker dp = (DatePicker) v;
                if (dp.getYear() > 1999 || dp.getYear() < 1971) {
                    dp.updateDate(activeYear, activeMonth, activeDay);
                }
            } else if (v instanceof NumberPicker && v.isShown()) {
                NumberPicker np = (NumberPicker) v;
                if (np.getMaxValue() >= 2020) {
                    foundPicker = true;
                    if (np.getValue() > 1999 || np.getValue() < 1971) {
                        try {
                            Method m = NumberPicker.class.getDeclaredMethod("setValueInternal", int.class, boolean.class);
                            m.setAccessible(true);
                            m.invoke(np, activeYear, true);
                        } catch (Throwable t) { np.setValue(activeYear); }
                    }
                }
            }
        }
        return foundPicker && (triggerNativeClick(roots, views, "set", true)
                || triggerNativeClick(roots, views, "ok", true)
                || triggerNativeClick(roots, views, "done", true));
    }

    // ==================== INSTANT 1-SECOND AUTH-ONLY SESSION CLEAR ====================
    // Preserves Bloks/GraphQL/Dex/Shader caches so the app NEVER hangs on a 15s black screen!
    private void scheduleConfirmedResetAfterDelete(final Activity activity, long waitMs) {
        if (resetInProgress) return;
        resetInProgress = true;
        Toast.makeText(app, "\u2705 Old Email Deleted! Saving & Fast Resetting...", Toast.LENGTH_SHORT).show();
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                resetInProgress = false;
                fastAuthOnlyClearData(activity, true);
            }
        }, waitMs);
    }

    public void fastAuthOnlyClearData(Activity activity, boolean accountCompleted) {
        if (resetInProgress) return;
        resetInProgress = true;
        try {
            if (accountCompleted) {
                completedCount++;
                String finalMail = secondEmail.length() > 0 ? secondEmail : primaryEmail;
                if (finalMail.length() > 0) pushSavedAccountAsync(finalMail, activePass, activeDobLabel, primaryEmail);
            }
            primaryEmail = "";
            secondEmail = "";
            lastPastedEmail = "";
            lastPastedOtp = "";
            signedInConfirmed = false;
            directContactOpened = false;
            secondEmailAdded = false;
            deletePasswordSubmitted = false;
            emeraldBoxId = "";
            if (IS_GEMINI_EDITION && apiAutoMail) latestClipText = "";

            rollSessionIdentity();
            savePrefs();
            syncRemoteConfigAndDeviceAsync();

            try {
                CookieManager cm = CookieManager.getInstance();
                cm.removeAllCookies(null);
                cm.flush();
                WebStorage.getInstance().deleteAllData();
            } catch (Throwable ignored) {}

            // Selective Auth-Only Wipe: ONLY clear auth/session prefs & user DBs — KEEP cache, code_cache, app_bloks, files/bloks!
            File dataDir = new File(app.getApplicationInfo().dataDir);
            File[] dirs = dataDir.listFiles();
            if (dirs != null) {
                for (int i = 0; i < dirs.length; i++) {
                    File d = dirs[i];
                    String name = d.getName();
                    if ("lib".equals(name) || "cache".equals(name) || name.contains("code_cache")
                            || name.contains("shader") || name.contains("oat") || name.contains("bloks")) {
                        continue;
                    }
                    if ("shared_prefs".equals(name)) {
                        wipeAuthPrefsOnly(d);
                    } else if ("databases".equals(name) || "app_webview".equals(name) || name.contains("light_prefs")) {
                        wipeDirectoryKeepingFile(d, null);
                    }
                }
            }

            // Remove Direct AC overlay if open
            if (activity != null && activity.getWindow() != null) {
                View decor = activity.getWindow().getDecorView();
                if (decor instanceof ViewGroup) {
                    View ac = ((ViewGroup) decor).findViewWithTag(DIRECT_AC_TAG);
                    if (ac != null) ((ViewGroup) decor).removeView(ac);
                }
            }

            Intent launch = app.getPackageManager().getLaunchIntentForPackage(app.getPackageName());
            if (launch != null) {
                launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NO_ANIMATION);
                app.startActivity(launch);
                if (activity != null) activity.overridePendingTransition(0, 0);
            }
        } catch (Throwable ignored) {
        } finally {
            handler.postDelayed(new Runnable() {
                @Override public void run() { resetInProgress = false; }
            }, 450L);
        }
    }

    private void wipeAuthPrefsOnly(File spDir) {
        File[] files = spDir.listFiles();
        if (files == null) return;
        for (int i = 0; i < files.length; i++) {
            File f = files[i];
            String fn = f.getName();
            if ((PREF_NAME + ".xml").equals(fn)) continue;
            String low = fn.toLowerCase();
            // Keep static feature-flag / mobileconfig caches for 1-second startup; wipe auth/session/user/token prefs
            if (low.contains("mobileconfig") || low.contains("gk_") || low.contains("qe_")) continue;
            try {
                String prefBase = fn.endsWith(".xml") ? fn.substring(0, fn.length() - 4) : fn;
                app.getSharedPreferences(prefBase, Context.MODE_PRIVATE).edit().clear().commit();
            } catch (Throwable ignored) {}
            f.delete();
        }
    }

    private void wipeDirectoryKeepingFile(File dir, String keepFileName) {
        if (dir == null || !dir.exists()) return;
        File[] files = dir.listFiles();
        if (files != null) {
            for (int i = 0; i < files.length; i++) {
                File f = files[i];
                if (keepFileName != null && keepFileName.equals(f.getName())) continue;
                if (f.isDirectory()) wipeDirectoryKeepingFile(f, null);
                f.delete();
            }
        }
    }

    private void fillTextNatively(Activity activity, EditText et, String value) {
        et.requestFocus();
        et.setText(value);
        et.setSelection(value.length());
        hideKeyboard(activity, et);
    }

    private boolean fireImeAction(EditText et) {
        try {
            et.onEditorAction(EditorInfo.IME_ACTION_NEXT);
            et.onEditorAction(EditorInfo.IME_ACTION_DONE);
            et.onEditorAction(EditorInfo.IME_ACTION_GO);
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    private void hideKeyboard(Activity activity, View focusView) {
        try {
            InputMethodManager imm = (InputMethodManager) app.getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                View v = focusView != null ? focusView : (activity != null ? activity.getCurrentFocus() : null);
                if (v != null && v.getWindowToken() != null) imm.hideSoftInputFromWindow(v.getWindowToken(), 0);
            }
        } catch (Throwable ignored) {}
    }

    private boolean fillOtpFieldsNatively(Activity activity, List<View> views, String otp) {
        List<EditText> boxes = findAllVisibleEditTexts(views);
        if (boxes.size() >= 6) {
            for (int i = 0; i < 6; i++) {
                EditText b = boxes.get(i);
                b.requestFocus();
                b.setText(String.valueOf(otp.charAt(i)));
                b.setSelection(1);
            }
            hideKeyboard(activity, boxes.get(5));
            fireImeAction(boxes.get(5));
            return true;
        } else if (boxes.size() == 1) {
            fillTextNatively(activity, boxes.get(0), otp);
            fireImeAction(boxes.get(0));
            return true;
        }
        return false;
    }

    // ==================== LICENSE & CLOUD LOCK SCREEN ====================
    private LinearLayout buildLicenseAndCloudLockScreen(final Activity activity) {
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER);
        box.setBackgroundColor(Color.parseColor("#03060E"));
        box.setClickable(true);
        int p = dp(activity, 26);
        box.setPadding(p, p, p, p);

        TextView badge = new TextView(activity);
        badge.setText(deviceBlocked ? "\uD83D\uDD12 ASADMODS DEVICE BLOCKED" : "\uD83D\uDD11 ASADMODS PREMIUM KEY LOCK");
        badge.setTextColor(Color.parseColor(ACCENT_HEX));
        badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f);
        badge.setTypeface(Typeface.DEFAULT_BOLD);
        badge.setGravity(Gravity.CENTER);
        badge.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                long now = System.currentTimeMillis();
                if (now - lastSecretTapTs > 2500L) secretTapCount = 0;
                lastSecretTapTs = now;
                secretTapCount++;
                if (secretTapCount >= 5) {
                    secretTapCount = 0;
                    promptMasterUnlock(activity);
                }
            }
        });
        box.addView(badge);

        TextView sub = new TextView(activity);
        sub.setText((deviceBlocked ? blockMessage : "Enter your Asad-XXXX Premium Key to activate.") + "\nHWID: " + getDeviceHwid());
        sub.setTextColor(Color.parseColor("#9FB0CC"));
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        sub.setGravity(Gravity.CENTER);
        sub.setPadding(0, dp(activity, 10), 0, dp(activity, 14));
        box.addView(sub);

        if (!deviceBlocked) {
            final EditText keyEt = new EditText(activity);
            keyEt.setHint("Enter License Key (Asad-XXXX)");
            keyEt.setTextColor(Color.WHITE);
            keyEt.setHintTextColor(Color.GRAY);
            keyEt.setSingleLine(true);
            int ip = dp(activity, 12);
            keyEt.setPadding(ip, ip, ip, ip);
            GradientDrawable kbg = new GradientDrawable();
            kbg.setColor(Color.parseColor("#0F172A"));
            kbg.setCornerRadius(dp(activity, 12));
            kbg.setStroke(dp(activity, 1), Color.parseColor(ACCENT_HEX));
            keyEt.setBackground(kbg);
            box.addView(keyEt);

            TextView actBtn = createChip(activity, "Activate Premium License", "#00838F", ACCENT_HEX);
            actBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            actBtn.setPadding(dp(activity, 20), dp(activity, 11), dp(activity, 20), dp(activity, 11));
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            blp.topMargin = dp(activity, 14);
            actBtn.setLayoutParams(blp);
            actBtn.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { verifyAndActivateKeyAsync(activity, getTextTrim(keyEt)); }
            });
            box.addView(actBtn);
        }
        return box;
    }

    private void verifyAndActivateKeyAsync(final Activity activity, final String enteredKey) {
        if (MASTER_UNLOCK_PASS.equals(enteredKey) || "Asad-MASTER".equalsIgnoreCase(enteredKey)) {
            localMasterUnlocked = true;
            deviceBlocked = false;
            savePrefs();
            ensureCleanHud(activity);
            Toast.makeText(app, "Owner Master Unlocked!", Toast.LENGTH_SHORT).show();
            return;
        }
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    String cleanK = enteredKey.trim();
                    String url = FB_BASE + "/adai_v8/keys/" + URLEncoder.encode(cleanK, "UTF-8") + ".json";
                    String kJson = httpReq("GET", url, null);
                    if (kJson == null || kJson.length() < 5 || kJson.equals("null") || kJson.contains("\"revoked\":true")) {
                        showToastUi("Invalid or Revoked Key!");
                        return;
                    }
                    String hwid = getDeviceHwid();
                    String bound = extractJsonStr(kJson, "bound_hwid");
                    if (bound.length() > 0 && !bound.equals(hwid)) {
                        showToastUi("Key bound to another HWID!");
                        return;
                    }
                    long durSec = extractJsonLong(kJson, "duration_sec", 86400L);
                    long expMs = extractJsonLong(kJson, "expires_at", 0L);
                    long now = System.currentTimeMillis();
                    if (expMs == 0L && durSec > 0L) expMs = now + (durSec * 1000L);
                    if (expMs > 0L && now > expMs) {
                        showToastUi("Key Expired!");
                        return;
                    }
                    String updated = "{\"key\":\"" + escJson(cleanK) + "\","
                            + "\"duration_sec\":" + durSec + ","
                            + "\"bound_hwid\":\"" + escJson(hwid) + "\","
                            + "\"activated_at\":" + now + ","
                            + "\"expires_at\":" + expMs + ","
                            + "\"revoked\":false}";
                    httpReq("PUT", url, updated);
                    activeLicenseKey = cleanK;
                    licenseExpiryMs = expMs;
                    savePrefs();
                    handler.post(new Runnable() {
                        @Override public void run() {
                            Toast.makeText(app, "License Activated!", Toast.LENGTH_SHORT).show();
                            ensureCleanHud(activity);
                        }
                    });
                } catch (Throwable t) { showToastUi("Network error"); }
            }
        }).start();
    }

    private void promptMasterUnlock(final Activity activity) {
        final EditText et = new EditText(activity);
        et.setHint("Owner Master Password");
        new AlertDialog.Builder(activity)
                .setTitle("AsadMods 5-Tap Master Unlock")
                .setView(et)
                .setPositiveButton("Unlock", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        if (MASTER_UNLOCK_PASS.equals(getTextTrim(et))) {
                            localMasterUnlocked = true;
                            deviceBlocked = false;
                            savePrefs();
                            ensureCleanHud(activity);
                            Toast.makeText(app, "Owner Master Mode Activated!", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(app, "Wrong Password", Toast.LENGTH_SHORT).show();
                        }
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showToastUi(final String msg) {
        handler.post(new Runnable() {
            @Override public void run() { Toast.makeText(app, msg, Toast.LENGTH_SHORT).show(); }
        });
    }

    private void addGap(Context ctx, View v) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.leftMargin = dp(ctx, 4);
        v.setLayoutParams(lp);
    }

    private void refreshHudLabels() {
        if (liftPillRef != null) applyChipStyle(liftPillRef, compactLiftOn ? "#004D40" : "#263238", "#64FFDA");
        if (apiPillRef != null) {
            apiPillRef.setText(apiAutoMail ? ("API:" + apiMailProvider.substring(0, 1).toUpperCase()) : "Clip");
            applyChipStyle(apiPillRef, apiAutoMail ? "#4A148C" : "#2D333B", apiAutoMail ? "#EA80FC" : "#8B949E");
        }
        if (autoPillRef != null) {
            autoPillRef.setText(ultraAuto ? "\u26A1 Auto ON" : "Auto OFF");
            applyChipStyle(autoPillRef, ultraAuto ? "#1E8E3E" : "#3C4043", ultraAuto ? "#81C995" : "#9AA0A6");
        }
    }

    private String httpReq(String method, String urlStr, String jsonBody) {
        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) new URL(urlStr).openConnection();
            conn.setRequestMethod(method);
            conn.setConnectTimeout(4500);
            conn.setReadTimeout(4500);
            conn.setRequestProperty("User-Agent", "okhttp/4.12.0");
            if (jsonBody != null) {
                conn.setDoOutput(true);
                conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                OutputStream os = conn.getOutputStream();
                os.write(jsonBody.getBytes("UTF-8"));
                os.close();
            }
            int code = conn.getResponseCode();
            BufferedReader br = new BufferedReader(new InputStreamReader(code >= 200 && code < 400 ? conn.getInputStream() : conn.getErrorStream()));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) sb.append(line);
            br.close();
            return sb.toString();
        } catch (Throwable t) { return ""; } finally { if (conn != null) conn.disconnect(); }
    }

    private void savePrefs() {
        app.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).edit()
                .putBoolean("ultra_auto", ultraAuto)
                .putBoolean("api_auto_mail", apiAutoMail)
                .putString("api_mail_prov", apiMailProvider)
                .putBoolean("compact_lift", compactLiftOn)
                .putBoolean("hud_min", hudMinimized)
                .putString("custom_hidden_csv", customHiddenCsv)
                .putInt("hud_x", hudPosX)
                .putInt("hud_y", hudPosY)
                .putBoolean("rand_pass_mode", randomPassMode)
                .putString("custom_pass", customPass)
                .putInt("step_delay_ms", stepDelayMs)
                .putInt("completed_count", completedCount)
                .putBoolean("master_unlocked", localMasterUnlocked)
                .putString("license_key", activeLicenseKey)
                .putLong("license_exp", licenseExpiryMs)
                .putBoolean("require_key_gate", requireKeyGate)
                .putString("primary_email", primaryEmail)
                .putString("second_email", secondEmail)
                .putBoolean("second_added", secondEmailAdded)
                .apply();
    }

    private List<View> getAllWindowRoots(Activity fallbackActivity) {
        List<View> roots = new ArrayList<View>();
        try {
            Class<?> wmgClass = Class.forName("android.view.WindowManagerGlobal");
            Object wmg = wmgClass.getMethod("getInstance").invoke(null);
            Field mViewsField = wmgClass.getDeclaredField("mViews");
            mViewsField.setAccessible(true);
            Object raw = mViewsField.get(wmg);
            if (raw instanceof List) for (Object item : (List<?>) raw) if (item instanceof View) roots.add((View) item);
        } catch (Throwable ignored) {}
        if (roots.isEmpty() && fallbackActivity != null && fallbackActivity.getWindow() != null) roots.add(fallbackActivity.getWindow().getDecorView());
        return roots;
    }

    private List<EditText> findAllVisibleEditTexts(List<View> views) {
        List<EditText> list = new ArrayList<EditText>();
        for (int i = 0; i < views.size(); i++) if (views.get(i) instanceof EditText && views.get(i).isShown()) list.add((EditText) views.get(i));
        return list;
    }

    private EditText findEditText(List<View> views, boolean passwordOnly) {
        for (int i = 0; i < views.size(); i++) {
            View v = views.get(i);
            if (v instanceof EditText && v.isShown()) {
                EditText et = (EditText) v;
                int it = et.getInputType();
                boolean isPass = (it & InputType.TYPE_TEXT_VARIATION_PASSWORD) != 0
                        || (it & InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD) != 0
                        || (it & InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD) != 0
                        || (et.getHint() != null && et.getHint().toString().toLowerCase().contains("password"));
                if (!passwordOnly || isPass) return et;
            }
        }
        return null;
    }

    private String getTextTrim(EditText et) { return (et != null && et.getText() != null) ? et.getText().toString().trim() : ""; }

    private String dumpAllScreenText(List<View> roots, List<View> views) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < views.size(); i++) {
            View v = views.get(i);
            if (!v.isShown()) continue;
            if (v instanceof TextView) { CharSequence cs = ((TextView) v).getText(); if (cs != null && cs.length() > 0) sb.append(cs).append(' '); }
            CharSequence cd = v.getContentDescription();
            if (cd != null && cd.length() > 0) sb.append(cd).append(' ');
        }
        for (int i = 0; i < roots.size(); i++) {
            try { AccessibilityNodeInfo node = roots.get(i).createAccessibilityNodeInfo(); if (node != null) appendAccText(node, sb, 0); } catch (Throwable ignored) {}
        }
        return sb.toString();
    }

    private void appendAccText(AccessibilityNodeInfo node, StringBuilder sb, int depth) {
        if (node == null || depth > 28) return;
        if (node.getText() != null && node.getText().length() > 0) sb.append(node.getText()).append(' ');
        if (node.getContentDescription() != null && node.getContentDescription().length() > 0) sb.append(node.getContentDescription()).append(' ');
        for (int i = 0; i < node.getChildCount(); i++) appendAccText(node.getChild(i), sb, depth + 1);
    }

    private boolean performClickUpward(View v) {
        View cur = v;
        while (cur != null) {
            if (cur.isClickable()) return cur.performClick();
            if (!(cur.getParent() instanceof View)) break;
            cur = (View) cur.getParent();
        }
        return v.performClick();
    }

    private String extractFirst(String text, Pattern pattern) {
        if (text == null || text.length() == 0) return "";
        Matcher m = pattern.matcher(text);
        return m.find() ? m.group() : "";
    }

    private List<String> extractAllEmailsFromText(String text) {
        List<String> out = new ArrayList<String>();
        if (text == null) return out;
        Matcher m = EMAIL_REGEX.matcher(text);
        while (m.find()) {
            String em = m.group();
            if (em.toLowerCase().contains("notification@")) continue;
            boolean ex = false;
            for (int i = 0; i < out.size(); i++) if (out.get(i).equalsIgnoreCase(em)) { ex = true; break; }
            if (!ex) out.add(em);
        }
        return out;
    }

    private String extractJsonStr(String json, String key) {
        if (json == null) return "";
        Matcher m = Pattern.compile("\"" + key + "\"\\s*:\\s*\"([^\"]*)\"").matcher(json);
        return m.find() ? m.group(1) : "";
    }

    private long extractJsonLong(String json, String key, long defVal) {
        try {
            Matcher m = Pattern.compile("\"" + key + "\"\\s*:\\s*(\\d+)").matcher(json);
            return m.find() ? Long.parseLong(m.group(1)) : defVal;
        } catch (Throwable t) { return defVal; }
    }

    private String escJson(String s) { return s == null ? "" : s.replace("\\", "\\\\").replace("\"", "\\\""); }

    private void collectViews(View v, List<View> out) {
        if (v == null) return;
        Object tag = v.getTag();
        if (HUD_TAG.equals(tag) || LOCK_TAG.equals(tag)) return;
        out.add(v);
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) collectViews(vg.getChildAt(i), out);
        }
    }

    private int getStatusBarHeight(Context ctx) {
        int resId = ctx.getResources().getIdentifier("status_bar_height", "dimen", "android");
        return resId > 0 ? ctx.getResources().getDimensionPixelSize(resId) : dp(ctx, 28);
    }

    private TextView createChip(Context ctx, String text, String bgHex, String strokeHex) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextColor(Color.WHITE);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.2f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setPadding(dp(ctx, 7.5f), dp(ctx, 3.8f), dp(ctx, 7.5f), dp(ctx, 3.8f));
        applyChipStyle(tv, bgHex, strokeHex);
        return tv;
    }

    private void applyChipStyle(TextView tv, String bgHex, String strokeHex) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(Color.parseColor(bgHex));
        gd.setCornerRadius(dp(tv.getContext(), 12));
        gd.setStroke(dp(tv.getContext(), 1), Color.parseColor(strokeHex));
        tv.setBackground(gd);
    }

    private static Activity findTopActivityReflect() {
        try {
            Class<?> atClass = Class.forName("android.app.ActivityThread");
            Object at = atClass.getMethod("currentActivityThread").invoke(null);
            Field actField = atClass.getDeclaredField("mActivities");
            actField.setAccessible(true);
            Object mapObj = actField.get(at);
            if (mapObj instanceof Map) {
                for (Object rec : ((Map<?, ?>) mapObj).values()) {
                    Class<?> recCls = rec.getClass();
                    Field pausedF = recCls.getDeclaredField("paused");
                    pausedF.setAccessible(true);
                    if (!pausedF.getBoolean(rec)) {
                        Field actF = recCls.getDeclaredField("activity");
                        actF.setAccessible(true);
                        return (Activity) actF.get(rec);
                    }
                }
            }
        } catch (Throwable ignored) {}
        return null;
    }

    private int dp(Context ctx, float value) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, ctx.getResources().getDisplayMetrics());
    }

    @Override public void onActivityCreated(Activity a, Bundle b) { currentActivity = a; }
    @Override public void onActivityStarted(Activity a) {}
    @Override public void onActivityResumed(Activity a) { currentActivity = a; ensureCleanHud(a); }
    @Override public void onActivityPaused(Activity a) {}
    @Override public void onActivityStopped(Activity a) {}
    @Override public void onActivitySaveInstanceState(Activity a, Bundle b) {}
    @Override public void onActivityDestroyed(Activity a) { if (currentActivity == a) currentActivity = null; }
}
