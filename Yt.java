import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.MotionEvent;
import android.graphics.drawable.GradientDrawable;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import java.io.FileWriter;
import java.lang.reflect.Field;
import java.util.Map;

public class Yt implements Runnable, View.OnTouchListener, View.OnClickListener {
    static final String UA = "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36";
    static final String JS = "(function(){if(window.__yt)return;window.__yt=1;"
        + "function send(n,d){try{YT.ev(n,JSON.stringify(d||{}))}catch(e){}}"
        + "function info(){var v=document.querySelector('video'),p=document.getElementById('movie_player'),o={};"
        + "if(v){o.t=v.currentTime;o.d=v.duration;o.paused=v.paused;o.rate=v.playbackRate}"
        + "try{var g=p.getVideoData();o.id=g.video_id;o.title=g.title}catch(e){}return o}"
        + "['play','pause','ended','ratechange'].forEach(function(n){document.addEventListener(n,function(e){if(e.target.tagName=='VIDEO')send(n,info())},true)});"
        + "window.addEventListener('yt-navigate-finish',function(){send('navigate',{url:location.href})});"
        + "setInterval(function(){var v=document.querySelector('video');if(v&&!v.paused)send('tick',info())},5000);"
        + "send('hooked',{url:location.href})})()";
    static Yt ui;
    static String pkg = "";
    final String url;
    Activity a;
    LinearLayout root;
    TextView title, closeB, grip;
    View fr;
    float d, dx, dy;
    int w, h, sw, sh;
    WebView wv;

    Yt(String u) { url = u; }

    public static void start(Context c, String u) {
        pkg = c.getPackageName();
        new Handler(Looper.getMainLooper()).post(ui != null ? ui : new Yt(u));
    }

    static Activity activity() throws Exception {
        Class<?> at = Class.forName("android.app.ActivityThread");
        Object th = at.getMethod("currentActivityThread").invoke(null);
        Field f = at.getDeclaredField("mActivities");
        f.setAccessible(true);
        for (Object r : ((Map<?, ?>) f.get(th)).values()) {
            Field af = r.getClass().getDeclaredField("activity");
            af.setAccessible(true);
            Activity x = (Activity) af.get(r);
            if (x != null && !x.isFinishing()) return x;
        }
        return null;
    }

    public static class Bridge {
        @JavascriptInterface
        public void ev(String name, String json) {
            log(name + " " + json);
        }
    }

    public void run() {
        try {
            if (root != null) {
                root.setVisibility(root.getVisibility() == View.VISIBLE ? View.GONE : View.VISIBLE);
                return;
            }
            a = activity();
            if (a == null) { log("activity tidak ada"); return; }
            new java.io.File("/data/data/" + pkg + "/yt.log").delete();
            wv = new WebView(a);
            WebSettings s = wv.getSettings();
            s.setJavaScriptEnabled(true);
            s.setDomStorageEnabled(true);
            s.setUserAgentString(UA);
            s.setMediaPlaybackRequiresUserGesture(false);
            wv.addJavascriptInterface(new Bridge(), "YT");
            wv.setWebViewClient(new WebViewClient() {
                public boolean shouldOverrideUrlLoading(WebView v, String u) {
                    return !u.startsWith("http");
                }
                public void onPageFinished(WebView v, String u) {
                    v.evaluateJavascript(JS, null);
                    if (title != null) title.setText(v.getTitle());
                }
            });
            d = a.getResources().getDisplayMetrics().density;
            sw = a.getResources().getDisplayMetrics().widthPixels;
            sh = a.getResources().getDisplayMetrics().heightPixels;
            w = sw * 7 / 10;
            h = sh * 7 / 10;
            root = new LinearLayout(a);
            root.setOrientation(LinearLayout.VERTICAL);
            root.setBackgroundColor(0xFF16171B);
            root.setClickable(true);
            LinearLayout head = new LinearLayout(a);
            title = new TextView(a);
            title.setText("YouTube");
            title.setTextColor(Color.WHITE);
            title.setTextSize(13);
            title.setSingleLine(true);
            title.setGravity(Gravity.CENTER_VERTICAL);
            title.setPadding(dp(10), 0, 0, 0);
            title.setOnTouchListener(this);
            head.addView(title, new LinearLayout.LayoutParams(0, dp(30), 1));
            closeB = new TextView(a);
            closeB.setText("\u2715");
            closeB.setTextColor(0xFFFF6B6B);
            closeB.setTextSize(16);
            closeB.setGravity(Gravity.CENTER);
            closeB.setOnClickListener(this);
            head.addView(closeB, new LinearLayout.LayoutParams(dp(36), dp(30)));
            root.addView(head);
            root.addView(wv, new LinearLayout.LayoutParams(-1, 0, 1));
            LinearLayout foot = new LinearLayout(a);
            foot.setGravity(Gravity.END);
            grip = new TextView(a);
            grip.setText("\u25E2");
            grip.setTextColor(Color.LTGRAY);
            grip.setGravity(Gravity.CENTER);
            grip.setOnTouchListener(this);
            foot.addView(grip, new LinearLayout.LayoutParams(dp(40), dp(22)));
            root.addView(foot);
            a.addContentView(root, new FrameLayout.LayoutParams(w, h, Gravity.TOP | Gravity.LEFT));
            root.setX((sw - w) / 2);
            root.setY((sh - h) / 2);
            wv.loadUrl(url);
            ui = this;
            log("jendela dibuat");
        } catch (Throwable t) {
            log("error " + t);
        }
    }

    int dp(int v) { return (int) (v * d); }

    public void onClick(View v) {
        if (v == closeB) root.setVisibility(View.GONE);
    }

    public boolean onTouch(View v, MotionEvent e) {
        int act = e.getActionMasked();
        if (act == MotionEvent.ACTION_DOWN) {
            dx = e.getRawX() - (v == title ? root.getX() : w);
            dy = e.getRawY() - (v == title ? root.getY() : h);
        } else if (act == MotionEvent.ACTION_MOVE) {
            if (v == title) {
                root.setX(Math.max(0, Math.min(sw - dp(80), e.getRawX() - dx)));
                root.setY(Math.max(0, Math.min(sh - dp(30), e.getRawY() - dy)));
            } else {
                w = Math.max(dp(260), Math.min(sw, (int) (e.getRawX() - dx)));
                h = Math.max(dp(180), Math.min(sh, (int) (e.getRawY() - dy)));
                frame();
            }
        } else if (act == MotionEvent.ACTION_UP && v == grip) {
            if (fr != null) fr.setVisibility(View.GONE);
            FrameLayout.LayoutParams p = (FrameLayout.LayoutParams) root.getLayoutParams();
            p.width = w;
            p.height = h;
            root.setLayoutParams(p);
        }
        return true;
    }

    void frame() {
        if (fr == null) {
            fr = new View(a);
            GradientDrawable g = new GradientDrawable();
            g.setColor(0x228AB4F8);
            g.setStroke(dp(2), 0xFF8AB4F8);
            g.setCornerRadius(dp(8));
            fr.setBackground(g);
            a.addContentView(fr, new FrameLayout.LayoutParams(w, h, Gravity.TOP | Gravity.LEFT));
        }
        if (fr.getVisibility() != View.VISIBLE) {
            fr.bringToFront();
            fr.setVisibility(View.VISIBLE);
        }
        fr.setX(root.getX());
        fr.setY(root.getY());
        FrameLayout.LayoutParams p = (FrameLayout.LayoutParams) fr.getLayoutParams();
        p.width = w;
        p.height = h;
        fr.setLayoutParams(p);
    }

    static void log(String s) {
        Log.i("yt", s);
        try {
            FileWriter f = new FileWriter("/data/data/" + pkg + "/yt.log", true);
            f.write(s + "\n");
            f.close();
        } catch (Throwable t) {}
    }
}
