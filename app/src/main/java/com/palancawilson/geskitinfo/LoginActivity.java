package com.palancawilson.geskitinfo;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.palancawilson.geskitinfo.data.User;
import com.palancawilson.geskitinfo.data.repository.Repositories;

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
            User u = Repositories.get().findUserByEmail(email);
            if (u == null || !pass.equals(u.password)) {
                tvError.setText("Credenciais inválidas. Verifique o email e a palavra-passe.");
                tvError.setVisibility(View.VISIBLE);
                return;
            }
            tvError.setVisibility(View.GONE);
            Repositories.get().setCurrentUser(u);
            openMain();
        });

        findViewById(R.id.btnGoogle).setOnClickListener(v ->
                startActivity(new Intent(this, EscolhaPerfilActivity.class)));

        findViewById(R.id.btnDemoSolicitante).setOnClickListener(v -> {
            Repositories.get().setCurrentUser(Repositories.get().getUsers().get(0)); // Maria
            openMain();
        });

        findViewById(R.id.btnDemoTecnico).setOnClickListener(v -> {
            Repositories.get().setCurrentUser(Repositories.get().findUserByEmail("joao.pedro@isptec.co.ao"));
            openMain();
        });

        findViewById(R.id.tvGoRegister).setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));

        findViewById(R.id.tvForgot).setOnClickListener(v ->
                Toast.makeText(this, "Recuperação de palavra-passe (simulada). Contacte o DTI.", Toast.LENGTH_SHORT).show());
    }

    private void openMain() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
