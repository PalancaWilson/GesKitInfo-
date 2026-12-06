package com.palancawilson.geskitinfo;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import com.palancawilson.geskitinfo.data.User;
import com.palancawilson.geskitinfo.data.repository.Repositories;
import com.palancawilson.geskitinfo.ui.BaseActivity;

public class EscolhaPerfilActivity extends BaseActivity {

    private boolean tecnico = false;

    private View cardSolicitante;
    private View cardTecnico;
    private TextView checkSolicitante;
    private TextView checkTecnico;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_escolha_perfil);
        bindHeader("Escolha do perfil");

        cardSolicitante = findViewById(R.id.cardSolicitante);
        cardTecnico = findViewById(R.id.cardTecnico);
        checkSolicitante = findViewById(R.id.tvCheckSolicitante);
        checkTecnico = findViewById(R.id.tvCheckTecnico);

        cardSolicitante.setOnClickListener(v -> select(false));
        cardTecnico.setOnClickListener(v -> select(true));

        findViewById(R.id.btnContinuarPerfil).setOnClickListener(v -> continuar());

        select(false);
    }

    private void select(boolean tecnico) {
        this.tecnico = tecnico;
        cardSolicitante.setBackgroundResource(tecnico ? R.drawable.bg_card : R.drawable.bg_card_selected);
        cardTecnico.setBackgroundResource(tecnico ? R.drawable.bg_card_selected : R.drawable.bg_card);

        checkSolicitante.setText(tecnico ? "○" : "●");
        checkSolicitante.setTextColor(getColor(tecnico ? R.color.gk_subtle : R.color.gk_primary));
        checkTecnico.setText(tecnico ? "●" : "○");
        checkTecnico.setTextColor(getColor(tecnico ? R.color.gk_primary : R.color.gk_subtle));
    }

    private void continuar() {
        User user = Repositories.get().findUserByEmail(
                tecnico ? "joao.pedro@isptec.co.ao" : "maria.santos@isptec.co.ao");
        if (user == null) {
            toast("Perfil indisponível.");
            return;
        }
        Repositories.get().setCurrentUser(user);
        Intent i = new Intent(this, MainActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
        finish();
    }
}
