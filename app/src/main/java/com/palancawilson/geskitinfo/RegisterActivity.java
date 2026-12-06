package com.palancawilson.geskitinfo;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;

import com.google.android.material.textfield.TextInputEditText;
import com.palancawilson.geskitinfo.data.User;
import com.palancawilson.geskitinfo.data.repository.Repositories;
import com.palancawilson.geskitinfo.ui.BaseActivity;

public class RegisterActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        bindHeader("Registo de utilizador");

        Spinner spinner = findViewById(R.id.spinnerDepartment);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, Repositories.get().getDepartments());
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);

        TextInputEditText etName = findViewById(R.id.etRegName);
        TextInputEditText etEmail = findViewById(R.id.etRegEmail);
        TextInputEditText etPass = findViewById(R.id.etRegPassword);
        TextInputEditText etPass2 = findViewById(R.id.etRegPassword2);
        TextView tvError = findViewById(R.id.tvRegError);

        findViewById(R.id.btnRegister).setOnClickListener(v -> {
            String name = text(etName);
            String email = text(etEmail);
            String pass = text(etPass);
            String pass2 = text(etPass2);
            String dept = spinner.getSelectedItem() != null ? spinner.getSelectedItem().toString() : "";

            if (name.isEmpty() || email.isEmpty() || pass.isEmpty()) {
                showError(tvError, "Preencha nome, email e palavra-passe.");
                return;
            }
            if (!email.contains("@")) {
                showError(tvError, "Introduza um email válido.");
                return;
            }
            if (!pass.equals(pass2)) {
                showError(tvError, "As palavras-passe não coincidem.");
                return;
            }
            if (Repositories.get().emailExists(email)) {
                showError(tvError, "Este email já está registado.");
                return;
            }

            User u = Repositories.get().addUser(name, email, dept, pass);
            Repositories.get().setCurrentUser(u);
            Repositories.get().addNotification("Conta criada para " + name + " (" + dept + ").");
            toast("Registo efectuado com sucesso.");
            startActivity(new Intent(this, MainActivity.class));
            finish();
        });

        findViewById(R.id.btnRegisterGoogle).setOnClickListener(v ->
                toast("Registo com Google (simulado)."));

        findViewById(R.id.tvGoLogin).setOnClickListener(v -> finish());
    }

    private String text(TextInputEditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }

    private void showError(TextView tv, String msg) {
        tv.setText(msg);
        tv.setVisibility(View.VISIBLE);
    }
}
