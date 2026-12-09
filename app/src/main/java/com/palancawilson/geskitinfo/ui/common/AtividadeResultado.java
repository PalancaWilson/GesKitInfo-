package com.palancawilson.geskitinfo.ui.common;
import com.palancawilson.geskitinfo.R;
import com.palancawilson.geskitinfo.ui.main.AtividadePrincipal;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.StyleSpan;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.palancawilson.geskitinfo.ui.base.AtividadeBase;

/**
 * Confirmação que resume o resultado de uma operação.
 */
public class AtividadeResultado extends AtividadeBase {

    public static final String EXTRA_TITLE = "title";
    public static final String EXTRA_MESSAGE = "message";
    public static final String EXTRA_HEADER = "header";
    public static final String EXTRA_LINES = "lines";
    public static final String EXTRA_ERROR = "error";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_resultado);

        String header = getIntent().getStringExtra(EXTRA_HEADER);
        vincularCabecalho(header != null ? header : "Resultado");

        boolean error = getIntent().getBooleanExtra(EXTRA_ERROR, false);
        TextView icon = findViewById(R.id.tvResultIcon);
        if (error) {
            icon.setText("✕");
            icon.setTextColor(getColor(R.color.gk_atrasada));
            icon.setBackgroundResource(R.drawable.bg_icon_circle);
        }

        TextView title = findViewById(R.id.tvResultTitle);
        title.setText(getIntent().getStringExtra(EXTRA_TITLE) != null
                ? getIntent().getStringExtra(EXTRA_TITLE) : "Operação realizada");

        TextView msg = findViewById(R.id.tvResultMessage);
        String m = getIntent().getStringExtra(EXTRA_MESSAGE);
        msg.setText(m != null ? m : "");

        LinearLayout list = findViewById(R.id.listResultLines);
        String[] lines = getIntent().getStringArrayExtra(EXTRA_LINES);
        if (lines == null || lines.length == 0) {
            list.setVisibility(android.view.View.GONE);
        } else {
            for (int i = 0; i < lines.length; i++) {
                list.addView(row(lines[i], i < lines.length - 1));
            }
        }

        findViewById(R.id.btnResultHome).setOnClickListener(v -> {
            Intent i = new Intent(this, AtividadePrincipal.class);
            i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(i);
            finish();
        });
        findViewById(R.id.btnResultDone).setOnClickListener(v -> finish());
    }

    private TextView row(String line, boolean divider) {
        TextView tv = new TextView(this);
        int idx = line.indexOf(':');
        SpannableStringBuilder sb = new SpannableStringBuilder();
        if (idx > 0) {
            int s = sb.length();
            sb.append(line.substring(0, idx));
            sb.setSpan(new StyleSpan(Typeface.BOLD), s, sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            sb.append(":");
            sb.append(line.substring(idx + 1));
        } else {
            sb.append(line);
        }
        tv.setText(sb);
        tv.setTextColor(ContextCompat.getColor(this, R.color.gk_text));
        tv.setTextSize(14f);
        tv.setPadding(0, dp(8), 0, dp(8));
        if (divider) {
            tv.setBackgroundColor(0x00000000);
        }
        tv.setGravity(Gravity.START);
        return tv;
    }
}
