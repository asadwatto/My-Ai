package com.ad.mod;

import android.content.Context;

public class AdCleanEngine {
    public static void init(Context context) {
        AdUltraEngine.initWithMode(context, false);
    }
}
