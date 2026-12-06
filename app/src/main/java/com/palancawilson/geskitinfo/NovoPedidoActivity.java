package com.palancawilson.geskitinfo;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

import com.palancawilson.geskitinfo.data.AppLocation;
import com.palancawilson.geskitinfo.data.Equipment;
import com.palancawilson.geskitinfo.data.LoanRequest;
import com.palancawilson.geskitinfo.data.RequestItem;
import com.palancawilson.geskitinfo.data.User;
import com.palancawilson.geskitinfo.data.repository.Repositories;
import com.palancawilson.geskitinfo.ui.BaseActivity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class NovoPedidoActivity extends BaseActivity {

    private final List<Equipment> selected = new ArrayList<>();
    private final List<User> requesters = new ArrayList<>();
    private final List<AppLocation> locations = new ArrayList<>();
    private ActivityResultLauncher<Intent> scanner;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_novo_pedido);
        bindHeader("Novo pedido");

        scanner = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                addEquipment(result.getData().getStringExtra(ScannerActivity.EXTRA_RESULT));
            }
        });

        setupRequesters();
        setupLocations();
        updateDeadline();

        findViewById(R.id.btnScanEquipment).setOnClickListener(v -> {
            Intent i = new Intent(this, ScannerActivity.class);
            i.putExtra(ScannerActivity.EXTRA_KIND, ScannerActivity.KIND_EQUIPMENT);
            i.putExtra(ScannerActivity.EXTRA_TITLE, "Ler equipamento");
            scanner.launch(i);
        });
        findViewById(R.id.btnRegisterRequest).setOnClickListener(v -> register());
        findViewById(R.id.cbSelfLoan).setOnClickListener(v ->
                findViewById(R.id.spinnerRequester)
                        .setVisibility(((CheckBox) v).isChecked() ? View.GONE : View.VISIBLE));

        renderEquipment();
    }

    private void setupRequesters() {
        Spinner spinner = findViewById(R.id.spinnerRequester);
        requesters.clear();
        List<String> names = new ArrayList<>();
        for (User u : Repositories.get().getUsers()) {
            if (u.role == User.Role.SOLICITANTE) {
                requesters.add(u);
                names.add(u.name + " (" + u.department + ")");
            }
        }
        ArrayAdapter<String> a = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, names);
        a.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(a);
    }

    private void setupLocations() {
        Spinner spinner = findViewById(R.id.spinnerLoanLocation);
        locations.clear();
        List<String> names = new ArrayList<>();
        for (AppLocation l : Repositories.get().getLocations()) {
            locations.add(l);
            names.add(l.name);
        }
        ArrayAdapter<String> a = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, names);
        a.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(a);
    }

    private void updateDeadline() {
        Calendar c = Calendar.getInstance();
        c.add(Calendar.DAY_OF_MONTH, 2);
        String deadline = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(c.getTime());
        ((TextView) findViewById(R.id.tvLoanDeadline))
                .setText("Prazo de devolução: " + deadline + "\n(2 dias após o levantamento)");
    }

    private void addEquipment(String code) {
        Equipment e = Repositories.get().findEquipment(code);
        if (e == null) {
            toast("Equipamento não encontrado.");
            return;
        }
        for (Equipment s : selected) {
            if (s.code.equals(e.code)) {
                toast("Equipamento já adicionado.");
                return;
            }
        }
        selected.add(e);
        renderEquipment();
        toast(e.name + " adicionado.");
    }

    private void renderEquipment() {
        LinearLayout list = findViewById(R.id.listNewPedidoEquip);
        list.removeAllViews();
        if (selected.isEmpty()) {
            list.addView(makeCard(this, "Nenhum equipamento adicionado.", "Leia o código de um equipamento para o adicionar ao pedido."));
            return;
        }
        for (Equipment e : selected) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            TextView card = makeCard(this, e.code + " — " + e.name, e.type + " • " + e.brand + " • " + e.condition);
            LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) card.getLayoutParams();
            lp.weight = 1;
            lp.width = 0;
            card.setLayoutParams(lp);
            card.setOnClickListener(v -> {
                Intent i = new Intent(this, EquipmentDetailActivity.class);
                i.putExtra(EquipmentDetailActivity.EXTRA_EQUIPMENT_CODE, e.code);
                startActivity(i);
            });
            row.addView(card);

            Button remove = new Button(this);
            remove.setText("✕");
            remove.setOnClickListener(v -> {
                selected.remove(e);
                renderEquipment();
            });
            row.addView(remove);
            list.addView(row);
        }
    }

    private void register() {
        if (selected.isEmpty()) {
            toast("Adicione pelo menos um equipamento.");
            return;
        }

        User tech = Repositories.get().getCurrentUser();
        boolean self = ((CheckBox) findViewById(R.id.cbSelfLoan)).isChecked();
        User requester;
        if (self) {
            requester = tech;
        } else {
            Spinner spinner = findViewById(R.id.spinnerRequester);
            if (requesters.isEmpty() || spinner.getSelectedItemPosition() < 0) {
                toast("Seleccione o solicitante.");
                return;
            }
            requester = requesters.get(spinner.getSelectedItemPosition());
        }
        if (requester == null) {
            toast("Seleccione o solicitante.");
            return;
        }

        Spinner locSpinner = findViewById(R.id.spinnerLoanLocation);
        AppLocation loc = (!locations.isEmpty() && locSpinner.getSelectedItemPosition() >= 0)
                ? locations.get(locSpinner.getSelectedItemPosition()) : null;
        String locationName = loc != null ? loc.name : "DTI/ISPTEC";

        Calendar c = Calendar.getInstance();
        c.add(Calendar.DAY_OF_MONTH, 2);
        String deadline = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(c.getTime());

        List<String> codes = new ArrayList<>();
        for (Equipment e : selected) codes.add(e.code);

        Intent i = new Intent(this, ReverPedidoActivity.class);
        i.putExtra(ReverPedidoActivity.EXTRA_REQUESTER_EMAIL, requester.email);
        i.putExtra(ReverPedidoActivity.EXTRA_TECHNICIAN, tech != null ? tech.name : "DTI");
        i.putExtra(ReverPedidoActivity.EXTRA_LOCATION, locationName);
        i.putExtra(ReverPedidoActivity.EXTRA_DEADLINE, deadline);
        i.putExtra(ReverPedidoActivity.EXTRA_EQUIPMENT_CODES, codes.toArray(new String[0]));
        startActivity(i);
    }
}
