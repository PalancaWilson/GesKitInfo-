package com.palancawilson.geskitinfo.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.textfield.TextInputEditText;
import com.palancawilson.geskitinfo.R;
import com.palancawilson.geskitinfo.ui.main.AtividadePrincipal;
import com.palancawilson.geskitinfo.viewmodel.auth.EstadoAutenticacao;
import com.palancawilson.geskitinfo.viewmodel.auth.ModeloVisaoEntrada;

/**
 * Autenticação do utilizador: valida credenciais e inicia a sessão.
 */
public class AtividadeEntrada extends AppCompatActivity {

    private ModeloVisaoEntrada modeloVisao;
    private TextView tvErro;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        modeloVisao = new ViewModelProvider(this).get(ModeloVisaoEntrada.class);

        TextInputEditText campoEmail = findViewById(R.id.etEmail);
        TextInputEditText campoSenha = findViewById(R.id.etPassword);
        tvErro = findViewById(R.id.tvLoginError);

        findViewById(R.id.btnLogin).setOnClickListener(v -> {
            String email = campoEmail.getText() != null ? campoEmail.getText().toString().trim() : "";
            String senha = campoSenha.getText() != null ? campoSenha.getText().toString().trim() : "";
            modeloVisao.autenticar(email, senha);
        });

        findViewById(R.id.btnGoogle).setOnClickListener(v ->
                startActivity(new Intent(this, AtividadeEscolhaPerfil.class)));

        findViewById(R.id.tvGoRegister).setOnClickListener(v ->
                startActivity(new Intent(this, AtividadeRegisto.class)));

        findViewById(R.id.tvForgot).setOnClickListener(v ->
                Toast.makeText(this, "Recuperação de palavra-passe (simulada). Contacte o DTI.",
                        Toast.LENGTH_SHORT).show());

        modeloVisao.obterEstado().observe(this, this::apresentar);
    }

    /** Reage ao resultado da autenticação fornecido pelo ViewModel. */
    private void apresentar(EstadoAutenticacao estado) {
        if (estado.sucesso) {
            tvErro.setVisibility(View.GONE);
            abrirPrincipal();
        } else {
            tvErro.setText(estado.mensagem);
            tvErro.setVisibility(View.VISIBLE);
        }
    }

    private void abrirPrincipal() {
        startActivity(new Intent(this, AtividadePrincipal.class));
        finish();
    }
}
