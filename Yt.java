import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import java.io.FileWriter;
import java.lang.reflect.Field;
import java.util.Map;

public class Yt implements Runnable {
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
    FrameLayout root;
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
                }
            });
            root = new FrameLayout(a);
            root.setBackgroundColor(Color.BLACK);
            root.addView(wv, new FrameLayout.LayoutParams(-1, -1));
            int w = a.getResources().getDisplayMetrics().widthPixels * 7 / 10;
            int h = a.getResources().getDisplayMetrics().heightPixels * 7 / 10;
            a.addContentView(root, new FrameLayout.LayoutParams(w, h, Gravity.CENTER));
            wv.loadUrl(url);
            ui = this;
            log("jendela dibuat");
        } catch (Throwable t) {
            log("error " + t);
        }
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
