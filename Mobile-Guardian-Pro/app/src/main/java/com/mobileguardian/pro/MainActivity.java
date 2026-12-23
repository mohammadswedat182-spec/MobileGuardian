package com.mobileguardian.pro;

import android.app.Activity;
import android.os.Bundle;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.ApplicationInfo;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
    private LinearLayout root;
    private TextView status;
    private final String[] watched = {
        "android.permission.CAMERA",
        "android.permission.RECORD_AUDIO",
        "android.permission.ACCESS_FINE_LOCATION",
        "android.permission.READ_CONTACTS",
        "android.permission.READ_SMS",
        "android.permission.READ_CALL_LOG",
        "android.permission.READ_PHONE_STATE",
        "android.permission.REQUEST_INSTALL_PACKAGES",
        "android.permission.SYSTEM_ALERT_WINDOW"
    };

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(10, 22, 42));
        getWindow().setNavigationBarColor(Color.rgb(10, 22, 42));
        buildHome();
    }

    private void buildHome() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(28, 34, 28, 24);
        root.setBackgroundColor(Color.rgb(7, 17, 34));

        TextView title = new TextView(this);
        title.setText("🛡  Mobile Guardian Pro");
        title.setTextColor(Color.WHITE);
        title.setTextSize(25);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        TextView sub = new TextView(this);
        sub.setText("مركز أمان الهاتف");
        sub.setTextColor(Color.LTGRAY);
        sub.setTextSize(16);
        sub.setGravity(Gravity.CENTER);
        sub.setPadding(0, 10, 0, 24);
        root.addView(sub);

        status = new TextView(this);
        status.setText("جاهز لفحص التطبيقات والصلاحيات");
        status.setTextColor(Color.rgb(120, 220, 180));
        status.setTextSize(16);
        status.setPadding(0, 12, 0, 20);
        root.addView(status);

        Button scan = new Button(this);
        scan.setText("ابدأ فحص التطبيقات");
        scan.setOnClickListener(v -> scanApps());
        root.addView(scan);

        Button settings = new Button(this);
        settings.setText("فتح إعدادات أمان Android");
        settings.setOnClickListener(v -> {
            try { startActivity(new android.content.Intent(android.provider.Settings.ACTION_SECURITY_SETTINGS)); }
            catch (Exception e) { status.setText("تعذر فتح الإعدادات"); }
        });
        root.addView(settings);

        TextView note = new TextView(this);
        note.setText("\nملاحظة: هذا الإصدار يفحص التطبيقات المثبتة والصلاحيات المعلنة فقط. لا يستطيع ضمان اكتشاف كل الاختراقات أو إزالة البرمجيات الضارة تلقائيًا.");
        note.setTextColor(Color.LTGRAY);
        note.setTextSize(13);
        root.addView(note);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(root);
        setContentView(scroll);
    }

    private void scanApps() {
        status.setText("جارٍ فحص التطبيقات...");
        root.removeViews(4, Math.max(0, root.getChildCount() - 4));
        PackageManager pm = getPackageManager();
        List<PackageInfo> apps = pm.getInstalledPackages(PackageManager.GET_PERMISSIONS);
        int reviewed = 0, flagged = 0;

        TextView summary = new TextView(this);
        summary.setTextColor(Color.WHITE);
        summary.setTextSize(16);
        summary.setPadding(0, 16, 0, 12);
        root.addView(summary);

        for (PackageInfo p : apps) {
            if (p.applicationInfo == null) continue;
            boolean system = (p.applicationInfo.flags & ApplicationInfo.FLAG_SYSTEM) != 0;
            String label;
            try { label = pm.getApplicationLabel(p.applicationInfo).toString(); }
            catch (Exception e) { label = p.packageName; }

            ArrayList<String> found = new ArrayList<>();
            if (p.requestedPermissions != null) {
                for (String permission : p.requestedPermissions) {
                    if (Arrays.asList(watched).contains(permission)) found.add(permission.substring(permission.lastIndexOf('.') + 1));
                }
            }
            if (!system) reviewed++;
            if (!found.isEmpty() && !system) flagged++;

            if (!system && !found.isEmpty()) {
                TextView item = new TextView(this);
                item.setText("• " + label + "\n  صلاحيات تستحق المراجعة: " + android.text.TextUtils.join("، ", found));
                item.setTextColor(Color.rgb(255, 210, 130));
                item.setTextSize(14);
                item.setPadding(0, 10, 0, 10);
                root.addView(item);
            }
        }
        summary.setText("اكتمل الفحص الأولي\nالتطبيقات غير التابعة للنظام: " + reviewed +
                "\nتطبيقات لديها صلاحيات حساسة معلنة: " + flagged +
                "\n\nوجود صلاحية لا يعني أن التطبيق خبيث؛ راجع هل يحتاجها فعلًا.");
        status.setText("اكتمل الفحص الأولي");
    }
}
