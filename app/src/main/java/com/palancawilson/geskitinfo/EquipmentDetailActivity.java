package com.palancawilson.geskitinfo;

import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;

import com.palancawilson.geskitinfo.data.Equipment;
import com.palancawilson.geskitinfo.data.LoanRequest;
import com.palancawilson.geskitinfo.data.RequestItem;
import com.palancawilson.geskitinfo.data.repository.Repositories;
import com.palancawilson.geskitinfo.ui.BaseActivity;

public class EquipmentDetailActivity extends BaseActivity {

    public static final String EXTRA_EQUIPMENT_CODE = "equipment_code";
    public static final String EXTRA_REQUEST_CODE = "request_code";
    public static final String EXTRA_ITEM_INDEX = "item_index";

    private static final String[] PROBLEM_TYPES = {
            "Não liga", "Ecrã danificado", "Bateria com defeito",
            "Falta de acessórios", "Arranhões / danos físicos", "Outro"
    };

    private Equipment equipment;
    private RequestItem item;
    private LoanRequest request;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_equipment_detail);
        bindHeader("Detalhes do equipamento");

        String eqCode = getIntent().getStringExtra(EXTRA_EQUIPMENT_CODE);
        equipment = Repositories.get().findEquipment(eqCode);
        if (equipment == null) {
            toast("Equipamento não encontrado.");
            finish();
            return;
        }

        String reqCode = getIntent().getStringExtra(EXTRA_REQUEST_CODE);
        int idx = getIntent().getIntExtra(EXTRA_ITEM_INDEX, -1);
        request = Repositories.get().findRequest(reqCode);
        if (request != null && idx >= 0 && idx < request.items.size()) {
            item = request.items.get(idx);
        }

        TextView tvName = findViewById(R.id.tvEquipName);
        tvName.setText(equipment.code + " — " + equipment.name);

        TextView tvDetails = findViewById(R.id.tvEquipDetails);
        tvDetails.setText("Designação: " + equipment.name
                + "\nTipo: " + equipment.type
                + "\nMarca: " + equipment.brand
                + "\nEstado: " + equipment.condition
                + "\nObservações: " + (equipment.notes.isEmpty() ? "—" : equipment.notes));

        refreshProblem();
        findViewById(R.id.btnReportProblem).setOnClickListener(v -> showProblemDialog());
    }

    private void refreshProblem() {
        TextView tvProblem = findViewById(R.id.tvEquipProblem);
        if (item != null && item.problemType != null) {
            String desc = item.problemDesc != null && !item.problemDesc.isEmpty() ? " — " + item.problemDesc : "";
            tvProblem.setText("Problema relatado: " + item.problemType + desc);
            tvProblem.setVisibility(View.VISIBLE);
        } else {
            tvProblem.setVisibility(View.GONE);
        }
    }

    private void showProblemDialog() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        box.setPadding(pad, pad, pad, 0);

        TextView label = new TextView(this);
        label.setText("Tipo de problema");
        box.addView(label);

        Spinner spinner = new Spinner(this);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, PROBLEM_TYPES);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
        box.addView(spinner);

        EditText desc = new EditText(this);
        desc.setHint("Descrição do problema");
        desc.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        desc.setMinLines(2);
        box.addView(desc);

        new AlertDialog.Builder(this)
                .setTitle("Relatar problema")
                .setView(box)
                .setPositiveButton("Guardar", (d, w) -> {
                    if (item != null) {
                        item.problemType = spinner.getSelectedItem().toString();
                        item.problemDesc = desc.getText().toString().trim();
                        if (request != null) {
                            Repositories.get().updateRequest(request);
                        }
                        refreshProblem();
                        toast("Problema registado.");
                    } else {
                        toast("Problema registado (sem pedido associado).");
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}
