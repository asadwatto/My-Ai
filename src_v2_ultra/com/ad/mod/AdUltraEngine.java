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
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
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

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AdUltraEngine implements Application.ActivityLifecycleCallbacks {

    private static final String PREF_NAME = "adai_fast_v4";
    private static final String HUD_TAG = "ADAI_HUD_V4";
    private static final Pattern EMAIL_REGEX =
            Pattern.compile("[a-zA-Z0-9._%+\\-]+@[a-zA-Z0-9.\\-]+\\.[a-zA-Z]{2,}");
    private static final Pattern OTP_REGEX =
            Pattern.compile("\\b(\\d{6})\\b");

    private static AdUltraEngine instance;
    private final Application app;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private Activity currentActivity;

    private boolean ultraAuto = true;
    private String defaultPass = "asad1122";
    private int stepDelayMs = 150;
    private int completedCount = 0;

    // Ready slot for Mail Studio API key in next update
    private String mailStudioApiKey = "";
    private String savedAccountsLog = "";

    private String primaryEmail = "";
    private String secondEmail = "";
    private String lastPastedEmail = "";
    private String lastPastedOtp = "";
    private boolean secondEmailAdded = false;

    // Locked strictly between 1971 and 1999 (never 2000+)
    private int activeYear = 1992;
    private int activeMonth = 4;
    private int activeDay = 15;
    private String activeDobLabel = "15 May 1992";

    private long lastActionTs = 0L;
    private String latestClipText = "";
    private boolean resetInProgress = false;
    private TextView autoPillRef;
    private TextView savedPillRef;

    private AdUltraEngine(Application application, boolean defaultAutoMode) {
        this.app = application;
        SharedPreferences sp = app.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        this.ultraAuto = sp.getBoolean("ultra_auto", defaultAutoMode);
        this.defaultPass = sp.getString("def_pass", "asad1122");
        this.stepDelayMs = sp.getInt("step_delay_ms", 150);
        this.completedCount = sp.getInt("completed_count", 0);
        this.mailStudioApiKey = sp.getString("mail_api_key", "");
        this.savedAccountsLog = sp.getString("saved_accounts", "");
        this.primaryEmail = sp.getString("primary_email", "");
        this.secondEmail = sp.getString("second_email", "");
        this.secondEmailAdded = sp.getBoolean("second_added", false);

        rollRandomDob1971To1999();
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

    private void rollRandomDob1971To1999() {
        String[] months = {
                "January", "February", "March", "April", "May", "June",
                "July", "August", "September", "October", "November", "December"
        };
        Random r = new Random();
        this.activeYear = 1971 + r.nextInt(29); // Strictly 1971..1999
        this.activeMonth = r.nextInt(12);
        this.activeDay = 1 + r.nextInt(28);
        this.activeDobLabel = this.activeDay + " " + months[this.activeMonth] + " " + this.activeYear;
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
                                runFastStateMachine(currentActivity);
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

    private void startFastLoop() {
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                try {
                    if (currentActivity == null) currentActivity = findTopActivityReflect();
                    if (currentActivity != null && !currentActivity.isFinishing() && !resetInProgress) {
                        ensureHudPinned(currentActivity);
                        runFastStateMachine(currentActivity);
                    }
                } catch (Throwable ignored) {
                }
                handler.postDelayed(this, Math.max(120, stepDelayMs));
            }
        }, 160L);
    }

    // Minimal HUD below Status Bar: [Saved #N] [⚡ Auto ON] [Clear Data]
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

            final TextView savedPill = createPill(activity, "#" + completedCount, "#0F4C81", "#64B5F6");
            this.savedPillRef = savedPill;
            savedPill.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    openSavedAccountsAndConfig(activity);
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
                    savePrefs();
                    refreshHud();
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

            bar.addView(savedPill);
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

    private void refreshHud() {
        if (savedPillRef != null) savedPillRef.setText("#" + completedCount);
        if (autoPillRef != null) {
            autoPillRef.setText(ultraAuto ? "\u26A1 Auto ON" : "Auto OFF");
            applyPillStyle(autoPillRef,
                    ultraAuto ? "#1E8E3E" : "#3C4043",
                    ultraAuto ? "#81C995" : "#9AA0A6");
        }
    }

    // Compact Saved Accounts + Password + Mail Studio API Key Viewer
    private void openSavedAccountsAndConfig(final Activity activity) {
        try {
            ScrollView scroll = new ScrollView(activity);
            LinearLayout root = new LinearLayout(activity);
            root.setOrientation(LinearLayout.VERTICAL);
            root.setBackgroundColor(Color.parseColor("#0D1117"));
            int pad = dp(activity, 14);
            root.setPadding(pad, pad, pad, pad);
            scroll.addView(root);

            TextView title = new TextView(activity);
            title.setText("AD AI — Saved Accounts (#" + completedCount + ")");
            title.setTextColor(Color.parseColor("#58A6FF"));
            title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
            title.setTypeface(Typeface.DEFAULT_BOLD);
            root.addView(title);

            TextView passLbl = makeLabel(activity, "Auto Password:");
            root.addView(passLbl);
            final EditText passBox = makeInput(activity, defaultPass, false);
            root.addView(passBox);

            TextView apiLbl = makeLabel(activity, "Mail Studio API Key (Next Update Ready):");
            root.addView(apiLbl);
            final EditText apiBox = makeInput(activity, mailStudioApiKey, false);
            root.addView(apiBox);

            TextView logLbl = makeLabel(activity, "Saved Accounts (email | pass | dob):");
            root.addView(logLbl);
            final EditText logBox = makeInput(activity, savedAccountsLog.length() > 0 ? savedAccountsLog : "No accounts saved yet.", true);
            logBox.setMinLines(4);
            root.addView(logBox);

            TextView copyBtn = createPill(activity, "Copy All Saved Accounts", "#1F6FEB", "#79C0FF");
            LinearLayout.LayoutParams lpCopy = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lpCopy.topMargin = dp(activity, 10);
            copyBtn.setGravity(Gravity.CENTER);
            copyBtn.setLayoutParams(lpCopy);
            copyBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    ClipboardManager cm = (ClipboardManager) app.getSystemService(Context.CLIPBOARD_SERVICE);
                    if (cm != null) {
                        cm.setPrimaryClip(ClipData.newPlainText("adai_accounts", savedAccountsLog));
                        Toast.makeText(app, "Copied Saved Accounts!", Toast.LENGTH_SHORT).show();
                    }
                }
            });
            root.addView(copyBtn);

            new AlertDialog.Builder(activity)
                    .setView(scroll)
                    .setPositiveButton("Save", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            String p = getTextTrim(passBox);
                            if (p.length() > 0) defaultPass = p;
                            mailStudioApiKey = getTextTrim(apiBox);
                            savePrefs();
                            Toast.makeText(app, "Saved!", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNeutralButton("Clear List", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            savedAccountsLog = "";
                            completedCount = 0;
                            savePrefs();
                            refreshHud();
                        }
                    })
                    .setNegativeButton("Close", null)
                    .show();
        } catch (Throwable ignored) {
        }
    }

    private void runFastStateMachine(final Activity activity) {
        List<View> roots = getAllWindowRoots(activity);
        List<View> allViews = new ArrayList<View>();
        for (int i = 0; i < roots.size(); i++) {
            collectViews(roots.get(i), allViews);
        }

        // Hide extra clutter text & extra settings rows so ONLY Meta Account shows!
        String dump = dumpAllScreenText(roots, allViews).toLowerCase();
        hideClutterTextAndNonMetaSettings(allViews, dump);

        driveWebViews(allViews, activity);

        long now = System.currentTimeMillis();
        if (now - lastActionTs < Math.max(120L, stepDelayMs)) return;

        if (handleDateDialogAndPickers(allViews)) {
            lastActionTs = now;
            return;
        }

        if (dump.length() == 0) return;

        // Account deleted -> Auto save & fast selective clear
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

        // ==================== PART 1: SIGNUP / LOGIN ====================
        if ((dump.contains("get started with meta ai") || dump.contains("set up a device"))
                && !dump.contains("mobile number or email")) {
            if (realTapByText(roots, allViews, "log in or create an account")
                    || realTapByText(roots, allViews, "continue")
                    || realTapByText(roots, allViews, "log in")) {
                lastActionTs = now;
                return;
            }
        }

        // Step 1: 1st Email Clean Paste (NO fake space/delete event!) + Real Tap Next
        if (dump.contains("mobile number or email") && !dump.contains("confirm your account")) {
            EditText emailEt = findEditText(allViews, false);
            if (emailEt != null) {
                String curVal = getTextTrim(emailEt);
                String clipEmail = extractFirst(latestClipText, EMAIL_REGEX);
                if (curVal.length() == 0 && clipEmail.length() > 0 && !clipEmail.equalsIgnoreCase(lastPastedEmail)) {
                    cleanFill(emailEt, clipEmail);
                    lastPastedEmail = clipEmail;
                    primaryEmail = clipEmail;
                    savePrefs();
                    lastActionTs = now;
                    tapDelayed("next", 140L);
                    return;
                } else if (extractFirst(curVal, EMAIL_REGEX).length() > 0) {
                    if (primaryEmail.length() == 0) {
                        primaryEmail = extractFirst(curVal, EMAIL_REGEX);
                        savePrefs();
                    }
                    if (realTapByText(roots, allViews, "next")) {
                        lastActionTs = now;
                        return;
                    }
                }
            }
        }

        if (dump.contains("create new account") && !dump.contains("mobile number or email")) {
            if (realTapByText(roots, allViews, "create new account")) {
                lastActionTs = now;
                return;
            }
        }

        // Step 2: Birthday strictly 1971..1999 + Password + Continue
        if (dump.contains("get started on meta ai") || (dump.contains("birthday") && dump.contains("password"))) {
            boolean badDob = dump.contains("0 years old")
                    || dump.contains("1 year old")
                    || dump.contains("2026")
                    || dump.contains("2025")
                    || dump.contains("2000");
            if (badDob) {
                if (realTapByText(roots, allViews, "0 years old")
                        || realTapByText(roots, allViews, "2000")
                        || realTapByText(roots, allViews, "2026")
                        || realTapByText(roots, allViews, "birthday")) {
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
                    cleanFill(passEt, defaultPass);
                    lastActionTs = now;
                    if (!badDob) tapDelayed("continue", 140L);
                    return;
                } else if (!badDob && realTapByText(roots, allViews, "continue")) {
                    lastActionTs = now;
                    return;
                }
            }
        }

        // Step 3: Username page -> NEVER touch Name(Optional)! Just Confirm directly!
        // Only if "already taken" appears, put clean lowercase+digits in Username box (index 0) ONLY.
        if (dump.contains("edit your meta ai details") || dump.contains("name (optional)")) {
            if (dump.contains("already taken") || dump.contains("not available") || dump.contains("try another")) {
                List<EditText> ets = findAllVisibleEditTexts(allViews);
                if (!ets.isEmpty()) {
                    EditText userEt = ets.get(0); // TOP Username box ONLY
                    Random r = new Random();
                    String cleanUser = "ad" + (char) ('a' + r.nextInt(26)) + (char) ('a' + r.nextInt(26)) + (1000 + r.nextInt(8999));
                    cleanFill(userEt, cleanUser);
                    lastActionTs = now;
                    tapDelayed("confirm", 150L);
                    return;
                }
            }
            if (realTapByText(roots, allViews, "confirm") || realTapByText(roots, allViews, "continue")) {
                lastActionTs = now;
                return;
            }
        }

        // Step 4 & Step 6: 6-Digit OTP + Real Tap Next / Continue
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
                        savePrefs();
                    }
                    lastActionTs = now;
                    tapDelayed("next", 140L);
                    tapDelayed("continue", 200L);
                    return;
                }
            } else if (otp.length() == 6 && otp.equals(lastPastedOtp)) {
                if (realTapByText(roots, allViews, "next") || realTapByText(roots, allViews, "continue")) {
                    lastActionTs = now;
                    return;
                }
            }
        }

        // ==================== PART 2: ULTRA-FAST CONTACT INFO & AUTO DELETE ====================
        if (dump.contains("continue with meta ai")) {
            if (realTapByText(roots, allViews, "continue with meta ai")) {
                lastActionTs = now;
                return;
            }
        }

        if (dump.contains("turn on notifications")) {
            if (!clickByDesc(allViews, "close")
                    && !clickByDesc(allViews, "dismiss")
                    && !realTapByText(roots, allViews, "not now")) {
                try { activity.onBackPressed(); } catch (Throwable ignored) {}
            }
            lastActionTs = now;
            return;
        }

        // If on main chat screen before 2nd email added -> fast tap top-left drawer
        if (!secondEmailAdded && (dump.contains("ask meta ai")
                || dump.contains("where should we start")
                || dump.contains("hey! i'm meta ai"))) {
            if (!dump.contains("new chat") && clickTopLeftDrawerButton(allViews, activity)) {
                lastActionTs = now;
                return;
            }
        }

        if (!secondEmailAdded && dump.contains("new chat") && (dump.contains("devices") || dump.contains("history") || dump.contains("settings"))) {
            if (realTapByText(roots, allViews, "settings") || clickSidebarSettings(allViews)) {
                lastActionTs = now;
                return;
            }
        }

        // Settings Screen (All other options hidden -> ONLY Meta Account visible -> Instant Tap!)
        if (!secondEmailAdded && (dump.contains("meta account") || dump.contains("accounts centre") || dump.contains("app appearance"))) {
            if (realTapByText(roots, allViews, "meta account") || realTapByText(roots, allViews, "accounts centre")) {
                lastActionTs = now;
                return;
            }
        }

        if (!secondEmailAdded && (dump.contains("manage account") || dump.contains("login and security") || dump.contains("personal details"))) {
            if (realTapByText(roots, allViews, "contact info")
                    || realTapByText(roots, allViews, "login and security")
                    || realTapByText(roots, allViews, "personal details")) {
                lastActionTs = now;
                return;
            }
        }

        if (!secondEmailAdded && dump.contains("two-factor authentication") && dump.contains("contact info")) {
            if (realTapByText(roots, allViews, "contact info")) {
                lastActionTs = now;
                return;
            }
        }

        // Step 5: Add 2nd Email -> Clean Paste + Real Tap Next
        if (dump.contains("add email") && (dump.contains("enter email") || dump.contains("access any profiles"))) {
            EditText addEt = findEditText(allViews, false);
            if (addEt != null) {
                String cur = getTextTrim(addEt);
                String clipEmail = extractFirst(latestClipText, EMAIL_REGEX);
                if (cur.length() == 0
                        && clipEmail.length() > 0
                        && !clipEmail.equalsIgnoreCase(primaryEmail)
                        && !clipEmail.equalsIgnoreCase(lastPastedEmail)) {
                    cleanFill(addEt, clipEmail);
                    lastPastedEmail = clipEmail;
                    secondEmail = clipEmail;
                    savePrefs();
                    lastActionTs = now;
                    tapDelayed("next", 140L);
                    return;
                } else if (extractFirst(cur, EMAIL_REGEX).length() > 0 && realTapByText(roots, allViews, "next")) {
                    lastActionTs = now;
                    return;
                }
            }
        }

        if (dump.contains("added your email") || dump.contains("email added")) {
            secondEmailAdded = true;
            savePrefs();
            if (realTapByText(roots, allViews, "done") || realTapByText(roots, allViews, "close")) {
                lastActionTs = now;
                return;
            }
        }

        // Step 7: Delete old email bottom sheet & confirmation
        if (dump.contains("delete email")) {
            if (dump.contains("cancel") || dump.contains("no longer be able") || dump.contains("delete email?")) {
                if (realTapExact(roots, allViews, "delete") || realTapByText(roots, allViews, "delete")) {
                    lastActionTs = now;
                    return;
                }
            } else if (dump.contains("manage visibility") || secondEmailAdded) {
                if (realTapByText(roots, allViews, "delete email")) {
                    lastActionTs = now;
                    return;
                }
            }
        }

        // Contact Info Hub -> Open Add email OR Tap old email to delete OR Auto Clear Data
        if (dump.contains("contact info") && !dump.contains("manage visibility")) {
            if (dump.contains("add mobile number") && dump.contains("add email")) {
                if (realTapByText(roots, allViews, "add email")) {
                    lastActionTs = now;
                    return;
                }
            }

            List<String> visibleEmails = extractAllEmailsFromText(dump);
            if (visibleEmails.size() >= 2) {
                secondEmailAdded = true;
                savePrefs();
                String targetOld = primaryEmail;
                if (targetOld.length() == 0) {
                    for (int i = 0; i < visibleEmails.size(); i++) {
                        if (!visibleEmails.get(i).equalsIgnoreCase(secondEmail)) {
                            targetOld = visibleEmails.get(i);
                            break;
                        }
                    }
                }
                if (targetOld.length() > 0 && realTapByText(roots, allViews, targetOld.toLowerCase())) {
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
                    savePrefs();
                }
                if (realTapByText(roots, allViews, "add new contact info") || realTapByText(roots, allViews, "add email")) {
                    lastActionTs = now;
                    return;
                }
            }
        }

        // Step 8: Security Password Re-entry + Real Tap Continue
        if (dump.contains("for your security") || dump.contains("re-enter your password")) {
            EditText secPass = findEditText(allViews, true);
            if (secPass == null) secPass = findEditText(allViews, false);
            if (secPass != null) {
                if (getTextTrim(secPass).length() == 0) {
                    cleanFill(secPass, defaultPass);
                    lastActionTs = now;
                    tapDelayed("continue", 140L);
                    return;
                } else if (realTapByText(roots, allViews, "continue")) {
                    lastActionTs = now;
                    return;
                }
            }
        }
    }

    // Hides all extra descriptive texts A-to-Z AND hides every Settings row EXCEPT Meta Account / Accounts Centre!
    private void hideClutterTextAndNonMetaSettings(List<View> views, String screenDumpLower) {
        String[] extraTextsToHide = {
                "log in or create an account",
                "why do i need to provide my birthday",
                "we'll use this info",
                "look for an email from notification@",
                "you'll be able to log in",
                "you can change this later",
                "by tapping confirm"
        };
        boolean isSettingsScreen = screenDumpLower.contains("app appearance")
                || screenDumpLower.contains("meta ai settings")
                || screenDumpLower.contains("data & privacy")
                || screenDumpLower.contains("help & support");

        String[] nonMetaSettingsRows = {
                "app appearance", "voice", "data & privacy", "family centre", "family center",
                "help & support", "help and support", "notifications", "media", "devices",
                "about", "privacy policy", "terms of service", "app version", "log out", "logout",
                "appearance", "language", "accessibility", "storage", "downloads", "subscriptions",
                "meta one", "report a problem", "safety"
        };

        for (int i = 0; i < views.size(); i++) {
            View v = views.get(i);
            if (v instanceof TextView && !(v instanceof EditText) && v.isShown()) {
                CharSequence cs = ((TextView) v).getText();
                if (cs == null) continue;
                String low = cs.toString().trim().toLowerCase();
                if (low.length() == 0) continue;

                // Always hide clutter helper texts
                for (int j = 0; j < extraTextsToHide.length; j++) {
                    if (low.contains(extraTextsToHide[j])) {
                        v.setVisibility(View.GONE);
                        break;
                    }
                }

                // On Settings screen: keep ONLY Meta Account / Accounts Centre / Contact info!
                if (isSettingsScreen && !low.contains("meta account") && !low.contains("accounts centre")
                        && !low.contains("accounts center") && !low.contains("contact info")
                        && !low.equals("settings")) {
                    for (int k = 0; k < nonMetaSettingsRows.length; k++) {
                        if (low.equals(nonMetaSettingsRows[k]) || low.contains(nonMetaSettingsRows[k])) {
                            v.setVisibility(View.GONE);
                            if (v.getParent() instanceof ViewGroup) {
                                ViewGroup p = (ViewGroup) v.getParent();
                                if (p.getChildCount() <= 4 && !(p instanceof FrameLayout)) {
                                    p.setVisibility(View.GONE);
                                }
                            }
                            break;
                        }
                    }
                }
            }
        }
    }

    public void fastSelectiveClearData(Activity activity, boolean accountCompleted) {
        if (resetInProgress) return;
        resetInProgress = true;
        try {
            if (accountCompleted) {
                completedCount++;
                String finalMail = secondEmail.length() > 0 ? secondEmail : primaryEmail;
                if (finalMail.length() > 0) {
                    String line = finalMail + " | " + defaultPass + " | " + activeDobLabel + "\n";
                    savedAccountsLog = line + savedAccountsLog;
                }
            }
            primaryEmail = "";
            secondEmail = "";
            lastPastedEmail = "";
            lastPastedOtp = "";
            secondEmailAdded = false;

            rollRandomDob1971To1999();
            savePrefs();
            refreshHud();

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
                    if ("lib".equals(name) || name.contains("code_cache") || name.contains("shader")) continue;
                    if ("shared_prefs".equals(name)) {
                        wipeDirectoryKeepingFile(d, PREF_NAME + ".xml");
                    } else {
                        wipeDirectoryKeepingFile(d, null);
                    }
                }
            }

            Toast.makeText(app, accountCompleted
                    ? ("\u26A1 #" + completedCount + " Saved! Resetting...")
                    : "\u26A1 Cleared! Auto Ready", Toast.LENGTH_SHORT).show();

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
            }, 550L);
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

    // Dispatches BOTH performClick() AND real MotionEvent DOWN/UP at button coordinates
    private boolean dispatchRealTap(View v) {
        if (v == null) return false;
        boolean clicked = performClickUpward(v);
        try {
            int[] loc = new int[2];
            v.getLocationOnScreen(loc);
            float cx = loc[0] + v.getWidth() / 2f;
            float cy = loc[1] + v.getHeight() / 2f;
            long downTime = SystemClock.uptimeMillis();
            MotionEvent down = MotionEvent.obtain(downTime, downTime, MotionEvent.ACTION_DOWN, cx, cy, 0);
            MotionEvent up = MotionEvent.obtain(downTime, downTime + 45, MotionEvent.ACTION_UP, cx, cy, 0);
            if (currentActivity != null && currentActivity.getWindow() != null) {
                currentActivity.getWindow().getDecorView().dispatchTouchEvent(down);
                currentActivity.getWindow().getDecorView().dispatchTouchEvent(up);
            }
            down.recycle();
            up.recycle();
        } catch (Throwable ignored) {
        }
        return clicked;
    }

    private void cleanFill(EditText et, String value) {
        et.requestFocus();
        et.setText(value);
        et.setSelection(value.length());
    }

    private boolean fillOtpFields(List<View> views, String otp) {
        List<EditText> boxes = findAllVisibleEditTexts(views);
        if (boxes.size() >= 6) {
            for (int i = 0; i < 6; i++) {
                cleanFill(boxes.get(i), String.valueOf(otp.charAt(i)));
            }
            return true;
        } else if (boxes.size() == 1) {
            cleanFill(boxes.get(0), otp);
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
                        } catch (Throwable t) {
                            np.setValue(activeYear);
                        }
                    }
                }
            }
        }
        return foundPicker && (clickByText(views, "set") || clickByText(views, "ok") || clickByText(views, "done"));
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
                        realTapByText(roots, views, targetLower);
                    }
                } catch (Throwable ignored) {
                }
            }
        }, delayMs);
    }

    private void savePrefs() {
        app.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                .edit()
                .putBoolean("ultra_auto", ultraAuto)
                .putString("def_pass", defaultPass)
                .putInt("step_delay_ms", stepDelayMs)
                .putInt("completed_count", completedCount)
                .putString("mail_api_key", mailStudioApiKey)
                .putString("saved_accounts", savedAccountsLog)
                .putString("primary_email", primaryEmail)
                .putString("second_email", secondEmail)
                .putBoolean("second_added", secondEmailAdded)
                .apply();
    }

    private boolean realTapExact(List<View> roots, List<View> views, String exactLower) {
        for (int i = views.size() - 1; i >= 0; i--) {
            View v = views.get(i);
            if (!v.isShown()) continue;
            if (v instanceof TextView && !(v instanceof EditText)) {
                CharSequence cs = ((TextView) v).getText();
                if (cs != null && cs.toString().trim().toLowerCase().equals(exactLower)) {
                    dispatchRealTap(v);
                    return true;
                }
            }
        }
        for (int i = roots.size() - 1; i >= 0; i--) {
            try {
                AccessibilityNodeInfo node = roots.get(i).createAccessibilityNodeInfo();
                if (node != null && clickNodeRecursive(node, exactLower, true, 0)) return true;
            } catch (Throwable ignored) {
            }
        }
        return false;
    }

    private boolean realTapByText(List<View> roots, List<View> views, String targetLower) {
        if (realTapExact(roots, views, targetLower)) return true;
        for (int i = views.size() - 1; i >= 0; i--) {
            View v = views.get(i);
            if (!v.isShown()) continue;
            if (v instanceof TextView && !(v instanceof EditText)) {
                CharSequence cs = ((TextView) v).getText();
                if (cs != null && cs.toString().trim().toLowerCase().contains(targetLower)) {
                    dispatchRealTap(v);
                    return true;
                }
            }
        }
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

    private boolean clickByText(List<View> views, String targetLower) {
        for (int i = views.size() - 1; i >= 0; i--) {
            View v = views.get(i);
            if (!v.isShown()) continue;
            if (v instanceof TextView && !(v instanceof EditText)) {
                CharSequence cs = ((TextView) v).getText();
                if (cs != null && cs.toString().trim().toLowerCase().contains(targetLower)) {
                    dispatchRealTap(v);
                    return true;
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
                dispatchRealTap(v);
                return true;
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
                if (score < bestScore) { bestScore = score; best = v; }
            }
        }
        return best != null && dispatchRealTap(best);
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
                if (loc[1] > maxY) { maxY = loc[1]; best = v; }
            }
        }
        return best != null && dispatchRealTap(best);
    }

    private List<View> getAllWindowRoots(Activity fallbackActivity) {
        List<View> roots = new ArrayList<View>();
        try {
            Class<?> wmgClass = Class.forName("android.view.WindowManagerGlobal");
            Object wmg = wmgClass.getMethod("getInstance").invoke(null);
            Field mViewsField = wmgClass.getDeclaredField("mViews");
            mViewsField.setAccessible(true);
            Object raw = mViewsField.get(wmg);
            if (raw instanceof List) {
                for (Object item : (List<?>) raw) {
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

    private List<EditText> findAllVisibleEditTexts(List<View> views) {
        List<EditText> list = new ArrayList<EditText>();
        for (int i = 0; i < views.size(); i++) {
            if (views.get(i) instanceof EditText && views.get(i).isShown()) list.add((EditText) views.get(i));
        }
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

    private String getTextTrim(EditText et) {
        return (et != null && et.getText() != null) ? et.getText().toString().trim() : "";
    }

    private String dumpAllScreenText(List<View> roots, List<View> views) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < views.size(); i++) {
            View v = views.get(i);
            if (!v.isShown()) continue;
            if (v instanceof TextView) {
                CharSequence cs = ((TextView) v).getText();
                if (cs != null && cs.length() > 0) sb.append(cs).append(' ');
            }
            CharSequence cd = v.getContentDescription();
            if (cd != null && cd.length() > 0) sb.append(cd).append(' ');
        }
        for (int i = 0; i < roots.size(); i++) {
            try {
                AccessibilityNodeInfo node = roots.get(i).createAccessibilityNodeInfo();
                if (node != null) appendAccText(node, sb, 0);
            } catch (Throwable ignored) {
            }
        }
        return sb.toString();
    }

    private void appendAccText(AccessibilityNodeInfo node, StringBuilder sb, int depth) {
        if (node == null || depth > 28) return;
        CharSequence t = node.getText();
        if (t != null && t.length() > 0) sb.append(t).append(' ');
        CharSequence d = node.getContentDescription();
        if (d != null && d.length() > 0) sb.append(d).append(' ');
        int count = node.getChildCount();
        for (int i = 0; i < count; i++) appendAccText(node.getChild(i), sb, depth + 1);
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
            for (int i = 0; i < vg.getChildCount(); i++) collectViews(vg.getChildAt(i), out);
        }
    }

    private TextView makeLabel(Context ctx, String txt) {
        TextView tv = new TextView(ctx);
        tv.setText(txt);
        tv.setTextColor(Color.parseColor("#C9D1D9"));
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        tv.setPadding(0, dp(ctx, 8), 0, dp(ctx, 3));
        return tv;
    }

    private EditText makeInput(Context ctx, String val, boolean multiLine) {
        EditText et = new EditText(ctx);
        et.setText(val);
        et.setTextColor(Color.WHITE);
        et.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        if (multiLine) { et.setMinLines(3); et.setMaxLines(8); } else { et.setSingleLine(true); }
        int p = dp(ctx, 8);
        et.setPadding(p, p, p, p);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor("#161B22"));
        bg.setCornerRadius(dp(ctx, 8));
        bg.setStroke(dp(ctx, 1), Color.parseColor("#30363D"));
        et.setBackground(bg);
        return et;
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
