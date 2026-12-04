package com.equilibriumbreath.app;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

/**
 * Equilibrium Breath – aplikacja Android opakowująca wersję HTML v42/v43.
 * Cała aplikacja (index.html z grafiką i dźwiękami) jest w assets/www,
 * więc działa w pełni offline, bez hostingu.
 */
public class MainActivity extends Activity {

    private static final String START_URL = "file:///android_asset/www/index.html";

    /**
     * Android WebView nie obsługuje navigator.wakeLock (Screen Wake Lock API).
     * Ten skrypt dodaje zgodny zamiennik, który wywołuje natywny most
     * i włącza/wyłącza FLAG_KEEP_SCREEN_ON. Kod strony pozostaje bez zmian.
     */
    private static final String WAKE_LOCK_SHIM =
            "(function(){"
          + " if(!window.AndroidWake||('wakeLock' in navigator))return;"
          + " var active=0;"
          + " function make(){"
          + "  var ls=[];"
          + "  var s={type:'screen',released:false,onrelease:null,"
          + "   addEventListener:function(t,f){if(t==='release')ls.push(f);},"
          + "   removeEventListener:function(t,f){ls=ls.filter(function(x){return x!==f;});},"
          + "   release:function(){"
          + "    if(!s.released){s.released=true;active=Math.max(0,active-1);"
          + "     if(!active)AndroidWake.keepScreenOn(false);"
          + "     var ev={type:'release',target:s};"
          + "     ls.forEach(function(f){try{f(ev);}catch(e){}});"
          + "     if(typeof s.onrelease==='function'){try{s.onrelease(ev);}catch(e){}}}"
          + "    return Promise.resolve();}};"
          + "  return s;}"
          + " Object.defineProperty(navigator,'wakeLock',{configurable:true,value:{"
          + "  request:function(){active++;AndroidWake.keepScreenOn(true);return Promise.resolve(make());}"
          + " }});"
          + "})();";

    private WebView webView;

    @SuppressLint({"SetJavaScriptEnabled", "AddJavascriptInterface"})
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        webView = new WebView(this);
        webView.setBackgroundColor(Color.parseColor("#091426"));
        setContentView(webView);

        WebSettings s = webView.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setAllowFileAccess(true);
        s.setBuiltInZoomControls(false);
        s.setDisplayZoomControls(false);
        s.setSupportZoom(false);
        s.setTextZoom(100); // ignoruj systemowe powiększenie czcionki, żeby układ się nie rozjeżdżał

        webView.addJavascriptInterface(new WakeBridge(), "AndroidWake");

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                // Aplikacja nie ma linków zewnętrznych – zostajemy w lokalnych plikach.
                return !request.getUrl().toString().startsWith("file:///android_asset/");
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                view.evaluateJavascript(WAKE_LOCK_SHIM, null);
            }
        });

        if (savedInstanceState != null) {
            webView.restoreState(savedInstanceState);
        } else {
            webView.loadUrl(START_URL);
        }

        enterFullscreen();
    }

    /** Most JS → Android dla zamiennika Screen Wake Lock. */
    private class WakeBridge {
        @JavascriptInterface
        public void keepScreenOn(final boolean on) {
            runOnUiThread(() -> {
                Window w = getWindow();
                if (on) {
                    w.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                } else {
                    w.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                }
            });
        }
    }

    @SuppressWarnings("deprecation")
    private void enterFullscreen() {
        Window w = getWindow();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            w.setDecorFitsSystemWindows(false);
            WindowInsetsController c = w.getInsetsController();
            if (c != null) {
                c.hide(WindowInsets.Type.statusBars() | WindowInsets.Type.navigationBars());
                c.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
            }
        } else {
            w.getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                  | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                  | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                  | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                  | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                  | View.SYSTEM_UI_FLAG_FULLSCREEN);
        }
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) enterFullscreen();
    }

    @Override
    protected void onPause() {
        // Strona sama zatrzymuje ćwiczenie przy visibilitychange (document.hidden).
        webView.onPause();
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        super.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        webView.onResume();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        webView.saveState(outState);
    }

    @Override
    protected void onDestroy() {
        if (webView != null) {
            webView.destroy();
        }
        super.onDestroy();
    }
}
