package com.ton.terapi;
import android.app.Activity;
import android.os.Bundle;
import android.text.TextUtils;
import android.webkit.WebView;
import java.io.*;
import java.nio.file.Files;

public class ReportActivity extends Activity {
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        String md;
        try {
            md = new String(Files.readAllBytes(new File(getFilesDir(), getIntent().getStringExtra("file")).toPath()), "UTF-8");
        } catch (Exception e) { md = "Không đọc được báo cáo"; }
        WebView w = new WebView(this);
        w.loadDataWithBaseURL(null, html(md), "text/html", "UTF-8", null);
        setContentView(w);
    }

    private static String inline(String s) {
        return TextUtils.htmlEncode(s).replaceAll("`([^`]+)`", "<code>$1</code>")
            .replaceAll("\\*\\*(.+?)\\*\\*", "<b>$1</b>");
    }

    // Markdown tối giản: tiêu đề, bảng, danh sách, khối code
    static String html(String md) {
        StringBuilder h = new StringBuilder("<meta name='viewport' content='width=device-width'><style>"
            + "body{background:#121212;color:#eee;font:16px sans-serif;padding:12px}"
            + "table{border-collapse:collapse;display:block;overflow-x:auto}td,th{border:1px solid #555;padding:6px 10px}"
            + "th{background:#2a2a2a}pre{background:#222;padding:8px;overflow-x:auto}code{color:#8fd}</style>");
        boolean code = false, table = false, list = false;
        for (String line : md.split("\r?\n")) {
            String t = line.trim();
            if (t.startsWith("```")) { h.append(code ? "</pre>" : "<pre>"); code = !code; continue; }
            if (code) { h.append(TextUtils.htmlEncode(line)).append('\n'); continue; }
            boolean row = t.startsWith("|"), item = t.startsWith("- ") || t.startsWith("* ");
            if (table && !row) { h.append("</table>"); table = false; }
            if (list && !item) { h.append("</ul>"); list = false; }
            if (row) {
                if (table && t.matches("[|:\\- ]+")) continue;
                String tag = table ? "td" : "th";
                if (!table) { h.append("<table>"); table = true; }
                h.append("<tr>");
                for (String c : t.replaceAll("^\\||\\|$", "").split("\\|"))
                    h.append('<').append(tag).append('>').append(inline(c.trim())).append("</").append(tag).append('>');
                h.append("</tr>");
            } else if (item) {
                if (!list) { h.append("<ul>"); list = true; }
                h.append("<li>").append(inline(t.substring(2))).append("</li>");
            } else if (t.matches("#{1,6} .*")) {
                int n = t.indexOf(' ');
                h.append("<h" + n + ">").append(inline(t.substring(n + 1))).append("</h" + n + ">");
            } else if (!t.isEmpty()) h.append("<p>").append(inline(t)).append("</p>");
        }
        return h.toString();
    }
}
