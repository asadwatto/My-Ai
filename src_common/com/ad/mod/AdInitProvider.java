package com.ad.mod;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;

public class AdInitProvider extends ContentProvider {

    @Override
    public boolean onCreate() {
        try {
            final Context ctx = getContext();
            if (ctx != null) {
                Handler h = new Handler(Looper.getMainLooper());
                h.post(new Runnable() {
                    @Override public void run() { try { AdBootstrap.start(ctx); } catch (Throwable ignored) {} }
                });
                h.postDelayed(new Runnable() {
                    @Override public void run() { try { AdBootstrap.start(ctx); } catch (Throwable ignored) {} }
                }, 350L);
                h.postDelayed(new Runnable() {
                    @Override public void run() { try { AdBootstrap.start(ctx); } catch (Throwable ignored) {} }
                }, 1100L);
            }
        } catch (Throwable ignored) {
        }
        return true;
    }

    @Override public Cursor query(Uri u, String[] p, String s, String[] sa, String so) { return null; }
    @Override public String getType(Uri u) { return null; }
    @Override public Uri insert(Uri u, ContentValues v) { return null; }
    @Override public int delete(Uri u, String s, String[] sa) { return 0; }
    @Override public int update(Uri u, ContentValues v, String s, String[] sa) { return 0; }
}
