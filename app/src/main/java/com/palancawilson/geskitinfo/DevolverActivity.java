package com.palancawilson.geskitinfo;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.palancawilson.geskitinfo.data.LoanRequest;
import com.palancawilson.geskitinfo.data.User;
import com.palancawilson.geskitinfo.data.repository.Repositories;
import com.palancawilson.geskitinfo.ui.BaseActivity;

import java.util.ArrayList;
import java.util.List;

public class DevolverActivity extends BaseActivity {

    public static final String EXTRA_REQUEST_CODE = "request_code";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_devolver);
        bindHeader("Devolver equipamento");

        String direct = getIntent().getStringExtra(EXTRA_REQUEST_CODE);
        if (direct != null) {
            LoanRequest r = Repositories.get().findRequest(direct);
            if (r != null) {
                showCode(r);
                return;
            }
        }
        buildList();
    }

    private void buildList() {
        LinearLayout list = findViewById(R.id.listDevolverPedidos);
        list.removeAllViews();

        User u = Repositories.get().getCurrentUser();
        List<LoanRequest> pending = new ArrayList<>();
        for (LoanRequest r : Repositories.get().requestsFor(u)) {
            if (r.isPending()) pending.add(r);
        }

        if (pending.isEmpty()) {
            list.addView(makeCard(this, "Sem pedidos pendentes.", "Não tem equipamentos por devolver."));
            return;
        }

        for (LoanRequest r : pending) {
            String body = r.createdAt + " • " + r.items.size() + " equipamento(s)"
                    + "\nDevolver até " + r.returnDeadline + (r.atrasada ? " (ATRASADA)" : "");
            TextView card = makeCard(this, r.code + " — " + r.status, body);
            card.setOnClickListener(v -> showCode(r));
            list.addView(card);
        }
    }

    private void showCode(LoanRequest r) {
        findViewById(R.id.panelDevolverCode).setVisibility(View.VISIBLE);
        findViewById(R.id.tvDevolverSelectedLabel).setVisibility(View.GONE);
        findViewById(R.id.listDevolverPedidos).setVisibility(View.GONE);

        ((TextView) findViewById(R.id.tvDevolverCode)).setText(r.code);
        TextView qr = findViewById(R.id.tvDevolverQR);
        qr.setText("▦");
        ((TextView) findViewById(R.id.tvDevolverInfo)).setText(
                "Solicitante: " + r.requesterName
                        + "\nDepartamento: " + r.department
                        + "\nLocal de devolução: " + r.locationNote
                        + "\nEstado: " + r.status + (r.atrasada ? " • ATRASADA" : " • NORMAL"));
    }
}
