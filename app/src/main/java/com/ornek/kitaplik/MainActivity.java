package com.ornek.kitaplik;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.*;
import java.io.IOException;

public class MainActivity extends Activity {
    private static final String HOME = "https://app.local/index.html";
    private WebView web;
    private ValueCallback<Uri[]> picker;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        web = new WebView(this);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        // Sayfayı sabit bir https adresinden sun: kitaplık kalıcı olur, modüller çalışır
        web.setWebViewClient(new WebViewClient() {
            @Override public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest r) {
                if (!"app.local".equals(r.getUrl().getHost())) return null;
                try {
                    return new WebResourceResponse("text/html", "utf-8", getAssets().open("index.html"));
                } catch (IOException e) {
                    return null;
                }
            }
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> callback, FileChooserParams p) {
                if (picker != null) picker.onReceiveValue(null);
                picker = callback;
                Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                i.addCategory(Intent.CATEGORY_OPENABLE);
                i.setType("*/*");
                i.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
                startActivityForResult(i, 1);
                return true;
            }
        });
        setContentView(web);
        web.loadUrl(HOME);
    }

    @Override protected void onActivityResult(int request, int result, Intent data) {
        if (picker == null) return;
        Uri[] uris = null;
        if (result == RESULT_OK && data != null) {
            if (data.getClipData() != null) {
                uris = new Uri[data.getClipData().getItemCount()];
                for (int i = 0; i < uris.length; i++) uris[i] = data.getClipData().getItemAt(i).getUri();
            } else if (data.getData() != null) {
                uris = new Uri[]{data.getData()};
            }
        }
        picker.onReceiveValue(uris);
        picker = null;
    }

    // Geri tuşu: tam ekrandan çık, sonra kitaplığa dön, sonra uygulamayı kapat
    @Override public void onBackPressed() {
        web.evaluateJavascript(
            "(function(){if(document.body.classList.contains('full')){document.body.classList.remove('full');return true}"
            + "if(book){close();return true}return false})()",
            handled -> { if (!"true".equals(handled)) finish(); });
    }
}
