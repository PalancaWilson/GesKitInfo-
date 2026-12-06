package com.palancawilson.geskitinfo;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.LinearLayout;

import com.palancawilson.geskitinfo.data.Equipment;
import com.palancawilson.geskitinfo.data.LoanRequest;
import com.palancawilson.geskitinfo.data.repository.Repositories;
import com.palancawilson.geskitinfo.ui.BaseActivity;

public class ScannerActivity extends BaseActivity {

    public static final String EXTRA_KIND = "kind";
    public static final String EXTRA_TITLE = "title";
    public static final String EXTRA_RESULT = "scan_result";

    public static final String KIND_REQUEST = "REQUEST";
    public static final String KIND_EQUIPMENT = "EQUIPMENT";
    public static final String KIND_FORWARD = "FORWARD";
    public static final String KIND_ANY = "ANY";

    private EditText etCode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scanner);

        String title = getIntent().getStringExtra(EXTRA_TITLE);
        bindHeader(title != null ? title : "Ler código");

        etCode = findViewById(R.id.etScanCode);
        findViewById(R.id.btnScanConfirm).setOnClickListener(v -> confirm());

        buildSuggestions();
    }

    private void buildSuggestions() {
        String kind = getIntent().getStringExtra(EXTRA_KIND);
        if (kind == null) kind = KIND_ANY;
        LinearLayout list = findViewById(R.id.listSuggestions);
        list.removeAllViews();

        if (kind.equals(KIND_REQUEST) || kind.equals(KIND_ANY)) {
            for (LoanRequest r : Repositories.get().getRequests()) {
                addSuggestion(list, r.code, r.code + " • " + r.requesterName + " • " + r.status);
            }
        }
        if (kind.equals(KIND_EQUIPMENT) || kind.equals(KIND_ANY)) {
            for (Equipment e : Repositories.get().getEquipment()) {
                addSuggestion(list, e.code, e.code + " • " + e.name);
            }
        }
        if (kind.equals(KIND_FORWARD) || kind.equals(KIND_ANY)) {
            for (LoanRequest r : Repositories.get().getRequests()) {
                if (r.forwardingCode != null && r.status == LoanRequest.Status.REPASSADO) {
                    addSuggestion(list, r.forwardingCode,
                            r.forwardingCode + " • repasse de " + r.requesterName);
                }
            }
        }
    }

    private void addSuggestion(LinearLayout list, String code, String label) {
        android.widget.TextView tv = makeCard(this, label, "Código: " + code);
        tv.setOnClickListener(v -> {
            etCode.setText(code);
            confirm();
        });
        list.addView(tv);
    }

    private void confirm() {
        String code = etCode.getText() != null ? etCode.getText().toString().trim() : "";
        if (code.isEmpty()) {
            toast("Introduza ou seleccione um código.");
            return;
        }
        Intent data = new Intent();
        data.putExtra(EXTRA_RESULT, code);
        setResult(RESULT_OK, data);
        finish();
    }
}
