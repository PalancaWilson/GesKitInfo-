package com.palancawilson.geskitinfo.ui.common;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.LinearLayout;

import androidx.lifecycle.ViewModelProvider;

import com.palancawilson.geskitinfo.R;
import com.palancawilson.geskitinfo.ui.base.AtividadeBase;
import com.palancawilson.geskitinfo.viewmodel.common.EstadoLeitorCodigo;
import com.palancawilson.geskitinfo.viewmodel.common.ModeloVisaoLeitorCodigo;
import com.palancawilson.geskitinfo.viewmodel.common.SugestaoCodigo;

/**
 * Leitura/inserção manual de códigos de pedido, equipamento ou repasse.
 */
public class AtividadeLeitorCodigo extends AtividadeBase {

    public static final String EXTRA_KIND = "kind";
    public static final String EXTRA_TITLE = "title";
    public static final String EXTRA_RESULT = "scan_result";

    public static final String KIND_REQUEST = "REQUEST";
    public static final String KIND_EQUIPMENT = "EQUIPMENT";
    public static final String KIND_FORWARD = "FORWARD";
    public static final String KIND_ANY = "ANY";

    private EditText campoCodigo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scanner);

        String titulo = getIntent().getStringExtra(EXTRA_TITLE);
        vincularCabecalho(titulo != null ? titulo : "Ler código");

        campoCodigo = findViewById(R.id.etScanCode);
        findViewById(R.id.btnScanConfirm).setOnClickListener(v -> confirmar());

        ModeloVisaoLeitorCodigo modeloVisao = new ViewModelProvider(this).get(ModeloVisaoLeitorCodigo.class);
        modeloVisao.obterEstado().observe(this, this::apresentar);
        modeloVisao.carregar(getIntent().getStringExtra(EXTRA_KIND));
    }

    /** Desenha as sugestões de código fornecidas pelo ViewModel. */
    private void apresentar(EstadoLeitorCodigo estado) {
        LinearLayout lista = findViewById(R.id.listSuggestions);
        lista.removeAllViews();
        for (SugestaoCodigo sugestao : estado.sugestoes) {
            android.widget.TextView cartao = criarCartao(this, sugestao.rotulo, "Código: " + sugestao.codigo);
            cartao.setOnClickListener(v -> {
                campoCodigo.setText(sugestao.codigo);
                confirmar();
            });
            lista.addView(cartao);
        }
    }

    private void confirmar() {
        String codigo = campoCodigo.getText() != null ? campoCodigo.getText().toString().trim() : "";
        if (codigo.isEmpty()) {
            mostrarMensagem("Introduza ou seleccione um código.");
            return;
        }
        Intent dados = new Intent();
        dados.putExtra(EXTRA_RESULT, codigo);
        setResult(RESULT_OK, dados);
        finish();
    }
}
