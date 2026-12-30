package de.ladenreich;
import android.app.Activity;
import android.graphics.Color;
import android.os.*;
import android.view.*;
import android.webkit.*;
import android.widget.*;
import java.io.*;
public class Main extends Activity {
  private static final String QUELLE = "https://raw.githubusercontent.com/xSolatar574/ladenreich/main/app/";
  private static final long WARTEN = 7000; // so lange darf die Update-Suche den Start aufhalten
  private WebView w; private View laden; private Updater up; private long last; private boolean busy, dead, gestartet;
  private final Handler hd = new Handler(Looper.getMainLooper());

  /** Spielstand als Datei im App-Ordner, damit er jedes Update uebersteht. */
  public class Speicher {
    private final File f = new File(getFilesDir(), "stand.json"), t = new File(getFilesDir(), "stand.tmp");
    @JavascriptInterface public synchronized void sichern(String s) {
      if (s == null || s.length() > 500000) return;
      try { FileOutputStream o = new FileOutputStream(t); try { o.write(s.getBytes("UTF-8")); o.getFD().sync(); } finally { o.close(); } t.renameTo(f); } catch (IOException e) { }
    }
    @JavascriptInterface public synchronized String laden() {
      try { DataInputStream i = new DataInputStream(new FileInputStream(f)); try { byte[] b = new byte[(int) f.length()]; i.readFully(b); return new String(b, "UTF-8"); } finally { i.close(); } } catch (IOException e) { return null; }
    }
  }
  @Override protected void onCreate(Bundle b) {
    super.onCreate(b);
    randlos();
    File d = new File(getFilesDir(), "spiel"); d.mkdirs();
    up = new Updater(d, QUELLE, builtin());
    w = new WebView(this);
    w.setBackgroundColor(0xffe23d3d);
    w.setOverScrollMode(View.OVER_SCROLL_NEVER);
    WebSettings s = w.getSettings();
    s.setJavaScriptEnabled(true); s.setDomStorageEnabled(true); s.setAllowFileAccess(true);
    s.setTextZoom(100); s.setMediaPlaybackRequiresUserGesture(false);
    w.addJavascriptInterface(new Speicher(), "Speicher");
    w.setWebChromeClient(new WebChromeClient());
    w.setWebViewClient(new WebViewClient() {
      @Override public boolean shouldOverrideUrlLoading(WebView v, String url) {
        if (url.startsWith("ladenreich://neustart")) play();
        return !url.startsWith("file:");
      }
      @Override public void onPageFinished(WebView v, String url) {
        abstand();
        v.evaluateJavascript("window.spielBereit===true", new ValueCallback<String>() {
          @Override public void onReceiveValue(String r) { if ("true".equals(r)) { up.started(); laden.setVisibility(View.GONE); } }
        });
      }
    });
    LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); l.setGravity(Gravity.CENTER); l.setBackgroundColor(0xffe23d3d);
    TextView t = new TextView(this); t.setText("Ladenreich"); t.setTextColor(Color.WHITE); t.setTextSize(38); t.setTypeface(null, 1); t.setGravity(Gravity.CENTER);
    TextView u = new TextView(this); u.setText("Suche nach Updates \u2026"); u.setTextColor(Color.WHITE); u.setTextSize(16); u.setGravity(Gravity.CENTER); u.setPadding(0, 24, 0, 0);
    l.addView(t); l.addView(u); laden = l;
    FrameLayout r = new FrameLayout(this); r.addView(w); r.addView(l); setContentView(r);
    hd.postDelayed(new Runnable() { @Override public void run() { start(); } }, WARTEN);
    update();
  }
  private void start() { if (gestartet || dead) return; gestartet = true; play(); }
  private void play() {
    File f = up.start();
    w.loadUrl(f == null ? "file:///android_asset/index.html" : "file://" + f.getAbsolutePath());
  }
  /** Beim Start: Update laden, dann erst spielen. Spaeter: nur laden und im Spiel anbieten. */
  private void update() {
    long t = SystemClock.elapsedRealtime();
    if (busy || last != 0 && t - last < 1800000L) return;
    busy = true; last = t;
    new Thread(new Runnable() {
      @Override public void run() {
        final boolean neu = up.check();
        runOnUiThread(new Runnable() {
          @Override public void run() { busy = false; if (dead) return; if (!gestartet) start(); else if (neu) w.evaluateJavascript("window.updateDa&&window.updateDa()", null); }
        });
      }
    }).start();
  }
  private void randlos() {
    if (Build.VERSION.SDK_INT < 28) return;
    try { WindowManager.LayoutParams p = getWindow().getAttributes(); p.getClass().getField("layoutInDisplayCutoutMode").setInt(p, 1); getWindow().setAttributes(p); } catch (Exception e) { }
  }
  private void abstand() {
    if (Build.VERSION.SDK_INT < 28) return;
    try {
      Object i = View.class.getMethod("getRootWindowInsets").invoke(w); if (i == null) return;
      Object c = i.getClass().getMethod("getDisplayCutout").invoke(i); if (c == null) return;
      int px = Math.round((Integer) c.getClass().getMethod("getSafeInsetTop").invoke(c) / getResources().getDisplayMetrics().density);
      w.evaluateJavascript("document.documentElement.style.setProperty('--t','max(env(safe-area-inset-top,0px)," + px + "px)')", null);
    } catch (Exception e) { }
  }
  private int builtin() {
    try { BufferedReader r = new BufferedReader(new InputStreamReader(getAssets().open("version.txt"))); try { return Integer.parseInt(r.readLine().trim()); } finally { r.close(); } } catch (Exception e) { return 0; }
  }
  @Override public void onWindowFocusChanged(boolean f) {
    super.onWindowFocusChanged(f); if (!f) return; abstand();
    getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
  }
  @Override public void onBackPressed() {
    w.evaluateJavascript("window.zurueck?window.zurueck():false", new ValueCallback<String>() {
      @Override public void onReceiveValue(String v) { if (!"true".equals(v)) moveTaskToBack(true); }
    });
  }
  @Override protected void onPause() { super.onPause(); w.evaluateJavascript("window.sichern&&sichern()", null); w.onPause(); }
  @Override protected void onResume() { super.onResume(); w.onResume(); update(); }
  @Override protected void onDestroy() { dead = true; w.destroy(); super.onDestroy(); }
}
