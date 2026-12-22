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
import android.widget.SeekBar;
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
        + "function P(){return document.getElementById('movie_player')}"
        + "function V(){return document.querySelector('video')}"
        + "function info(){var v=V(),p=P(),o={};"
        + "if(v){o.t=v.currentTime;o.d=v.duration;o.paused=v.paused;o.rate=v.playbackRate}"
        + "try{var g=p.getVideoData();o.id=g.video_id;o.title=g.title}catch(e){}return o}"
        + "var CSS='html,body{overflow:hidden!important;background:#000!important}"
        + "#movie_player{position:fixed!important;top:0!important;left:0!important;width:var(--yw,100vw)!important;height:var(--yh,100vh)!important;z-index:2147483647!important;background:#000!important}"
        + "#movie_player video{width:var(--yw,100vw)!important;height:var(--yh,100vh)!important;left:0!important;top:0!important;object-fit:contain!important}"
        + ".ytp-chrome-bottom,.ytp-gradient-bottom,.ytp-gradient-top,.ytp-chrome-top,.ytp-ce-element,.ytp-pause-overlay,.ytp-endscreen-content,.ytp-cards-teaser,.ytp-paid-content-overlay,#cinematics,ytd-masthead,#masthead-container{display:none!important}.html5-video-container{width:var(--yw,100vw)!important;height:var(--yh,100vh)!important}';"
        + "function clean(on){var s=document.getElementById('__yc');"
        + "if(on){if(!s){s=document.createElement('style');s.id='__yc';s.textContent=CSS;document.head.appendChild(s)}}else if(s)s.remove()}"
        + "(function(){var s=document.createElement('style');s.textContent='ytd-ad-slot-renderer,ytd-display-ad-renderer,ytd-promoted-sparkles-web-renderer,ytd-banner-promo-renderer,#player-ads,.ytp-ad-overlay-container{display:none!important}';document.head.appendChild(s)})();"
        + "function ads(){var p=P(),v=V();if(!p||!v)return;var ad=p.classList.contains('ad-showing');"
        + "if(ad){var b=document.querySelector('.ytp-skip-ad-button,.ytp-ad-skip-button,.ytp-ad-skip-button-modern');if(b)b.click();"
        + "if(!window.__am){window.__am=1;v.muted=true}if(isFinite(v.duration)&&v.duration>0)v.currentTime=v.duration}"
        + "else if(window.__am){window.__am=0;v.muted=false}"
        + "var c=document.querySelector('.ytp-ad-overlay-close-button');if(c)c.click()}"
        + "window.__fit=function(w,h,q){w=innerWidth;h=innerHeight;var s=document.documentElement.style;s.setProperty('--yw',w+'px');s.setProperty('--yh',h+'px');if(!q)setTimeout(function(){var p=P(),v=V(),a=p?p.getBoundingClientRect():{},b=v?v.getBoundingClientRect():{};send('size',{cw:document.documentElement.clientWidth,iw:innerWidth,ih:innerHeight,dpr:devicePixelRatio,w:w,h:h,p:[a.left,a.top,a.width,a.height].map(Math.round),v:[b.left,b.top,b.width,b.height].map(Math.round),vs:v?v.getAttribute('style'):''})},400)};"
        + "var cur=-1,n=0;"
        + "function chk(){var on=location.pathname=='/watch'?1:0;if(on&&window.__fit)window.__fit(0,0,1);if(on!==cur){cur=on;clean(on);try{YT.mode(on)}catch(e){}window.dispatchEvent(new Event('resize'))}}"
        + "['play','pause','ended','ratechange'].forEach(function(k){document.addEventListener(k,function(e){if(e.target.tagName=='VIDEO')send(k,info())},true)});"
        + "window.addEventListener('yt-navigate-finish',function(){send('navigate',{url:location.href});chk()});"
        + "setInterval(function(){chk();ads();var v=V();if(v&&isFinite(v.duration)){try{YT.st(v.currentTime,v.duration,v.paused?1:0,v.playbackRate)}catch(e){}"
        + "n++;if(n%10==0&&!v.paused)send('tick',info())}},500);"
        + "window.__cmd=function(c,a){var p=P(),v=V();"
        + "if(c=='toggle'){if(v){if(v.paused)v.play();else v.pause()}}"
        + "else if(c=='seek'){if(p)p.seekTo(a,true)}"
        + "else if(c=='rate'){if(p)p.setPlaybackRate(a)}"
        + "else if(c=='loop'){if(v)v.loop=!v.loop}};"
        + "chk();send('hooked',{url:location.href})})()";
    static final float[] RATES = {0.5f, 0.75f, 1f, 1.25f, 1.5f, 2f};
    static final Handler H = new Handler(Looper.getMainLooper());
    static Yt ui;
    static String pkg = "";
    final String url;
    Activity a;
    LinearLayout root;
    TextView title, closeB, grip;
    View fr;
    LinearLayout bar;
    TextView play, tm, spd, lp, back, home;
    SeekBar sk;
    boolean drag, loopOn;
    double dur;
    int ri = 2;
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
        @JavascriptInterface
        public void st(double t, double d, int p, double r) {
            if (ui != null) ui.hSt(t, d, p == 1, r);
        }
        @JavascriptInterface
        public void mode(int on) {
            if (ui != null) ui.hMode(on == 1);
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
                    fit();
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
            back = tb(head, "\u25C0", 16, 0xFFFFFFFF);
            home = tb(head, "\u2302", 18, 0xFFFFFFFF);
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
            bar = new LinearLayout(a);
            bar.setBackgroundColor(0xFF1E1F24);
            bar.setGravity(Gravity.CENTER_VERTICAL);
            play = tb(bar, "\u25B6", 16, 0xFFFFFFFF);
            tm = new TextView(a);
            tm.setText("0:00 / 0:00");
            tm.setTextColor(Color.WHITE);
            tm.setTextSize(11);
            bar.addView(tm);
            sk = new SeekBar(a);
            sk.setMax(1000);
            sk.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                public void onProgressChanged(SeekBar x, int p, boolean u) {
                    if (u) tm.setText(fmt(p / 1000.0 * dur) + " / " + fmt(dur));
                }
                public void onStartTrackingTouch(SeekBar x) { drag = true; }
                public void onStopTrackingTouch(SeekBar x) {
                    drag = false;
                    js("'seek'," + (x.getProgress() / 1000.0 * dur));
                }
            });
            bar.addView(sk, new LinearLayout.LayoutParams(0, dp(30), 1));
            spd = tb(bar, "1.0x", 11, 0xFFFFFFFF);
            lp = tb(bar, "\u21BB", 16, 0xFFFFFFFF);
            bar.setVisibility(View.GONE);
            root.addView(bar, new LinearLayout.LayoutParams(-1, dp(34)));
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

    TextView tb(LinearLayout p, String t, int sz, int c) {
        TextView x = new TextView(a);
        x.setText(t);
        x.setTextColor(c);
        x.setTextSize(sz);
        x.setGravity(Gravity.CENTER);
        x.setOnClickListener(this);
        p.addView(x, new LinearLayout.LayoutParams(dp(sz > 12 ? 36 : 44), dp(30)));
        return x;
    }

    void js(String args) {
        wv.evaluateJavascript("window.__cmd&&window.__cmd(" + args + ")", null);
    }

    static String fmt(double s) {
        int x = (int) s;
        return (x / 60) + ":" + (x % 60 < 10 ? "0" : "") + (x % 60);
    }

    void hSt(final double t, final double dd, final boolean paused, final double r) {
        H.post(new Runnable() {
            public void run() {
                dur = dd;
                play.setText(paused ? "\u25B6" : "II");
                spd.setText(((float) r) + "x");
                if (!drag && dd > 0) {
                    sk.setProgress((int) (t / dd * 1000));
                    tm.setText(fmt(t) + " / " + fmt(dd));
                }
            }
        });
    }

    void hMode(final boolean on) {
        H.post(new Runnable() {
            public void run() { bar.setVisibility(on ? View.VISIBLE : View.GONE); rz(); }
        });
    }

    public void onClick(View v) {
        if (v == closeB) root.setVisibility(View.GONE);
        else if (v == back) { if (wv.canGoBack()) wv.goBack(); }
        else if (v == home) wv.loadUrl("https://www.youtube.com");
        else if (v == play) js("'toggle'");
        else if (v == spd) { ri = (ri + 1) % RATES.length; js("'rate'," + RATES[ri]); }
        else if (v == lp) { loopOn = !loopOn; lp.setTextColor(loopOn ? 0xFF8AB4F8 : Color.WHITE); js("'loop'"); }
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
            rz();
        }
        return true;
    }

    void fit() {
        int cw = (int) (wv.getWidth() / d), ch = (int) (wv.getHeight() / d);
        if (cw > 0 && ch > 0) wv.evaluateJavascript("window.__fit&&window.__fit(" + cw + "," + ch + ")", null);
    }

    void rz() {
        int[] t = {150, 600, 1500};
        for (int i = 0; i < t.length; i++) {
            wv.postDelayed(new Runnable() {
                public void run() {
                    fit();
                    wv.evaluateJavascript("window.dispatchEvent(new Event('resize'))", null);
                }
            }, t[i]);
        }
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
