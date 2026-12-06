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
import com.palancawilson.geskitinfo.data.repository.Repositories;
import com.palancawilson.geskitinfo.ui.BaseActivity;

public class LevantarActivity extends BaseActivity {

    private LoanRequest request;
    private ActivityResultLauncher<Intent> scanner;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_levantar);
        bindHeader("Levantar equipamento");

        scanner = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                loadRequest(result.getData().getStringExtra(ScannerActivity.EXTRA_RESULT));
            }
        });

        findViewById(R.id.btnScanRequest).setOnClickListener(v -> openScanner());
        findViewById(R.id.btnConfirmPickup).setOnClickListener(v -> confirmPickup());
        findViewById(R.id.btnCancelPickup).setOnClickListener(v -> cancelRequest());
    }

    private void openScanner() {
        Intent i = new Intent(this, ScannerActivity.class);
        i.putExtra(ScannerActivity.EXTRA_KIND, ScannerActivity.KIND_REQUEST);
        i.putExtra(ScannerActivity.EXTRA_TITLE, "Ler código do pedido");
        scanner.launch(i);
    }

    private void loadRequest(String code) {
        request = Repositories.get().findRequest(code);
        if (request == null) {
            toast("Pedido não encontrado.");
            return;
        }
        if (!request.isPending()) {
            toast("Este pedido não está pendente.");
            return;
        }

        TextView tvInfo = findViewById(R.id.tvPickupInfo);
        tvInfo.setText("Pedido: " + request.code
                + "\nSolicitante: " + request.requesterName + " (" + request.department + ")"
                + "\nTécnico: " + request.technicianName
                + "\nData/hora do pedido: " + request.createdAt
                + "\nDevolver até: " + request.returnDeadline
                + "\nLocal de devolução: " + request.locationNote);

        LinearLayout list = findViewById(R.id.listPickupEquip);
        list.removeAllViews();
        for (int i = 0; i < request.items.size(); i++) {
            RequestItem it = request.items.get(i);
            final int idx = i;
            TextView card = makeCard(this, it.equipment.code + " — " + it.equipment.name,
                    it.equipment.type + " • " + it.equipment.brand
                            + (it.problemType != null ? "\nProblema: " + it.problemType : ""));
            card.setOnClickListener(v -> openEquipment(it, idx));
            list.addView(card);
        }

        findViewById(R.id.panelPickup).setVisibility(View.VISIBLE);
        findViewById(R.id.btnScanRequest).setEnabled(false);
    }

    private void openEquipment(RequestItem it, int idx) {
        Intent i = new Intent(this, EquipmentDetailActivity.class);
        i.putExtra(EquipmentDetailActivity.EXTRA_EQUIPMENT_CODE, it.equipment.code);
        i.putExtra(EquipmentDetailActivity.EXTRA_REQUEST_CODE, request.code);
        i.putExtra(EquipmentDetailActivity.EXTRA_ITEM_INDEX, idx);
        startActivity(i);
    }

    private void confirmPickup() {
        if (request == null) return;
        request.pickupAt = now();
        request.addEvent("Levantamento confirmado por " + (Repositories.get().getCurrentUser() != null
                ? Repositories.get().getCurrentUser().name : request.requesterName));
        Repositories.get().updateRequest(request);
        Repositories.get().addNotification("Levantamento do pedido " + request.code + " confirmado.");

        Intent i = new Intent(this, ResultadoActivity.class);
        i.putExtra(ResultadoActivity.EXTRA_HEADER, "Levantamento");
        i.putExtra(ResultadoActivity.EXTRA_TITLE, "Operação realizada com sucesso");
        i.putExtra(ResultadoActivity.EXTRA_MESSAGE, "Levantamento de equipamento confirmado.");
        i.putExtra(ResultadoActivity.EXTRA_LINES, new String[]{
                "Código do pedido: " + request.code,
                "Devolver até: " + request.returnDeadline,
                "Local de devolução: " + request.locationNote,
                "Técnico do DTI: " + request.technicianName,
                "Nota: conserve os equipamentos e devolva-os no prazo indicado."
        });
        startActivity(i);
        finish();
    }

    private void cancelRequest() {
        if (request == null) return;
        request.status = LoanRequest.Status.ARQUIVADO;
        request.addEvent("Pedido cancelado no levantamento.");
        Repositories.get().updateRequest(request);
        Repositories.get().addNotification("Pedido " + request.code + " cancelado.");
        toast("Pedido cancelado.");
        finish();
    }
}
