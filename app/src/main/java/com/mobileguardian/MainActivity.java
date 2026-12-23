package com.mobileguardian;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Button;

public class MainActivity extends Activity {
    private TextView status;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER_HORIZONTAL);
        layout.setPadding(32, 56, 32, 32);
        layout.setBackgroundColor(Color.rgb(12, 20, 38));

        TextView title = new TextView(this);
        title.setText("🛡️ MOBILE GUARDIAN");
        title.setTextColor(Color.WHITE);
        title.setTextSize(26);
        title.setGravity(Gravity.CENTER);
        layout.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("مركز أمان هاتفك");
        subtitle.setTextColor(Color.LTGRAY);
        subtitle.setTextSize(18);
        subtitle.setPadding(0, 20, 0, 36);
        layout.addView(subtitle);

        Button scan = new Button(this);
        scan.setText("فحص معلومات الجهاز");
        layout.addView(scan);

        status = new TextView(this);
        status.setText("التطبيق جاهز. لم يبدأ أي فحص أمني بعد.");
        status.setTextColor(Color.WHITE);
        status.setTextSize(16);
        status.setPadding(0, 28, 0, 0);
        layout.addView(status);

        TextView note = new TextView(this);
        note.setText("الإصدار الأولي: واجهة تجريبية فقط، ولا يحظر الاتصالات أو يفحص التطبيقات حالياً.");
        note.setTextColor(Color.rgb(255, 210, 120));
        note.setTextSize(14);
        note.setPadding(0, 24, 0, 0);
        layout.addView(note);

        scan.setOnClickListener(v ->
            status.setText("لم يتم تنفيذ فحص أمني فعلي في هذا الإصدار التجريبي.")
        );

        setContentView(layout);
    }
}
