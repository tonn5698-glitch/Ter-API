package com.ton.terapi;
import android.app.*;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.IBinder;
import android.text.*;
import android.text.style.*;
import java.io.*;
import java.net.*;
import org.json.JSONObject;

public class ApiService extends Service {
    private ServerSocket server;
    private int nextId = (int) (System.currentTimeMillis() % 100000) + 10;

    @Override public IBinder onBind(Intent i) { return null; }

    @Override public void onCreate() {
        NotificationManager nm = getSystemService(NotificationManager.class);
        nm.createNotificationChannel(new NotificationChannel("srv", "Server", NotificationManager.IMPORTANCE_MIN));
        // IMPORTANCE_HIGH: thông báo nổi trên màn hình
        nm.createNotificationChannel(new NotificationChannel("api", "Thông báo API", NotificationManager.IMPORTANCE_HIGH));
        startForeground(1, new Notification.Builder(this, "srv")
            .setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle("Ter:API đang chạy").build());
        new Thread(this::serve).start();
    }

    @Override public void onDestroy() {
        try { if (server != null) server.close(); } catch (IOException ignored) {}
    }

    private void serve() {
        try {
            server = new ServerSocket(8765, 16, InetAddress.getByName("127.0.0.1"));
            while (!server.isClosed()) {
                try (Socket s = server.accept()) { handle(s); }
                catch (Exception e) { android.util.Log.w("TerAPI", e); }
            }
        } catch (IOException e) { android.util.Log.e("TerAPI", "server", e); }
    }

    private static String line(InputStream in) throws IOException {
        StringBuilder b = new StringBuilder();
        for (int c; (c = in.read()) != -1 && c != '\n'; ) {
            if (b.length() > 4096) throw new IOException("header too long");
            if (c != '\r') b.append((char) c);
        }
        return b.toString();
    }

    private void handle(Socket s) throws Exception {
        s.setSoTimeout(3000);
        DataInputStream in = new DataInputStream(new BufferedInputStream(s.getInputStream()));
        boolean post = line(in).startsWith("POST /notify ");
        int len = 0; String tok = "";
        for (String h; !(h = line(in)).isEmpty(); ) {
            String[] kv = h.split(":", 2);
            if (kv.length < 2) continue;
            if (kv[0].equalsIgnoreCase("Content-Length")) len = Integer.parseInt(kv[1].trim());
            if (kv[0].equalsIgnoreCase("X-Token")) tok = kv[1].trim();
        }
        String status = "200 OK";
        if (!tok.equals(MainActivity.token(this))) status = "401 Unauthorized";
        else if (!post || len <= 0 || len > 1048576) status = "400 Bad Request";
        else {
            byte[] body = new byte[len];
            in.readFully(body);
            try { show(new JSONObject(new String(body, "UTF-8"))); }
            catch (Exception e) { status = "400 Bad Request"; }
        }
        s.getOutputStream().write(("HTTP/1.1 " + status + "\r\nContent-Length: 0\r\nConnection: close\r\n\r\n").getBytes());
    }

    private void show(JSONObject j) throws Exception {
        String title = j.optString("title", "Ter:API"), content = j.optString("content", ""), hl = j.optString("highlight", "");
        int color = Color.parseColor(j.optString("color", "#00C853"));
        SpannableString text = new SpannableString(content);
        int at = hl.isEmpty() ? -1 : content.indexOf(hl);
        if (at >= 0) {
            text.setSpan(new StyleSpan(Typeface.BOLD), at, at + hl.length(), 0);
            text.setSpan(new ForegroundColorSpan(color), at, at + hl.length(), 0);
        }
        int id = j.has("id") ? j.getInt("id") : nextId++;
        Notification.Builder n = new Notification.Builder(this, "api")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title).setContentText(text)
            .setStyle(new Notification.BigTextStyle().bigText(text))
            .setColor(color).setAutoCancel(true);
        String report = j.optString("report", "");
        if (!report.isEmpty()) {
            String file = "report_" + System.currentTimeMillis() + "_" + id + ".md";
            try (FileOutputStream out = openFileOutput(file, MODE_PRIVATE)) { out.write(report.getBytes("UTF-8")); }
            n.setContentIntent(PendingIntent.getActivity(this, id,
                new Intent(this, ReportActivity.class).putExtra("file", file),
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT));
            n.setSubText("Nhấn để xem");
        }
        getSystemService(NotificationManager.class).notify(id, n.build());
    }
}
