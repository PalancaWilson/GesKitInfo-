package com.palancawilson.geskitinfo.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.textfield.TextInputEditText;
import com.palancawilson.geskitinfo.R;
import com.palancawilson.geskitinfo.ui.base.AtividadeBase;
import com.palancawilson.geskitinfo.ui.main.AtividadePrincipal;
import com.palancawilson.geskitinfo.viewmodel.auth.EstadoAutenticacao;
import com.palancawilson.geskitinfo.viewmodel.auth.ModeloVisaoRegisto;

/**
 * Criação de conta para novos solicitantes.
 */
public class AtividadeRegisto extends AtividadeBase {

    private ModeloVisaoRegisto modeloVisao;
    private TextView tvErro;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        vincularCabecalho("Registo de utilizador");

        modeloVisao = new ViewModelProvider(this).get(ModeloVisaoRegisto.class);

        Spinner seletor = findViewById(R.id.spinnerDepartment);
        ArrayAdapter<String> adaptador = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, modeloVisao.obterDepartamentos());
        adaptador.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        seletor.setAdapter(adaptador);

        TextInputEditText campoNome = findViewById(R.id.etRegName);
        TextInputEditText campoEmail = findViewById(R.id.etRegEmail);
        TextInputEditText campoSenha = findViewById(R.id.etRegPassword);
        TextInputEditText campoConfirmacao = findViewById(R.id.etRegPassword2);
        tvErro = findViewById(R.id.tvRegError);

        findViewById(R.id.btnRegister).setOnClickListener(v -> {
            String nome = texto(campoNome);
            String email = texto(campoEmail);
            String senha = campoSenha.getText() != null ? campoSenha.getText().toString() : "";
            String confirmacao = campoConfirmacao.getText() != null ? campoConfirmacao.getText().toString() : "";
            String departamento = seletor.getSelectedItem() != null
                    ? seletor.getSelectedItem().toString() : "";
            modeloVisao.registar(nome, email, senha, confirmacao, departamento);
        });

        findViewById(R.id.btnRegisterGoogle).setOnClickListener(v ->
                new androidx.appcompat.app.AlertDialog.Builder(this)
                        .setTitle("Registo com Google")
                        .setMessage("Funcionalidade pendente de configuração pelo DTI.")
                        .setPositiveButton("Fechar", null)
                        .show());

        findViewById(R.id.tvGoLogin).setOnClickListener(v -> finish());

        modeloVisao.obterEstado().observe(this, this::apresentar);
    }

    /** Reage ao resultado do registo fornecido pelo ViewModel. */
    private void apresentar(EstadoAutenticacao estado) {
        if (estado.sucesso) {
            mostrarMensagem(estado.mensagem);
            startActivity(new Intent(this, AtividadePrincipal.class));
            finish();
        } else {
            tvErro.setText(estado.mensagem);
            tvErro.setVisibility(View.VISIBLE);
        }
    }

    private String texto(TextInputEditText campo) {
        return campo.getText() != null ? campo.getText().toString().trim() : "";
    }
}
