package com.apksahl.ratib;

import android.app.Activity;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.apksahl.uikit.Ui;

/** حاسبة الراتب — APKSahl. تجمع الأساسي والبدلات، تطرح الاستقطاعات بالنسبة أو بمبلغ ثابت، وتظهر صافي الراتب. */
public class MainActivity extends Activity {
    private Ui u;
    private EditText basic, allow, pct, fixed;
    private LinearLayout out, res;
    private TextView big, sub, hint;
    private final TextView[] vals = new TextView[6];
    private final String[] keys = {"الراتب الأساسي", "إجمالي البدلات", "إجمالي الراتب (الإجمالي)", "استقطاع النسبة", "استقطاع ثابت", "نسبة الاستقطاع من الإجمالي"};

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        u = new Ui(this);
        int c1 = 0xFF1B5E7B, c2 = 0xFF3FA7C9;
        u.statusBar(c1);
        LinearLayout root = u.col();
        root.setBackgroundColor(u.bg);
        root.addView(u.hero("أدوات APK سهل", "حاسبة الراتب", "احسب إجمالي راتبك من الأساسي والبدلات، ثم اطرح الاستقطاعات بالنسبة المئوية أو بمبلغ ثابت لتعرف الصافي.", c1, c2));

        LinearLayout body = u.body();
        LinearLayout card = u.card();
        card.addView(u.tv("بيانات الراتب", 16, u.ink, true));
        card.addView(u.tv("الراتب الأساسي", 13.5f, u.muted, false), u.match(12));
        basic = u.input("مثال: 8000", true);
        card.addView(basic, u.match(4));
        card.addView(u.tv("البدلات والتقويات (اختياري)", 13.5f, u.muted, false), u.match(10));
        allow = u.input("مثال: 1500", true);
        card.addView(allow, u.match(4));
        card.addView(u.tv("نسبة الاستقطاع % (اختياري)", 13.5f, u.muted, false), u.match(10));
        pct = u.input("مثال: 10", true);
        card.addView(pct, u.match(4));
        card.addView(u.tv("استقطاع مبلغ ثابت (اختياري)", 13.5f, u.muted, false), u.match(10));
        fixed = u.input("مثال: 300", true);
        card.addView(fixed, u.match(4));
        hint = u.tv("مثال: أساسي 8000 + بدلات 1500، استقطاع 10% ← الصافي 8550.", 12.5f, u.muted, false);
        card.addView(hint, u.match(8));
        TextView btn = u.button("احسب الراتب الصافي", c1, c2);
        card.addView(btn);
        body.addView(card);

        out = u.col();
        out.setBackground(u.rd(0xFF0E2733, 22));
        out.setPadding(u.dp(18), u.dp(18), u.dp(18), u.dp(18));
        out.setLayoutParams(u.match(14));
        out.setVisibility(View.GONE);
        out.addView(u.tv("صافي الراتب المستحق", 13, 0xFF9FD4E8, true));
        big = u.tv("", 30, 0xFFFFFFFF, true);
        out.addView(big, u.match(4));
        sub = u.tv("", 13.5f, 0xFFF3D08A, true);
        out.addView(sub, u.match(6));
        body.addView(out);

        res = u.card();
        res.addView(u.tv("تفصيل الراتب", 16, u.ink, true));
        res.addView(u.divider());
        for (int i = 0; i < keys.length; i++) {
            LinearLayout r = u.row();
            r.setPadding(0, u.dp(6), 0, u.dp(6));
            r.addView(u.tv(keys[i], 13.5f, u.muted, false), u.weight(1f));
            vals[i] = u.tv("—", 14, u.ink, true);
            vals[i].setGravity(Gravity.END);
            r.addView(vals[i]);
            res.addView(r);
        }
        res.setVisibility(View.GONE);
        body.addView(res);

        btn.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { calc(); } });
        root.addView(body);
        setContentView(u.scroll(root));
    }

    private double opt(EditText e) {
        String s = e.getText().toString().trim();
        if (s.length() == 0) return 0;
        return Ui.parse(s);
    }

    private void fail(String msg) {
        hint.setText(msg);
        hint.setTextColor(u.bad);
        out.setVisibility(View.GONE);
        res.setVisibility(View.GONE);
    }

    private void calc() {
        double base = Ui.parse(basic.getText().toString());
        if (Double.isNaN(base) || base <= 0 || base > 1e12) { fail("أدخل الراتب الأساسي بالأرقام (أكبر من صفر)."); return; }
        double al = opt(allow), pc = opt(pct), fx = opt(fixed);
        if (Double.isNaN(al) || al < 0 || al > 1e12) { fail("أدخل البدلات بالأرقام أو اتركها فارغة."); return; }
        if (Double.isNaN(pc) || pc < 0 || pc > 100) { fail("أدخل نسبة الاستقطاع بين 0 و100 أو اتركها فارغة."); return; }
        if (Double.isNaN(fx) || fx < 0 || fx > 1e12) { fail("أدخل مبلغ الاستقطاع الثابت بالأرقام أو اتركه فارغاً."); return; }
        double gross = base + al;
        double pctAmt = gross * pc / 100.0;
        double totalDed = pctAmt + fx;
        if (totalDed > gross) { fail("الاستقطاعات أكبر من إجمالي الراتب. راجع النسبة أو المبلغ الثابت."); return; }
        hint.setText("مثال: أساسي 8000 + بدلات 1500، استقطاع 10% ← الصافي 8550.");
        hint.setTextColor(u.muted);
        double net = gross - totalDed;
        big.setText(Ui.num(net, 2));
        sub.setText("إجمالي الراتب " + Ui.num(gross, 2) + " — إجمالي الاستقطاعات " + Ui.num(totalDed, 2));
        vals[0].setText(Ui.num(base, 2));
        vals[1].setText(Ui.num(al, 2));
        vals[2].setText(Ui.num(gross, 2));
        vals[3].setText(Ui.num(pctAmt, 2) + " (" + Ui.num(pc, 2) + "%)");
        vals[4].setText(Ui.num(fx, 2));
        double ratio = gross > 0 ? totalDed / gross * 100.0 : 0;
        vals[5].setText(Ui.num(ratio, 2) + "%");
        out.setVisibility(View.VISIBLE);
        res.setVisibility(View.VISIBLE);
    }
}
