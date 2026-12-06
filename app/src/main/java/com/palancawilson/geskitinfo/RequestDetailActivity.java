package com.palancawilson.geskitinfo;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.StyleSpan;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.palancawilson.geskitinfo.data.LoanRequest;
import com.palancawilson.geskitinfo.data.RequestItem;
import com.palancawilson.geskitinfo.data.User;
import com.palancawilson.geskitinfo.data.repository.Repositories;
import com.palancawilson.geskitinfo.ui.BaseActivity;

public class RequestDetailActivity extends BaseActivity {

    public static final String EXTRA_REQUEST_CODE = "request_code";

    private LoanRequest request;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_request_detail);
        bindHeader("Detalhes do pedido");

        request = Repositories.get().findRequest(getIntent().getStringExtra(EXTRA_REQUEST_CODE));
        if (request == null) {
            toast("Pedido não encontrado.");
            finish();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (request != null) render();
    }

    private void render() {
        TextView tvCode = findViewById(R.id.tvDetailCode);
        tvCode.setText("Pedido " + request.code);

        TextView tvStatus = findViewById(R.id.tvDetailStatus);
        tvStatus.setBackgroundResource(R.drawable.bg_chip);
        applyStatus(tvStatus, request);

        TextView tvNormal = findViewById(R.id.tvDetailNormal);
        tvNormal.setBackgroundResource(R.drawable.bg_chip);
        int nBg = request.atrasada ? R.color.gk_atrasada_bg : R.color.gk_normal_bg;
        int nFg = request.atrasada ? R.color.gk_atrasada : R.color.gk_normal;
        tvNormal.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this, nBg)));
        tvNormal.setTextColor(ContextCompat.getColor(this, nFg));
        tvNormal.setText(request.atrasada ? "ATRASADA" : "NORMAL");

        LinearLayout info = findViewById(R.id.listDetailInfo);
        info.removeAllViews();
        addInfo(info, "Data do pedido", request.createdAt);
        addInfo(info, "Solicitante", request.requesterName + " · " + request.department);
        addInfo(info, "Técnico", request.technicianName);
        addInfo(info, "Prazo de devolução", request.returnDeadline);
        addInfo(info, "Local de devolução", request.locationNote);
        if (request.pickupAt != null) addInfo(info, "Levantamento", request.pickupAt);
        if (request.forwardedToName != null) {
            addInfo(info, "Repasse para", request.forwardedToName);
            if (request.forwardedAt != null) addInfo(info, "Data do repasse", request.forwardedAt);
            if (request.forwardMode != null) addInfo(info, "Modo do repasse", request.forwardMode);
        }
        if (request.returnAt != null) addInfo(info, "Devolução", request.returnAt);
        if (request.receivedBy != null) addInfo(info, "Recebido por", request.receivedBy);

        LinearLayout listEq = findViewById(R.id.listDetailEquip);
        listEq.removeAllViews();
        for (int i = 0; i < request.items.size(); i++) {
            RequestItem it = request.items.get(i);
            final int idx = i;
            String body = it.equipment.type + " • " + it.equipment.brand
                    + (it.problemType != null ? "\nProblema: " + it.problemType : "");
            TextView card = makeCard(this, it.equipment.code + " — " + it.equipment.name, body);
            card.setOnClickListener(v -> {
                Intent i2 = new Intent(this, EquipmentDetailActivity.class);
                i2.putExtra(EquipmentDetailActivity.EXTRA_EQUIPMENT_CODE, it.equipment.code);
                i2.putExtra(EquipmentDetailActivity.EXTRA_REQUEST_CODE, request.code);
                i2.putExtra(EquipmentDetailActivity.EXTRA_ITEM_INDEX, idx);
                startActivity(i2);
            });
            listEq.addView(card);
        }

        LinearLayout listEvents = findViewById(R.id.listDetailEvents);
        listEvents.removeAllViews();
        if (request.events.isEmpty()) {
            listEvents.addView(makeCard(this, "Sem eventos registados.", ""));
        } else {
            for (String e : request.events) {
                TextView tv = new TextView(this);
                tv.setText("•  " + e);
                tv.setTextColor(ContextCompat.getColor(this, R.color.gk_text));
                tv.setTextSize(13f);
                tv.setBackgroundResource(R.drawable.bg_card);
                tv.setPadding(dp(14), dp(10), dp(14), dp(10));
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                lp.bottomMargin = dp(8);
                tv.setLayoutParams(lp);
                listEvents.addView(tv);
            }
        }

        User u = Repositories.get().getCurrentUser();
        boolean isOwner = u != null && (request.requesterEmail.equalsIgnoreCase(u.email)
                || (request.forwardedToName != null && request.forwardedToEmail != null
                && request.forwardedToEmail.equalsIgnoreCase(u.email)));
        boolean isTecnico = u != null && u.role == User.Role.TECNICO;
        boolean pending = request.status == LoanRequest.Status.PENDENTE;

        View btnDevolver = findViewById(R.id.btnDetailDevolver);
        View btnRepassar = findViewById(R.id.btnDetailRepassar);
        View btnReceber = findViewById(R.id.btnDetailReceber);

        btnDevolver.setVisibility(isOwner && request.isPending() ? View.VISIBLE : View.GONE);
        btnRepassar.setVisibility(isOwner && pending ? View.VISIBLE : View.GONE);
        btnReceber.setVisibility(isTecnico && request.isPending() ? View.VISIBLE : View.GONE);

        btnDevolver.setOnClickListener(v -> {
            Intent i = new Intent(this, DevolverActivity.class);
            i.putExtra(DevolverActivity.EXTRA_REQUEST_CODE, request.code);
            startActivity(i);
        });
        btnRepassar.setOnClickListener(v -> {
            Intent i = new Intent(this, RepassarActivity.class);
            i.putExtra(RepassarActivity.EXTRA_REQUEST_CODE, request.code);
            startActivity(i);
        });
        btnReceber.setOnClickListener(v -> {
            Intent i = new Intent(this, ReceberDevolucaoActivity.class);
            i.putExtra(ReceberDevolucaoActivity.EXTRA_REQUEST_CODE, request.code);
            startActivity(i);
        });

        View btnQr = findViewById(R.id.btnDetailQr);
        btnQr.setVisibility(request.isPending() && (isOwner || isTecnico) ? View.VISIBLE : View.GONE);
        btnQr.setOnClickListener(v -> {
            Intent i = new Intent(this, QrPedidoActivity.class);
            i.putExtra(QrPedidoActivity.EXTRA_REQUEST_CODE, request.code);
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
