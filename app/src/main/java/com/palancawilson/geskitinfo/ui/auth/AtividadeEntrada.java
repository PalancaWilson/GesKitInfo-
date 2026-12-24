package com.palancawilson.geskitinfo.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.textfield.TextInputEditText;
import com.palancawilson.geskitinfo.R;
import com.palancawilson.geskitinfo.ui.main.AtividadePrincipal;
import com.palancawilson.geskitinfo.viewmodel.auth.EstadoAutenticacao;
import com.palancawilson.geskitinfo.viewmodel.auth.ModeloVisaoEntrada;

/** Autenticação do utilizador: valida credenciais e inicia a sessão. */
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

        findViewById(R.id.btnGoogle).setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle("Entrar com Google")
                .setMessage("Funcionalidade pendente de configuração pelo DTI.")
                .setPositiveButton("Fechar", null)
                .show());

        findViewById(R.id.tvGoRegister).setOnClickListener(v ->
                startActivity(new Intent(this, AtividadeRegisto.class)));

        findViewById(R.id.tvForgot).setOnClickListener(v -> recuperarPalavraPasse(campoEmail));

        modeloVisao.obterEstado().observe(this, this::apresentar);
        modeloVisao.obterMensagemRecuperacao().observe(this, mensagem ->
                new AlertDialog.Builder(this)
                        .setTitle("Recuperação de palavra-passe")
                        .setMessage(mensagem)
                        .setPositiveButton("Fechar", null)
                        .show());
    }

    private void recuperarPalavraPasse(TextInputEditText campoEmail) {
        EditText entrada = new EditText(this);
        entrada.setHint("Email");
        entrada.setInputType(InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        if (campoEmail.getText() != null) entrada.setText(campoEmail.getText().toString().trim());
        int margem = Math.round(16 * getResources().getDisplayMetrics().density);
        entrada.setPadding(margem, margem, margem, 0);
        new AlertDialog.Builder(this)
                .setTitle("Recuperar palavra-passe")
                .setMessage("Indique o email da conta para receber as instruções.")
                .setView(entrada)
                .setPositiveButton("Enviar", (d, w) -> modeloVisao.recuperarPalavraPasse(entrada.getText().toString()))
                .setNegativeButton("Cancelar", null)
                .show();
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
