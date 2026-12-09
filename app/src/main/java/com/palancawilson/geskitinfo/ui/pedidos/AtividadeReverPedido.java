package com.palancawilson.geskitinfo.ui.pedidos;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.StyleSpan;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;

import com.palancawilson.geskitinfo.R;
import com.palancawilson.geskitinfo.data.model.Equipamento;
import com.palancawilson.geskitinfo.ui.base.AtividadeBase;
import com.palancawilson.geskitinfo.viewmodel.pedidos.EstadoReverPedido;
import com.palancawilson.geskitinfo.viewmodel.pedidos.ModeloVisaoReverPedido;

/**
 * Revisão de um pedido antes da confirmação.
 */
public class AtividadeReverPedido extends AtividadeBase {

    public static final String EXTRA_REQUESTER_EMAIL = "requester_email";
    public static final String EXTRA_TECHNICIAN = "technician";
    public static final String EXTRA_LOCATION = "local";
    public static final String EXTRA_DEADLINE = "deadline";
    public static final String EXTRA_EQUIPMENT_CODES = "equipment_codes";

    private ModeloVisaoReverPedido modeloVisao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rever_pedido);
        vincularCabecalho("Rever pedido");

        modeloVisao = new ViewModelProvider(this).get(ModeloVisaoReverPedido.class);
        modeloVisao.obterEstado().observe(this, this::apresentar);

        findViewById(R.id.btnBackEdit).setOnClickListener(v -> finish());
        findViewById(R.id.btnConfirmRever).setOnClickListener(v -> confirmar());

        modeloVisao.carregar(
                getIntent().getStringExtra(EXTRA_REQUESTER_EMAIL),
                getIntent().getStringExtra(EXTRA_TECHNICIAN),
                getIntent().getStringExtra(EXTRA_LOCATION),
                getIntent().getStringExtra(EXTRA_DEADLINE),
                getIntent().getStringArrayExtra(EXTRA_EQUIPMENT_CODES));
    }

    /** Desenha o resumo da revisão a partir do estado do ViewModel. */
    private void apresentar(EstadoReverPedido estado) {
        if (!estado.valido) {
            mostrarMensagem("Dados do pedido incompletos.");
            finish();
            return;
        }

        LinearLayout informacao = findViewById(R.id.listReverInfo);
        informacao.removeAllViews();
        addInfo(informacao, "Solicitante",
                estado.requerente.nome + " (" + estado.requerente.departamento + ")");
        addInfo(informacao, "Email", estado.requerente.email);
        addInfo(informacao, "Técnico", estado.tecnico);
        addInfo(informacao, "Local", estado.local);
        addInfo(informacao, "Devolver até", estado.prazo);

        LinearLayout lista = findViewById(R.id.listReverEquip);
        lista.removeAllViews();
        for (Equipamento equipamento : estado.equipamentos) {
            lista.addView(criarCartao(this, equipamento.codigo + " — " + equipamento.nome,
                    equipamento.tipo + " • " + equipamento.marca + " • " + equipamento.estadoConservacao));
        }
    }

    private void confirmar() {
        String codigo = modeloVisao.confirmar();
        if (codigo == null) return;

        Intent intencao = new Intent(this, AtividadeQrPedido.class);
        intencao.putExtra(AtividadeQrPedido.EXTRA_REQUEST_CODE, codigo);
        startActivity(intencao);
        finish();
    }

    private void addInfo(LinearLayout pai, String rotulo, String valor) {
        TextView tv = new TextView(this);
        SpannableStringBuilder texto = new SpannableStringBuilder();
        int inicio = texto.length();
        texto.append(rotulo);
        texto.setSpan(new StyleSpan(Typeface.BOLD), inicio, texto.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        texto.append("\n").append(valor == null ? "—" : valor);
        tv.setText(texto);
        tv.setTextSize(13f);
        tv.setTextColor(ContextCompat.getColor(this, R.color.gk_muted));
        tv.setPadding(0, dp(6), 0, dp(6));
        pai.addView(tv);
    }
}
