package com.ad.mod;

import android.app.Activity;
import android.app.ActivityManager;
import android.app.AlarmManager;
import android.app.AlertDialog;
import android.app.Application;
import android.app.PendingIntent;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;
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

    private static final String PREF_NAME = "adai_43s_prefs";
    private static final String HUD_TAG = "ADAI_43S_HUD";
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

    private String primaryEmail = "";
    private String secondEmail = "";
    private String lastPastedEmail = "";
    private String lastPastedOtp = "";
    private boolean signedInStage = false;
    private boolean deepLinkFired = false;
    private boolean secondEmailAdded = false;

    private int randYear = 1979;
    private int randMonth = 11;
    private int randDay = 20;
    private String randDobLabel = "20 December 1979";

    private long lastActionTs = 0L;
    private long lastClipReadTs = 0L;
    private String cachedClip = "";
    private boolean resetInProgress = false;

    private AdUltraEngine(Application application, boolean defaultAutoMode) {
        this.app = application;
        SharedPreferences sp = app.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        this.ultraAuto = sp.getBoolean("ultra_auto", defaultAutoMode);
        this.defaultPass = sp.getString("def_pass", "asad1122");
        this.primaryEmail = sp.getString("primary_email", "");
        this.secondEmail = sp.getString("second_email", "");
        this.secondEmailAdded = sp.getBoolean("second_added", false);
        rollRandomDob();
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
            if (appCtx == null && context instanceof Application) {
                appCtx = context;
            }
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
                instance.startLoop();
            }
        } catch (Throwable ignored) {
        }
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

    private void rollRandomDob() {
        String[] months = {
                "January", "February", "March", "April", "May", "June",
                "July", "August", "September", "October", "November", "December"
        };
        Random r = new Random();
        this.randYear = 1970 + r.nextInt(29);
        this.randMonth = r.nextInt(12);
        this.randDay = 1 + r.nextInt(28);
        this.randDobLabel = this.randDay + " " + months[this.randMonth] + " " + this.randYear;
    }

    private void startLoop() {
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                try {
                    if (currentActivity == null) {
                        currentActivity = findTopActivityReflect();
                    }
                    if (currentActivity != null && !currentActivity.isFinishing() && !resetInProgress) {
                        ensureHudPinned(currentActivity);
                        run43sFlow(currentActivity);
                    }
                } catch (Throwable ignored) {
                }
                handler.postDelayed(this, 280L);
            }
        }, 300L);
    }

    private void ensureHudPinned(final Activity activity) {
        try {
            if (activity == null || activity.getWindow() == null) return;
            View decor = activity.getWindow().getDecorView();
            if (!(decor instanceof ViewGroup)) return;
            ViewGroup root = (ViewGroup) decor;
            if (root.findViewWithTag(HUD_TAG) != null) return;

            LinearLayout bar = new LinearLayout(activity);
            bar.setTag(HUD_TAG);
            bar.setOrientation(LinearLayout.HORIZONTAL);
            bar.setGravity(Gravity.CENTER_VERTICAL);

            final TextView autoPill = createPill(
                    activity,
                    ultraAuto ? "\u26A1 Auto ON" : "Auto OFF",
                    ultraAuto ? "#1E8E3E" : "#3C4043",
                    ultraAuto ? "#81C995" : "#9AA0A6"
            );

            autoPill.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    ultraAuto = !ultraAuto;
                    app.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                            .edit().putBoolean("ultra_auto", ultraAuto).apply();
                    autoPill.setText(ultraAuto ? "\u26A1 Auto ON" : "Auto OFF");
                    applyPillStyle(autoPill,
                            ultraAuto ? "#1E8E3E" : "#3C4043",
                            ultraAuto ? "#81C995" : "#9AA0A6");
                }
            });

            autoPill.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View v) {
                    openPasswordDialog(activity);
                    return true;
                }
            });

            TextView clearPill = createPill(activity, "Clear Data", "#D93025", "#F28B82");
            LinearLayout.LayoutParams lpClear = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lpClear.leftMargin = dp(activity, 6);
            clearPill.setLayoutParams(lpClear);
            clearPill.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    realClearDataAndRestart(activity);
                }
            });

            bar.addView(autoPill);
            bar.addView(clearPill);

            int statusBarH = getStatusBarHeight(activity);
            FrameLayout.LayoutParams flp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            flp.gravity = Gravity.TOP | Gravity.END;
            flp.topMargin = Math.max(dp(activity, 6), statusBarH > 0 ? (statusBarH / 4) : dp(activity, 8));
            flp.rightMargin = dp(activity, 10);
            root.addView(bar, flp);
        } catch (Throwable ignored) {
        }
    }

    private void run43sFlow(final Activity activity) {
        List<View> roots = getAllWindowRoots(activity);
        List<View> allViews = new ArrayList<View>();
        for (int i = 0; i < roots.size(); i++) {
            collectViews(roots.get(i), allViews);
        }

        hideLegacyOverlaysOnly(allViews);
        driveWebViewsIfPresent(allViews, activity);

        long now = System.currentTimeMillis();
        if (now - lastActionTs < 420L) return;

        if (handleDateDialogAndPickers(allViews)) {
            lastActionTs = now;
            return;
        }

        String dump = dumpAllScreenText(roots, allViews).toLowerCase();
        if (dump.length() == 0) return;

        if (dump.contains("email deleted")) {
            lastActionTs = now;
            realClearDataAndRestart(activity);
            return;
        }

        if (!ultraAuto) return;

        // PART 1: WELCOME -> LOGIN/SIGNUP -> DOB/PASS -> USERNAME -> 1st OTP
        if ((dump.contains("get started with meta ai") || dump.contains("set up a device"))
                && !dump.contains("mobile number or email")) {
            if (clickSmart(roots, allViews, "log in or create an account")
                    || clickSmart(roots, allViews, "log in")
                    || clickSmart(roots, allViews, "continue")
                    || clickSmart(roots, allViews, "get started")) {
                lastActionTs = now;
                return;
            }
        }

        if (dump.contains("mobile number or email") && !dump.contains("confirm your account")) {
            EditText emailEt = findEditText(allViews, false);
            if (emailEt != null) {
                String curVal = getTextTrim(emailEt);
                if (curVal.length() == 0) {
                    String clipEmail = extractFirst(readClipboardThrottled(now), EMAIL_REGEX);
                    if (clipEmail.length() > 0 && !clipEmail.equalsIgnoreCase(lastPastedEmail)) {
                        fillEditText(emailEt, clipEmail);
                        lastPastedEmail = clipEmail;
                        primaryEmail = clipEmail;
                        saveState();
                        lastActionTs = now;
                        clickDelayed("next", 240L);
                        return;
                    }
                } else if (extractFirst(curVal, EMAIL_REGEX).length() > 0) {
                    if (primaryEmail.length() == 0) {
                        primaryEmail = extractFirst(curVal, EMAIL_REGEX);
                        saveState();
                    }
                    if (curVal.equalsIgnoreCase(lastPastedEmail) && clickSmart(roots, allViews, "next")) {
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
                    || dump.contains("2025")
                    || dump.contains("2024");
            if (badDob) {
                if (clickSmart(roots, allViews, "0 years old")
                        || clickSmart(roots, allViews, "2026")
                        || clickSmart(roots, allViews, "birthday")) {
                    lastActionTs = now;
                    return;
                }
                replaceTextIfContains(allViews, "0 years old", randDobLabel);
                replaceTextIfContains(allViews, "2026", randDobLabel);
            }

            EditText passEt = findEditText(allViews, true);
            if (passEt == null) {
                List<EditText> ets = findAllVisibleEditTexts(allViews);
                if (ets.size() >= 1) passEt = ets.get(ets.size() - 1);
            }
            if (passEt != null) {
                String curPass = getTextTrim(passEt);
                if (curPass.length() == 0) {
                    fillEditText(passEt, defaultPass);
                    lastActionTs = now;
                    return;
                } else if (!badDob) {
                    if (clickSmart(roots, allViews, "continue")) {
                        lastActionTs = now;
                        return;
                    }
                }
            }
        }

        if (dump.contains("edit your meta ai details") || dump.contains("name (optional)")) {
            if (dump.contains("already taken") || dump.contains("not available") || dump.contains("try another")) {
                EditText userEt = findEditText(allViews, false);
                if (userEt != null) {
                    String base = getTextTrim(userEt);
                    if (base.length() == 0) base = "meta_user";
                    fillEditText(userEt, base + (10 + new Random().nextInt(89)));
                    lastActionTs = now;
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
            String otp = extractFirst(readClipboardThrottled(now), OTP_REGEX);
            if (otp.length() == 6 && !otp.equals(lastPastedOtp)) {
                if (fillOtpFields(allViews, otp)) {
                    lastPastedOtp = otp;
                    if (dump.contains("confirm your account")) {
                        signedInStage = true;
                    } else {
                        secondEmailAdded = true;
                        saveState();
                    }
                    lastActionTs = now;
                    clickDelayed("next", 260L);
                    clickDelayed("continue", 320L);
                    return;
                }
            }
        }

        // PART 2: SIGNING IN -> DIRECT ADD EMAIL -> 2nd OTP -> DELETE OLD -> CLEAR DATA
        if (dump.contains("signing in")) {
            signedInStage = true;
            return;
        }

        if (dump.contains("continue with meta ai")) {
            signedInStage = true;
            if (!deepLinkFired && tryOpenContactPointsDeepLink(activity)) {
                deepLinkFired = true;
                lastActionTs = now;
                return;
            }
            if (clickSmart(roots, allViews, "continue with meta ai")) {
                lastActionTs = now;
                return;
            }
        }

        if (dump.contains("turn on notifications")) {
            signedInStage = true;
            if (!deepLinkFired && tryOpenContactPointsDeepLink(activity)) {
                deepLinkFired = true;
                lastActionTs = now;
                return;
            }
            if (!clickByDesc(allViews, "close")
                    && !clickByDesc(allViews, "dismiss")
                    && !clickSmart(roots, allViews, "not now")
                    && !clickSmart(roots, allViews, "skip")) {
                try {
                    activity.onBackPressed();
                } catch (Throwable ignored) {
                }
            }
            lastActionTs = now;
            return;
        }

        if (!secondEmailAdded && (dump.contains("ask meta ai")
                || dump.contains("where should we start")
                || dump.contains("friendly assistant"))) {
            if (!deepLinkFired && tryOpenContactPointsDeepLink(activity)) {
                deepLinkFired = true;
                lastActionTs = now;
                return;
            }
            if (!dump.contains("new chat")) {
                if (clickTopLeftDrawerButton(allViews, activity)) {
                    lastActionTs = now;
                    return;
                }
            }
        }

        if (!secondEmailAdded && dump.contains("new chat") && (dump.contains("devices") || dump.contains("history") || dump.contains("media"))) {
            if (clickSmart(roots, allViews, "settings") || clickSidebarSettings(allViews)) {
                lastActionTs = now;
                return;
            }
        }

        if (!secondEmailAdded && (dump.contains("app appearance") || dump.contains("voice") || dump.contains("data & privacy") || dump.contains("meta ai settings"))) {
            if (clickSmart(roots, allViews, "meta account")
                    || clickSmart(roots, allViews, "accounts centre")
                    || clickSmart(roots, allViews, "accounts center")) {
                lastActionTs = now;
                return;
            }
            scrollDownAnyList(allViews);
            lastActionTs = now;
            return;
        }

        if (!secondEmailAdded && (dump.contains("personal details") || dump.contains("password and security") || dump.contains("login and security"))) {
            if (clickSmart(roots, allViews, "contact info")
                    || clickSmart(roots, allViews, "personal details")
                    || clickSmart(roots, allViews, "login and security")) {
                lastActionTs = now;
                return;
            }
        }

        if (!secondEmailAdded && dump.contains("identity confirmation") && dump.contains("contact info")) {
            if (clickSmart(roots, allViews, "contact info")) {
                lastActionTs = now;
                return;
            }
        }

        if (dump.contains("add email") && (dump.contains("enter email") || dump.contains("access any profiles"))) {
            EditText addEt = findEditText(allViews, false);
            if (addEt != null) {
                String cur = getTextTrim(addEt);
                if (cur.length() == 0) {
                    String clipEmail = extractFirst(readClipboardThrottled(now), EMAIL_REGEX);
                    if (clipEmail.length() > 0
                            && !clipEmail.equalsIgnoreCase(primaryEmail)
                            && !clipEmail.equalsIgnoreCase(lastPastedEmail)) {
                        fillEditText(addEt, clipEmail);
                        lastPastedEmail = clipEmail;
                        secondEmail = clipEmail;
                        saveState();
                        lastActionTs = now;
                        clickDelayed("next", 240L);
                        return;
                    }
                } else if (cur.equalsIgnoreCase(secondEmail) && clickSmart(roots, allViews, "next")) {
                    lastActionTs = now;
                    return;
                }
            }
        }

        if (dump.contains("added your email") || dump.contains("email added")) {
            secondEmailAdded = true;
            saveState();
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
                saveState();
                String targetToDelete = primaryEmail;
                if (targetToDelete.length() == 0) {
                    for (int i = 0; i < visibleEmails.size(); i++) {
                        if (!visibleEmails.get(i).equalsIgnoreCase(secondEmail)) {
                            targetToDelete = visibleEmails.get(i);
                            break;
                        }
                    }
                }
                if (targetToDelete.length() > 0 && clickSmart(roots, allViews, targetToDelete.toLowerCase())) {
                    lastActionTs = now;
                    return;
                }
            } else if (visibleEmails.size() == 1) {
                String onlyEmail = visibleEmails.get(0);
                if (secondEmailAdded && (primaryEmail.length() == 0 || !onlyEmail.equalsIgnoreCase(primaryEmail))) {
                    lastActionTs = now;
                    realClearDataAndRestart(activity);
                    return;
                }
                if (primaryEmail.length() == 0) {
                    primaryEmail = onlyEmail;
                    saveState();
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
                String cur = getTextTrim(secPass);
                if (cur.length() == 0) {
                    fillEditText(secPass, defaultPass);
                    lastActionTs = now;
                    clickDelayed("continue", 250L);
                    return;
                } else if (clickSmart(roots, allViews, "continue")) {
                    lastActionTs = now;
                    return;
                }
            }
        }
    }

    private boolean tryOpenContactPointsDeepLink(Activity activity) {
        String[] uris = {
                "https://accountscenter.meta.com/personal_info/contact_points/",
                "fb-messenger://accountscenter/personal_info/contact_points"
        };
        for (int i = 0; i < uris.length; i++) {
            try {
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(uris[i]));
                intent.setPackage(app.getPackageName());
                if (intent.resolveActivity(app.getPackageManager()) != null) {
                    activity.startActivity(intent);
                    return true;
                }
            } catch (Throwable ignored) {
            }
        }
        return false;
    }

    public void realClearDataAndRestart(Activity activity) {
        if (resetInProgress) return;
        resetInProgress = true;
        try {
            Toast.makeText(app, "Clearing Data...", Toast.LENGTH_SHORT).show();

            Intent launch = app.getPackageManager().getLaunchIntentForPackage(app.getPackageName());
            if (launch != null) {
                launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                int flags = PendingIntent.FLAG_CANCEL_CURRENT;
                if (Build.VERSION.SDK_INT >= 23) {
                    flags |= PendingIntent.FLAG_IMMUTABLE;
                }
                PendingIntent pi = PendingIntent.getActivity(app, 4301, launch, flags);
                AlarmManager am = (AlarmManager) app.getSystemService(Context.ALARM_SERVICE);
                if (am != null) {
                    am.set(AlarmManager.RTC, System.currentTimeMillis() + 750L, pi);
                }
            }

            try {
                CookieManager cm = CookieManager.getInstance();
                cm.removeAllCookies(null);
                cm.flush();
                WebStorage.getInstance().deleteAllData();
            } catch (Throwable ignored) {
            }

            File dataDir = new File(app.getApplicationInfo().dataDir);
            File[] children = dataDir.listFiles();
            if (children != null) {
                for (int i = 0; i < children.length; i++) {
                    File c = children[i];
                    String name = c.getName();
                    if ("lib".equals(name)) continue;
                    wipeRecursive(c);
                }
            }

            if (Build.VERSION.SDK_INT >= 19) {
                ActivityManager actMgr = (ActivityManager) app.getSystemService(Context.ACTIVITY_SERVICE);
                if (actMgr != null) {
                    actMgr.clearApplicationUserData();
                }
            }

            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    Process.killProcess(Process.myPid());
                    System.exit(0);
                }
            }, 250L);
        } catch (Throwable t) {
            Process.killProcess(Process.myPid());
            System.exit(0);
        }
    }

    private void wipeRecursive(File file) {
        if (file == null || !file.exists()) return;
        if (file.isDirectory()) {
            File[] list = file.listFiles();
            if (list != null) {
                for (int i = 0; i < list.length; i++) {
                    wipeRecursive(list[i]);
                }
            }
        }
        file.delete();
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

    private void saveState() {
        app.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString("primary_email", primaryEmail)
                .putString("second_email", secondEmail)
                .putBoolean("second_added", secondEmailAdded)
                .apply();
    }

    private void openPasswordDialog(Activity activity) {
        try {
            LinearLayout layout = new LinearLayout(activity);
            layout.setOrientation(LinearLayout.VERTICAL);
            int pad = dp(activity, 16);
            layout.setPadding(pad, pad, pad, pad);

            final EditText passBox = new EditText(activity);
            passBox.setText(defaultPass);
            passBox.setHint("Auto Password");
            layout.addView(passBox);

            new AlertDialog.Builder(activity)
                    .setTitle("AD AI Auto Password")
                    .setView(layout)
                    .setPositiveButton("Save", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            String val = getTextTrim(passBox);
                            if (val.length() > 0) {
                                defaultPass = val;
                                app.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                                        .edit().putString("def_pass", defaultPass).apply();
                                Toast.makeText(app, "Saved: " + defaultPass, Toast.LENGTH_SHORT).show();
                            }
                        }
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        } catch (Throwable ignored) {
        }
    }

    private void hideLegacyOverlaysOnly(List<View> views) {
        for (int i = 0; i < views.size(); i++) {
            View v = views.get(i);
            if (v instanceof TextView && !(v instanceof EditText)) {
                CharSequence cs = ((TextView) v).getText();
                if (cs == null) continue;
                String low = cs.toString().trim().toLowerCase();
                if (low.equals("urao") || low.contains("ad quick panel") || low.contains("fill pass:")) {
                    v.setVisibility(View.GONE);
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
                if (dp.getYear() > 1998 || dp.getYear() < 1970) {
                    dp.updateDate(randYear, randMonth, randDay);
                }
            } else if (v instanceof NumberPicker && v.isShown()) {
                NumberPicker np = (NumberPicker) v;
                if (np.getMaxValue() >= 2020) {
                    foundPicker = true;
                    if (np.getValue() > 1998 || np.getValue() < 1970) {
                        try {
                            Method m = NumberPicker.class.getDeclaredMethod("setValueInternal", int.class, boolean.class);
                            m.setAccessible(true);
                            m.invoke(np, randYear, true);
                        } catch (Throwable t) {
                            np.setValue(randYear);
                        }
                    }
                }
            }
        }
        if (foundPicker) {
            return clickByText(views, "set") || clickByText(views, "ok") || clickByText(views, "done");
        }
        return false;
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
            fillEditText(boxes.get(0), otp);
            return true;
        }
        return false;
    }

    private List<EditText> findAllVisibleEditTexts(List<View> views) {
        List<EditText> list = new ArrayList<EditText>();
        for (int i = 0; i < views.size(); i++) {
            View v = views.get(i);
            if (v instanceof EditText && v.isShown()) {
                list.add((EditText) v);
            }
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
                if (node != null) {
                    appendAccessibilityText(node, sb, 0);
                }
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
        for (int i = 0; i < count; i++) {
            appendAccessibilityText(node.getChild(i), sb, depth + 1);
        }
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
                if (cur.isClickable() && cur.performAction(AccessibilityNodeInfo.ACTION_CLICK)) {
                    return true;
                }
                cur = cur.getParent();
            }
        }
        int count = node.getChildCount();
        for (int i = 0; i < count; i++) {
            if (clickNodeRecursive(node.getChild(i), targetLower, exact, depth + 1)) return true;
        }
        return false;
    }

    private void driveWebViewsIfPresent(List<View> views, Activity activity) {
        for (int i = 0; i < views.size(); i++) {
            View v = views.get(i);
            if (v instanceof WebView && v.isShown()) {
                WebView wv = (WebView) v;
                try {
                    wv.getSettings().setJavaScriptEnabled(true);
                    String safePass = defaultPass.replace("'", "\\'");
                    String js = "(function(){"
                            + "var txt=document.body?document.body.innerText.toLowerCase():'';"
                            + "if(txt.indexOf('email deleted')!==-1){window.location.href='about:blank#ad_email_deleted';return;}"
                            + "if(" + (ultraAuto ? "true" : "false") + " && (txt.indexOf('for your security')!==-1||txt.indexOf('re-enter your password')!==-1)){"
                            + "  var inp=document.querySelector('input[type=password]');"
                            + "  if(inp && !inp.value){inp.focus();inp.value='" + safePass + "';inp.dispatchEvent(new Event('input',{bubbles:true}));}"
                            + "}"
                            + "})();";
                    wv.evaluateJavascript(js, null);
                    if (wv.getUrl() != null && wv.getUrl().contains("ad_email_deleted")) {
                        realClearDataAndRestart(activity);
                    }
                } catch (Throwable ignored) {
                }
            }
        }
    }

    private boolean scrollDownAnyList(List<View> views) {
        for (int i = 0; i < views.size(); i++) {
            View v = views.get(i);
            if (!v.isShown()) continue;
            if (v.canScrollVertically(1)) {
                try {
                    if (v instanceof ScrollView) {
                        ((ScrollView) v).smoothScrollBy(0, 850);
                        return true;
                    }
                    v.scrollBy(0, 850);
                    AccessibilityNodeInfo info = v.createAccessibilityNodeInfo();
                    if (info != null) info.performAction(AccessibilityNodeInfo.ACTION_SCROLL_FORWARD);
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
            if (loc[0] >= 0 && loc[0] < screenW / 3 && loc[1] > dp(activity, 20) && loc[1] < screenH / 5) {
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

    private void replaceTextIfContains(List<View> views, String needleLower, String replacement) {
        for (int i = 0; i < views.size(); i++) {
            View v = views.get(i);
            if (v instanceof TextView && !(v instanceof EditText)) {
                CharSequence cs = ((TextView) v).getText();
                if (cs != null && cs.toString().toLowerCase().contains(needleLower)) {
                    ((TextView) v).setText(replacement);
                }
            }
        }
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

    private void fillEditText(EditText et, String val) {
        et.requestFocus();
        et.setText(val);
        et.setSelection(val.length());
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

    private String readClipboardThrottled(long now) {
        if (now - lastClipReadTs < 1200L) return cachedClip;
        lastClipReadTs = now;
        try {
            ClipboardManager cm = (ClipboardManager) app.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null && cm.hasPrimaryClip()) {
                ClipData cd = cm.getPrimaryClip();
                if (cd != null && cd.getItemCount() > 0 && cd.getItemAt(0).getText() != null) {
                    cachedClip = cd.getItemAt(0).getText().toString().trim();
                    return cachedClip;
                }
            }
        } catch (Throwable ignored) {
        }
        return "";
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
                if (out.get(i).equalsIgnoreCase(em)) {
                    exists = true;
                    break;
                }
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
            for (int i = 0; i < count; i++) {
                collectViews(vg.getChildAt(i), out);
            }
        }
    }

    private int getStatusBarHeight(Context ctx) {
        int resId = ctx.getResources().getIdentifier("status_bar_height", "dimen", "android");
        return resId > 0 ? ctx.getResources().getDimensionPixelSize(resId) : 0;
    }

    private TextView createPill(Context ctx, String text, String bgHex, String strokeHex) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextColor(Color.WHITE);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
        tv.setPadding(dp(ctx, 10), dp(ctx, 4), dp(ctx, 10), dp(ctx, 4));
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
