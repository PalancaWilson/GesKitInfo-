package com.palancawilson.geskitinfo.ui.locais;
import com.palancawilson.geskitinfo.R;

import android.os.Bundle;
import android.widget.TextView;

import com.palancawilson.geskitinfo.ui.base.AtividadeBase;

/**
 * Confirmação de que um local foi registado ou atualizado.
 */
public class AtividadeLocalAtualizado extends AtividadeBase {

    public static final String EXTRA_NAME = "local_name";
    public static final String EXTRA_DETAILS = "local_details";
    public static final String EXTRA_IS_NEW = "local_is_new";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_local_atualizado);
        vincularCabecalho("Gerir locais");

        boolean isNew = getIntent().getBooleanExtra(EXTRA_IS_NEW, false);
        ((TextView) findViewById(R.id.tvLocalTitulo))
                .setText(isNew ? "Local adicionado" : "Local atualizado");
        ((TextView) findViewById(R.id.tvLocalMsg)).setText(isNew
                ? "O novo local foi registado com sucesso."
                : "Os dados do local foram guardados com sucesso.");
        ((TextView) findViewById(R.id.tvLocalName))
                .setText(getIntent().getStringExtra(EXTRA_NAME));
        ((TextView) findViewById(R.id.tvLocalDetails))
                .setText(getIntent().getStringExtra(EXTRA_DETAILS));

        findViewById(R.id.btnLocalVoltar).setOnClickListener(v -> finish());
    }
}
