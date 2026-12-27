package com.ad.mod;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.Settings;
import android.text.InputType;
import android.util.Base64;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.inputmethod.InputMethodManager;
import android.webkit.CookieManager;
import android.webkit.WebStorage;
import android.webkit.WebView;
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
 * AD AI V7 Complete Studio Engine — GEMINI-ULTRA
 * Unencrypted Plain Java Source per user instruction.
 * Features:
 * 1. Live In-App UI Studio Customizer (🛠 button: Move ▲▼◄►, Zoom -/+, Tap-to-Hide Clutter, Export Layout JSON)
 * 2. Ruby-Mail Style Draggable & Minimizable Floating Bar + Cyber-OLED Neon Grid Frame (⊞)
 * 3. AsadMods License Key Gate (Asad-XXXX, Timer on First Login, HWID Bind, Kick/Block) + 5-Tap Master Unlock (Asad1234@)
 * 4. Litho/Bloks Coordinate Touch Clicker + Litho Mask Blocker (Hides Add Mobile Number & Non-Essential Settings)
 * 5. Confirmed "Email deleted" + 1.5s Delay -> Firebase Admin Save -> Selective Clear Data
 * 6. Built-in Ruby / Baba / Emerald Auto-Mail & Auto-OTP Engine (Gemini Edition)
 */
public class AdUltraEngine implements Application.ActivityLifecycleCallbacks {

    private static final String PREF_NAME = "adai_suite_v7";
    private static final String HUD_TAG = "ADAI_HUD_V7";
    private static final String STUDIO_TAG = "ADAI_STUDIO_V7";
    private static final String MASK_TAG = "ADAI_MASK_V7";
    private static final String GRID_TAG = "ADAI_GRID_V7";
    private static final String LOCK_TAG = "ADAI_LOCK_V7";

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
    private boolean cyberThemeOn = true;
    private boolean hudMinimized = false;
    private boolean studioPanelOpen = false;
    private boolean tapToHideMode = false;

    // Live UI Transform & Custom Hidden Words (Persisted across Clear Data!)
    private int zoomPercent = 82;
    private int offsetXDp = 0;
    private int offsetYDp = -14; // Lifts Continue / Confirm / Next higher automatically
    private String customHiddenCsv = "";
    private int hudPosX = -1;
    private int hudPosY = -1;

    private boolean randomPassMode = false;
    private String customPass = "asad1122";
    private String activePass = "asad1122";
    private int stepDelayMs = 145;
    private int completedCount = 0;

    // AsadMods Cloud HWID & License Key Gate
    private boolean deviceBlocked = false;
    private boolean requireKeyGate = false;
    private boolean localMasterUnlocked = false;
    private String activeLicenseKey = "";
    private long licenseExpiryMs = 0L;
    private String blockMessage = "Device or License Locked by AsadMods Admin.";
    private int secretTapCount = 0;
    private long lastSecretTapTs = 0L;

    private String primaryEmail = "";
    private String secondEmail = "";
    private String lastPastedEmail = "";
    private String lastPastedOtp = "";
    private boolean secondEmailAdded = false;
    private boolean deletePasswordSubmitted = false;
    private long deletePassSubmitTs = 0L;
    private boolean apiFetchBusy = false;
    private long lastApiPollTs = 0L;
    private String emeraldBoxId = "";

    private int activeYear = 1991;
    private int activeMonth = 4;
    private int activeDay = 14;
    private String activeDobLabel = "14 May 1991";

    private long lastActionTs = 0L;
    private long lastSyncTs = 0L;
    private String latestClipText = "";
    private boolean resetInProgress = false;

    private TextView autoPillRef;
    private TextView zoomPillRef;
    private TextView apiPillRef;
    private TextView gridPillRef;
    private TextView studioPillRef;

    private AdUltraEngine(Application application) {
        this.app = application;
        SharedPreferences sp = app.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        this.ultraAuto = sp.getBoolean("ultra_auto", true);
        this.apiAutoMail = sp.getBoolean("api_auto_mail", false);
        this.apiMailProvider = sp.getString("api_mail_prov", "ruby");
        this.cyberThemeOn = sp.getBoolean("cyber_theme", true);
        this.hudMinimized = sp.getBoolean("hud_min", false);
        this.zoomPercent = sp.getInt("zoom_pct", 82);
        this.offsetXDp = sp.getInt("off_x_dp", 0);
        this.offsetYDp = sp.getInt("off_y_dp", -14);
        this.customHiddenCsv = sp.getString("custom_hidden_csv", "");
        this.hudPosX = sp.getInt("hud_x", -1);
        this.hudPosY = sp.getInt("hud_y", -1);
        this.randomPassMode = sp.getBoolean("rand_pass_mode", false);
        this.customPass = sp.getString("custom_pass", "asad1122");
        this.stepDelayMs = sp.getInt("step_delay_ms", 145);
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
                    instance.applyCyberZoomAndHud(top);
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
                if (instance.currentActivity != null) instance.applyCyberZoomAndHud(instance.currentActivity);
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
                    String devUrl = FB_BASE + "/adai_v7/devices/" + hwid + ".json";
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

                    String json = httpReq("GET", FB_BASE + "/adai_v7/config.json", null);
                    if (json.length() > 2 && !json.equals("null")) {
                        String remotePass = extractJsonStr(json, "custom_pass");
                        if (remotePass.length() >= 4) customPass = remotePass;
                        String remoteProv = extractJsonStr(json, "api_mail_prov");
                        if (remoteProv.length() >= 3) apiMailProvider = remoteProv;
                        if (json.contains("\"rand_pass_mode\":true")) randomPassMode = true;
                        else if (json.contains("\"rand_pass_mode\":false")) randomPassMode = false;
                        if (json.contains("\"require_key_gate\":true")) requireKeyGate = true;
                        else if (json.contains("\"require_key_gate\":false")) requireKeyGate = false;

                        SharedPreferences sp = app.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
                        if (!sp.getBoolean("user_ui_override", false)) {
                            int rZoom = extractJsonInt(json, "zoom_pct", -1);
                            if (rZoom >= 64 && rZoom <= 100) zoomPercent = rZoom;
                            int rOffY = extractJsonSignedInt(json, "off_y_dp", -999);
                            if (rOffY != -999) offsetYDp = rOffY;
                        }
                        if (!randomPassMode) activePass = customPass;
                        savePrefs();
                    }

                    // Re-verify active license key if present
                    if (activeLicenseKey.length() >= 4 && !localMasterUnlocked) {
                        String kJson = httpReq("GET", FB_BASE + "/adai_v7/keys/" + URLEncoder.encode(activeLicenseKey, "UTF-8") + ".json", null);
                        if (kJson.equals("null") || kJson.contains("\"revoked\":true")) {
                            activeLicenseKey = "";
                            savePrefs();
                        } else {
                            String bound = extractJsonStr(kJson, "bound_hwid");
                            if (bound.length() > 0 && !bound.equals(hwid)) {
                                activeLicenseKey = "";
                                blockMessage = "License Key bound to another device.";
                                savePrefs();
                            }
                        }
                    }

                    handler.post(new Runnable() {
                        @Override
                        public void run() {
                            if (currentActivity != null && !currentActivity.isFinishing()) applyCyberZoomAndHud(currentActivity);
                        }
                    });
                } catch (Throwable ignored) {
                }
            }
        }).start();
    }

    private void verifyAndActivateKeyAsync(final Activity activity, final String enteredKey) {
        if (MASTER_UNLOCK_PASS.equals(enteredKey) || "Asad-MASTER".equalsIgnoreCase(enteredKey)) {
            localMasterUnlocked = true;
            deviceBlocked = false;
            savePrefs();
            applyCyberZoomAndHud(activity);
            Toast.makeText(app, "\uD83D\uDD13 Owner Master Unlocked!", Toast.LENGTH_SHORT).show();
            return;
        }
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    String cleanK = enteredKey.trim();
                    String url = FB_BASE + "/adai_v7/keys/" + URLEncoder.encode(cleanK, "UTF-8") + ".json";
                    String kJson = httpReq("GET", url, null);
                    if (kJson == null || kJson.length() < 5 || kJson.equals("null") || kJson.contains("\"revoked\":true")) {
                        showToastUi("Invalid or Revoked License Key!");
                        return;
                    }
                    String hwid = getDeviceHwid();
                    String bound = extractJsonStr(kJson, "bound_hwid");
                    if (bound.length() > 0 && !bound.equals(hwid)) {
                        showToastUi("Key already bound to another HWID!");
                        return;
                    }
                    long durSec = extractJsonLong(kJson, "duration_sec", 86400L);
                    long expMs = extractJsonLong(kJson, "expires_at", 0L);
                    long now = System.currentTimeMillis();
                    if (expMs == 0L && durSec > 0L) {
                        expMs = now + (durSec * 1000L);
                    }
                    if (expMs > 0L && now > expMs) {
                        showToastUi("This License Key has Expired!");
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
                        @Override
                        public void run() {
                            Toast.makeText(app, "\u2705 License Activated!", Toast.LENGTH_SHORT).show();
                            applyCyberZoomAndHud(activity);
                        }
                    });
                } catch (Throwable t) {
                    showToastUi("Network check failed");
                }
            }
        }).start();
    }

    private void showToastUi(final String msg) {
        handler.post(new Runnable() {
            @Override public void run() { Toast.makeText(app, msg, Toast.LENGTH_SHORT).show(); }
        });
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
                    httpReq("PUT", FB_BASE + "/adai_v7/accounts/" + safeId + ".json", payload);
                } catch (Throwable ignored) {
                }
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
                    String genMail;
                    if ("baba".equalsIgnoreCase(apiMailProvider)) {
                        genMail = prefix + "@downloaderbaba.com";
                    } else if ("emerald".equalsIgnoreCase(apiMailProvider)) {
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
                                Toast.makeText(app, "\uD83E\uDD16 Auto-Mail: " + fm, Toast.LENGTH_SHORT).show();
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
        if (apiFetchBusy || targetEmail == null || targetEmail.length() < 5 || (now - lastApiPollTs < 2400L)) return;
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
                                Toast.makeText(app, "\uD83E\uDD16 Auto-OTP: " + otp, Toast.LENGTH_SHORT).show();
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
                                runFastStateMachine(currentActivity);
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
                    if (now - lastSyncTs > 14000L) {
                        lastSyncTs = now;
                        syncRemoteConfigAndDeviceAsync();
                    }
                    if (currentActivity == null) currentActivity = findTopActivityReflect();
                    if (currentActivity != null && !currentActivity.isFinishing() && !resetInProgress) {
                        applyCyberZoomAndHud(currentActivity);
                        if (!isGateLocked() && !tapToHideMode) {
                            runFastStateMachine(currentActivity);
                        }
                    }
                } catch (Throwable ignored) {}
                handler.postDelayed(this, Math.max(125, stepDelayMs));
            }
        }, 150L);
    }

    // ==================== CYBER-OLED THEME, ZOOM-BACK, LIVE UI STUDIO & DRAGGABLE BAR ====================
    private void applyCyberZoomAndHud(final Activity activity) {
        try {
            if (activity == null || activity.getWindow() == null) return;
            View decor = activity.getWindow().getDecorView();
            if (!(decor instanceof ViewGroup)) return;
            final ViewGroup root = (ViewGroup) decor;

            View content = activity.findViewById(android.R.id.content);
            if (content != null) {
                float scale = Math.max(0.64f, Math.min(1.00f, zoomPercent / 100f));
                int w = content.getWidth() > 0 ? content.getWidth() : activity.getResources().getDisplayMetrics().widthPixels;
                content.setPivotX(w / 2f);
                content.setPivotY(dp(activity, 24));
                content.setScaleX(scale);
                content.setScaleY(scale);
                content.setTranslationX(dp(activity, offsetXDp));
                content.setTranslationY(dp(activity, offsetYDp) - ((1.0f - scale) * dp(activity, 95)));

                if (cyberThemeOn) {
                    root.setBackgroundColor(Color.parseColor("#04070F"));
                    GradientDrawable frame = new GradientDrawable();
                    frame.setColor(Color.parseColor("#080D1A"));
                    frame.setCornerRadius(scale < 0.98f ? dp(activity, 18) : 0);
                    frame.setStroke(dp(activity, 1.6f), Color.parseColor(ACCENT_HEX));
                    content.setBackground(frame);
                } else {
                    content.setBackground(null);
                }
            }

            View gridView = root.findViewWithTag(GRID_TAG);
            if (cyberThemeOn && gridView == null) {
                View gv = new View(activity) {
                    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
                    @Override
                    protected void onDraw(Canvas c) {
                        super.onDraw(c);
                        p.setColor(Color.parseColor(ACCENT_HEX));
                        p.setAlpha(35);
                        p.setStrokeWidth(1.4f);
                        int step = dp(getContext(), 22);
                        for (int x = 0; x < getWidth(); x += step) c.drawLine(x, 0, x, getHeight(), p);
                        for (int y = 0; y < getHeight(); y += step) c.drawLine(0, y, getWidth(), y, p);
                    }
                };
                gv.setTag(GRID_TAG);
                gv.setClickable(false);
                root.addView(gv, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(activity, 62)));
            } else if (!cyberThemeOn && gridView != null) {
                root.removeView(gridView);
            }

            // Key / Cloud Lock Gate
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

            // Live UI Studio Dock (🛠)
            View studioView = root.findViewWithTag(STUDIO_TAG);
            if (studioPanelOpen && studioView == null) {
                root.addView(buildLiveUiStudioDock(activity, root));
            } else if (!studioPanelOpen && studioView != null) {
                root.removeView(studioView);
            } else if (studioView != null) {
                studioView.bringToFront();
            }

            View existingHud = root.findViewWithTag(HUD_TAG);
            if (existingHud != null) {
                existingHud.bringToFront();
                return;
            }
            buildDraggableHud(activity, root);
        } catch (Throwable ignored) {
        }
    }

    private View buildLiveUiStudioDock(final Activity activity, final ViewGroup root) {
        LinearLayout dock = new LinearLayout(activity);
        dock.setTag(STUDIO_TAG);
        dock.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(activity, 10);
        dock.setPadding(pad, pad, pad, pad);

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor("#F20A1020"));
        bg.setCornerRadius(dp(activity, 16));
        bg.setStroke(dp(activity, 1.5f), Color.parseColor(ACCENT_HEX));
        dock.setBackground(bg);

        TextView title = new TextView(activity);
        title.setText("\uD83D\uDEE0 Live UI Customizer Studio (Move • Zoom • Hide • Export)");
        title.setTextColor(Color.parseColor(ACCENT_HEX));
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        dock.addView(title);

        LinearLayout row1 = new LinearLayout(activity);
        row1.setOrientation(LinearLayout.HORIZONTAL);
        row1.setGravity(Gravity.CENTER);
        row1.setPadding(0, dp(activity, 6), 0, 0);

        TextView bUp = createChip(activity, "\u25B2 Up", "#162447", ACCENT_HEX);
        bUp.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { offsetYDp -= 8; markUiOverride(activity); }
        });
        row1.addView(bUp);

        TextView bDn = createChip(activity, "\u25BC Down", "#162447", ACCENT_HEX);
        addGap(activity, bDn);
        bDn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { offsetYDp += 8; markUiOverride(activity); }
        });
        row1.addView(bDn);

        TextView bLt = createChip(activity, "\u25C4 Left", "#162447", ACCENT_HEX);
        addGap(activity, bLt);
        bLt.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { offsetXDp -= 6; markUiOverride(activity); }
        });
        row1.addView(bLt);

        TextView bRt = createChip(activity, "\u25BA Right", "#162447", ACCENT_HEX);
        addGap(activity, bRt);
        bRt.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { offsetXDp += 6; markUiOverride(activity); }
        });
        row1.addView(bRt);
        dock.addView(row1);

        LinearLayout row2 = new LinearLayout(activity);
        row2.setOrientation(LinearLayout.HORIZONTAL);
        row2.setGravity(Gravity.CENTER);
        row2.setPadding(0, dp(activity, 6), 0, 0);

        final TextView bHide = createChip(activity, tapToHideMode ? "\uD83D\uDDD1 Hide: ON" : "+ Hide Text", tapToHideMode ? "#B71C1C" : "#1F2937", "#FF8A80");
        bHide.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                promptAddHiddenWord(activity);
            }
        });
        row2.addView(bHide);

        TextView bReset = createChip(activity, "Reset UI", "#263238", "#90A4AE");
        addGap(activity, bReset);
        bReset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                zoomPercent = 82;
                offsetXDp = 0;
                offsetYDp = -14;
                customHiddenCsv = "";
                markUiOverride(activity);
                Toast.makeText(app, "UI Layout Reset to 82%!", Toast.LENGTH_SHORT).show();
            }
        });
        row2.addView(bReset);

        TextView bExport = createChip(activity, "\uD83D\uDCCB Export Code", "#00695C", "#64FFDA");
        addGap(activity, bExport);
        bExport.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String json = "{\"adai_ui_v7\":1,\"zoom_pct\":" + zoomPercent
                        + ",\"off_x_dp\":" + offsetXDp
                        + ",\"off_y_dp\":" + offsetYDp
                        + ",\"cyber_theme\":" + cyberThemeOn
                        + ",\"custom_hidden\":\"" + escJson(customHiddenCsv) + "\"}";
                copyToClipboardInternal(json);
                Toast.makeText(app, "Custom UI JSON Copied to Clipboard!", Toast.LENGTH_LONG).show();
            }
        });
        row2.addView(bExport);

        TextView bClose = createChip(activity, "\u2715", "#37474F", "#CFD8DC");
        addGap(activity, bClose);
        bClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                studioPanelOpen = false;
                tapToHideMode = false;
                applyCyberZoomAndHud(activity);
            }
        });
        row2.addView(bClose);
        dock.addView(row2);

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
        lp.bottomMargin = dp(activity, 18);
        dock.setLayoutParams(lp);
        return dock;
    }

    private void promptAddHiddenWord(final Activity activity) {
        final EditText et = new EditText(activity);
        et.setText(customHiddenCsv);
        et.setHint("Comma-separated texts to hide (e.g. birthday,privacy,terms)");
        new AlertDialog.Builder(activity)
                .setTitle("Hide Any Screen Text / Option")
                .setView(et)
                .setPositiveButton("Apply & Hide", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        customHiddenCsv = getTextTrim(et);
                        markUiOverride(activity);
                        Toast.makeText(app, "Custom Hide Rules Saved!", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void markUiOverride(Activity activity) {
        app.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).edit().putBoolean("user_ui_override", true).apply();
        savePrefs();
        refreshHudLabels();
        applyCyberZoomAndHud(activity);
    }

    private void buildDraggableHud(final Activity activity, final ViewGroup root) {
        final LinearLayout bar = new LinearLayout(activity);
        bar.setTag(HUD_TAG);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(dp(activity, 6), dp(activity, 4), dp(activity, 6), dp(activity, 4));

        GradientDrawable barBg = new GradientDrawable();
        barBg.setColor(Color.parseColor("#EB090E1C"));
        barBg.setCornerRadius(dp(activity, 18));
        barBg.setStroke(dp(activity, 1.3f), Color.parseColor(ACCENT_HEX));
        bar.setBackground(barBg);

        int statusH = getStatusBarHeight(activity);
        final FrameLayout.LayoutParams flp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        flp.gravity = Gravity.TOP | Gravity.START;
        int screenW = activity.getResources().getDisplayMetrics().widthPixels;
        flp.leftMargin = (hudPosX >= 0) ? Math.min(hudPosX, screenW - dp(activity, 75)) : dp(activity, 8);
        flp.topMargin = (hudPosY >= 0) ? hudPosY : ((statusH > 0 ? statusH : dp(activity, 28)) + dp(activity, 8));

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
                            buildDraggableHud(activity, root);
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

        TextView grip = createChip(activity, "\u283F", "#151F38", "#4A609A");
        grip.setOnTouchListener(dragListener);
        bar.addView(grip);

        TextView minusBtn = createChip(activity, "\u2212", "#17223B", "#58A6FF");
        addGap(activity, minusBtn);
        minusBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { zoomPercent = Math.max(64, zoomPercent - 4); markUiOverride(activity); }
        });
        bar.addView(minusBtn);

        TextView zoomLbl = createChip(activity, zoomPercent + "%", "#0E1629", ACCENT_HEX);
        this.zoomPillRef = zoomLbl;
        addGap(activity, zoomLbl);
        zoomLbl.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { zoomPercent = (zoomPercent == 82) ? 100 : 82; markUiOverride(activity); }
        });
        bar.addView(zoomLbl);

        TextView plusBtn = createChip(activity, "+", "#17223B", "#58A6FF");
        addGap(activity, plusBtn);
        plusBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { zoomPercent = Math.min(100, zoomPercent + 4); markUiOverride(activity); }
        });
        bar.addView(plusBtn);

        TextView gridBtn = createChip(activity, "\u229E", cyberThemeOn ? "#1A2B4C" : "#2B2F36", cyberThemeOn ? ACCENT_HEX : "#777777");
        this.gridPillRef = gridBtn;
        addGap(activity, gridBtn);
        gridBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { cyberThemeOn = !cyberThemeOn; markUiOverride(activity); }
        });
        bar.addView(gridBtn);

        TextView studioBtn = createChip(activity, "\uD83D\uDEE0", studioPanelOpen ? "#004D40" : "#1B263B", "#64FFDA");
        this.studioPillRef = studioBtn;
        addGap(activity, studioBtn);
        studioBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { studioPanelOpen = !studioPanelOpen; applyCyberZoomAndHud(activity); }
        });
        bar.addView(studioBtn);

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

        TextView autoPill = createChip(
                activity,
                ultraAuto ? "\u26A1 ON" : "OFF",
                ultraAuto ? "#1E8E3E" : "#3C4043",
                ultraAuto ? "#81C995" : "#9AA0A6"
        );
        this.autoPillRef = autoPill;
        addGap(activity, autoPill);
        autoPill.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { ultraAuto = !ultraAuto; savePrefs(); refreshHudLabels(); }
        });
        autoPill.setOnLongClickListener(new View.OnLongClickListener() {
            @Override public boolean onLongClick(View v) { openQuickSettingsPopup(activity); return true; }
        });
        bar.addView(autoPill);

        TextView clearPill = createChip(activity, "Clear", "#D93025", "#F28B82");
        addGap(activity, clearPill);
        clearPill.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { fastSelectiveClearData(activity, false); }
        });
        bar.addView(clearPill);

        TextView minBtn = createChip(activity, "\u25BE", "#151F38", "#64B5F6");
        addGap(activity, minBtn);
        minBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                hudMinimized = true;
                savePrefs();
                root.removeView(bar);
                buildDraggableHud(activity, root);
            }
        });
        bar.addView(minBtn);

        root.addView(bar, flp);
    }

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
                            applyCyberZoomAndHud(activity);
                            Toast.makeText(app, "Owner Master Mode Activated!", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(app, "Wrong Master Password", Toast.LENGTH_SHORT).show();
                        }
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void openQuickSettingsPopup(Activity activity) {
        try {
            final EditText passEt = new EditText(activity);
            passEt.setText(customPass);
            new AlertDialog.Builder(activity)
                    .setTitle("Password Mode (" + (randomPassMode ? "RANDOM" : "CUSTOM") + ")")
                    .setView(passEt)
                    .setPositiveButton("Use Custom", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface d, int w) {
                            String v = getTextTrim(passEt);
                            if (v.length() >= 4) customPass = v;
                            randomPassMode = false;
                            activePass = customPass;
                            savePrefs();
                            Toast.makeText(app, "Custom Pass: " + customPass, Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNeutralButton("Use Random", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface d, int w) {
                            randomPassMode = true;
                            rollSessionIdentity();
                            savePrefs();
                            Toast.makeText(app, "Random Pass ON", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNegativeButton("Close", null)
                    .show();
        } catch (Throwable ignored) {}
    }

    private void addGap(Context ctx, View v) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.leftMargin = dp(ctx, 4);
        v.setLayoutParams(lp);
    }

    private void refreshHudLabels() {
        if (zoomPillRef != null) zoomPillRef.setText(zoomPercent + "%");
        if (gridPillRef != null) applyChipStyle(gridPillRef, cyberThemeOn ? "#1A2B4C" : "#2B2F36", cyberThemeOn ? ACCENT_HEX : "#777777");
        if (apiPillRef != null) {
            apiPillRef.setText(apiAutoMail ? ("API:" + apiMailProvider.substring(0, 1).toUpperCase()) : "Clip");
            applyChipStyle(apiPillRef, apiAutoMail ? "#4A148C" : "#2D333B", apiAutoMail ? "#EA80FC" : "#8B949E");
        }
        if (autoPillRef != null) {
            autoPillRef.setText(ultraAuto ? "\u26A1 ON" : "OFF");
            applyChipStyle(autoPillRef, ultraAuto ? "#1E8E3E" : "#3C4043", ultraAuto ? "#81C995" : "#9AA0A6");
        }
    }

    // ==================== CORE 43s AUTOMATION + LITHO MASK & BOUNDS CLICKER ====================
    private void runFastStateMachine(final Activity activity) {
        List<View> roots = getAllWindowRoots(activity);
        List<View> allViews = new ArrayList<View>();
        for (int i = 0; i < roots.size(); i++) collectViews(roots.get(i), allViews);

        String dump = dumpAllScreenText(roots, allViews).toLowerCase();
        applyLithoAndViewClutterMask(activity, roots, allViews, dump);
        driveWebViews(allViews, activity);

        long now = System.currentTimeMillis();
        if (now - lastActionTs < Math.max(125L, stepDelayMs)) return;

        if (handleDateDialogAndPickers(roots, allViews)) {
            lastActionTs = now;
            return;
        }
        if (dump.length() == 0) return;

        // Auto-grant/dismiss system notification dialog immediately
        if (dump.contains("allow") && dump.contains("notifications") && dump.contains("don't allow")) {
            if (tapNodeOrView(roots, allViews, "allow", true)) {
                lastActionTs = now;
                return;
            }
        }

        // STRICT CONFIRMED DELETE -> 1.5s WAIT -> SAVE & CLEAR DATA
        if (dump.contains("email deleted") || dump.contains("deleted email") || dump.contains("email removed")) {
            lastActionTs = now;
            scheduleConfirmedResetAfterDelete(activity, 1500L);
            return;
        }
        if (deletePasswordSubmitted && (now - deletePassSubmitTs > 2300L) && dump.contains("contact info")) {
            List<String> curMails = extractAllEmailsFromText(dump);
            if (curMails.size() == 1 && secondEmail.length() > 0 && curMails.get(0).equalsIgnoreCase(secondEmail)) {
                lastActionTs = now;
                scheduleConfirmedResetAfterDelete(activity, 1200L);
                return;
            }
        }

        if (!ultraAuto) return;

        if (dump.contains("mobile number or email") || dump.contains("add email")
                || dump.contains("confirm your account") || dump.contains("confirmation code") || dump.contains("6-digit code")) {
            ClipboardManager cm = (ClipboardManager) app.getSystemService(Context.CLIPBOARD_SERVICE);
            readClipOnce(cm);
        }

        if ((dump.contains("get started with meta ai") || dump.contains("set up a device")) && !dump.contains("mobile number or email")) {
            if (tapNodeOrView(roots, allViews, "log in or create an account", false)
                    || tapNodeOrView(roots, allViews, "continue", false)
                    || tapNodeOrView(roots, allViews, "log in", false)) {
                lastActionTs = now;
                return;
            }
        }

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
                    cleanFillAndHideIme(activity, emailEt, clipEmail);
                    lastPastedEmail = clipEmail;
                    primaryEmail = clipEmail;
                    savePrefs();
                    lastActionTs = now;
                    tapDelayed("next", 160L);
                    return;
                } else if (extractFirst(curVal, EMAIL_REGEX).length() > 0) {
                    if (primaryEmail.length() == 0) { primaryEmail = extractFirst(curVal, EMAIL_REGEX); savePrefs(); }
                    hideKeyboard(activity, emailEt);
                    if (tapNodeOrView(roots, allViews, "next", true) || tapNodeOrView(roots, allViews, "next", false)) {
                        lastActionTs = now;
                        return;
                    }
                }
            }
        }

        if (dump.contains("create new account") && !dump.contains("mobile number or email")) {
            if (tapNodeOrView(roots, allViews, "create new account", false)) { lastActionTs = now; return; }
        }

        if (dump.contains("get started on meta ai") || (dump.contains("birthday") && dump.contains("password"))) {
            boolean badDob = dump.contains("0 years old") || dump.contains("1 year old")
                    || dump.contains("2026") || dump.contains("2025") || dump.contains("2000");
            if (badDob) {
                if (tapNodeOrView(roots, allViews, "0 years old", false)
                        || tapNodeOrView(roots, allViews, "2000", false)
                        || tapNodeOrView(roots, allViews, "2026", false)
                        || tapNodeOrView(roots, allViews, "birthday", false)) {
                    lastActionTs = now;
                    return;
                }
            }
            EditText passEt = findEditText(allViews, true);
            if (passEt == null) {
                List<EditText> ets = findAllVisibleEditTexts(allViews);
                if (!ets.isEmpty()) passEt = ets.get(ets.size() - 1);
            }
            if (passEt != null) {
                if (getTextTrim(passEt).length() == 0) {
                    cleanFillAndHideIme(activity, passEt, activePass);
                    lastActionTs = now;
                    if (!badDob) tapDelayed("continue", 160L);
                    return;
                } else if (!badDob) {
                    hideKeyboard(activity, passEt);
                    if (tapNodeOrView(roots, allViews, "continue", true) || tapNodeOrView(roots, allViews, "continue", false)) {
                        lastActionTs = now;
                        return;
                    }
                }
            }
        }

        if (dump.contains("edit your meta ai details") || dump.contains("name (optional)")) {
            if (dump.contains("already taken") || dump.contains("not available") || dump.contains("try another")) {
                List<EditText> ets = findAllVisibleEditTexts(allViews);
                if (!ets.isEmpty()) {
                    Random r = new Random();
                    String cleanUser = "ad" + (char) ('a' + r.nextInt(26)) + (char) ('a' + r.nextInt(26)) + (1000 + r.nextInt(8999));
                    cleanFillAndHideIme(activity, ets.get(0), cleanUser);
                    lastActionTs = now;
                    tapDelayed("confirm", 160L);
                    return;
                }
            }
            if (tapNodeOrView(roots, allViews, "confirm", true) || tapNodeOrView(roots, allViews, "confirm", false)) {
                lastActionTs = now;
                return;
            }
        }

        if (dump.contains("confirm your account") || dump.contains("6-digit code")
                || dump.contains("enter your confirmation code") || dump.contains("we sent an email with your confirmation code")) {
            if (IS_GEMINI_EDITION && apiAutoMail) {
                triggerApiPollOtpAsync(dump.contains("confirm your account") ? primaryEmail : (secondEmail.length() > 0 ? secondEmail : primaryEmail));
            }
            String otp = extractFirst(latestClipText, OTP_REGEX);
            if (otp.length() == 6 && !otp.equals(lastPastedOtp)) {
                if (fillOtpFields(activity, allViews, otp)) {
                    lastPastedOtp = otp;
                    if (!dump.contains("confirm your account")) { secondEmailAdded = true; savePrefs(); }
                    if (IS_GEMINI_EDITION && apiAutoMail) latestClipText = "";
                    lastActionTs = now;
                    tapDelayed("next", 160L);
                    tapDelayed("continue", 220L);
                    return;
                }
            } else if (otp.length() == 6 && otp.equals(lastPastedOtp)) {
                if (tapNodeOrView(roots, allViews, "next", true) || tapNodeOrView(roots, allViews, "continue", true)
                        || tapNodeOrView(roots, allViews, "next", false) || tapNodeOrView(roots, allViews, "continue", false)) {
                    lastActionTs = now;
                    return;
                }
            }
        }

        if (dump.contains("continue with meta ai")) {
            if (tapNodeOrView(roots, allViews, "continue with meta ai", false) || tapNodeOrView(roots, allViews, "continue", false)) {
                lastActionTs = now;
                return;
            }
        }

        if (dump.contains("turn on notifications")) {
            if (!clickByDesc(roots, allViews, "close") && !clickByDesc(roots, allViews, "dismiss") && !tapNodeOrView(roots, allViews, "not now", false)) {
                try { activity.onBackPressed(); } catch (Throwable ignored) {}
            }
            lastActionTs = now;
            return;
        }

        if (!secondEmailAdded && (dump.contains("ask meta ai") || dump.contains("where should we start") || dump.contains("hey! i'm meta ai"))) {
            if (!dump.contains("new chat") && clickTopLeftDrawerButton(roots, allViews, activity)) {
                lastActionTs = now;
                return;
            }
        }

        if (!secondEmailAdded && dump.contains("new chat") && (dump.contains("history") || dump.contains("settings") || dump.contains("devices"))) {
            if (tapNodeOrView(roots, allViews, "settings", false) || clickSidebarSettings(roots, allViews, activity)) {
                lastActionTs = now;
                return;
            }
        }

        if (!secondEmailAdded && (dump.contains("meta account") || dump.contains("accounts centre")
                || dump.contains("app appearance") || dump.contains("view profile") || dump.contains("data & privacy"))) {
            if (tapNodeOrView(roots, allViews, "meta account", false) || tapNodeOrView(roots, allViews, "accounts centre", false)) {
                lastActionTs = now;
                return;
            }
            scrollDownAnyContainer(roots, allViews);
            lastActionTs = now;
            return;
        }

        if (!secondEmailAdded && (dump.contains("login and security") || dump.contains("cross-profile") || dump.contains("manage account"))) {
            if (tapNodeOrView(roots, allViews, "contact info", false) || tapNodeOrView(roots, allViews, "login and security", false)) {
                lastActionTs = now;
                return;
            }
        }

        if (!secondEmailAdded && (dump.contains("two-factor") || dump.contains("change password") || dump.contains("security checkup")) && dump.contains("contact info")) {
            if (tapNodeOrView(roots, allViews, "contact info", false)) { lastActionTs = now; return; }
        }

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
                    cleanFillAndHideIme(activity, addEt, clipEmail);
                    lastPastedEmail = clipEmail;
                    secondEmail = clipEmail;
                    savePrefs();
                    lastActionTs = now;
                    tapDelayed("next", 160L);
                    return;
                } else if (extractFirst(cur, EMAIL_REGEX).length() > 0) {
                    if (secondEmail.length() == 0) { secondEmail = extractFirst(cur, EMAIL_REGEX); savePrefs(); }
                    hideKeyboard(activity, addEt);
                    if (tapNodeOrView(roots, allViews, "next", true) || tapNodeOrView(roots, allViews, "next", false)) {
                        lastActionTs = now;
                        return;
                    }
                }
            }
        }

        if (dump.contains("added your email") || dump.contains("email added")) {
            secondEmailAdded = true;
            savePrefs();
            if (tapNodeOrView(roots, allViews, "done", false) || tapNodeOrView(roots, allViews, "close", false)) {
                lastActionTs = now;
                return;
            }
        }

        if (dump.contains("for your security") || dump.contains("re-enter your password")) {
            EditText secPass = findEditText(allViews, true);
            if (secPass == null) secPass = findEditText(allViews, false);
            if (secPass != null) {
                if (getTextTrim(secPass).length() == 0) {
                    cleanFillAndHideIme(activity, secPass, activePass);
                    deletePasswordSubmitted = true;
                    deletePassSubmitTs = now;
                    lastActionTs = now;
                    tapDelayed("continue", 160L);
                    return;
                } else {
                    hideKeyboard(activity, secPass);
                    deletePasswordSubmitted = true;
                    deletePassSubmitTs = now;
                    if (tapNodeOrView(roots, allViews, "continue", true) || tapNodeOrView(roots, allViews, "continue", false)) {
                        lastActionTs = now;
                        return;
                    }
                }
            }
        }

        if (dump.contains("delete email")) {
            if (dump.contains("cancel") || dump.contains("no longer be able") || dump.contains("delete email?")) {
                if (tapNodeOrView(roots, allViews, "delete", true)) { lastActionTs = now; return; }
            } else if (dump.contains("manage visibility") || secondEmailAdded) {
                if (tapNodeOrView(roots, allViews, "delete email", false)) { lastActionTs = now; return; }
            }
        }

        if (dump.contains("contact info") && !dump.contains("manage visibility")) {
            if (dump.contains("add email")) {
                if (tapNodeOrView(roots, allViews, "add email", true) || tapNodeOrView(roots, allViews, "add email", false)) {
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
                if (targetOld.length() > 0 && tapNodeOrView(roots, allViews, targetOld.toLowerCase(), false)) {
                    lastActionTs = now;
                    return;
                }
            } else if (visibleEmails.size() == 1 && !secondEmailAdded) {
                if (primaryEmail.length() == 0) { primaryEmail = visibleEmails.get(0); savePrefs(); }
                if (tapNodeOrView(roots, allViews, "add new contact info", false)) { lastActionTs = now; return; }
            }
        }
    }

    private void applyLithoAndViewClutterMask(Activity activity, List<View> roots, List<View> views, String dumpLower) {
        try {
            if (activity == null || activity.getWindow() == null) return;
            View decor = activity.getWindow().getDecorView();
            if (!(decor instanceof ViewGroup)) return;
            ViewGroup rootGroup = (ViewGroup) decor;

            View oldMask = rootGroup.findViewWithTag(MASK_TAG);
            if (oldMask != null) rootGroup.removeView(oldMask);

            String[] keepWords = {
                    "meta account", "accounts centre", "accounts center",
                    "login and security", "contact info", "add new contact info",
                    "add email", "delete email", "delete", "continue", "next", "confirm"
            };
            List<String> blockList = new ArrayList<String>();
            String[] defaults = {
                    "add mobile number", "view profile", "apps", "your likeness", "saved locations",
                    "shop online", "virtual try-on", "devices", "meta ai free", "app appearance",
                    "accent colour", "accent color", "help & support", "help and support",
                    "data & privacy", "app info", "legal & safety", "family centre", "family center",
                    "account status", "subscriptions", "log out", "logout", "voice", "notifications",
                    "cross-profile experiences", "your information and permissions", "meta pay",
                    "manage account", "meta security checkup", "change password",
                    "two-factor authentication", "passkey", "where you're logged in", "emails from meta"
            };
            for (int i = 0; i < defaults.length; i++) blockList.add(defaults[i]);
            if (customHiddenCsv != null && customHiddenCsv.trim().length() > 0) {
                String[] parts = customHiddenCsv.split(",");
                for (int i = 0; i < parts.length; i++) {
                    String w = parts[i].trim().toLowerCase();
                    if (w.length() >= 2) blockList.add(w);
                }
            }
            String[] blockRows = blockList.toArray(new String[0]);

            boolean shouldMaskScreen = (customHiddenCsv != null && customHiddenCsv.trim().length() > 0)
                    || dumpLower.contains("app appearance") || dumpLower.contains("view profile")
                    || dumpLower.contains("family centre") || dumpLower.contains("cross-profile")
                    || dumpLower.contains("meta pay") || dumpLower.contains("two-factor")
                    || dumpLower.contains("change password") || dumpLower.contains("add mobile number");
            if (!shouldMaskScreen) return;

            for (int i = 0; i < views.size(); i++) {
                View v = views.get(i);
                if (v instanceof TextView && !(v instanceof EditText) && v.isShown()) {
                    CharSequence cs = ((TextView) v).getText();
                    if (cs == null) continue;
                    String low = cs.toString().trim().toLowerCase();
                    if (low.length() == 0 || matchesAny(low, keepWords)) continue;
                    if (matchesAny(low, blockRows)) v.setVisibility(View.GONE);
                }
            }

            List<Rect> maskRects = new ArrayList<Rect>();
            List<Rect> keepRects = new ArrayList<Rect>();
            int[] decorLoc = new int[2];
            rootGroup.getLocationOnScreen(decorLoc);

            for (int i = 0; i < roots.size(); i++) {
                try {
                    AccessibilityNodeInfo n = roots.get(i).createAccessibilityNodeInfo();
                    if (n != null) collectLithoMaskRects(n, keepWords, blockRows, maskRects, keepRects, decorLoc, 0);
                } catch (Throwable ignored) {}
            }

            if (!maskRects.isEmpty()) {
                FrameLayout maskLayer = new FrameLayout(activity);
                maskLayer.setTag(MASK_TAG);
                int screenW = activity.getResources().getDisplayMetrics().widthPixels;
                for (int i = 0; i < maskRects.size(); i++) {
                    Rect r = maskRects.get(i);
                    if (overlapsAny(r, keepRects)) continue;
                    View blocker = new View(activity);
                    blocker.setBackgroundColor(Color.parseColor("#080D1A"));
                    blocker.setClickable(true);
                    FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                            Math.min(screenW, Math.max(r.width() + dp(activity, 24), screenW - dp(activity, 20))),
                            Math.max(dp(activity, 28), r.height() + dp(activity, 6))
                    );
                    lp.leftMargin = Math.max(0, r.left - dp(activity, 8));
                    lp.topMargin = Math.max(dp(activity, 48), r.top - dp(activity, 3));
                    maskLayer.addView(blocker, lp);
                }
                rootGroup.addView(maskLayer, new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                View studio = rootGroup.findViewWithTag(STUDIO_TAG);
                if (studio != null) studio.bringToFront();
                View hud = rootGroup.findViewWithTag(HUD_TAG);
                if (hud != null) hud.bringToFront();
            }
        } catch (Throwable ignored) {}
    }

    private void collectLithoMaskRects(AccessibilityNodeInfo node, String[] keepWords, String[] blockRows,
                                       List<Rect> outMasks, List<Rect> outKeeps, int[] decorLoc, int depth) {
        if (node == null || depth > 26) return;
        String txt = "";
        if (node.getText() != null) txt += node.getText().toString().trim().toLowerCase() + " ";
        if (node.getContentDescription() != null) txt += node.getContentDescription().toString().trim().toLowerCase();
        txt = txt.trim();
        if (txt.length() > 0 && txt.length() < 120) {
            Rect b = new Rect();
            node.getBoundsInScreen(b);
            b.offset(-decorLoc[0], -decorLoc[1]);
            if (b.width() > 20 && b.height() > 14 && b.height() < 240) {
                if (matchesAny(txt, keepWords)) outKeeps.add(b);
                else if (matchesAny(txt, blockRows)) outMasks.add(b);
            }
        }
        for (int i = 0; i < node.getChildCount(); i++) {
            collectLithoMaskRects(node.getChild(i), keepWords, blockRows, outMasks, outKeeps, decorLoc, depth + 1);
        }
    }

    private boolean matchesAny(String text, String[] arr) {
        for (int i = 0; i < arr.length; i++) if (text.equals(arr[i]) || text.contains(arr[i])) return true;
        return false;
    }

    private boolean overlapsAny(Rect target, List<Rect> keeps) {
        for (int i = 0; i < keeps.size(); i++) if (Rect.intersects(target, keeps.get(i))) return true;
        return false;
    }

    private void scheduleConfirmedResetAfterDelete(final Activity activity, long waitMs) {
        if (resetInProgress) return;
        resetInProgress = true;
        Toast.makeText(app, "\u2705 Email Deleted! Saving & Resetting...", Toast.LENGTH_SHORT).show();
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                resetInProgress = false;
                fastSelectiveClearData(activity, true);
            }
        }, waitMs);
    }

    public void fastSelectiveClearData(Activity activity, boolean accountCompleted) {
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

            File dataDir = new File(app.getApplicationInfo().dataDir);
            File[] dirs = dataDir.listFiles();
            if (dirs != null) {
                for (int i = 0; i < dirs.length; i++) {
                    File d = dirs[i];
                    String name = d.getName();
                    if ("lib".equals(name) || name.contains("code_cache") || name.contains("shader")) continue;
                    if ("shared_prefs".equals(name)) wipeDirectoryKeepingFile(d, PREF_NAME + ".xml");
                    else wipeDirectoryKeepingFile(d, null);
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
            }, 600L);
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

    private boolean tapNodeOrView(List<View> roots, List<View> views, String targetLower, boolean exact) {
        for (int i = roots.size() - 1; i >= 0; i--) {
            View rootView = roots.get(i);
            try {
                AccessibilityNodeInfo node = rootView.createAccessibilityNodeInfo();
                if (node != null && tapAccNodeWithBounds(rootView, node, targetLower, exact, 0)) return true;
            } catch (Throwable ignored) {}
        }
        for (int i = views.size() - 1; i >= 0; i--) {
            View v = views.get(i);
            if (!v.isShown() || v instanceof EditText) continue;
            if (v instanceof TextView) {
                CharSequence cs = ((TextView) v).getText();
                if (cs != null) {
                    String s = cs.toString().trim().toLowerCase();
                    if (exact ? s.equals(targetLower) : s.contains(targetLower)) {
                        dispatchViewAndCoordTap(v);
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private boolean tapAccNodeWithBounds(View windowRoot, AccessibilityNodeInfo node, String targetLower, boolean exact, int depth) {
        if (node == null || depth > 28) return false;
        for (int i = node.getChildCount() - 1; i >= 0; i--) {
            if (tapAccNodeWithBounds(windowRoot, node.getChild(i), targetLower, exact, depth + 1)) return true;
        }
        String ts = node.getText() != null ? node.getText().toString().trim().toLowerCase() : "";
        String ds = node.getContentDescription() != null ? node.getContentDescription().toString().trim().toLowerCase() : "";
        boolean matched = exact
                ? (ts.equals(targetLower) || ds.equals(targetLower))
                : ((ts.length() > 0 && ts.contains(targetLower)) || (ds.length() > 0 && ds.contains(targetLower)));
        if (matched && node.isVisibleToUser()) {
            Rect bounds = new Rect();
            node.getBoundsInScreen(bounds);
            boolean actionOk = false;
            AccessibilityNodeInfo cur = node;
            for (int up = 0; up < 6 && cur != null; up++) {
                if (cur.isClickable() && cur.isEnabled()) {
                    Rect cb = new Rect();
                    cur.getBoundsInScreen(cb);
                    if (cb.width() > 10 && cb.height() > 10) bounds = cb;
                    if (cur.performAction(AccessibilityNodeInfo.ACTION_CLICK)) { actionOk = true; break; }
                }
                cur = cur.getParent();
            }
            if (bounds.width() > 8 && bounds.height() > 8) {
                dispatchScreenTouchToWindow(windowRoot, bounds.exactCenterX(), bounds.exactCenterY());
                return true;
            }
            return actionOk;
        }
        return false;
    }

    private void dispatchScreenTouchToWindow(View windowRoot, float screenX, float screenY) {
        try {
            View targetRoot = windowRoot != null ? windowRoot : (currentActivity != null ? currentActivity.getWindow().getDecorView() : null);
            if (targetRoot == null) return;
            int[] winLoc = new int[2];
            targetRoot.getLocationOnScreen(winLoc);
            float lx = screenX - winLoc[0];
            float ly = screenY - winLoc[1];
            long downTime = SystemClock.uptimeMillis();
            MotionEvent down = MotionEvent.obtain(downTime, downTime, MotionEvent.ACTION_DOWN, lx, ly, 0);
            MotionEvent up = MotionEvent.obtain(downTime, downTime + 42L, MotionEvent.ACTION_UP, lx, ly, 0);
            targetRoot.dispatchTouchEvent(down);
            targetRoot.dispatchTouchEvent(up);
            down.recycle();
            up.recycle();
        } catch (Throwable ignored) {}
    }

    private void dispatchViewAndCoordTap(View v) {
        if (v == null) return;
        performClickUpward(v);
        int[] loc = new int[2];
        v.getLocationOnScreen(loc);
        dispatchScreenTouchToWindow(v.getRootView(), loc[0] + v.getWidth() / 2f, loc[1] + v.getHeight() / 2f);
    }

    private void cleanFillAndHideIme(Activity activity, EditText et, String value) {
        et.requestFocus();
        et.setText(value);
        et.setSelection(value.length());
        hideKeyboard(activity, et);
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

    private boolean fillOtpFields(Activity activity, List<View> views, String otp) {
        List<EditText> boxes = findAllVisibleEditTexts(views);
        if (boxes.size() >= 6) {
            for (int i = 0; i < 6; i++) {
                EditText b = boxes.get(i);
                b.requestFocus();
                b.setText(String.valueOf(otp.charAt(i)));
                b.setSelection(1);
            }
            hideKeyboard(activity, boxes.get(5));
            return true;
        } else if (boxes.size() == 1) {
            cleanFillAndHideIme(activity, boxes.get(0), otp);
            return true;
        }
        return false;
    }

    private void driveWebViews(List<View> views, Activity activity) {
        for (int i = 0; i < views.size(); i++) {
            View v = views.get(i);
            if (v instanceof WebView && v.isShown()) {
                WebView wv = (WebView) v;
                try {
                    wv.getSettings().setJavaScriptEnabled(true);
                    String safePass = activePass.replace("'", "\\'");
                    String js = "(function(){"
                            + "var b=document.body?document.body.innerText.toLowerCase():'';"
                            + "if(b.indexOf('email deleted')!==-1){window.location.href='about:blank#ad_email_deleted';return;}"
                            + "if(!" + (ultraAuto ? "true" : "false") + ")return;"
                            + "if(b.indexOf('for your security')!==-1||b.indexOf('re-enter your password')!==-1){"
                            + "  var p=document.querySelector('input[type=password]');"
                            + "  if(p&&!p.value){p.focus();p.value='" + safePass + "';p.dispatchEvent(new Event('input',{bubbles:true}));}"
                            + "  var btns=document.querySelectorAll('button,[role=button]');"
                            + "  for(var k=0;k<btns.length;k++){if((btns[k].innerText||'').toLowerCase().indexOf('continue')!==-1)btns[k].click();}"
                            + "}"
                            + "})();";
                    wv.evaluateJavascript(js, null);
                    if (wv.getUrl() != null && wv.getUrl().contains("ad_email_deleted")) scheduleConfirmedResetAfterDelete(activity, 1400L);
                } catch (Throwable ignored) {}
            }
        }
    }

    private boolean handleDateDialogAndPickers(List<View> roots, List<View> views) {
        boolean foundPicker = false;
        for (int i = 0; i < views.size(); i++) {
            View v = views.get(i);
            if (v instanceof DatePicker && v.isShown()) {
                foundPicker = true;
                DatePicker dp = (DatePicker) v;
                if (dp.getYear() > 1999 || dp.getYear() < 1971) dp.updateDate(activeYear, activeMonth, activeDay);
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
        return foundPicker && (tapNodeOrView(roots, views, "set", true)
                || tapNodeOrView(roots, views, "ok", true) || tapNodeOrView(roots, views, "done", true));
    }

    private void tapDelayed(final String targetLower, long delayMs) {
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                try {
                    if (currentActivity != null && !currentActivity.isFinishing()) {
                        List<View> roots = getAllWindowRoots(currentActivity);
                        List<View> views = new ArrayList<View>();
                        for (int i = 0; i < roots.size(); i++) collectViews(roots.get(i), views);
                        if (!tapNodeOrView(roots, views, targetLower, true)) tapNodeOrView(roots, views, targetLower, false);
                    }
                } catch (Throwable ignored) {}
            }
        }, delayMs);
    }

    private boolean clickByDesc(List<View> roots, List<View> views, String descLower) {
        if (tapNodeOrView(roots, views, descLower, false)) return true;
        for (int i = 0; i < views.size(); i++) {
            View v = views.get(i);
            if (!v.isShown()) continue;
            CharSequence cd = v.getContentDescription();
            if (cd != null && cd.toString().toLowerCase().contains(descLower)) { dispatchViewAndCoordTap(v); return true; }
        }
        return false;
    }

    private boolean clickTopLeftDrawerButton(List<View> roots, List<View> views, Activity activity) {
        if (clickByDesc(roots, views, "menu") || clickByDesc(roots, views, "navigation")
                || clickByDesc(roots, views, "drawer") || clickByDesc(roots, views, "sidebar")) return true;
        int sw = activity.getResources().getDisplayMetrics().widthPixels;
        int sh = activity.getResources().getDisplayMetrics().heightPixels;
        for (int i = roots.size() - 1; i >= 0; i--) {
            try {
                Rect r = findTopLeftClickableNode(roots.get(i).createAccessibilityNodeInfo(), sw, sh, dp(activity, 24), 0);
                if (r != null) { dispatchScreenTouchToWindow(roots.get(i), r.exactCenterX(), r.exactCenterY()); return true; }
            } catch (Throwable ignored) {}
        }
        View best = null;
        int bestScore = Integer.MAX_VALUE;
        int[] loc = new int[2];
        for (int i = 0; i < views.size(); i++) {
            View v = views.get(i);
            if (!v.isShown() || !v.isClickable() || v instanceof EditText) continue;
            v.getLocationOnScreen(loc);
            if (loc[0] >= 0 && loc[0] < sw / 3 && loc[1] > dp(activity, 24) && loc[1] < sh / 4) {
                int sc = loc[1] * 2 + loc[0];
                if (sc < bestScore) { bestScore = sc; best = v; }
            }
        }
        if (best != null) { dispatchViewAndCoordTap(best); return true; }
        return false;
    }

    private Rect findTopLeftClickableNode(AccessibilityNodeInfo node, int sw, int sh, int minY, int depth) {
        if (node == null || depth > 22) return null;
        if (node.isClickable() && node.isVisibleToUser()) {
            Rect b = new Rect();
            node.getBoundsInScreen(b);
            if (b.left >= 0 && b.right < sw / 3 && b.top > minY && b.bottom < sh / 4 && b.width() > 20 && b.height() > 20) {
                node.performAction(AccessibilityNodeInfo.ACTION_CLICK);
                return b;
            }
        }
        for (int i = 0; i < node.getChildCount(); i++) {
            Rect found = findTopLeftClickableNode(node.getChild(i), sw, sh, minY, depth + 1);
            if (found != null) return found;
        }
        return null;
    }

    private boolean clickSidebarSettings(List<View> roots, List<View> views, Activity activity) {
        if (clickByDesc(roots, views, "settings")) return true;
        View best = null;
        int maxY = 0;
        int[] loc = new int[2];
        for (int i = 0; i < views.size(); i++) {
            View v = views.get(i);
            if (v.isShown() && v.isClickable() && !(v instanceof EditText)) {
                v.getLocationOnScreen(loc);
                if (loc[1] > maxY) { maxY = loc[1]; best = v; }
            }
        }
        if (best != null) { dispatchViewAndCoordTap(best); return true; }
        return false;
    }

    private void scrollDownAnyContainer(List<View> roots, List<View> views) {
        for (int i = 0; i < roots.size(); i++) {
            try { if (scrollAccNode(roots.get(i).createAccessibilityNodeInfo(), 0)) return; } catch (Throwable ignored) {}
        }
        for (int i = 0; i < views.size(); i++) {
            View v = views.get(i);
            if (v.isShown() && v.canScrollVertically(1)) { try { v.scrollBy(0, 700); return; } catch (Throwable ignored) {} }
        }
    }

    private boolean scrollAccNode(AccessibilityNodeInfo node, int depth) {
        if (node == null || depth > 20) return false;
        if (node.isScrollable() && node.performAction(AccessibilityNodeInfo.ACTION_SCROLL_FORWARD)) return true;
        for (int i = 0; i < node.getChildCount(); i++) if (scrollAccNode(node.getChild(i), depth + 1)) return true;
        return false;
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
                .putBoolean("cyber_theme", cyberThemeOn)
                .putBoolean("hud_min", hudMinimized)
                .putInt("zoom_pct", zoomPercent)
                .putInt("off_x_dp", offsetXDp)
                .putInt("off_y_dp", offsetYDp)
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

    private int extractJsonInt(String json, String key, int defVal) {
        try {
            Matcher m = Pattern.compile("\"" + key + "\"\\s*:\\s*(\\d+)").matcher(json);
            return m.find() ? Integer.parseInt(m.group(1)) : defVal;
        } catch (Throwable t) { return defVal; }
    }

    private int extractJsonSignedInt(String json, String key, int defVal) {
        try {
            Matcher m = Pattern.compile("\"" + key + "\"\\s*:\\s*(-?\\d+)").matcher(json);
            return m.find() ? Integer.parseInt(m.group(1)) : defVal;
        } catch (Throwable t) { return defVal; }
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
        if (HUD_TAG.equals(tag) || STUDIO_TAG.equals(tag) || MASK_TAG.equals(tag) || GRID_TAG.equals(tag) || LOCK_TAG.equals(tag)) return;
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
        tv.setPadding(dp(ctx, 7f), dp(ctx, 3.5f), dp(ctx, 7f), dp(ctx, 3.5f));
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
    @Override public void onActivityResumed(Activity a) { currentActivity = a; applyCyberZoomAndHud(a); }
    @Override public void onActivityPaused(Activity a) {}
    @Override public void onActivityStopped(Activity a) {}
    @Override public void onActivitySaveInstanceState(Activity a, Bundle b) {}
    @Override public void onActivityDestroyed(Activity a) { if (currentActivity == a) currentActivity = null; }
}
