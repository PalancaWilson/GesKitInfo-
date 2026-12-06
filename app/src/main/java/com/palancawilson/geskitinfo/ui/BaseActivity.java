package com.palancawilson.geskitinfo.ui;

import android.content.Context;
import android.graphics.Typeface;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.StyleSpan;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.palancawilson.geskitinfo.R;
import com.palancawilson.geskitinfo.data.LoanRequest;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public abstract class BaseActivity extends AppCompatActivity {

    protected void bindHeader(String title) {
        View back = findViewById(R.id.btnBack);
        if (back != null) back.setOnClickListener(v -> finish());
        TextView tv = findViewById(R.id.tvToolbarTitle);
        if (tv != null) tv.setText(title);
    }

    protected void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }

    protected String now() {
        return new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date());
    }

    protected int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    /** Cria uma "card" com título a negrito e linhas de detalhe. */
    protected TextView makeCard(Context ctx, String title, String body) {
        TextView tv = new TextView(ctx);
        SpannableStringBuilder sb = new SpannableStringBuilder();
        int start = sb.length();
        sb.append(title);
        sb.setSpan(new StyleSpan(Typeface.BOLD), start, sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        if (body != null && !body.isEmpty()) sb.append("\n").append(body);
        tv.setText(sb);
        tv.setPadding(dp(16), dp(14), dp(16), dp(14));
        tv.setTextSize(14f);
        tv.setTextColor(ContextCompat.getColor(ctx, R.color.gk_text));
        tv.setBackgroundResource(R.drawable.bg_card);
        tv.setLineSpacing(dp(3), 1f);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(10);
        tv.setLayoutParams(lp);
        return tv;
    }

    protected TextView makeSectionTitle(Context ctx, String text) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setTextSize(13f);
        tv.setTextColor(ContextCompat.getColor(ctx, R.color.gk_muted));
        tv.setPadding(dp(4), dp(8), dp(4), dp(8));
        return tv;
    }

    protected void applyStatus(TextView chip, LoanRequest r) {
        int bg;
        int fg;
        if (r.atrasada && r.isPending()) {
            bg = R.color.gk_atrasada_bg;
            fg = R.color.gk_atrasada;
        } else {
            switch (r.status) {
                case DEVOLVIDO:
                    bg = R.color.gk_devolvido_bg;
                    fg = R.color.gk_devolvido;
                    break;
                case REPASSADO:
                    bg = R.color.gk_repassado_bg;
                    fg = R.color.gk_repassado;
                    break;
                case ARQUIVADO:
                    bg = R.color.gk_arquivado_bg;
                    fg = R.color.gk_arquivado;
                    break;
                default:
                    bg = R.color.gk_pendente_bg;
                    fg = R.color.gk_pendente;
            }
        }
        chip.setBackgroundResource(R.drawable.bg_chip);
        chip.setBackgroundTintList(android.content.res.ColorStateList.valueOf(ContextCompat.getColor(this, bg)));
        chip.setTextColor(ContextCompat.getColor(this, fg));
        chip.setText(r.atrasada && r.isPending() ? "ATRASADO" : String.valueOf(r.status));
    }
}
