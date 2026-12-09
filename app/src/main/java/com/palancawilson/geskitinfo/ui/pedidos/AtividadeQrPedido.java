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
import com.palancawilson.geskitinfo.data.model.PedidoEmprestimo;
import com.palancawilson.geskitinfo.ui.base.AtividadeBase;
import com.palancawilson.geskitinfo.ui.main.AtividadePrincipal;
import com.palancawilson.geskitinfo.viewmodel.pedidos.EstadoQrPedido;
import com.palancawilson.geskitinfo.viewmodel.pedidos.ModeloVisaoQrPedido;

/**
 * Apresentação do código QR do pedido para leitura.
 */
public class AtividadeQrPedido extends AtividadeBase {

    public static final String EXTRA_REQUEST_CODE = "request_code";

    private ModeloVisaoQrPedido modeloVisao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_qr_pedido);
        vincularCabecalho("QR do pedido");

        modeloVisao = new ViewModelProvider(this).get(ModeloVisaoQrPedido.class);
        modeloVisao.obterEstado().observe(this, this::apresentar);
        modeloVisao.carregar(getIntent().getStringExtra(EXTRA_REQUEST_CODE));
    }

    /** Desenha o QR a partir do estado fornecido pelo ViewModel. */
    private void apresentar(EstadoQrPedido estado) {
        if (!estado.encontrado) {
            mostrarMensagem("Pedido não encontrado.");
            finish();
            return;
        }

        PedidoEmprestimo pedido = estado.pedido;

        ((TextView) findViewById(R.id.tvQrCode)).setText(pedido.codigo);
        ((TextView) findViewById(R.id.tvQrRequester))
                .setText(pedido.nomeRequerente + " · " + pedido.departamento);

        LinearLayout informacao = findViewById(R.id.listQrInfo);
        informacao.removeAllViews();
        addInfo(informacao, "Técnico", pedido.nomeTecnico);
        addInfo(informacao, "Local", pedido.notaLocal);
        addInfo(informacao, "Devolver até", pedido.prazoDevolucao);
        addInfo(informacao, "Equipamentos", String.valueOf(pedido.itens.size()));

        findViewById(R.id.btnQrConcluir).setOnClickListener(v -> {
            Intent intencao = new Intent(this, AtividadePrincipal.class);
            intencao.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intencao);
            finish();
        });
        findViewById(R.id.btnQrDetalhes).setOnClickListener(v -> {
            Intent intencao = new Intent(this, AtividadeDetalhePedido.class);
            intencao.putExtra(AtividadeDetalhePedido.EXTRA_REQUEST_CODE, pedido.codigo);
            startActivity(intencao);
        });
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
