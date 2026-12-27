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
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityNodeInfo;
import android.webkit.CookieManager;
import android.webkit.WebStorage;
import android.webkit.WebView;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.NumberPicker;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONObject;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AdUltraEngine implements Application.ActivityLifecycleCallbacks {

    private static final String PREF_NAME = "adai_admin_v3";
    private static final String HUD_TAG = "ADAI_HUD_V3";
    private static final Pattern EMAIL_REGEX =
            Pattern.compile("[a-zA-Z0-9._%+\\-]+@[a-zA-Z0-9.\\-]+\\.[a-zA-Z]{2,}");
    private static final Pattern OTP_REGEX =
            Pattern.compile("\\b(\\d{6})\\b");

    private static final String[] RANDOM_NAMES = {
            "Ayan Malik", "Zain Raza", "Bilal Tariq", "Hamza Sheikh",
            "Saad Farooq", "Usman Javed", "Fahad Mirza", "Danish Awan",
            "Haris Qureshi", "Salman Gill"
    };

    private static AdUltraEngine instance;
    private final Application app;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private Activity currentActivity;

    private boolean ultraAuto = true;
    private String defaultPass = "asad1122";
    private int stepDelayMs = 220;
    private int completedCount = 0;

    private String ageRulesRaw = "5:24-30\n5:31-42\n10:random";
    private String nameRulesRaw = "5:random";

    private String primaryEmail = "";
    private String secondEmail = "";
    private String lastPastedEmail = "";
    private String lastPastedOtp = "";
    private boolean nameFilledForSession = false;
    private boolean accountsCenterLaunched = false;
    private boolean secondEmailAdded = false;

    private int activeYear = 1994;
    private int activeMonth = 4;
    private int activeDay = 15;
    private String activeDobLabel = "15 May 1994";
    private String activeProfileName = "";

    private long lastActionTs = 0L;
    private String latestClipText = "";
    private boolean resetInProgress = false;
    private TextView adminPillRef;
    private TextView autoPillRef;

    private AdUltraEngine(Application application, boolean defaultAutoMode) {
        this.app = application;
        SharedPreferences sp = app.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        this.ultraAuto = sp.getBoolean("ultra_auto", defaultAutoMode);
        this.defaultPass = sp.getString("def_pass", "asad1122");
        this.stepDelayMs = sp.getInt("step_delay_ms", 220);
        this.completedCount = sp.getInt("completed_count", 0);
        this.ageRulesRaw = sp.getString("age_rules", "5:24-30\n5:31-42\n10:random");
        this.nameRulesRaw = sp.getString("name_rules", "5:random");
        this.primaryEmail = sp.getString("primary_email", "");
        this.secondEmail = sp.getString("second_email", "");
        this.secondEmailAdded = sp.getBoolean("second_added", false);

        computeProfileForCurrentLoopIndex();
        registerInstantClipboardWatcher();
    }

    public static void init(Context context) {
        initWithMode(context, true);
    }

    public static void initWithMode(Context context, boolean defaultAutoMode) {
        try {
            if (context == null) return;
            if (instance != null) {
                if (context instanceof Activity) {
                    instance.currentActivity = (Activity) context;
                    instance.ensureHudPinned((Activity) context);
                }
                return;
            }
            Context appCtx = context.getApplicationContext();
            if (appCtx == null && context instanceof Application) appCtx = context;
            if (appCtx instanceof Application) {
                Application application = (Application) appCtx;
                instance = new AdUltraEngine(application, defaultAutoMode);
                application.registerActivityLifecycleCallbacks(instance);
                if (context instanceof Activity) {
                    instance.currentActivity = (Activity) context;
                } else {
                    Activity top = findTopActivityReflect();
                    if (top != null) instance.currentActivity = top;
                }
                instance.startFastLoop();
            }
        } catch (Throwable ignored) {
        }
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
                            if (currentActivity != null && !currentActivity.isFinishing() && !resetInProgress) {
                                run43sStateMachine(currentActivity);
                            }
                        }
                    });
                }
            });
        } catch (Throwable ignored) {
        }
    }

    private void readClipOnce(ClipboardManager cm) {
        try {
            if (cm != null && cm.hasPrimaryClip()) {
                ClipData cd = cm.getPrimaryClip();
                if (cd != null && cd.getItemCount() > 0 && cd.getItemAt(0).getText() != null) {
                    latestClipText = cd.getItemAt(0).getText().toString().trim();
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private void computeProfileForCurrentLoopIndex() {
        String[] months = {
                "January", "February", "March", "April", "May", "June",
                "July", "August", "September", "October", "November", "December"
        };
        Random r = new Random();
        int curYear = Calendar.getInstance().get(Calendar.YEAR);
        if (curYear < 2025) curYear = 2026;

        String ageSpec = resolveBatchRule(ageRulesRaw, completedCount, "random");
        int minAge = 24;
        int maxAge = 52;
        if (!"random".equalsIgnoreCase(ageSpec) && ageSpec.contains("-")) {
            try {
                String[] parts = ageSpec.split("-");
                minAge = Integer.parseInt(parts[0].trim());
                maxAge = Integer.parseInt(parts[1].trim());
                if (minAge < 18) minAge = 18;
                if (maxAge < minAge) maxAge = minAge;
            } catch (Throwable ignored) {
            }
        } else if (!"random".equalsIgnoreCase(ageSpec)) {
            try {
                minAge = Integer.parseInt(ageSpec.trim());
                maxAge = minAge;
            } catch (Throwable ignored) {
            }
        }

        int chosenAge = minAge + (maxAge > minAge ? r.nextInt(maxAge - minAge + 1) : 0);
        this.activeYear = curYear - chosenAge;
        this.activeMonth = r.nextInt(12);
        this.activeDay = 1 + r.nextInt(28);
        this.activeDobLabel = this.activeDay + " " + months[this.activeMonth] + " " + this.activeYear;

        String nameSpec = resolveBatchRule(nameRulesRaw, completedCount, "random");
        if ("random".equalsIgnoreCase(nameSpec) || nameSpec.length() == 0) {
            this.activeProfileName = RANDOM_NAMES[r.nextInt(RANDOM_NAMES.length)];
        } else {
            this.activeProfileName = nameSpec;
        }
    }

    private String resolveBatchRule(String rawRules, int index, String fallback) {
        if (rawRules == null || rawRules.trim().length() == 0) return fallback;
        String[] lines = rawRules.split("\\r?\\n");
        List<Integer> counts = new ArrayList<Integer>();
        List<String> values = new ArrayList<String>();
        int totalCycle = 0;

        for (int i = 0; i < lines.length; i++) {
            String line = lines[i].trim();
            if (line.length() == 0) continue;
            int colon = line.indexOf(':');
            if (colon > 0) {
                try {
                    int c = Integer.parseInt(line.substring(0, colon).trim());
                    String val = line.substring(colon + 1).trim();
                    if (c > 0 && val.length() > 0) {
                        counts.add(c);
                        values.add(val);
                        totalCycle += c;
                    }
                } catch (Throwable ignored) {
                }
            }
        }
        if (totalCycle <= 0) return fallback;
        int pos = index % totalCycle;
        int acc = 0;
        for (int i = 0; i < counts.size(); i++) {
            acc += counts.get(i);
            if (pos < acc) return values.get(i);
        }
        return fallback;
    }

    private void startFastLoop() {
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                try {
                    if (currentActivity == null) {
                        currentActivity = findTopActivityReflect();
                    }
                    if (currentActivity != null && !currentActivity.isFinishing() && !resetInProgress) {
                        ensureHudPinned(currentActivity);
                        run43sStateMachine(currentActivity);
                    }
                } catch (Throwable ignored) {
                }
                handler.postDelayed(this, Math.max(150, stepDelayMs));
            }
        }, 220L);
    }

    private void ensureHudPinned(final Activity activity) {
        try {
            if (activity == null || activity.getWindow() == null) return;
            View decor = activity.getWindow().getDecorView();
            if (!(decor instanceof ViewGroup)) return;
            ViewGroup root = (ViewGroup) decor;
            View existing = root.findViewWithTag(HUD_TAG);
            if (existing != null) {
                existing.bringToFront();
                return;
            }

            LinearLayout bar = new LinearLayout(activity);
            bar.setTag(HUD_TAG);
            bar.setOrientation(LinearLayout.HORIZONTAL);
            bar.setGravity(Gravity.CENTER_VERTICAL);

            final TextView adminPill = createPill(
                    activity,
                    "\u2699 Admin #" + completedCount,
                    "#0F4C81",
                    "#64B5F6"
            );
            this.adminPillRef = adminPill;
            adminPill.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    openInAppAdminPage(activity);
                }
            });

            final TextView autoPill = createPill(
                    activity,
                    ultraAuto ? "\u26A1 Auto ON" : "Auto OFF",
                    ultraAuto ? "#1E8E3E" : "#3C4043",
                    ultraAuto ? "#81C995" : "#9AA0A6"
            );
            this.autoPillRef = autoPill;
            LinearLayout.LayoutParams lpAuto = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lpAuto.leftMargin = dp(activity, 5);
            autoPill.setLayoutParams(lpAuto);

            autoPill.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    ultraAuto = !ultraAuto;
                    saveAdminPrefs();
                    refreshHudLabels();
                }
            });

            TextView clearPill = createPill(activity, "Clear Data", "#D93025", "#F28B82");
            LinearLayout.LayoutParams lpClear = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lpClear.leftMargin = dp(activity, 5);
            clearPill.setLayoutParams(lpClear);
            clearPill.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    fastSelectiveClearData(activity, false);
                }
            });

            bar.addView(adminPill);
            bar.addView(autoPill);
            bar.addView(clearPill);

            int statusH = getStatusBarHeight(activity);
            FrameLayout.LayoutParams flp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            flp.gravity = Gravity.TOP | Gravity.END;
            flp.topMargin = (statusH > 0 ? statusH : dp(activity, 28)) + dp(activity, 8);
            flp.rightMargin = dp(activity, 10);
            root.addView(bar, flp);
        } catch (Throwable ignored) {
        }
    }

    private void refreshHudLabels() {
        if (adminPillRef != null) {
            adminPillRef.setText("\u2699 Admin #" + completedCount);
        }
        if (autoPillRef != null) {
            autoPillRef.setText(ultraAuto ? "\u26A1 Auto ON" : "Auto OFF");
            applyPillStyle(autoPillRef,
                    ultraAuto ? "#1E8E3E" : "#3C4043",
                    ultraAuto ? "#81C995" : "#9AA0A6");
        }
    }

    private void openInAppAdminPage(final Activity activity) {
        try {
            ScrollView scroll = new ScrollView(activity);
            LinearLayout root = new LinearLayout(activity);
            root.setOrientation(LinearLayout.VERTICAL);
            root.setBackgroundColor(Color.parseColor("#0D1117"));
            int pad = dp(activity, 16);
            root.setPadding(pad, pad, pad, pad);
            scroll.addView(root);

            TextView header = new TextView(activity);
            header.setText("AD AI — Admin Loop Studio (Completed: #" + completedCount + ")");
            header.setTextColor(Color.parseColor("#58A6FF"));
            header.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
            header.setTypeface(Typeface.DEFAULT_BOLD);
            root.addView(header);

            TextView sub = new TextView(activity);
            sub.setText("Next Active Profile -> DOB: " + activeDobLabel + " | Name: " + activeProfileName);
            sub.setTextColor(Color.parseColor("#8B949E"));
            sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            sub.setPadding(0, dp(activity, 4), 0, dp(activity, 10));
            root.addView(sub);

            root.addView(makeAdminLabel(activity, "1. Age Loop Rules (Count:Min-Max or Count:random):"));
            final EditText ageBox = makeAdminInput(activity, ageRulesRaw, true);
            root.addView(ageBox);

            root.addView(makeAdminLabel(activity, "2. Name Loop Rules (Count:Name or Count:random):"));
            final EditText nameBox = makeAdminInput(activity, nameRulesRaw, true);
            root.addView(nameBox);

            root.addView(makeAdminLabel(activity, "3. Default Auto Password:"));
            final EditText passBox = makeAdminInput(activity, defaultPass, false);
            root.addView(passBox);

            root.addView(makeAdminLabel(activity, "4. Fast Action Speed (ms, 180-260):"));
            final EditText speedBox = makeAdminInput(activity, String.valueOf(stepDelayMs), false);
            speedBox.setInputType(InputType.TYPE_CLASS_NUMBER);
            root.addView(speedBox);

            TextView importBtn = createPill(activity, "\uD83D\uDCCB Import Web App Config from Clipboard", "#1F6FEB", "#79C0FF");
            LinearLayout.LayoutParams lpImp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lpImp.topMargin = dp(activity, 12);
            importBtn.setGravity(Gravity.CENTER);
            importBtn.setLayoutParams(lpImp);
            importBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    ClipboardManager cm = (ClipboardManager) app.getSystemService(Context.CLIPBOARD_SERVICE);
                    readClipOnce(cm);
                    if (applyWebJsonConfig(latestClipText)) {
                        ageBox.setText(ageRulesRaw);
                        nameBox.setText(nameRulesRaw);
                        passBox.setText(defaultPass);
                        speedBox.setText(String.valueOf(stepDelayMs));
                        Toast.makeText(app, "Web App Config Imported!", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(app, "Copy Config JSON from AD AI Web App first", Toast.LENGTH_SHORT).show();
                    }
                }
            });
            root.addView(importBtn);

            new AlertDialog.Builder(activity)
                    .setView(scroll)
                    .setPositiveButton("Save Rules", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            ageRulesRaw = getTextTrim(ageBox);
                            nameRulesRaw = getTextTrim(nameBox);
                            String p = getTextTrim(passBox);
                            if (p.length() > 0) defaultPass = p;
                            try {
                                int spd = Integer.parseInt(getTextTrim(speedBox));
                                stepDelayMs = Math.max(140, Math.min(1000, spd));
                            } catch (Throwable ignored) {
                            }
                            computeProfileForCurrentLoopIndex();
                            saveAdminPrefs();
                            refreshHudLabels();
                            Toast.makeText(app, "Admin Loop Saved! Next DOB: " + activeDobLabel, Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNeutralButton("Reset #0", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            completedCount = 0;
                            computeProfileForCurrentLoopIndex();
                            saveAdminPrefs();
                            refreshHudLabels();
                            Toast.makeText(app, "Loop Counter Reset to #0", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNegativeButton("Close", null)
                    .show();
        } catch (Throwable ignored) {
        }
    }

    private boolean applyWebJsonConfig(String raw) {
        try {
            if (raw == null || !raw.contains("adai_cfg")) return false;
            int start = raw.indexOf('{');
            int end = raw.lastIndexOf('}');
            if (start < 0 || end <= start) return false;
            JSONObject obj = new JSONObject(raw.substring(start, end + 1));
            if (obj.optInt("adai_cfg", 0) != 1) return false;
            this.ageRulesRaw = obj.optString("age_rules", this.ageRulesRaw);
            this.nameRulesRaw = obj.optString("name_rules", this.nameRulesRaw);
            this.defaultPass = obj.optString("def_pass", this.defaultPass);
            this.stepDelayMs = obj.optInt("step_delay_ms", this.stepDelayMs);
            computeProfileForCurrentLoopIndex();
            saveAdminPrefs();
            refreshHudLabels();
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private void run43sStateMachine(final Activity activity) {
        List<View> roots = getAllWindowRoots(activity);
        List<View> allViews = new ArrayList<View>();
        for (int i = 0; i < roots.size(); i++) {
            collectViews(roots.get(i), allViews);
        }

        driveAccountsCenterWebViews(allViews, activity);

        long now = System.currentTimeMillis();
        if (now - lastActionTs < Math.max(150L, stepDelayMs)) return;

        if (handleDateDialogAndPickers(allViews)) {
            lastActionTs = now;
            return;
        }

        String dump = dumpAllScreenText(roots, allViews).toLowerCase();
        if (dump.length() == 0) return;

        if (dump.contains("email deleted")) {
            lastActionTs = now;
            fastSelectiveClearData(activity, true);
            return;
        }

        if (!ultraAuto) return;

        if (dump.contains("mobile number or email")
                || dump.contains("add email")
                || dump.contains("confirm your account")
                || dump.contains("confirmation code")
                || dump.contains("6-digit code")) {
            ClipboardManager cm = (ClipboardManager) app.getSystemService(Context.CLIPBOARD_SERVICE);
            readClipOnce(cm);
        }

        // PART 1: SIGNUP / LOGIN
        if ((dump.contains("get started with meta ai") || dump.contains("set up a device"))
                && !dump.contains("mobile number or email")) {
            if (clickSmart(roots, allViews, "log in or create an account")
                    || clickSmart(roots, allViews, "continue")
                    || clickSmart(roots, allViews, "log in")) {
                lastActionTs = now;
                return;
            }
        }

        if (dump.contains("mobile number or email") && !dump.contains("confirm your account")) {
            EditText emailEt = findEditText(allViews, false);
            if (emailEt != null) {
                String curVal = getTextTrim(emailEt);
                String clipEmail = extractFirst(latestClipText, EMAIL_REGEX);
                if (curVal.length() == 0 && clipEmail.length() > 0 && !clipEmail.equalsIgnoreCase(lastPastedEmail)) {
                    fillInputAndNotify(emailEt, clipEmail);
                    lastPastedEmail = clipEmail;
                    primaryEmail = clipEmail;
                    saveAdminPrefs();
                    lastActionTs = now;
                    clickDelayed("next", 160L);
                    return;
                } else if (extractFirst(curVal, EMAIL_REGEX).length() > 0) {
                    if (primaryEmail.length() == 0) {
                        primaryEmail = extractFirst(curVal, EMAIL_REGEX);
                        saveAdminPrefs();
                    }
                    if (clickSmart(roots, allViews, "next")) {
                        lastActionTs = now;
                        return;
                    }
                }
            }
        }

        if (dump.contains("create new account") && !dump.contains("mobile number or email")) {
            if (clickSmart(roots, allViews, "create new account")) {
                lastActionTs = now;
                return;
            }
        }

        if (dump.contains("get started on meta ai") || (dump.contains("birthday") && dump.contains("password"))) {
            boolean badDob = dump.contains("0 years old")
                    || dump.contains("1 year old")
                    || dump.contains("2026")
                    || dump.contains("2025");
            if (badDob) {
                if (clickSmart(roots, allViews, "0 years old")
                        || clickSmart(roots, allViews, "2026")
                        || clickSmart(roots, allViews, "birthday")) {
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
                    fillInputAndNotify(passEt, defaultPass);
                    lastActionTs = now;
                    if (!badDob) clickDelayed("continue", 160L);
                    return;
                } else if (!badDob && clickSmart(roots, allViews, "continue")) {
                    lastActionTs = now;
                    return;
                }
            }
        }

        if (dump.contains("edit your meta ai details") || dump.contains("name (optional)")) {
            List<EditText> ets = findAllVisibleEditTexts(allViews);
            if (!nameFilledForSession && !ets.isEmpty() && activeProfileName.length() > 0) {
                fillInputAndNotify(ets.get(0), activeProfileName);
                nameFilledForSession = true;
                lastActionTs = now;
                clickDelayed("confirm", 150L);
                return;
            }
            if (dump.contains("already taken") || dump.contains("not available") || dump.contains("try another")) {
                if (!ets.isEmpty()) {
                    EditText target = ets.get(ets.size() - 1);
                    String base = getTextTrim(target).replaceAll("\\s+", "_").toLowerCase();
                    if (base.length() == 0) base = "user";
                    fillInputAndNotify(target, base + (100 + new Random().nextInt(899)));
                    lastActionTs = now;
                    clickDelayed("confirm", 160L);
                    return;
                }
            }
            if (clickSmart(roots, allViews, "confirm") || clickSmart(roots, allViews, "continue")) {
                lastActionTs = now;
                return;
            }
        }

        if (dump.contains("confirm your account")
                || dump.contains("6-digit code")
                || dump.contains("enter your confirmation code")
                || dump.contains("we sent an email with your confirmation code")) {
            String otp = extractFirst(latestClipText, OTP_REGEX);
            if (otp.length() == 6 && !otp.equals(lastPastedOtp)) {
                if (fillOtpFields(allViews, otp)) {
                    lastPastedOtp = otp;
                    if (!dump.contains("confirm your account")) {
                        secondEmailAdded = true;
                        saveAdminPrefs();
                    }
                    lastActionTs = now;
                    clickDelayed("next", 170L);
                    clickDelayed("continue", 220L);
                    return;
                }
            } else if (otp.length() == 6 && otp.equals(lastPastedOtp)) {
                if (clickSmart(roots, allViews, "next") || clickSmart(roots, allViews, "continue")) {
                    lastActionTs = now;
                    return;
                }
            }
        }

        // PART 2: DIRECT ADD EMAIL -> DELETE OLD -> FAST CLEAR
        if (!secondEmailAdded && (dump.contains("continue with meta ai")
                || dump.contains("turn on notifications")
                || dump.contains("ask meta ai")
                || dump.contains("where should we start")
                || dump.contains("hey! i'm meta ai"))) {

            if (!accountsCenterLaunched && launchInternalAccountsCenter(activity)) {
                accountsCenterLaunched = true;
                lastActionTs = now;
                return;
            }

            if (dump.contains("continue with meta ai") && clickSmart(roots, allViews, "continue with meta ai")) {
                lastActionTs = now;
                return;
            }
            if (dump.contains("turn on notifications")) {
                if (!clickByDesc(allViews, "close")
                        && !clickByDesc(allViews, "dismiss")
                        && !clickSmart(roots, allViews, "not now")) {
                    try { activity.onBackPressed(); } catch (Throwable ignored) {}
                }
                lastActionTs = now;
                return;
            }
            if (!dump.contains("new chat") && clickTopLeftDrawerButton(allViews, activity)) {
                lastActionTs = now;
                return;
            }
        }

        if (!secondEmailAdded && dump.contains("new chat") && (dump.contains("devices") || dump.contains("history") || dump.contains("settings"))) {
            if (clickSmart(roots, allViews, "settings") || clickSidebarSettings(allViews)) {
                lastActionTs = now;
                return;
            }
        }

        if (!secondEmailAdded && (dump.contains("app appearance") || dump.contains("voice") || dump.contains("data & privacy"))) {
            if (clickSmart(roots, allViews, "meta account") || clickSmart(roots, allViews, "accounts centre")) {
                lastActionTs = now;
                return;
            }
            scrollDownAnyList(allViews);
            lastActionTs = now;
            return;
        }

        if (!secondEmailAdded && (dump.contains("manage account") || dump.contains("login and security") || dump.contains("personal details"))) {
            if (clickSmart(roots, allViews, "contact info")
                    || clickSmart(roots, allViews, "login and security")
                    || clickSmart(roots, allViews, "personal details")) {
                lastActionTs = now;
                return;
            }
        }

        if (!secondEmailAdded && dump.contains("two-factor authentication") && dump.contains("contact info")) {
            if (clickSmart(roots, allViews, "contact info")) {
                lastActionTs = now;
                return;
            }
        }

        if (dump.contains("add email") && (dump.contains("enter email") || dump.contains("access any profiles"))) {
            EditText addEt = findEditText(allViews, false);
            if (addEt != null) {
                String cur = getTextTrim(addEt);
                String clipEmail = extractFirst(latestClipText, EMAIL_REGEX);
                if (cur.length() == 0
                        && clipEmail.length() > 0
                        && !clipEmail.equalsIgnoreCase(primaryEmail)
                        && !clipEmail.equalsIgnoreCase(lastPastedEmail)) {
                    fillInputAndNotify(addEt, clipEmail);
                    lastPastedEmail = clipEmail;
                    secondEmail = clipEmail;
                    saveAdminPrefs();
                    lastActionTs = now;
                    clickDelayed("next", 160L);
                    return;
                } else if (extractFirst(cur, EMAIL_REGEX).length() > 0 && clickSmart(roots, allViews, "next")) {
                    lastActionTs = now;
                    return;
                }
            }
        }

        if (dump.contains("added your email") || dump.contains("email added")) {
            secondEmailAdded = true;
            saveAdminPrefs();
            if (clickSmart(roots, allViews, "done") || clickSmart(roots, allViews, "close")) {
                lastActionTs = now;
                return;
            }
        }

        if (dump.contains("delete email")) {
            if (dump.contains("cancel") || dump.contains("no longer be able") || dump.contains("delete email?")) {
                if (clickExactSmart(roots, allViews, "delete") || clickSmart(roots, allViews, "delete")) {
                    lastActionTs = now;
                    return;
                }
            } else if (dump.contains("manage visibility") || secondEmailAdded) {
                if (clickSmart(roots, allViews, "delete email")) {
                    lastActionTs = now;
                    return;
                }
            }
        }

        if (dump.contains("contact info") && !dump.contains("manage visibility")) {
            if (dump.contains("add mobile number") && dump.contains("add email")) {
                if (clickSmart(roots, allViews, "add email")) {
                    lastActionTs = now;
                    return;
                }
            }

            List<String> visibleEmails = extractAllEmailsFromText(dump);
            if (visibleEmails.size() >= 2) {
                secondEmailAdded = true;
                saveAdminPrefs();
                String targetOld = primaryEmail;
                if (targetOld.length() == 0) {
                    for (int i = 0; i < visibleEmails.size(); i++) {
                        if (!visibleEmails.get(i).equalsIgnoreCase(secondEmail)) {
                            targetOld = visibleEmails.get(i);
                            break;
                        }
                    }
                }
                if (targetOld.length() > 0 && clickSmart(roots, allViews, targetOld.toLowerCase())) {
                    lastActionTs = now;
                    return;
                }
            } else if (visibleEmails.size() == 1) {
                String sole = visibleEmails.get(0);
                if (secondEmailAdded && (primaryEmail.length() == 0 || !sole.equalsIgnoreCase(primaryEmail))) {
                    lastActionTs = now;
                    fastSelectiveClearData(activity, true);
                    return;
                }
                if (primaryEmail.length() == 0) {
                    primaryEmail = sole;
                    saveAdminPrefs();
                }
                if (clickSmart(roots, allViews, "add new contact info") || clickSmart(roots, allViews, "add email")) {
                    lastActionTs = now;
                    return;
                }
            }
        }

        if (dump.contains("for your security") || dump.contains("re-enter your password")) {
            EditText secPass = findEditText(allViews, true);
            if (secPass == null) secPass = findEditText(allViews, false);
            if (secPass != null) {
                if (getTextTrim(secPass).length() == 0) {
                    fillInputAndNotify(secPass, defaultPass);
                    lastActionTs = now;
                    clickDelayed("continue", 160L);
                    return;
                } else if (clickSmart(roots, allViews, "continue")) {
                    lastActionTs = now;
                    return;
                }
            }
        }
    }

    private boolean launchInternalAccountsCenter(Activity activity) {
        String targetUrl = "https://accountscenter.meta.com/personal_info/contact_points/";
        try {
            Intent ac = new Intent();
            ac.setComponent(new ComponentName(
                    app.getPackageName(),
                    "com.facebook.wearable.companion.accountcenter.MwaWebViewAccountsCenterActivity"
            ));
            ac.setData(Uri.parse(targetUrl));
            ac.putExtra("initial_url", targetUrl);
            ac.putExtra("url", targetUrl);
            ac.putExtra("entrypoint", "meta_ai_account_settings");
            activity.startActivity(ac);
            return true;
        } catch (Throwable ignored) {
        }
        return false;
    }

    public void fastSelectiveClearData(Activity activity, boolean accountCompleted) {
        if (resetInProgress) return;
        resetInProgress = true;
        try {
            if (accountCompleted) {
                completedCount++;
            }
            primaryEmail = "";
            secondEmail = "";
            lastPastedEmail = "";
            lastPastedOtp = "";
            nameFilledForSession = false;
            accountsCenterLaunched = false;
            secondEmailAdded = false;

            computeProfileForCurrentLoopIndex();
            saveAdminPrefs();
            refreshHudLabels();

            try {
                CookieManager cm = CookieManager.getInstance();
                cm.removeAllCookies(null);
                cm.flush();
                WebStorage.getInstance().deleteAllData();
            } catch (Throwable ignored) {
            }

            File dataDir = new File(app.getApplicationInfo().dataDir);
            File[] dirs = dataDir.listFiles();
            if (dirs != null) {
                for (int i = 0; i < dirs.length; i++) {
                    File d = dirs[i];
                    String name = d.getName();
                    if ("lib".equals(name) || name.contains("code_cache") || name.contains("shader")) {
                        continue;
                    }
                    if ("shared_prefs".equals(name)) {
                        wipeDirectoryKeepingFile(d, PREF_NAME + ".xml");
                    } else {
                        wipeDirectoryKeepingFile(d, null);
                    }
                }
            }

            Toast.makeText(app, accountCompleted
                    ? ("\u26A1 #" + completedCount + " Done! Next DOB: " + activeDobLabel)
                    : "\u26A1 Session Cleared! Auto Ready", Toast.LENGTH_SHORT).show();

            Intent launch = app.getPackageManager().getLaunchIntentForPackage(app.getPackageName());
            if (launch != null) {
                launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_CLEAR_TASK
                        | Intent.FLAG_ACTIVITY_NO_ANIMATION);
                app.startActivity(launch);
                if (activity != null) activity.overridePendingTransition(0, 0);
            }
        } catch (Throwable ignored) {
        } finally {
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    resetInProgress = false;
                }
            }, 650L);
        }
    }

    private void wipeDirectoryKeepingFile(File dir, String keepFileName) {
        if (dir == null || !dir.exists()) return;
        File[] files = dir.listFiles();
        if (files != null) {
            for (int i = 0; i < files.length; i++) {
                File f = files[i];
                if (keepFileName != null && keepFileName.equals(f.getName())) continue;
                if (f.isDirectory()) {
                    wipeDirectoryKeepingFile(f, null);
                }
                f.delete();
            }
        }
    }

    private void fillInputAndNotify(EditText et, String value) {
        et.requestFocus();
        et.performClick();
        et.setText(value);
        et.setSelection(value.length());
        et.dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_SPACE));
        et.dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_DEL));
    }

    private boolean fillOtpFields(List<View> views, String otp) {
        List<EditText> boxes = findAllVisibleEditTexts(views);
        if (boxes.size() >= 6) {
            for (int i = 0; i < 6; i++) {
                EditText box = boxes.get(i);
                box.requestFocus();
                box.setText(String.valueOf(otp.charAt(i)));
                int code = KeyEvent.KEYCODE_0 + (otp.charAt(i) - '0');
                box.dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, code));
                box.dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, code));
            }
            return true;
        } else if (boxes.size() == 1) {
            fillInputAndNotify(boxes.get(0), otp);
            return true;
        }
        return false;
    }

    private void driveAccountsCenterWebViews(List<View> views, Activity activity) {
        for (int i = 0; i < views.size(); i++) {
            View v = views.get(i);
            if (v instanceof WebView && v.isShown()) {
                WebView wv = (WebView) v;
                try {
                    wv.getSettings().setJavaScriptEnabled(true);
                    String safePass = defaultPass.replace("'", "\\'");
                    String js = "(function(){"
                            + "var b=document.body?document.body.innerText.toLowerCase():'';"
                            + "if(b.indexOf('email deleted')!==-1){window.location.href='about:blank#ad_email_deleted';return;}"
                            + "if(!" + (ultraAuto ? "true" : "false") + ")return;"
                            + "if(b.indexOf('for your security')!==-1||b.indexOf('re-enter your password')!==-1){"
                            + "  var p=document.querySelector('input[type=password]');"
                            + "  if(p&&!p.value){p.focus();p.value='" + safePass + "';p.dispatchEvent(new Event('input',{bubbles:true}));}"
                            + "}"
                            + "})();";
                    wv.evaluateJavascript(js, null);
                    if (wv.getUrl() != null && wv.getUrl().contains("ad_email_deleted")) {
                        fastSelectiveClearData(activity, true);
                    }
                } catch (Throwable ignored) {
                }
            }
        }
    }

    private boolean handleDateDialogAndPickers(List<View> views) {
        boolean foundPicker = false;
        for (int i = 0; i < views.size(); i++) {
            View v = views.get(i);
            if (v instanceof DatePicker && v.isShown()) {
                foundPicker = true;
                DatePicker dp = (DatePicker) v;
                if (dp.getYear() != activeYear) {
                    dp.updateDate(activeYear, activeMonth, activeDay);
                }
            } else if (v instanceof NumberPicker && v.isShown()) {
                NumberPicker np = (NumberPicker) v;
                if (np.getMaxValue() >= 2020) {
                    foundPicker = true;
                    if (np.getValue() != activeYear) {
                        try {
                            Method m = NumberPicker.class.getDeclaredMethod("setValueInternal", int.class, boolean.class);
                            m.setAccessible(true);
                            m.invoke(np, activeYear, true);
                        } catch (Throwable t) {
                            np.setValue(activeYear);
                        }
                    }
                }
            }
        }
        return foundPicker && (clickByText(views, "set") || clickByText(views, "ok") || clickByText(views, "done"));
    }

    private void clickDelayed(final String targetLower, long delayMs) {
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                try {
                    if (currentActivity != null && !currentActivity.isFinishing()) {
                        List<View> roots = getAllWindowRoots(currentActivity);
                        List<View> views = new ArrayList<View>();
                        for (int i = 0; i < roots.size(); i++) collectViews(roots.get(i), views);
                        clickSmart(roots, views, targetLower);
                    }
                } catch (Throwable ignored) {
                }
            }
        }, delayMs);
    }

    private void saveAdminPrefs() {
        app.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                .edit()
                .putBoolean("ultra_auto", ultraAuto)
                .putString("def_pass", defaultPass)
                .putInt("step_delay_ms", stepDelayMs)
                .putInt("completed_count", completedCount)
                .putString("age_rules", ageRulesRaw)
                .putString("name_rules", nameRulesRaw)
                .putString("primary_email", primaryEmail)
                .putString("second_email", secondEmail)
                .putBoolean("second_added", secondEmailAdded)
                .apply();
    }

    private TextView makeAdminLabel(Context ctx, String txt) {
        TextView tv = new TextView(ctx);
        tv.setText(txt);
        tv.setTextColor(Color.parseColor("#C9D1D9"));
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        tv.setPadding(0, dp(ctx, 8), 0, dp(ctx, 4));
        return tv;
    }

    private EditText makeAdminInput(Context ctx, String val, boolean multiLine) {
        EditText et = new EditText(ctx);
        et.setText(val);
        et.setTextColor(Color.WHITE);
        et.setHintTextColor(Color.GRAY);
        et.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        if (multiLine) {
            et.setMinLines(2);
            et.setMaxLines(5);
        } else {
            et.setSingleLine(true);
        }
        int p = dp(ctx, 8);
        et.setPadding(p, p, p, p);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor("#161B22"));
        bg.setCornerRadius(dp(ctx, 8));
        bg.setStroke(dp(ctx, 1), Color.parseColor("#30363D"));
        et.setBackground(bg);
        return et;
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
        } catch (Throwable ignored) {
        }
        return null;
    }

    private List<EditText> findAllVisibleEditTexts(List<View> views) {
        List<EditText> list = new ArrayList<EditText>();
        for (int i = 0; i < views.size(); i++) {
            View v = views.get(i);
            if (v instanceof EditText && v.isShown()) list.add((EditText) v);
        }
        return list;
    }

    private String dumpAllScreenText(List<View> roots, List<View> views) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < views.size(); i++) {
            View v = views.get(i);
            if (!v.isShown()) continue;
            if (v instanceof TextView) {
                CharSequence cs = ((TextView) v).getText();
                if (cs != null && cs.length() > 0) sb.append(cs).append(' ');
                CharSequence hint = ((TextView) v).getHint();
                if (hint != null && hint.length() > 0) sb.append(hint).append(' ');
            }
            CharSequence cd = v.getContentDescription();
            if (cd != null && cd.length() > 0) sb.append(cd).append(' ');
        }
        for (int i = 0; i < roots.size(); i++) {
            try {
                AccessibilityNodeInfo node = roots.get(i).createAccessibilityNodeInfo();
                if (node != null) appendAccessibilityText(node, sb, 0);
            } catch (Throwable ignored) {
            }
        }
        return sb.toString();
    }

    private void appendAccessibilityText(AccessibilityNodeInfo node, StringBuilder sb, int depth) {
        if (node == null || depth > 28) return;
        CharSequence t = node.getText();
        if (t != null && t.length() > 0) sb.append(t).append(' ');
        CharSequence d = node.getContentDescription();
        if (d != null && d.length() > 0) sb.append(d).append(' ');
        int count = node.getChildCount();
        for (int i = 0; i < count; i++) appendAccessibilityText(node.getChild(i), sb, depth + 1);
    }

    private boolean clickExactSmart(List<View> roots, List<View> views, String exactLower) {
        if (clickExactButton(views, exactLower)) return true;
        for (int i = roots.size() - 1; i >= 0; i--) {
            try {
                AccessibilityNodeInfo node = roots.get(i).createAccessibilityNodeInfo();
                if (node != null && clickNodeRecursive(node, exactLower, true, 0)) return true;
            } catch (Throwable ignored) {
            }
        }
        return false;
    }

    private boolean clickSmart(List<View> roots, List<View> views, String targetLower) {
        if (clickExactSmart(roots, views, targetLower)) return true;
        if (clickByText(views, targetLower)) return true;
        for (int i = roots.size() - 1; i >= 0; i--) {
            try {
                AccessibilityNodeInfo node = roots.get(i).createAccessibilityNodeInfo();
                if (node != null && clickNodeRecursive(node, targetLower, false, 0)) return true;
            } catch (Throwable ignored) {
            }
        }
        return false;
    }

    private boolean clickNodeRecursive(AccessibilityNodeInfo node, String targetLower, boolean exact, int depth) {
        if (node == null || depth > 28) return false;
        CharSequence t = node.getText();
        CharSequence d = node.getContentDescription();
        String ts = t != null ? t.toString().trim().toLowerCase() : "";
        String ds = d != null ? d.toString().trim().toLowerCase() : "";
        boolean matched = exact
                ? (ts.equals(targetLower) || ds.equals(targetLower))
                : (ts.contains(targetLower) || ds.contains(targetLower));
        if (matched) {
            AccessibilityNodeInfo cur = node;
            for (int up = 0; up < 5 && cur != null; up++) {
                if (cur.isClickable() && cur.performAction(AccessibilityNodeInfo.ACTION_CLICK)) return true;
                cur = cur.getParent();
            }
        }
        int count = node.getChildCount();
        for (int i = 0; i < count; i++) {
            if (clickNodeRecursive(node.getChild(i), targetLower, exact, depth + 1)) return true;
        }
        return false;
    }

    private boolean scrollDownAnyList(List<View> views) {
        for (int i = 0; i < views.size(); i++) {
            View v = views.get(i);
            if (v.isShown() && v.canScrollVertically(1)) {
                try {
                    if (v instanceof ScrollView) ((ScrollView) v).smoothScrollBy(0, 850);
                    else v.scrollBy(0, 850);
                    return true;
                } catch (Throwable ignored) {
                }
            }
        }
        return false;
    }

    private boolean clickTopLeftDrawerButton(List<View> views, Activity activity) {
        if (clickByDesc(views, "menu") || clickByDesc(views, "navigation") || clickByDesc(views, "drawer") || clickByDesc(views, "sidebar")) {
            return true;
        }
        int screenW = activity.getResources().getDisplayMetrics().widthPixels;
        int screenH = activity.getResources().getDisplayMetrics().heightPixels;
        View best = null;
        int bestScore = Integer.MAX_VALUE;
        int[] loc = new int[2];
        for (int i = 0; i < views.size(); i++) {
            View v = views.get(i);
            if (!v.isShown() || !v.isClickable() || v instanceof EditText) continue;
            v.getLocationOnScreen(loc);
            if (loc[0] >= 0 && loc[0] < screenW / 3 && loc[1] > dp(activity, 24) && loc[1] < screenH / 5) {
                int score = loc[1] * 2 + loc[0];
                if (score < bestScore) {
                    bestScore = score;
                    best = v;
                }
            }
        }
        return best != null && performClickUpward(best);
    }

    private boolean clickSidebarSettings(List<View> views) {
        if (clickByDesc(views, "settings")) return true;
        View best = null;
        int maxY = 0;
        int[] loc = new int[2];
        for (int i = 0; i < views.size(); i++) {
            View v = views.get(i);
            if (v.isShown() && v.isClickable() && !(v instanceof EditText)) {
                v.getLocationOnScreen(loc);
                if (loc[1] > maxY) {
                    maxY = loc[1];
                    best = v;
                }
            }
        }
        return best != null && performClickUpward(best);
    }

    private List<View> getAllWindowRoots(Activity fallbackActivity) {
        List<View> roots = new ArrayList<View>();
        try {
            Class<?> wmgClass = Class.forName("android.view.WindowManagerGlobal");
            Method getInst = wmgClass.getMethod("getInstance");
            Object wmg = getInst.invoke(null);
            Field mViewsField = wmgClass.getDeclaredField("mViews");
            mViewsField.setAccessible(true);
            Object raw = mViewsField.get(wmg);
            if (raw instanceof List) {
                List<?> list = (List<?>) raw;
                for (int i = 0; i < list.size(); i++) {
                    Object item = list.get(i);
                    if (item instanceof View) roots.add((View) item);
                }
            }
        } catch (Throwable ignored) {
        }
        if (roots.isEmpty() && fallbackActivity != null && fallbackActivity.getWindow() != null) {
            roots.add(fallbackActivity.getWindow().getDecorView());
        }
        return roots;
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

    private String getTextTrim(EditText et) {
        return (et != null && et.getText() != null) ? et.getText().toString().trim() : "";
    }

    private boolean clickExactButton(List<View> views, String exactLower) {
        for (int i = views.size() - 1; i >= 0; i--) {
            View v = views.get(i);
            if (!v.isShown()) continue;
            if (v instanceof TextView && !(v instanceof EditText)) {
                CharSequence cs = ((TextView) v).getText();
                if (cs != null && cs.toString().trim().toLowerCase().equals(exactLower)) {
                    if (performClickUpward(v)) return true;
                }
            }
        }
        return false;
    }

    private boolean clickByText(List<View> views, String targetLower) {
        if (clickExactButton(views, targetLower)) return true;
        for (int i = views.size() - 1; i >= 0; i--) {
            View v = views.get(i);
            if (!v.isShown()) continue;
            if (v instanceof TextView && !(v instanceof EditText)) {
                CharSequence cs = ((TextView) v).getText();
                if (cs != null && cs.toString().trim().toLowerCase().contains(targetLower)) {
                    if (performClickUpward(v)) return true;
                }
            }
        }
        return false;
    }

    private boolean clickByDesc(List<View> views, String descLower) {
        for (int i = 0; i < views.size(); i++) {
            View v = views.get(i);
            if (!v.isShown()) continue;
            CharSequence cd = v.getContentDescription();
            if (cd != null && cd.toString().toLowerCase().contains(descLower)) {
                if (performClickUpward(v)) return true;
            }
        }
        return false;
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
            boolean exists = false;
            for (int i = 0; i < out.size(); i++) {
                if (out.get(i).equalsIgnoreCase(em)) { exists = true; break; }
            }
            if (!exists) out.add(em);
        }
        return out;
    }

    private void collectViews(View v, List<View> out) {
        if (v == null || HUD_TAG.equals(v.getTag())) return;
        out.add(v);
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            int count = vg.getChildCount();
            for (int i = 0; i < count; i++) collectViews(vg.getChildAt(i), out);
        }
    }

    private int getStatusBarHeight(Context ctx) {
        int resId = ctx.getResources().getIdentifier("status_bar_height", "dimen", "android");
        return resId > 0 ? ctx.getResources().getDimensionPixelSize(resId) : dp(ctx, 28);
    }

    private TextView createPill(Context ctx, String text, String bgHex, String strokeHex) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextColor(Color.WHITE);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setPadding(dp(ctx, 9), dp(ctx, 4), dp(ctx, 9), dp(ctx, 4));
        applyPillStyle(tv, bgHex, strokeHex);
        return tv;
    }

    private void applyPillStyle(TextView tv, String bgHex, String strokeHex) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(Color.parseColor(bgHex));
        gd.setCornerRadius(dp(tv.getContext(), 14));
        gd.setStroke(dp(tv.getContext(), 1), Color.parseColor(strokeHex));
        tv.setBackground(gd);
    }

    private int dp(Context ctx, float value) {
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, ctx.getResources().getDisplayMetrics());
    }

    @Override public void onActivityCreated(Activity a, Bundle b) { currentActivity = a; }
    @Override public void onActivityStarted(Activity a) {}
    @Override public void onActivityResumed(Activity a) { currentActivity = a; ensureHudPinned(a); }
    @Override public void onActivityPaused(Activity a) {}
    @Override public void onActivityStopped(Activity a) {}
    @Override public void onActivitySaveInstanceState(Activity a, Bundle b) {}
    @Override public void onActivityDestroyed(Activity a) { if (currentActivity == a) currentActivity = null; }
}
