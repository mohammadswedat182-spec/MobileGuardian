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
        root.setPadding(22, 26, 22, 26);
        root.setBackgroundColor(BG);
        root.addView(text("🛡  Mobile Guardian Pro", 24, Color.WHITE, true));
        root.addView(text(heading, 21, Color.rgb(80, 190, 255), true));
        root.addView(text(subtitle, 14, Color.LTGRAY, false));
        status = text("● جاهز", 14, GREEN, true);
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
        box.setPadding(18, 14, 18, 14);
        box.setBackgroundColor(PANEL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.setMargins(0, 8, 0, 8);
        box.setLayoutParams(lp);
        box.addView(text(title, 18, Color.WHITE, true));
        box.addView(text(description, 13, Color.LTGRAY, false));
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
        setup("لوحة الحماية الرئيسية", "أدوات واضحة لمراجعة أمان هاتف Android");
        card("🔎 فحص التطبيقات والصلاحيات", "اعرف التطبيقات التي تطلب الكاميرا والميكروفون والموقع وغيرها.", () -> scanApps());
        card("📶 حالة اتصال Wi‑Fi والإنترنت", "اعرض نوع الاتصال وحالة الشبكة وعنوان IP المحلي المتاح.", () -> showNetwork());
        card("🔵 إعدادات Bluetooth", "افتح إعدادات Bluetooth لمراجعة الأجهزة المقترنة وإدارتها.", () -> openSettings("bluetooth"));
        card("🔐 إعدادات أمان الهاتف", "افتح صفحة أمان Android الرسمية على جهازك.", () -> openSecurity());
        card("ℹ️ حدود الحماية", "تعرّف ما يستطيع التطبيق فحصه وما لا تسمح به قيود Android.", () -> showAbout());
        TextView foot = text("تنبيه: لا يوجد تطبيق يستطيع ضمان منع جميع الاختراقات. هذا التطبيق يعرض معلومات متاحة للنظام ولا يتجسس على التطبيقات.", 12, Color.LTGRAY, false);
        foot.setPadding(4, 18, 4, 10);
        content.addView(foot);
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
