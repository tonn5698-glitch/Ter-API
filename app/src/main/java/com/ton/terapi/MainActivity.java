package com.ton.terapi;
import android.app.Activity;
import android.content.*;
import android.os.*;
import android.widget.*;

public class MainActivity extends Activity {
    static String token(Context c) {
        SharedPreferences p = c.getSharedPreferences("api", 0);
        String t = p.getString("token", null);
        if (t == null) p.edit().putString("token", t = java.util.UUID.randomUUID().toString().replace("-", "")).apply();
        return t;
    }
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (Build.VERSION.SDK_INT >= 33) requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 1);
        startForegroundService(new Intent(this, ApiService.class));
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(40, 120, 40, 40);
        TextView v = new TextView(this);
        v.setText("Ter:API 127.0.0.1:8765\n\nToken: " + token(this));
        v.setTextIsSelectable(true);
        Button copy = new Button(this);
        copy.setText("Copy lệnh lưu token");
        copy.setOnClickListener(x -> getSystemService(ClipboardManager.class).setPrimaryClip(
            ClipData.newPlainText("token", "echo " + token(this) + " > ~/.terapi_token")));
        l.addView(v); l.addView(copy);
        setContentView(l);
    }
}
