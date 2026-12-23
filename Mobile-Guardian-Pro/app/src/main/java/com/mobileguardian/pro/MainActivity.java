package com.mobileguardian.pro;

import android.app.Activity;
import android.os.Bundle;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.ApplicationInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.wifi.WifiManager;
import android.text.format.Formatter;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
    private static final int BG = Color.rgb(6, 16, 34);
    private static final int PANEL = Color.rgb(15, 34, 62);
    private static final int BLUE = Color.rgb(0, 155, 255);
    private static final int GREEN = Color.rgb(0, 210, 115);
    private LinearLayout root, content;
    private TextView status;

    private final String[] watched = {
        "android.permission.CAMERA", "android.permission.RECORD_AUDIO",
        "android.permission.ACCESS_FINE_LOCATION", "android.permission.ACCESS_COARSE_LOCATION",
        "android.permission.READ_CONTACTS", "android.permission.READ_SMS",
        "android.permission.READ_CALL_LOG", "android.permission.READ_PHONE_STATE",
        "android.permission.REQUEST_INSTALL_PACKAGES", "android.permission.SYSTEM_ALERT_WINDOW"
    };

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        showHome();
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value); t.setTextSize(size); t.setTextColor(color);
        t.setGravity(Gravity.RIGHT);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        t.setPadding(0, 8, 0, 8);
        return t;
    }

    private void setup(String heading, String subtitle) {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(18, 22, 18, 24);
        root.setBackgroundColor(BG);
        LinearLayout brand = new LinearLayout(this);
        brand.setOrientation(LinearLayout.HORIZONTAL);
        brand.setGravity(Gravity.CENTER_VERTICAL);
        TextView shield = text("🛡", 30, GREEN, true);
        shield.setGravity(Gravity.CENTER);
        shield.setBackground(round(Color.rgb(12, 53, 75), 18));
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(58, 58);
        sp.setMargins(0, 0, 12, 0);
        brand.addView(shield, sp);
        LinearLayout brandWords = new LinearLayout(this);
        brandWords.setOrientation(LinearLayout.VERTICAL);
        brandWords.addView(text("MOBILE GUARDIAN", 17, Color.WHITE, true));
        brandWords.addView(text("PRO  •  حماية الهاتف", 12, GREEN, true));
        brand.addView(brandWords);
        root.addView(brand);
        TextView headingView = text(heading, 23, Color.WHITE, true);
        headingView.setPadding(0, 22, 0, 3);
        root.addView(headingView);
        root.addView(text(subtitle, 13, Color.LTGRAY, false));
        status = text("● النظام جاهز", 13, GREEN, true);
        status.setPadding(14, 10, 14, 10);
        status.setBackground(round(Color.rgb(10, 55, 53), 14));
        root.addView(status);
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        root.addView(content);
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.addView(root);
        setContentView(scroll);
    }

    private void card(String title, String description, Runnable action) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(18, 15, 18, 15);
        box.setBackground(round(PANEL, 18));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.setMargins(0, 8, 0, 8);
        box.setLayoutParams(lp);
        TextView titleView = text(title, 17, Color.WHITE, true);
        titleView.setPadding(0, 2, 0, 7);
        box.addView(titleView);
        box.addView(text(description, 13, Color.rgb(190, 207, 226), false));
        box.setOnClickListener(v -> action.run());
        content.addView(box);
    }

    private void actionButton(String label, Runnable action) {
        Button b = new Button(this);
        b.setText(label);
        b.setOnClickListener(v -> action.run());
        content.addView(b);
    }

    private void showHome() {
        setup("مركز الأمان", "لوحة تحكم واضحة لمراجعة أمان هاتفك");
        LinearLayout hero = new LinearLayout(this);
        hero.setOrientation(LinearLayout.VERTICAL);
        hero.setPadding(20, 20, 20, 20);
        hero.setBackground(round(Color.rgb(9, 57, 79), 22));
        hero.addView(text("هاتفك تحت المراجعة", 20, Color.WHITE, true));
        hero.addView(text("ابدأ بفحص التطبيقات والصلاحيات الحساسة لمعرفة ما تطلبه التطبيقات من هاتفك.", 14, Color.rgb(214, 235, 245), false));
        Button start = new Button(this);
        start.setText("ابدأ الفحص الآن  ←");
        start.setTextColor(Color.WHITE);
        start.setBackgroundTintList(android.content.res.ColorStateList.valueOf(BLUE));
        start.setOnClickListener(v -> scanApps());
        hero.addView(start);
        LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(-1, -2);
        hp.setMargins(0, 16, 0, 14);
        content.addView(hero, hp);
        content.addView(text("أدوات الحماية", 19, Color.WHITE, true));
        card("🔎  فحص التطبيقات والصلاحيات", "راجع صلاحيات الكاميرا والميكروفون والموقع والرسائل وجهات الاتصال.", () -> scanApps());
        card("📶  الشبكة والاتصال", "اعرف نوع اتصال الهاتف وعنوان IP المحلي وافتح إعدادات Wi‑Fi.", () -> showNetwork());
        card("🔵  أجهزة Bluetooth", "افتح إعدادات Bluetooth لمراجعة الأجهزة المقترنة وإدارتها.", () -> openSettings("bluetooth"));
        card("🔐  أمان Android", "انتقل إلى إعدادات الأمان الرسمية في هاتفك.", () -> openSecurity());
        card("📘  دليل الحماية", "اقرأ شرحًا عربيًا لما يستطيع التطبيق فحصه وحدود النظام.", () -> showAbout());
        TextView foot = text("مهم: ظهور صلاحية حساسة لا يعني أن التطبيق مخترق أو ضار. راجع سبب استخدامها قبل اتخاذ أي إجراء.", 12, Color.rgb(190,207,226), false);
        foot.setPadding(5, 18, 5, 12);
        content.addView(foot);
    }

    private android.graphics.drawable.GradientDrawable round(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius * getResources().getDisplayMetrics().density);
        d.setStroke(1, Color.rgb(35, 67, 96));
        return d;
    }

    private void scanApps() {
        setup("فحص التطبيقات والصلاحيات", "فحص أولي للأذونات المعلنة في التطبيقات المثبتة");
        status.setText("جارٍ فحص التطبيقات...");
        int reviewed = 0, flagged = 0;
        PackageManager pm = getPackageManager();
        List<PackageInfo> apps = pm.getInstalledPackages(PackageManager.GET_PERMISSIONS);
        ArrayList<String> results = new ArrayList<>();
        for (PackageInfo p : apps) {
            if (p.applicationInfo == null) continue;
            boolean system = (p.applicationInfo.flags & ApplicationInfo.FLAG_SYSTEM) != 0;
            if (system) continue;
            reviewed++;
            String label;
            try { label = pm.getApplicationLabel(p.applicationInfo).toString(); }
            catch (Exception e) { label = p.packageName; }
            ArrayList<String> found = new ArrayList<>();
            if (p.requestedPermissions != null) {
                for (String permission : p.requestedPermissions) {
                    if (Arrays.asList(watched).contains(permission)) found.add(permission.substring(permission.lastIndexOf('.') + 1));
                }
            }
            if (!found.isEmpty()) {
                flagged++;
                results.add("📱 " + label + "\nالصلاحيات المعلنة: " + android.text.TextUtils.join("، ", found));
            }
        }
        content.addView(text("نتيجة الفحص الأولي", 19, GREEN, true));
        content.addView(text("التطبيقات التي تمت مراجعتها: " + reviewed + "\nتطبيقات لديها صلاحيات حساسة معلنة: " + flagged, 15, Color.WHITE, true));
        content.addView(text("التطبيقات التالية تستحق مراجعة سبب حاجتها لهذه الصلاحيات. وجود الصلاحية وحده لا يعني أن التطبيق ضار.", 13, Color.LTGRAY, false));
        for (String item : results) {
            TextView row = text(item, 14, Color.rgb(255, 211, 135), false);
            row.setPadding(14, 12, 14, 12);
            row.setBackgroundColor(PANEL);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
            lp.setMargins(0, 6, 0, 6); row.setLayoutParams(lp);
            content.addView(row);
        }
        status.setText("اكتمل الفحص");
        actionButton("العودة للرئيسية", () -> showHome());
    }

    private void showNetwork() {
        setup("حالة الشبكة", "معلومات اتصال يتيحها نظام Android لهذا التطبيق");
        String type = "غير متصل";
        try {
            ConnectivityManager cm = (ConnectivityManager)getSystemService(Context.CONNECTIVITY_SERVICE);
            Network active = cm.getActiveNetwork();
            NetworkCapabilities caps = active == null ? null : cm.getNetworkCapabilities(active);
            if (caps != null) {
                if (caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) type = "متصل عبر Wi‑Fi";
                else if (caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) type = "متصل عبر بيانات الهاتف";
                else if (caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)) type = "متصل عبر Ethernet";
                else type = "متصل عبر نوع شبكة آخر";
            }
        } catch (Exception ignored) {}
        String ip = "غير متاح";
        try {
            WifiManager wm = (WifiManager)getApplicationContext().getSystemService(Context.WIFI_SERVICE);
            if (wm != null && wm.getConnectionInfo() != null) {
                int raw = wm.getConnectionInfo().getIpAddress();
                if (raw != 0) ip = Formatter.formatIpAddress(raw);
            }
        } catch (Exception ignored) {}
        content.addView(text("حالة الاتصال: " + type, 17, Color.WHITE, true));
        content.addView(text("عنوان IP المحلي: " + ip, 16, Color.WHITE, false));
        content.addView(text("ملاحظة مهمة: هذه معلومات اتصال الهاتف نفسه. لا يستطيع التطبيق رؤية كل الأجهزة المتصلة بالراوتر أو قطع الإنترنت عنها دون دعم الراوتر وصلاحيات إدارته.", 14, Color.rgb(255, 211, 135), false));
        actionButton("فتح إعدادات Wi‑Fi", () -> openSettings("wifi"));
        actionButton("العودة للرئيسية", () -> showHome());
    }

    private void openSettings(String which) {
        try {
            if ("wifi".equals(which)) startActivity(new Intent(android.provider.Settings.ACTION_WIFI_SETTINGS));
            else startActivity(new Intent(android.provider.Settings.ACTION_BLUETOOTH_SETTINGS));
        } catch (Exception e) { status.setText("تعذر فتح الإعدادات"); }
    }

    private void openSecurity() {
        try { startActivity(new Intent(android.provider.Settings.ACTION_SECURITY_SETTINGS)); }
        catch (Exception e) { status.setText("تعذر فتح إعدادات الأمان"); }
    }

    private void showAbout() {
        setup("حول الفحص والحماية", "معلومات مهمة حتى تكون النتائج مفهومة");
        content.addView(text("• يفحص التطبيق أسماء الصلاحيات التي تعلن عنها التطبيقات المثبتة.\n\n• لا يفحص الملفات الخاصة داخل التطبيقات ولا يضمن كشف كل البرمجيات الضارة.\n\n• لا يستطيع تطبيق عادي التحكم بأجهزة الراوتر أو مراقبة كل حركة الإنترنت.\n\n• راجع تحديثات Android، واستخدم قفل شاشة قويًا، وثبّت التطبيقات من مصادر موثوقة.", 15, Color.WHITE, false));
        actionButton("العودة للرئيسية", () -> showHome());
    }
}
