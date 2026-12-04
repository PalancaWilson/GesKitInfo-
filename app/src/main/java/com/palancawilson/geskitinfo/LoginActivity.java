package com.palancawilson.geskitinfo;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.palancawilson.geskitinfo.store.AppState;

public class LoginActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        TextInputEditText etEmail = findViewById(R.id.etEmail);
        TextInputEditText etPassword = findViewById(R.id.etPassword);
        TextView tvError = findViewById(R.id.tvLoginError);

        findViewById(R.id.btnLogin).setOnClickListener(v -> {
            String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
            String pass = etPassword.getText() != null ? etPassword.getText().toString().trim() : "";
            if (email.isEmpty() || pass.isEmpty()) {
                tvError.setText("Preencha email e palavra-passe.");
                tvError.setVisibility(View.VISIBLE);
                return;
            }
            tvError.setVisibility(View.GONE);
            Toast.makeText(this, "Simulação: login aceite", Toast.LENGTH_SHORT).show();
        });

        findViewById(R.id.btnGoogle).setOnClickListener(v ->
                Toast.makeText(this, "Simulação: Entrar com Google", Toast.LENGTH_SHORT).show());

        findViewById(R.id.btnDemoSolicitante).setOnClickListener(v -> {
            AppState.get().currentUser = AppState.get().users.get(0); // Maria
            startActivity(new Intent(this, MainActivity.class));
            finish();
        });

        findViewById(R.id.btnDemoTecnico).setOnClickListener(v -> {
            AppState.get().currentUser = AppState.get().users.get(2); // João
            startActivity(new Intent(this, MainActivity.class));
            finish();
        });

        findViewById(R.id.tvGoRegister).setOnClickListener(v ->
                Toast.makeText(this, "Registo (simulado) — Nome de utilizador já existe (exemplo)", Toast.LENGTH_LONG).show());
    }
}
