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

import com.palancawilson.geskitinfo.data.Equipment;
import com.palancawilson.geskitinfo.data.LoanRequest;
import com.palancawilson.geskitinfo.data.RequestItem;
import com.palancawilson.geskitinfo.data.User;
import com.palancawilson.geskitinfo.data.repository.Repositories;
import com.palancawilson.geskitinfo.ui.BaseActivity;

import java.util.ArrayList;
import java.util.List;

public class ReverPedidoActivity extends BaseActivity {

    public static final String EXTRA_REQUESTER_EMAIL = "requester_email";
    public static final String EXTRA_TECHNICIAN = "technician";
    public static final String EXTRA_LOCATION = "location";
    public static final String EXTRA_DEADLINE = "deadline";
    public static final String EXTRA_EQUIPMENT_CODES = "equipment_codes";

    private final List<Equipment> equipment = new ArrayList<>();
    private User requester;
    private String technician;
    private String location;
    private String deadline;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rever_pedido);
        bindHeader("Rever pedido");

        requester = Repositories.get().findUserByEmail(getIntent().getStringExtra(EXTRA_REQUESTER_EMAIL));
        technician = getIntent().getStringExtra(EXTRA_TECHNICIAN);
        location = getIntent().getStringExtra(EXTRA_LOCATION);
        deadline = getIntent().getStringExtra(EXTRA_DEADLINE);

        String[] codes = getIntent().getStringArrayExtra(EXTRA_EQUIPMENT_CODES);
        if (codes != null) {
            for (String c : codes) {
                Equipment e = Repositories.get().findEquipment(c);
                if (e != null) equipment.add(e);
            }
        }

        if (requester == null || equipment.isEmpty()) {
            toast("Dados do pedido incompletos.");
            finish();
            return;
        }

        render();

        findViewById(R.id.btnBackEdit).setOnClickListener(v -> finish());
        findViewById(R.id.btnConfirmRever).setOnClickListener(v -> confirmar());
    }

    private void render() {
        LinearLayout info = findViewById(R.id.listReverInfo);
        info.removeAllViews();
        addInfo(info, "Solicitante", requester.name + " (" + requester.department + ")");
        addInfo(info, "Email", requester.email);
        addInfo(info, "Técnico", technician);
        addInfo(info, "Local", location);
        addInfo(info, "Devolver até", deadline);

        LinearLayout list = findViewById(R.id.listReverEquip);
        list.removeAllViews();
        for (Equipment e : equipment) {
            list.addView(makeCard(this, e.code + " — " + e.name, e.type + " • " + e.brand + " • " + e.condition));
        }
    }

    private void confirmar() {
        User tech = Repositories.get().getCurrentUser();
        String code = Repositories.get().nextRequestCode();

        LoanRequest r = new LoanRequest(code, requester.name, requester.email, requester.department,
                technician != null ? technician : (tech != null ? tech.name : "DTI"),
                now(), deadline, LoanRequest.Status.PENDENTE, false);
        r.locationNote = location != null ? location : "DTI/ISPTEC";
        for (Equipment e : equipment) r.items.add(new RequestItem(e));
        r.addEvent("Pedido registado por " + (tech != null ? tech.name : "DTI"));
        Repositories.get().addRequest(r);
        Repositories.get().addNotification("Novo pedido " + code + " registado para " + requester.name + ".");

        Intent i = new Intent(this, QrPedidoActivity.class);
        i.putExtra(QrPedidoActivity.EXTRA_REQUEST_CODE, code);
        startActivity(i);
        finish();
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
