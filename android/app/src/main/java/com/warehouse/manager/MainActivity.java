package com.warehouse.manager;

import android.annotation.SuppressLint;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.content.ContentValues;
import android.app.Activity;

public class MainActivity extends Activity {
    private StorageDbHelper storage;

    @SuppressLint("SetJavaScriptEnabled")
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        storage = new StorageDbHelper(this);
        WebView webView = new WebView(this);
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(false);
        settings.setAllowFileAccess(false);
        webView.setWebViewClient(new WebViewClient());
        webView.addJavascriptInterface(new NativeStorage(), "AndroidStorage");
        webView.loadUrl("file:///android_asset/indx.html");
        setContentView(webView);
    }

    private final class NativeStorage {
        @JavascriptInterface public synchronized String loadData() {
            try (Cursor cursor = storage.getReadableDatabase().rawQuery("SELECT payload FROM app_state WHERE id=1", null)) {
                return cursor.moveToFirst() ? cursor.getString(0) : "";
            }
        }

        @JavascriptInterface public synchronized void saveData(String payload) {
            if(payload == null || payload.length() > 20_000_000) throw new IllegalArgumentException("Invalid payload");
            ContentValues values = new ContentValues();
            values.put("id", 1);
            values.put("payload", payload);
            storage.getWritableDatabase().insertWithOnConflict("app_state", null, values, SQLiteDatabase.CONFLICT_REPLACE);
        }
    }
}
