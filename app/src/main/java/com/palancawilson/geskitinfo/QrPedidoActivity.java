package com.palancawilson.geskitinfo;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.StyleSpan;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.palancawilson.geskitinfo.data.LoanRequest;
import com.palancawilson.geskitinfo.data.repository.Repositories;
import com.palancawilson.geskitinfo.ui.BaseActivity;

public class QrPedidoActivity extends BaseActivity {

    public static final String EXTRA_REQUEST_CODE = "request_code";

    private LoanRequest request;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_qr_pedido);
        bindHeader("QR do pedido");

        request = Repositories.get().findRequest(getIntent().getStringExtra(EXTRA_REQUEST_CODE));
        if (request == null) {
            toast("Pedido não encontrado.");
            finish();
            return;
        }

        ((TextView) findViewById(R.id.tvQrCode)).setText(request.code);
        ((TextView) findViewById(R.id.tvQrRequester)).setText(request.requesterName + " · " + request.department);

        LinearLayout info = findViewById(R.id.listQrInfo);
        info.removeAllViews();
        addInfo(info, "Técnico", request.technicianName);
        addInfo(info, "Local", request.locationNote);
        addInfo(info, "Devolver até", request.returnDeadline);
        addInfo(info, "Equipamentos", String.valueOf(request.items.size()));

        findViewById(R.id.btnQrConcluir).setOnClickListener(v -> {
            Intent i = new Intent(this, MainActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(i);
            finish();
        });
        findViewById(R.id.btnQrDetalhes).setOnClickListener(v -> {
            Intent i = new Intent(this, RequestDetailActivity.class);
            i.putExtra(RequestDetailActivity.EXTRA_REQUEST_CODE, request.code);
            startActivity(i);
        });
    }

    private void addInfo(LinearLayout parent, String label, String value) {
        TextView tv = new TextView(this);
        SpannableStringBuilder sb = new SpannableStringBuilder();
        int s = sb.length();
        sb.append(label);
        sb.setSpan(new StyleSpan(Typeface.BOLD), s, sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        sb.append("\n").append(value == null ? "—" : value);
        tv.setText(sb);
        tv.setTextSize(13f);
        tv.setTextColor(ContextCompat.getColor(this, R.color.gk_muted));
        tv.setPadding(0, dp(6), 0, dp(6));
        parent.addView(tv);
    }
}
