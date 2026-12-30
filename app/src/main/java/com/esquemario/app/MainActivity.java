package com.esquemario.app;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.widget.FrameLayout;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

public class MainActivity extends Activity {
    private static final int PICK_IMAGE = 1;
    private static final int BACKGROUND = 0xFF161A36;
    private WebView web;
    private ValueCallback<Uri[]> filePick;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(BACKGROUND);
        getWindow().setNavigationBarColor(BACKGROUND);

        web = new WebView(this);
        web.setBackgroundColor(BACKGROUND);
        WebSettings settings = web.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        web.addJavascriptInterface(new Bridge(), "Android");
        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback, FileChooserParams params) {
                if (filePick != null) filePick.onReceiveValue(null);
                filePick = callback;
                try {
                    startActivityForResult(params.createIntent(), PICK_IMAGE);
                } catch (ActivityNotFoundException e) {
                    filePick = null;
                    return false;
                }
                return true;
            }
        });

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(BACKGROUND);
        root.setFitsSystemWindows(true); // respeta barras del sistema y teclado
        root.addView(web);
        setContentView(root);
        web.loadUrl("file:///android_asset/index.html");
    }

    @Override
    protected void onActivityResult(int request, int result, Intent data) {
        if (request == PICK_IMAGE && filePick != null) {
            filePick.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(result, data));
            filePick = null;
        }
    }

    @Override
    public void onBackPressed() {
        web.evaluateJavascript("goBack()", handled -> {
            if (!"true".equals(handled)) finish();
        });
    }

    public class Bridge {
        @JavascriptInterface
        public String load() {
            File db = new File(getFilesDir(), "db.json");
            try {
                return db.exists() ? new String(Files.readAllBytes(db.toPath()), StandardCharsets.UTF_8) : "";
            } catch (IOException e) {
                return null;
            }
        }

        @JavascriptInterface
        public boolean save(String json) {
            File tmp = new File(getFilesDir(), "db.tmp");
            try {
                Files.write(tmp.toPath(), json.getBytes(StandardCharsets.UTF_8));
                return tmp.renameTo(new File(getFilesDir(), "db.json"));
            } catch (IOException e) {
                return false;
            }
        }

        @JavascriptInterface
        public String catalog() throws IOException {
            try (InputStream in = getAssets().open("catalogo.txt")) {
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] buffer = new byte[16384];
                int n;
                while ((n = in.read(buffer)) > 0) out.write(buffer, 0, n);
                return out.toString("UTF-8");
            }
        }

        @JavascriptInterface
        public void copy(String text) {
            clipboard().setPrimaryClip(ClipData.newPlainText("Esquemario", text));
        }

        @JavascriptInterface
        public String paste() {
            ClipData clip = clipboard().getPrimaryClip();
            if (clip == null || clip.getItemCount() == 0) return "";
            CharSequence text = clip.getItemAt(0).coerceToText(MainActivity.this);
            return text == null ? "" : text.toString();
        }

        private ClipboardManager clipboard() {
            return (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
        }
    }
}
