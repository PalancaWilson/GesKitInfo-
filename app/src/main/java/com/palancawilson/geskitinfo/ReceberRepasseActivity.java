package com.palancawilson.geskitinfo;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

import com.palancawilson.geskitinfo.data.LoanRequest;
import com.palancawilson.geskitinfo.data.RequestItem;
import com.palancawilson.geskitinfo.data.User;
import com.palancawilson.geskitinfo.data.repository.Repositories;
import com.palancawilson.geskitinfo.ui.BaseActivity;

public class ReceberRepasseActivity extends BaseActivity {

    private LoanRequest request;
    private ActivityResultLauncher<Intent> scanner;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_receber_repasse);
        bindHeader("Receber repasse");

        scanner = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                load(result.getData().getStringExtra(ScannerActivity.EXTRA_RESULT));
            }
        });

        findViewById(R.id.btnScanForward).setOnClickListener(v -> {
            Intent i = new Intent(this, ScannerActivity.class);
            i.putExtra(ScannerActivity.EXTRA_KIND, ScannerActivity.KIND_FORWARD);
            i.putExtra(ScannerActivity.EXTRA_TITLE, "Ler código de repasse");
            scanner.launch(i);
        });
        findViewById(R.id.btnConfirmRepasse).setOnClickListener(v -> confirm());
        findViewById(R.id.btnCancelRepasse).setOnClickListener(v -> finish());
    }

    private void load(String code) {
        request = Repositories.get().findRequestByForwardingCode(code);
        if (request == null) {
            toast("Código de repasse inválido.");
            return;
        }
        if (request.status != LoanRequest.Status.REPASSADO) {
            toast("Este repasse já não está disponível.");
            return;
        }

        ((TextView) findViewById(R.id.tvRepasseInfo)).setText(
                "Pedido: " + request.code
                        + "\nPassante (dono original): " + request.requesterName
                        + "\nDepartamento: " + request.department
                        + "\nDestinatário: " + (request.forwardedToName != null ? request.forwardedToName : "—")
                        + "\nModo: " + request.forwardMode
                        + "\nData do repasse: " + request.forwardedAt
                        + "\nDevolver até: " + request.returnDeadline);

        LinearLayout list = findViewById(R.id.listRepasseEquip);
        list.removeAllViews();
        for (int i = 0; i < request.items.size(); i++) {
            RequestItem it = request.items.get(i);
            final int idx = i;
            TextView card = makeCard(this, it.equipment.code + " — " + it.equipment.name,
                    it.equipment.type + " • " + it.equipment.brand);
            card.setOnClickListener(v -> {
                Intent i2 = new Intent(this, EquipmentDetailActivity.class);
                i2.putExtra(EquipmentDetailActivity.EXTRA_EQUIPMENT_CODE, it.equipment.code);
                i2.putExtra(EquipmentDetailActivity.EXTRA_REQUEST_CODE, request.code);
                i2.putExtra(EquipmentDetailActivity.EXTRA_ITEM_INDEX, idx);
                startActivity(i2);
            });
            list.addView(card);
        }

        findViewById(R.id.panelRepasse).setVisibility(View.VISIBLE);
        findViewById(R.id.btnScanForward).setEnabled(false);
    }

    private void confirm() {
        if (request == null) return;
        User u = Repositories.get().getCurrentUser();
        String name = u != null ? u.name : "destinatário";
        request.pickupAt = now();
        request.addEvent("Repasse recebido por " + name);
        Repositories.get().updateRequest(request);
        Repositories.get().addNotification("Recebeu o pedido " + request.code + " por repasse. Responsável pela devolução.");

        Intent i = new Intent(this, ResultadoActivity.class);
        i.putExtra(ResultadoActivity.EXTRA_HEADER, "Repasse");
        i.putExtra(ResultadoActivity.EXTRA_TITLE, "Repasse recebido com sucesso");
        i.putExtra(ResultadoActivity.EXTRA_MESSAGE, "Passa a ser responsável pela devolução deste pedido.");
        i.putExtra(ResultadoActivity.EXTRA_LINES, new String[]{
                "Pedido: " + request.code,
                "Passante: " + request.requesterName,
                "Novo responsável: " + name,
                "Devolver até: " + request.returnDeadline,
                "Local de devolução: " + request.locationNote
        });
        startActivity(i);
        finish();
    }
}
