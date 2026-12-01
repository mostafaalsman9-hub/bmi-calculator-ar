package com.mostafa.bmi;

import android.app.Activity;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.*;
import java.util.Locale;

public class MainActivity extends Activity {
    final boolean ar = Locale.getDefault().getLanguage().equals("ar");
    boolean metric = true;
    EditText w, h;
    TextView out;
    Button unit;

    String t(String en, String a) { return ar ? a : en; }
    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density + 0.5f); }

    EditText field(LinearLayout root) {
        EditText e = new EditText(this);
        e.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        root.addView(e, new LinearLayout.LayoutParams(-1, -2));
        return e;
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setTitle(t("BMI Calculator", "حاسبة كتلة الجسم"));
        ScrollView sv = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(16), dp(16), dp(16));
        sv.addView(root);
        unit = new Button(this);
        unit.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { metric = !metric; refresh(); } });
        root.addView(unit, new LinearLayout.LayoutParams(-1, -2));
        w = field(root);
        h = field(root);
        Button go = new Button(this);
        go.setText(t("Calculate", "احسب"));
        go.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { calc(); } });
        root.addView(go, new LinearLayout.LayoutParams(-1, -2));
        out = new TextView(this);
        out.setTextSize(18);
        out.setPadding(0, dp(16), 0, dp(16));
        root.addView(out, new LinearLayout.LayoutParams(-1, -2));
        TextView note = new TextView(this);
        note.setText(t("General information only. BMI is a rough screening number, not a diagnosis or medical advice. It does not suit children, athletes or pregnant women. Ask a doctor about your health.",
            "معلومة عامة بس. المؤشر رقم تقريبي للفرز مش تشخيص ولا نصيحة طبية، وما بيناسبش الأطفال والرياضيين والحوامل. اسأل دكتور عن حالتك."));
        root.addView(note, new LinearLayout.LayoutParams(-1, -2));
        setContentView(sv);
        refresh();
    }

    void refresh() {
        unit.setText(metric ? t("Units: kg / cm (tap to switch)", "الوحدات: كجم / سم (اضغط للتبديل)") : t("Units: lb / in (tap to switch)", "الوحدات: رطل / بوصة (اضغط للتبديل)"));
        w.setHint(metric ? t("Weight (kg)", "الوزن (كجم)") : t("Weight (lb)", "الوزن (رطل)"));
        h.setHint(metric ? t("Height (cm)", "الطول (سم)") : t("Height (in)", "الطول (بوصة)"));
        out.setText("");
    }

    String f1(double v) { return String.format(Locale.US, "%.1f", v); }

    void calc() {
        double wt, ht;
        try {
            wt = Double.parseDouble(w.getText().toString().trim());
            ht = Double.parseDouble(h.getText().toString().trim());
        } catch (Exception e) {
            out.setText(t("Enter valid numbers.", "اكتب أرقام صحيحة."));
            return;
        }
        if (wt <= 0 || ht <= 0) {
            out.setText(t("Values must be above zero.", "القيم لازم تكون أكبر من صفر."));
            return;
        }
        double kg = metric ? wt : wt * 0.45359237;
        double m = metric ? ht / 100.0 : ht * 0.0254;
        if (m < 0.5 || m > 2.6 || kg < 10 || kg > 500) {
            out.setText(t("These values look unrealistic. Check the units.", "القيم دي مش منطقية. راجع الوحدات."));
            return;
        }
        double bmi = kg / (m * m);
        String cat;
        if (bmi < 18.5) cat = t("Underweight", "نقص في الوزن");
        else if (bmi < 25) cat = t("Normal range", "الوزن في النطاق الطبيعي");
        else if (bmi < 30) cat = t("Overweight", "زيادة في الوزن");
        else cat = t("Obesity range", "نطاق السمنة");
        double lo = 18.5 * m * m, hi = 24.9 * m * m;
        String unitName = metric ? t("kg", "كجم") : t("lb", "رطل");
        double k = metric ? 1 : 1 / 0.45359237;
        out.setText("BMI: " + f1(bmi) + "\n" + cat + "\n\n" + t("Weight range for BMI 18.5 to 24.9: ", "نطاق الوزن لمؤشر من 18.5 لـ 24.9: ") + f1(lo * k) + " - " + f1(hi * k) + " " + unitName);
    }
}
