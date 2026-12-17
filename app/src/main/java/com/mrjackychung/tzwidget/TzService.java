package com.mrjackychung.tzwidget;

import android.accessibilityservice.AccessibilityService;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

/** Drives the system "Date & time" settings screens to change the time zone. */
public class TzService extends AccessibilityService {
    static volatile TzService instance;
    /** True when SwitchActivity turned the service on by itself, so we turn it off again when done. */
    static volatile boolean autoMode;
    static final String HONOLULU = "Pacific/Honolulu";
    static final String SYDNEY = "Australia/Sydney";

    static final String[] TZ_ROW = {"time zone", "時區", "时区"};
    static final String[] REGION_ROW = {"region", "地區", "地区", "區域", "区域"};
    static final String[] REGION_US = {"united states", "美國", "美国"};
    static final String[] REGION_AU = {"australia", "澳洲", "澳大利亞", "澳大利亚"};
    static final String[] TARGET_H = {"honolulu", "檀香山", "火奴魯魯", "火奴鲁鲁", "hawaii", "夏威夷"};
    static final String[] TARGET_S = {"sydney", "悉尼", "雪梨", "canberra", "堪培拉"};

    private final Handler h = new Handler(Looper.getMainLooper());
    private final Runnable tick = this::process;
    private String target;
    private int step;
    private long startedAt, lastProgress, lastClick;
    private boolean searched;
    private String mode = "TZ";
    private int simStep;
    private boolean simInitial;
    private long simClickAt;
    private int simIdle, simBacks;

    @Override
    protected void onServiceConnected() { instance = this; }

    @Override
    public boolean onUnbind(android.content.Intent intent) { instance = null; return super.onUnbind(intent); }

    @Override
    public void onDestroy() { instance = null; removeOverlay(); super.onDestroy(); }

    @Override
    public void onInterrupt() { }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent e) {
        if (target != null) { h.removeCallbacks(tick); h.postDelayed(tick, 150); }
    }

    void begin(String tz) {
        mode = "TZ";
        target = tz;
        step = 0;
        startedAt = lastProgress = SystemClock.uptimeMillis();
        lastClick = 0;
        searched = false;
        h.removeCallbacks(tick);
        h.postDelayed(tick, 350);
    }

    private void process() {
        if (target == null) return;
        long now = SystemClock.uptimeMillis();
        if (now - startedAt > 60000) { fail(); return; }
        if (now - lastProgress > 15000) { fail(); return; }
        AccessibilityNodeInfo root = getRootInActiveWindow();
        if (root != null && now - lastClick > 350) {
            List<AccessibilityNodeInfo> all = new ArrayList<>();
            if ("SIM".equals(mode)) {
                collectAllWindows(all);
                if (all.isEmpty()) walk(root, all, 0);
                doSim(all);
            } else {
                walk(root, all, 0);
                doStep(all);
            }
        }
        h.removeCallbacks(tick);
        if (target != null) h.postDelayed(tick, 300);
    }

    // ---------------- CMCC SIM on/off ----------------
    static final String[] SIM_NAMES = {"cmcc", "china mobile", "中国移动", "中國移動"};  // matched exactly
    static final String[] SIM_NAV = {"sims", "sim cards", "sim 卡", "sim卡",
            "sims & mobile network", "mobile network", "移动网络", "行動網路"};
    static final String[] CONFIRM = {"turn off", "yes", "ok", "confirm", "disable", "turn on",
            "关闭", "關閉", "确定", "確定", "是", "停用", "启用", "啟用", "确认", "確認"};

    /** Toggles the CMCC SIM switch on the SIMs page. */
    void beginSim() {
        mode = "SIM";
        target = "SIM";
        simStep = 0;
        simIdle = 0;
        simBacks = 0;
        startedAt = lastProgress = SystemClock.uptimeMillis();
        lastClick = 0;
        h.removeCallbacks(tick);
        h.postDelayed(tick, 350);
    }

    private void collectAllWindows(List<AccessibilityNodeInfo> out) {
        try {
            List<android.view.accessibility.AccessibilityWindowInfo> ws = getWindows();
            if (ws == null) return;
            for (android.view.accessibility.AccessibilityWindowInfo w : ws) {
                AccessibilityNodeInfo r = w.getRoot();
                if (r != null) walk(r, out, 0);
            }
        } catch (Exception ignored) { }
    }

    /**
     * The on/off switch in the same row as the CMCC name. Only accepted when the name matches exactly
     * and the smallest enclosing group holds exactly one switch, so no other switch (airplane mode,
     * the other SIM, ...) can be picked by mistake.
     */
    private AccessibilityNodeInfo findSimSwitch(List<AccessibilityNodeInfo> all) {
        for (AccessibilityNodeInfo n : all) {
            if (n.isEditable()) continue;
            String t = text(n);
            boolean hit = false;
            for (String w : SIM_NAMES) if (t.equals(w)) { hit = true; break; }
            if (!hit) continue;
            AccessibilityNodeInfo p = n;
            for (int i = 0; i < 5 && p != null; i++) {
                List<AccessibilityNodeInfo> sub = new ArrayList<>();
                walk(p, sub, 0);
                List<AccessibilityNodeInfo> sw = new ArrayList<>();
                for (AccessibilityNodeInfo x : sub) if (x.isCheckable()) sw.add(x);
                if (sw.size() == 1) return sw.get(0);
                if (sw.size() > 1) break;       // group is too big: this match is not a single row
                p = p.getParent();
            }
        }
        return null;
    }

    private void doSim(List<AccessibilityNodeInfo> all) {
        long now = SystemClock.uptimeMillis();
        AccessibilityNodeInfo sw = findSimSwitch(all);
        if (simStep == 0) {
            if (sw != null) {
                simInitial = sw.isChecked();
                click(sw);
                simStep = 1;
                simClickAt = now;
                return;
            }
            if (find(all, new String[]{"use this sim", "sim identification"}, true) != null) {
                // landed on a single SIM's detail page: go back to the list
                performGlobalAction(GLOBAL_ACTION_BACK);
                lastClick = SystemClock.uptimeMillis();
                return;
            }
            for (String w : SIM_NAV) {
                AccessibilityNodeInfo nav = findClickable(all, new String[]{w}, true);
                if (nav != null) { click(nav); simIdle = 0; return; }
            }
            // Not on a page we recognise: back out a few times and look again
            if (++simIdle > 5 && simBacks < 3) {
                simIdle = 0;
                simBacks++;
                performGlobalAction(GLOBAL_ACTION_BACK);
                lastClick = lastProgress = SystemClock.uptimeMillis();
            }
            return;
        }
        AccessibilityNodeInfo ok = findClickable(all, CONFIRM, true);   // "Turn off" / "Turn on" dialog
        if (ok != null) { click(ok); return; }
        if (sw == null) return;
        if (sw.isChecked() != simInitial) {
            final boolean on = sw.isChecked();
            target = null;
            h.postDelayed(() -> showOverlay("✅ 已完成", "CMCC SIM 現在：" + (on ? "已開啟" : "已關閉")), 1200);
            return;
        }
        if (now - simClickAt > 10000) {
            target = null;
            showOverlay("⚠️ 沒有看到變化", "CMCC 的開關沒有改變，可能被系統拒絕，請手動檢查。");
        }
    }

    private void doStep(List<AccessibilityNodeInfo> all) {
        boolean toH = HONOLULU.equals(target);
        if (step == 0) {
            if (find(all, REGION_ROW, true) != null) { step = 1; progress(); return; }
            AccessibilityNodeInfo row = findClickable(all, TZ_ROW, true);
            if (row != null) { click(row); step = 1; }
            return;
        }
        if (step == 1) {
            if (isRegionList(all)) { step = 2; progress(); return; }
            AccessibilityNodeInfo auto = findAuto(all);
            if (auto != null && isChecked(auto)) { click(clickable(auto)); return; }
            AccessibilityNodeInfo region = findClickable(all, REGION_ROW, true);
            if (region != null) { click(region); step = 2; return; }
            AccessibilityNodeInfo row = findClickable(all, TZ_ROW, true);
            if (row != null) click(row);
            return;
        }
        if (step == 2) {
            String[] words = toH ? REGION_US : REGION_AU;
            if (!searched) {
                for (AccessibilityNodeInfo e : all) {
                    if (e.isEditable()) {
                        android.os.Bundle args = new android.os.Bundle();
                        args.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE,
                                toH ? "United States" : "Australia");
                        e.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, args);
                        searched = true;
                        lastClick = lastProgress = SystemClock.uptimeMillis();
                        return;
                    }
                }
            }
            AccessibilityNodeInfo n = findClickable(all, words, true);
            if (n == null) n = findClickable(all, words, false);
            if (n != null) { click(n); step = 3; return; }
            scroll(all);
            return;
        }
        if (step == 3) {
            for (AccessibilityNodeInfo e : all) {
                if (e.isEditable() && !text(e).isEmpty()) {
                    String t = text(e);
                    for (String w : REGION_US) if (t.equals(w)) { step = 2; return; }
                    for (String w : REGION_AU) if (t.equals(w)) { step = 2; return; }
                }
            }
            String[] words = toH ? TARGET_H : TARGET_S;
            AccessibilityNodeInfo n = findClickablePriority(all, words);
            if (n != null) { click(n); finish(); return; }
            AccessibilityNodeInfo row = findClickable(all, TZ_ROW, true);
            if (row != null) { click(row); return; }
            scroll(all);
        }
    }

    private static final String[] EXCLUDE = {"adak", "阿達克", "阿达克"};

    private boolean hasExcluded(String t) {
        for (String x : EXCLUDE) if (t.contains(x)) return true;
        return false;
    }

    /** Tries the words in order (best match first) and skips Adak / Hawaii-Aleutian rows. */
    private AccessibilityNodeInfo findClickablePriority(List<AccessibilityNodeInfo> all, String[] words) {
        for (String w : words) {
            for (AccessibilityNodeInfo n : all) {
                if (n.isEditable()) continue;
                String t = text(n);
                if (t.isEmpty() || !t.contains(w) || hasExcluded(t)) continue;
                AccessibilityNodeInfo c = clickable(n);
                if (c == null || !c.isEnabled() || c.isEditable()) continue;
                List<AccessibilityNodeInfo> sub = new ArrayList<>();
                walk(c, sub, 0);
                boolean bad = false;
                for (AccessibilityNodeInfo x : sub) {
                    if (hasExcluded(text(x))) { bad = true; break; }
                }
                if (!bad) return c;
            }
        }
        return null;
    }

    private boolean isRegionList(List<AccessibilityNodeInfo> all) {
        if (find(all, new String[]{"search region", "搜尋地區", "搜索地区", "搜尋區域", "搜索区域"}, false) != null) return true;
        return find(all, new String[]{"afghanistan", "albania", "阿富汗", "阿爾巴尼亞", "阿尔巴尼亚"}, true) != null;
    }

    private void finish() {
        final String tgt = target;
        target = null;
        h.postDelayed(() -> showResult(tgt), 700);
    }

    private void showResult(String tgt) {
        java.util.TimeZone.setDefault(null);
        java.util.TimeZone cur = java.util.TimeZone.getDefault();
        boolean ok = cur.getID().equals(tgt)
                || cur.hasSameRules(java.util.TimeZone.getTimeZone(tgt));
        String name = HONOLULU.equals(tgt) ? "🌺 Honolulu" : "🇦🇺 Sydney";
        String time = new java.text.SimpleDateFormat("M月d日 HH:mm", java.util.Locale.getDefault())
                .format(new java.util.Date());
        if (ok) {
            showOverlay("✅ 已經調好", "目前時區：" + name + "\n目前時間：" + time);
        } else {
            showOverlay("⚠️ 看起來沒有切換成功",
                    "目前系統時區：" + cur.getID() + "\n想要的時區：" + name + "\n請再點一次 widget 試試。");
        }
    }

    private android.view.View overlay;

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }

    private void removeOverlay() {
        if (overlay != null) {
            try {
                ((android.view.WindowManager) getSystemService(WINDOW_SERVICE)).removeView(overlay);
            } catch (Exception ignored) { }
            overlay = null;
        }
    }

    private void showOverlay(String title, String msg) {
        removeOverlay();
        android.widget.LinearLayout box = new android.widget.LinearLayout(this);
        box.setOrientation(android.widget.LinearLayout.VERTICAL);
        box.setPadding(dp(24), dp(24), dp(24), dp(16));
        android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable();
        bg.setColor(0xFFFFFFFF);
        bg.setCornerRadius(dp(24));
        box.setBackground(bg);
        android.widget.TextView t = new android.widget.TextView(this);
        t.setText(title);
        t.setTextSize(20);
        t.setTextColor(0xFF111111);
        android.widget.TextView m = new android.widget.TextView(this);
        m.setText(msg);
        m.setTextSize(16);
        m.setTextColor(0xFF333333);
        m.setPadding(0, dp(12), 0, dp(16));
        android.widget.Button b = new android.widget.Button(this);
        b.setText("好");
        b.setOnClickListener(v -> {
            removeOverlay();
            performGlobalAction(GLOBAL_ACTION_HOME);
            if (autoMode) {
                autoMode = false;
                h.postDelayed(this::disableSelf, 400);
            }
        });
        box.addView(t);
        box.addView(m);
        box.addView(b);
        android.view.WindowManager.LayoutParams lp = new android.view.WindowManager.LayoutParams(
                dp(300), android.view.WindowManager.LayoutParams.WRAP_CONTENT,
                android.view.WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                android.view.WindowManager.LayoutParams.FLAG_DIM_BEHIND,
                android.graphics.PixelFormat.TRANSLUCENT);
        lp.dimAmount = 0.5f;
        lp.gravity = android.view.Gravity.CENTER;
        try {
            ((android.view.WindowManager) getSystemService(WINDOW_SERVICE)).addView(box, lp);
            overlay = box;
        } catch (Exception e) {
            toast(title + " " + msg);
        }
    }

    private void fail() {
        List<AccessibilityNodeInfo> all = new ArrayList<>();
        AccessibilityNodeInfo root = getRootInActiveWindow();
        walk(root, all, 0);
        StringBuilder sb = new StringBuilder();
        int c = 0;
        for (AccessibilityNodeInfo n : all) {
            String t = text(n);
            if (!t.isEmpty() && c < 14) { sb.append(t).append(" | "); c++; }
        }
        target = null;
        showOverlay("⚠️ 切換失敗（卡在步驟 " + step + "）", "畫面文字：" + sb);
    }

    private void progress() { lastProgress = SystemClock.uptimeMillis(); }

    private void click(AccessibilityNodeInfo n) {
        if (n == null) return;
        AccessibilityNodeInfo p = n;
        for (int i = 0; i < 6 && p != null; i++) {
            if (p.performAction(AccessibilityNodeInfo.ACTION_CLICK)) break;
            p = p.getParent();
        }
        lastClick = lastProgress = SystemClock.uptimeMillis();
    }

    private void scroll(List<AccessibilityNodeInfo> all) {
        for (AccessibilityNodeInfo n : all) {
            if (n.isScrollable()) {
                n.performAction(AccessibilityNodeInfo.ACTION_SCROLL_FORWARD);
                lastClick = SystemClock.uptimeMillis();
                return;
            }
        }
    }

    private void toast(String msg) {
        if (msg.isEmpty()) return;
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
    }

    private void walk(AccessibilityNodeInfo n, List<AccessibilityNodeInfo> out, int d) {
        if (n == null || d > 30) return;
        out.add(n);
        for (int i = 0; i < n.getChildCount(); i++) walk(n.getChild(i), out, d + 1);
    }

    private static String text(AccessibilityNodeInfo n) {
        CharSequence c = n.getText();
        if ((c == null || c.length() == 0) && android.os.Build.VERSION.SDK_INT >= 26) c = n.getHintText();
        if (c == null || c.length() == 0) c = n.getContentDescription();
        return c == null ? "" : c.toString().trim().toLowerCase();
    }

    private static AccessibilityNodeInfo find(List<AccessibilityNodeInfo> all, String[] words, boolean exact) {
        for (AccessibilityNodeInfo n : all) {
            String t = text(n);
            if (t.isEmpty()) continue;
            for (String w : words) {
                if (exact ? t.equals(w) : t.contains(w)) return n;
            }
        }
        return null;
    }

    /** First node matching the words that actually has a clickable ancestor (skips section headers). */
    private static AccessibilityNodeInfo findClickable(List<AccessibilityNodeInfo> all, String[] words, boolean exact) {
        AccessibilityNodeInfo fallback = null;
        for (AccessibilityNodeInfo n : all) {
            if (n.isEditable()) continue;               // never match the search box itself
            String t = text(n);
            if (t.isEmpty()) continue;
            for (String w : words) {
                if (exact ? t.equals(w) : t.contains(w)) {
                    AccessibilityNodeInfo c = clickable(n);
                    if (c != null && c.isEnabled() && !c.isEditable()) return c;
                    if (fallback == null) fallback = n;
                    break;
                }
            }
        }
        return fallback;
    }

    private static AccessibilityNodeInfo clickable(AccessibilityNodeInfo n) {
        AccessibilityNodeInfo p = n;
        for (int i = 0; i < 6 && p != null; i++) {
            if (p.isClickable()) return p;
            p = p.getParent();
        }
        return null;
    }

    private static boolean isAutoText(String t) {
        boolean tz = t.contains("time zone") || t.contains("時區") || t.contains("时区");
        boolean au = t.contains("automatic") || t.contains("location") || t.contains("network")
                || t.contains("自動") || t.contains("自动") || t.contains("位置")
                || t.contains("網路") || t.contains("网络");
        return (tz && au) || t.equals("set automatically") || t.equals("自動設定") || t.equals("自动设置");
    }

    private AccessibilityNodeInfo findAuto(List<AccessibilityNodeInfo> all) {
        for (AccessibilityNodeInfo n : all) {
            String t = text(n);
            if (!t.isEmpty() && isAutoText(t) && clickable(n) != null) return n;
        }
        return null;
    }

    private boolean isChecked(AccessibilityNodeInfo node) {
        AccessibilityNodeInfo row = clickable(node);
        if (row == null) return false;
        List<AccessibilityNodeInfo> sub = new ArrayList<>();
        walk(row, sub, 0);
        AccessibilityNodeInfo up = row.getParent();
        if (up != null) walk(up, sub, 0);
        for (AccessibilityNodeInfo n : sub) {
            if (n.isCheckable()) return n.isChecked();
        }
        return false;
    }
}
