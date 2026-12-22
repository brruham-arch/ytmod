import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import java.io.FileWriter;
import java.lang.reflect.Field;
import java.util.Map;

public class Yt implements Runnable, View.OnTouchListener, View.OnClickListener {
    static final String UA = "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36";
    static final String JS = "(function(){if(window.__yt)return;window.__yt=1;"
        + "function send(n,d){try{YT.ev(n,JSON.stringify(d||{}))}catch(e){}}"
        + "function P(){return document.getElementById('movie_player')}"
        + "function V(){return document.querySelector('video')}"
        + "function info(){var v=V(),p=P(),o={};if(v){o.t=v.currentTime;o.d=v.duration;o.paused=v.paused;o.rate=v.playbackRate}try{var g=p.getVideoData();o.id=g.video_id;o.title=g.title}catch(e){}return o}"
        + "var CSS='html,body{overflow:hidden!important;background:#000!important}"
        + "#movie_player{position:fixed!important;top:0!important;left:0!important;width:var(--yw,100vw)!important;height:var(--yh,100vh)!important;z-index:2147483647!important;background:#000!important}"
        + "#movie_player video{width:var(--yw,100vw)!important;height:var(--yh,100vh)!important;left:0!important;top:0!important;object-fit:contain!important}"
        + ".ytp-chrome-bottom,.ytp-gradient-bottom,.ytp-gradient-top,.ytp-chrome-top,.ytp-ce-element,.ytp-pause-overlay,.ytp-endscreen-content,.ytp-cards-teaser,.ytp-paid-content-overlay,#cinematics,ytd-masthead,#masthead-container{display:none!important}"
        + ".html5-video-container{width:var(--yw,100vw)!important;height:var(--yh,100vh)!important}';"
        + "function clean(on){var s=document.getElementById('__yc');if(on){if(!s){s=document.createElement('style');s.id='__yc';s.textContent=CSS;document.head.appendChild(s)}}else if(s)s.remove()}"
        + "(function(){var s=document.createElement('style');s.textContent='ytd-ad-slot-renderer,ytd-display-ad-renderer,ytd-promoted-sparkles-web-renderer,ytd-banner-promo-renderer,#player-ads,.ytp-ad-overlay-container{display:none!important}';document.head.appendChild(s)})();"
        + "function ads(){var p=P(),v=V();if(!p||!v)return;var ad=p.classList.contains('ad-showing');"
        + "if(ad){var b=document.querySelector('.ytp-skip-ad-button,.ytp-ad-skip-button,.ytp-ad-skip-button-modern');if(b)b.click();"
        + "if(!window.__am){window.__am=1;v.muted=true}if(isFinite(v.duration)&&v.duration>0)v.currentTime=v.duration}"
        + "else if(window.__am){window.__am=0;v.muted=!!window.__mu}"
        + "var c=document.querySelector('.ytp-ad-overlay-close-button');if(c)c.click()}"
        + "window.__fit=function(){var s=document.documentElement.style;s.setProperty('--yw',innerWidth+'px');s.setProperty('--yh',innerHeight+'px')};"
        + "var cur=-1,n=0;"
        + "function chk(){var on=location.pathname=='/watch'?1:0;if(on)window.__fit();if(on!==cur){cur=on;clean(on);try{YT.mode(on)}catch(e){}window.dispatchEvent(new Event('resize'))}}"
        + "['play','pause','ended','ratechange'].forEach(function(k){document.addEventListener(k,function(e){if(e.target.tagName=='VIDEO')send(k,info())},true)});"
        + "window.addEventListener('yt-navigate-finish',function(){send('navigate',{url:location.href});chk()});"
        + "setInterval(function(){chk();ads();var v=V();if(v&&isFinite(v.duration)){try{YT.st(v.currentTime,v.duration,v.paused?1:0,v.playbackRate)}catch(e){}"
        + "n++;if(n%10==0&&!v.paused)send('tick',info())}},500);"
        + "window.__cmd=function(c,a){var p=P(),v=V();"
        + "if(c=='toggle'){if(v){if(v.paused)v.play();else v.pause()}}"
        + "else if(c=='seek'){if(p)p.seekTo(a,true)}"
        + "else if(c=='rate'){if(p)p.setPlaybackRate(a)}"
        + "else if(c=='loop'){if(v)v.loop=!v.loop}else if(c=='skip'){if(p)p.seekTo(p.getCurrentTime()+a,true)}else if(c=='mute'){window.__mu=a;if(v)v.muted=!!a}else if(c=='next'){var b=document.querySelector('.ytp-next-button');if(b)b.click();else if(p&&p.nextVideo)p.nextVideo()}};"
        + "chk();send('hooked',{url:location.href})})()";
    static final float[] RATES = {0.5f, 0.75f, 1f, 1.25f, 1.5f, 2f};
    static final Handler H = new Handler(Looper.getMainLooper());
    static Yt ui;
    static String pkg = "";
    final String url;
    final Runnable hide = new Runnable() {
        public void run() { if (ov != null) ov.setVisibility(View.GONE); }
    };
    Activity a;
    SharedPreferences sp;
    FrameLayout root, ov;
    LinearLayout col, head, bar, foot;
    TextView title, closeB, back, home, fBtn, play, tm, spd, lp, grip, fMove, fExit, fPlay, fGrip;
    SeekBar sk;
    WebView wv;
    View fr;
    float d, us = 0.6f, dx, dy, px = -1, py = -1;
    int w, h, sw, sh, uis = 60, ri = 2;
    boolean drag, loopOn, isFloat, watch;
    double dur;

    static final float[] ALPHA = {1f, 0.75f, 0.5f, 0.3f};
    TextView rw, ff, nx, mu, cr, al, lk, fRew, fFwd, fNext, fMute, fAlpha, fLock;
    boolean muted, locked;
    int ai;

    Yt(String u) { url = u; }

    public static void start(Context c, String u) {
        pkg = c.getPackageName();
        H.post(ui != null ? ui : new Yt(u));
    }

    public static void cmd(final String c) {
        H.post(new Runnable() {
            public void run() { if (ui != null) ui.doCmd(c); }
        });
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
        public void ev(String name, String json) { log(name + " " + json); }
        @JavascriptInterface
        public void st(double t, double d, int p, double r) { if (ui != null) ui.hSt(t, d, p == 1, r); }
        @JavascriptInterface
        public void mode(int on) { if (ui != null) ui.hMode(on == 1); }
    }

    public void run() {
        try {
            if (root != null) {
                boolean on = root.getVisibility() != View.VISIBLE;
                root.setVisibility(on ? View.VISIBLE : View.GONE);
                if (on) poke();
                return;
            }
            a = activity();
            if (a == null) { log("activity tidak ada"); return; }
            sp = a.getSharedPreferences("yt", 0);
            uis = sp.getInt("ui", 60);
            new java.io.File("/data/data/" + pkg + "/yt.log").delete();
            makeWeb();
            build();
            ui = this;
            log("jendela dibuat, skala " + uis);
        } catch (Throwable t) {
            log("error " + t);
        }
    }

    void makeWeb() {
        wv = new WebView(a);
        WebSettings s = wv.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setUserAgentString(UA);
        s.setUseWideViewPort(true);
        s.setLoadWithOverviewMode(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        wv.addJavascriptInterface(new Bridge(), "YT");
        wv.setWebViewClient(new WebViewClient() {
            public boolean shouldOverrideUrlLoading(WebView v, String u) { return !u.startsWith("http"); }
            public void onPageFinished(WebView v, String u) {
                v.evaluateJavascript(JS, null);
                if (muted) js("'mute',1");
                zoom();
                if (title != null) title.setText(v.getTitle());
            }
        });
        wv.setOnTouchListener(new View.OnTouchListener() {
            public boolean onTouch(View v, MotionEvent e) {
                if (e.getActionMasked() == MotionEvent.ACTION_DOWN) poke();
                return locked;
            }
        });
        wv.loadUrl(url);
    }

    void zoom() {
        if (wv.getWidth() == 0) return;
        int vw = (int) (wv.getWidth() / d / (us * 0.75f));
        wv.evaluateJavascript("(function(){var m=document.querySelector('meta[name=viewport]');"
            + "if(!m){m=document.createElement('meta');m.name='viewport';document.head.appendChild(m)}"
            + "m.content='width=" + vw + "'})()", null);
    }

    void ikon() {
        String m = muted ? "\uD83D\uDD07" : "\uD83D\uDD0A";
        mu.setText(m);
        fMute.setText(m);
        int bg = locked ? 0xFF2F5FA8 : 0;
        lk.setBackgroundColor(bg);
        fLock.setAlpha(locked ? 1f : 0.6f);
        for (View x : new View[]{fMove, fExit, fPlay, fGrip, fRew, fFwd, fAlpha, fNext, fMute}) x.setVisibility(locked ? View.GONE : View.VISIBLE);
    }

    boolean extra(View v) {
        if (v == rw || v == fRew) js("'skip',-10");
        else if (v == ff || v == fFwd) js("'skip',10");
        else if (v == nx || v == fNext) js("'next'");
        else if (v == mu || v == fMute) { muted = !muted; js("'mute'," + (muted ? 1 : 0)); ikon(); }
        else if (v == al || v == fAlpha) { ai = (ai + 1) % ALPHA.length; root.setAlpha(ALPHA[ai]); }
        else if (v == lk || v == fLock) { locked = !locked; ikon(); }
        else if (v == cr) tanya();
        else return false;
        return true;
    }

    void cari(String q) {
        if (q.trim().length() == 0) return;
        root.setVisibility(View.VISIBLE);
        wv.loadUrl("https://www.youtube.com/results?search_query=" + android.net.Uri.encode(q.trim()));
    }

    void tanya() {
        try {
            final android.widget.EditText e = new android.widget.EditText(a);
            e.setSingleLine(true);
            new android.app.AlertDialog.Builder(a).setTitle("Cari YouTube").setView(e)
                .setPositiveButton("Cari", new android.content.DialogInterface.OnClickListener() {
                    public void onClick(android.content.DialogInterface x, int i) { cari(e.getText().toString()); }
                })
                .setNegativeButton("Batal", null).show();
        } catch (Throwable t) { log("cari error " + t); }
    }

    int dp(int v) { return (int) (v * d * us); }

    TextView tb(LinearLayout p, String t, int sz) {
        TextView x = new TextView(a);
        x.setText(t);
        x.setTextColor(Color.WHITE);
        x.setTextSize(sz * us);
        x.setGravity(Gravity.CENTER);
        x.setOnClickListener(this);
        p.addView(x, new LinearLayout.LayoutParams(dp(sz > 12 ? 36 : 44), dp(30)));
        return x;
    }

    TextView ob(String t, int g, int wd, int ht) {
        TextView x = new TextView(a);
        x.setText(t);
        x.setTextColor(Color.WHITE);
        x.setTextSize(16 * us);
        x.setGravity(Gravity.CENTER);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xAA000000);
        bg.setCornerRadius(dp(10));
        x.setBackground(bg);
        x.setOnClickListener(this);
        FrameLayout.LayoutParams p = new FrameLayout.LayoutParams(dp(wd), dp(ht), g);
        p.setMargins(dp(6), dp(6), dp(6), dp(6));
        ov.addView(x, p);
        return x;
    }

    void build() {
        d = a.getResources().getDisplayMetrics().density;
        sw = a.getResources().getDisplayMetrics().widthPixels;
        sh = a.getResources().getDisplayMetrics().heightPixels;
        us = uis / 100f;
        if (w == 0) { w = sw * 7 / 10; h = sh * 7 / 10; }
        root = new FrameLayout(a);
        root.setBackgroundColor(0xFF16171B);
        root.setClickable(true);
        col = new LinearLayout(a);
        col.setOrientation(LinearLayout.VERTICAL);
        head = new LinearLayout(a);
        back = tb(head, "\u25C0", 16);
        home = tb(head, "\u2302", 18);
        title = new TextView(a);
        title.setText("YouTube");
        title.setTextColor(Color.WHITE);
        title.setTextSize(13 * us);
        title.setSingleLine(true);
        title.setGravity(Gravity.CENTER_VERTICAL);
        title.setPadding(dp(8), 0, 0, 0);
        title.setOnTouchListener(this);
        head.addView(title, new LinearLayout.LayoutParams(0, dp(30), 1));
        cr = tb(head, "\uD83D\uDD0D", 14);
        al = tb(head, "\u25D0", 16);
        lk = tb(head, "\uD83D\uDD12", 14);
        fBtn = tb(head, "\u25F1", 16);
        closeB = tb(head, "\u2715", 16);
        closeB.setTextColor(0xFFFF6B6B);
        col.addView(head, new LinearLayout.LayoutParams(-1, dp(30)));
        col.addView(wv, new LinearLayout.LayoutParams(-1, 0, 1));
        bar = new LinearLayout(a);
        bar.setBackgroundColor(0xFF1E1F24);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        rw = tb(bar, "-10", 11);
        play = tb(bar, "\u25B6", 16);
        ff = tb(bar, "+10", 11);
        nx = tb(bar, "\u23ED", 16);
        mu = tb(bar, "\uD83D\uDD0A", 14);
        tm = new TextView(a);
        tm.setText("0:00 / 0:00");
        tm.setTextColor(Color.WHITE);
        tm.setTextSize(11 * us);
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
        spd = tb(bar, RATES[ri] + "x", 11);
        lp = tb(bar, "\u21BB", 16);
        lp.setTextColor(loopOn ? 0xFF8AB4F8 : Color.WHITE);
        col.addView(bar, new LinearLayout.LayoutParams(-1, dp(34)));
        foot = new LinearLayout(a);
        foot.setGravity(Gravity.END);
        grip = new TextView(a);
        grip.setText("\u25E2");
        grip.setTextColor(Color.LTGRAY);
        grip.setGravity(Gravity.CENTER);
        grip.setOnTouchListener(this);
        foot.addView(grip, new LinearLayout.LayoutParams(dp(40), dp(22)));
        col.addView(foot);
        root.addView(col, new FrameLayout.LayoutParams(-1, -1));
        ov = new FrameLayout(a);
        ov.setVisibility(View.GONE);
        fMove = ob("\u2725", Gravity.TOP | Gravity.START, 40, 34);
        fExit = ob("\u25F1", Gravity.TOP | Gravity.END, 40, 34);
        fPlay = ob("\u25B6", Gravity.CENTER, 50, 44);
        fGrip = ob("\u25E2", Gravity.BOTTOM | Gravity.END, 40, 34);
        fMove.setOnTouchListener(this);
        fGrip.setOnTouchListener(this);
        fRew = ob("-10", Gravity.CENTER, 44, 38);
        fRew.setTranslationX(-dp(62));
        fFwd = ob("+10", Gravity.CENTER, 44, 38);
        fFwd.setTranslationX(dp(62));
        fLock = ob("\uD83D\uDD12", Gravity.TOP | Gravity.CENTER_HORIZONTAL, 40, 34);
        fLock.setTranslationX(-dp(26));
        fAlpha = ob("\u25D0", Gravity.TOP | Gravity.CENTER_HORIZONTAL, 40, 34);
        fAlpha.setTranslationX(dp(26));
        fMute = ob("\uD83D\uDD0A", Gravity.BOTTOM | Gravity.START, 40, 34);
        fNext = ob("\u23ED", Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL, 40, 34);
        root.addView(ov, new FrameLayout.LayoutParams(-1, -1));
        a.addContentView(root, new FrameLayout.LayoutParams(w, h, Gravity.TOP | Gravity.LEFT));
        root.setX(px < 0 ? (sw - w) / 2 : px);
        root.setY(py < 0 ? (sh - h) / 2 : py);
        applyLayout();
    }

    void rebuild() {
        px = root.getX();
        py = root.getY();
        boolean vis = root.getVisibility() == View.VISIBLE;
        ((ViewGroup) wv.getParent()).removeView(wv);
        ((ViewGroup) root.getParent()).removeView(root);
        build();
        root.setVisibility(vis ? View.VISIBLE : View.GONE);
    }

    void doCmd(String c) {
        try {
            if (c.startsWith("scale")) {
                int n = Integer.parseInt(c.substring(5).trim());
                uis = Math.max(40, Math.min(150, n));
                sp.edit().putInt("ui", uis).apply();
                rebuild();
                log("skala " + uis);
            } else if (c.startsWith("cari ")) {
                cari(c.substring(5));
            } else if (c.equals("float")) {
                isFloat = !isFloat;
                applyLayout();
            }
        } catch (Throwable t) { log("cmd error " + t); }
    }

    void applyLayout() {
        root.setAlpha(ALPHA[ai]);
        ikon();
        int v = isFloat ? View.GONE : View.VISIBLE;
        head.setVisibility(v);
        foot.setVisibility(v);
        bar.setVisibility(!isFloat && watch ? View.VISIBLE : View.GONE);
        if (isFloat) poke();
        else { ov.setVisibility(View.GONE); H.removeCallbacks(hide); }
        rz();
    }

    void poke() {
        if (!isFloat || ov == null) return;
        ov.setVisibility(View.VISIBLE);
        H.removeCallbacks(hide);
        H.postDelayed(hide, 3000);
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
                String pt = paused ? "\u25B6" : "II";
                play.setText(pt);
                fPlay.setText(pt);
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
            public void run() { watch = on; applyLayout(); }
        });
    }

    void rz() {
        int[] t = {150, 600, 1500};
        for (int i = 0; i < t.length; i++) {
            wv.postDelayed(new Runnable() {
                public void run() {
                    zoom();
                    wv.evaluateJavascript("window.__fit&&window.__fit();window.dispatchEvent(new Event('resize'))", null);
                }
            }, t[i]);
        }
    }

    public void onClick(View v) {
        if (isFloat) poke();
        if (extra(v)) return;
        if (v == closeB) root.setVisibility(View.GONE);
        else if (v == back) { if (wv.canGoBack()) wv.goBack(); }
        else if (v == home) wv.loadUrl("https://www.youtube.com");
        else if (v == fBtn) { isFloat = true; applyLayout(); }
        else if (v == fExit) { isFloat = false; applyLayout(); }
        else if (v == play || v == fPlay) js("'toggle'");
        else if (v == spd) { ri = (ri + 1) % RATES.length; js("'rate'," + RATES[ri]); }
        else if (v == lp) { loopOn = !loopOn; lp.setTextColor(loopOn ? 0xFF8AB4F8 : Color.WHITE); js("'loop'"); }
    }

    boolean mv(View v) { return v == title || v == fMove; }

    public boolean onTouch(View v, MotionEvent e) {
        int act = e.getActionMasked();
        if (v == fMove || v == fGrip) poke();
        if (locked) return true;
        if (act == MotionEvent.ACTION_DOWN) {
            dx = e.getRawX() - (mv(v) ? root.getX() : w);
            dy = e.getRawY() - (mv(v) ? root.getY() : h);
        } else if (act == MotionEvent.ACTION_MOVE) {
            if (mv(v)) {
                root.setX(Math.max(0, Math.min(sw - dp(80), e.getRawX() - dx)));
                root.setY(Math.max(0, Math.min(sh - dp(30), e.getRawY() - dy)));
            } else {
                w = Math.max(dp(260), Math.min(sw, (int) (e.getRawX() - dx)));
                h = Math.max(dp(180), Math.min(sh, (int) (e.getRawY() - dy)));
                frame();
            }
        } else if (act == MotionEvent.ACTION_UP && (v == grip || v == fGrip)) {
            if (fr != null) fr.setVisibility(View.GONE);
            FrameLayout.LayoutParams p = (FrameLayout.LayoutParams) root.getLayoutParams();
            p.width = w;
            p.height = h;
            root.setLayoutParams(p);
            rz();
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
