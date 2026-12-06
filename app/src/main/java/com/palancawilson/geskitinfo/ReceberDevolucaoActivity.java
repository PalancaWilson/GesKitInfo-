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

public class ReceberDevolucaoActivity extends BaseActivity {

    public static final String EXTRA_REQUEST_CODE = "request_code";

    private LoanRequest request;
    private ActivityResultLauncher<Intent> scanner;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_receber_devolucao);
        bindHeader("Receber equipamento");

        scanner = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                load(result.getData().getStringExtra(ScannerActivity.EXTRA_RESULT));
            }
        });

        findViewById(R.id.btnScanReturn).setOnClickListener(v -> {
            Intent i = new Intent(this, ScannerActivity.class);
            i.putExtra(ScannerActivity.EXTRA_KIND, ScannerActivity.KIND_REQUEST);
            i.putExtra(ScannerActivity.EXTRA_TITLE, "Ler código do pedido");
            scanner.launch(i);
        });
        findViewById(R.id.btnConfirmReturn).setOnClickListener(v -> confirm());
        findViewById(R.id.btnCancelReturn).setOnClickListener(v -> finish());

        String direct = getIntent().getStringExtra(EXTRA_REQUEST_CODE);
        if (direct != null) load(direct);
    }

    private void load(String code) {
        request = Repositories.get().findRequest(code);
        if (request == null) {
            toast("Pedido não encontrado.");
            return;
        }
        if (!request.isPending()) {
            toast("Este pedido não está pendente de devolução.");
            return;
        }

        String estado = request.atrasada ? "ATRASADA" : "NORMAL";
        ((TextView) findViewById(R.id.tvReturnInfo)).setText(
                "Pedido: " + request.code
                        + "\nSolicitante: " + request.requesterName
                        + "\nDepartamento: " + request.department
                        + "\nData/hora do pedido: " + request.createdAt
                        + "\nDevolver até: " + request.returnDeadline
                        + "\nEstado da entrega: " + estado
                        + (request.forwardedToName != null ? "\nRepassado a: " + request.forwardedToName : ""));

        LinearLayout list = findViewById(R.id.listReturnEquip);
        list.removeAllViews();
        for (int i = 0; i < request.items.size(); i++) {
            RequestItem it = request.items.get(i);
            final int idx = i;
            TextView card = makeCard(this, it.equipment.code + " — " + it.equipment.name,
                    it.equipment.type + " • " + it.equipment.brand
                            + (it.problemType != null ? "\nProblema: " + it.problemType : ""));
            card.setOnClickListener(v -> {
                Intent i2 = new Intent(this, EquipmentDetailActivity.class);
                i2.putExtra(EquipmentDetailActivity.EXTRA_EQUIPMENT_CODE, it.equipment.code);
                i2.putExtra(EquipmentDetailActivity.EXTRA_REQUEST_CODE, request.code);
                i2.putExtra(EquipmentDetailActivity.EXTRA_ITEM_INDEX, idx);
                startActivity(i2);
            });
            list.addView(card);
        }

        findViewById(R.id.panelReturn).setVisibility(View.VISIBLE);
        findViewById(R.id.btnScanReturn).setEnabled(false);
    }

    private void confirm() {
        if (request == null) return;
        User tech = Repositories.get().getCurrentUser();
        String techName = tech != null ? tech.name : "DTI";

        boolean wasRepassado = request.status == LoanRequest.Status.REPASSADO;
        request.status = wasRepassado ? LoanRequest.Status.ARQUIVADO : LoanRequest.Status.DEVOLVIDO;
        request.returnAt = now();
        request.receivedBy = techName;
        request.addEvent("Devolução recebida por " + techName);
        Repositories.get().updateRequest(request);
        Repositories.get().addNotification("Devolução do pedido " + request.code + " recebida por " + techName + ".");

        Intent i = new Intent(this, ResultadoActivity.class);
        i.putExtra(ResultadoActivity.EXTRA_HEADER, "Devolução");
        i.putExtra(ResultadoActivity.EXTRA_TITLE, "Recepção realizada com sucesso.");
        i.putExtra(ResultadoActivity.EXTRA_MESSAGE, "Os equipamentos foram recebidos pelo DTI.");
        i.putExtra(ResultadoActivity.EXTRA_LINES, new String[]{
                "Pedido: " + request.code,
                "Solicitante: " + request.requesterName,
                "Recebido por: " + techName,
                "Data/hora: " + request.returnAt,
                "Novo estado: " + request.status
        });
        startActivity(i);
        finish();
    }
}
