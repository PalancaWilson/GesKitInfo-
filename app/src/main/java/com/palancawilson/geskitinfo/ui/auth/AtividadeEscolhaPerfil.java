package com.palancawilson.geskitinfo.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.lifecycle.ViewModelProvider;

import com.palancawilson.geskitinfo.R;
import com.palancawilson.geskitinfo.ui.base.AtividadeBase;
import com.palancawilson.geskitinfo.ui.main.AtividadePrincipal;
import com.palancawilson.geskitinfo.viewmodel.auth.EstadoAutenticacao;
import com.palancawilson.geskitinfo.viewmodel.auth.ModeloVisaoEscolhaPerfil;

/**
 * Seleção do perfil (Solicitante ou Técnico) após a entrada.
 */
public class AtividadeEscolhaPerfil extends AtividadeBase {

    private ModeloVisaoEscolhaPerfil modeloVisao;

    private boolean tecnico = false;

    private View cartaoSolicitante;
    private View cartaoTecnico;
    private TextView marcaSolicitante;
    private TextView marcaTecnico;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_escolha_perfil);
        vincularCabecalho("Escolha do perfil");

        modeloVisao = new ViewModelProvider(this).get(ModeloVisaoEscolhaPerfil.class);

        cartaoSolicitante = findViewById(R.id.cardSolicitante);
        cartaoTecnico = findViewById(R.id.cardTecnico);
        marcaSolicitante = findViewById(R.id.tvCheckSolicitante);
        marcaTecnico = findViewById(R.id.tvCheckTecnico);

        cartaoSolicitante.setOnClickListener(v -> selecionar(false));
        cartaoTecnico.setOnClickListener(v -> selecionar(true));

        findViewById(R.id.btnContinuarPerfil).setOnClickListener(v -> modeloVisao.confirmar(tecnico));

        selecionar(false);

        modeloVisao.obterEstado().observe(this, this::apresentar);
    }

    private void selecionar(boolean ehTecnico) {
        this.tecnico = ehTecnico;
        cartaoSolicitante.setBackgroundResource(ehTecnico ? R.drawable.bg_card : R.drawable.bg_card_selected);
        cartaoTecnico.setBackgroundResource(ehTecnico ? R.drawable.bg_card_selected : R.drawable.bg_card);

        marcaSolicitante.setText(ehTecnico ? "○" : "●");
        marcaSolicitante.setTextColor(getColor(ehTecnico ? R.color.gk_subtle : R.color.gk_primary));
        marcaTecnico.setText(ehTecnico ? "●" : "○");
        marcaTecnico.setTextColor(getColor(ehTecnico ? R.color.gk_primary : R.color.gk_subtle));
    }

    /** Reage ao resultado da escolha de perfil fornecido pelo ViewModel. */
    private void apresentar(EstadoAutenticacao estado) {
        if (!estado.sucesso) {
            mostrarMensagem(estado.mensagem);
            return;
        }
        Intent intencao = new Intent(this, AtividadePrincipal.class);
        intencao.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intencao);
        finish();
    }
}
