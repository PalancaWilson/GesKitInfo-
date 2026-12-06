package com.palancawilson.geskitinfo;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.Spinner;
import android.widget.TextView;

import com.palancawilson.geskitinfo.data.LoanRequest;
import com.palancawilson.geskitinfo.data.User;
import com.palancawilson.geskitinfo.data.repository.Repositories;
import com.palancawilson.geskitinfo.ui.BaseActivity;

import java.util.ArrayList;
import java.util.List;

public class RepassarActivity extends BaseActivity {

    public static final String EXTRA_REQUEST_CODE = "request_code";

    private LoanRequest selected;
    private final List<User> recipients = new ArrayList<>();
    private String pendingCode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_repassar);
        bindHeader("Repassar pedido");

        findViewById(R.id.btnGenerateForward).setOnClickListener(v -> generate());
        findViewById(R.id.btnCancelForward).setOnClickListener(v -> finish());

        String direct = getIntent().getStringExtra(EXTRA_REQUEST_CODE);
        LoanRequest r = direct != null ? Repositories.get().findRequest(direct) : null;
        if (r != null) {
            select(r);
        } else {
            buildList();
        }
    }

    private void buildList() {
        LinearLayout list = findViewById(R.id.listRepassarPedidos);
        list.removeAllViews();

        User u = Repositories.get().getCurrentUser();
        List<LoanRequest> mine = new ArrayList<>();
        for (LoanRequest r : Repositories.get().requestsFor(u)) {
            if (r.status == LoanRequest.Status.PENDENTE && r.requesterEmail.equalsIgnoreCase(u.email)) {
                mine.add(r);
            }
        }

        if (mine.isEmpty()) {
            list.addView(makeCard(this, "Sem pedidos para repassar.", "Apenas pedidos pendentes da sua responsabilidade podem ser repassados."));
            return;
        }
        for (LoanRequest r : mine) {
            String body = r.createdAt + " • " + r.items.size() + " equipamento(s)"
                    + "\nDevolver até " + r.returnDeadline;
            TextView card = makeCard(this, r.code + " — " + r.requesterName, body);
            card.setOnClickListener(v -> select(r));
            list.addView(card);
        }
    }

    private void select(LoanRequest r) {
        selected = r;
        findViewById(R.id.tvRepassarLabel).setVisibility(View.GONE);
        findViewById(R.id.listRepassarPedidos).setVisibility(View.GONE);
        findViewById(R.id.panelRepassarForm).setVisibility(View.VISIBLE);

        ((TextView) findViewById(R.id.tvRepassarInfo)).setText(
                "Pedido: " + r.code
                        + "\nResponsável actual: " + r.requesterName
                        + "\nDepartamento: " + r.department
                        + "\nDevolver até: " + r.returnDeadline);

        Spinner spinner = findViewById(R.id.spinnerRecipient);
        recipients.clear();
        List<String> names = new ArrayList<>();
        for (User u : Repositories.get().getUsers()) {
            if (Repositories.get().getCurrentUser() != null && u.email.equalsIgnoreCase(Repositories.get().getCurrentUser().email)) continue;
            if (u.role != User.Role.SOLICITANTE && u.role != User.Role.TECNICO) continue;
            recipients.add(u);
            names.add(u.name + " (" + u.department + ")");
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, names);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
    }

    private void generate() {
        if (selected == null) return;
        if (recipients.isEmpty()) {
            toast("Não há destinatários disponíveis.");
            return;
        }
        RadioButton rbOffline = findViewById(R.id.rbOffline);
        String mode = rbOffline.isChecked() ? "OFFLINE" : "ONLINE";
        User dest = recipients.get(((Spinner) findViewById(R.id.spinnerRecipient)).getSelectedItemPosition());

        pendingCode = Repositories.get().nextForwardingCode();
        String when = now();
        String local = "DTI/ISPTEC";

        findViewById(R.id.panelForwardCode).setVisibility(View.VISIBLE);
        ((TextView) findViewById(R.id.tvForwardCode)).setText(pendingCode);
        ((TextView) findViewById(R.id.tvForwardInfo)).setText(
                "Pedido: " + selected.code
                        + "\nModo: " + mode
                        + "\nPara: " + dest.name + " (" + dest.department + ")"
                        + "\nData/hora: " + when
                        + "\nLocal: " + local
                        + "\n\nO destinatário deve ler este código para confirmar o levantamento.");

        findViewById(R.id.panelRepassarForm).setVisibility(View.GONE);
        final String fMode = mode;
        final String fWhen = when;
        final User fDest = dest;
        findViewById(R.id.btnConfirmForward).setOnClickListener(v -> {
            selected.forwardingCode = pendingCode;
            selected.forwardedToName = fDest.name;
            selected.forwardedToEmail = fDest.email;
            selected.forwardedAt = fWhen;
            selected.forwardMode = fMode;
            selected.status = LoanRequest.Status.REPASSADO;
            selected.addEvent("Repasse (" + fMode.toLowerCase() + ") para " + fDest.name);
            Repositories.get().updateRequest(selected);
            Repositories.get().addNotification("Pedido " + selected.code + " repassado para " + fDest.name + ".");

            Intent i = new Intent(this, ResultadoActivity.class);
            i.putExtra(ResultadoActivity.EXTRA_HEADER, "Repasse");
            i.putExtra(ResultadoActivity.EXTRA_TITLE, "Repasse gerado com sucesso");
            i.putExtra(ResultadoActivity.EXTRA_MESSAGE, "O código deve ser lido pelo destinatário.");
            i.putExtra(ResultadoActivity.EXTRA_LINES, new String[]{
                    "Código de repasse: " + pendingCode,
                    "Pedido: " + selected.code,
                    "Modo: " + fMode,
                    "Para: " + fDest.name + " (" + fDest.department + ")",
                    "Data/hora: " + fWhen,
                    "Local: DTI/ISPTEC"
            });
            startActivity(i);
            finish();
        });
    }
}
