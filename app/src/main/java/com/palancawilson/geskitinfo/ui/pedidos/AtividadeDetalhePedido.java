package com.palancawilson.geskitinfo.ui.pedidos;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.StyleSpan;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;

import com.palancawilson.geskitinfo.R;
import com.palancawilson.geskitinfo.data.model.ItemPedido;
import com.palancawilson.geskitinfo.data.model.PedidoEmprestimo;
import com.palancawilson.geskitinfo.ui.base.AtividadeBase;
import com.palancawilson.geskitinfo.ui.equipamentos.AtividadeDevolucao;
import com.palancawilson.geskitinfo.ui.equipamentos.AtividadeDetalheEquipamento;
import com.palancawilson.geskitinfo.ui.equipamentos.AtividadeReceberDevolucao;
import com.palancawilson.geskitinfo.ui.repasse.AtividadeRepasse;
import com.palancawilson.geskitinfo.viewmodel.pedidos.EstadoDetalhePedido;
import com.palancawilson.geskitinfo.viewmodel.pedidos.ModeloVisaoDetalhePedido;

/**
 * Detalhe completo de um pedido e respetivas ações.
 */
public class AtividadeDetalhePedido extends AtividadeBase {

    public static final String EXTRA_REQUEST_CODE = "request_code";

    private ModeloVisaoDetalhePedido modeloVisao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_request_detail);
        vincularCabecalho("Detalhes do pedido");

        modeloVisao = new ViewModelProvider(this).get(ModeloVisaoDetalhePedido.class);
        modeloVisao.obterEstado().observe(this, this::apresentar);
        modeloVisao.carregar(getIntent().getStringExtra(EXTRA_REQUEST_CODE));
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (modeloVisao != null) modeloVisao.atualizar();
    }

    /** Desenha o pedido e as ações permitidas a partir do estado do ViewModel. */
    private void apresentar(EstadoDetalhePedido estado) {
        if (!estado.encontrado) {
            mostrarMensagem("Pedido não encontrado.");
            finish();
            return;
        }

        PedidoEmprestimo pedido = estado.pedido;

        ((TextView) findViewById(R.id.tvDetailCode)).setText("Pedido " + pedido.codigo);

        TextView tvEstado = findViewById(R.id.tvDetailStatus);
        tvEstado.setBackgroundResource(R.drawable.bg_chip);
        aplicarEstado(tvEstado, pedido);

        TextView tvNormal = findViewById(R.id.tvDetailNormal);
        tvNormal.setBackgroundResource(R.drawable.bg_chip);
        int fundoNormal = pedido.atrasada ? R.color.gk_atrasada_bg : R.color.gk_normal_bg;
        int corNormal = pedido.atrasada ? R.color.gk_atrasada : R.color.gk_normal;
        tvNormal.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this, fundoNormal)));
        tvNormal.setTextColor(ContextCompat.getColor(this, corNormal));
        tvNormal.setText(pedido.atrasada ? "ATRASADA" : "NORMAL");

        LinearLayout informacao = findViewById(R.id.listDetailInfo);
        informacao.removeAllViews();
        addInfo(informacao, "Data do pedido", pedido.criadoEm);
        addInfo(informacao, "Solicitante", pedido.nomeRequerente + " · " + pedido.departamento);
        addInfo(informacao, "Técnico", pedido.nomeTecnico);
        addInfo(informacao, "Prazo de devolução", pedido.prazoDevolucao);
        addInfo(informacao, "Local de devolução", pedido.notaLocal);
        if (pedido.levantadoEm != null) addInfo(informacao, "Levantamento", pedido.levantadoEm);
        if (pedido.nomeDestinoRepasse != null) {
            addInfo(informacao, "Repasse para", pedido.nomeDestinoRepasse);
            if (pedido.repassadoEm != null) addInfo(informacao, "Data do repasse", pedido.repassadoEm);
            if (pedido.modoRepasse != null) addInfo(informacao, "Modo do repasse", pedido.modoRepasse);
        }
        if (pedido.devolvidoEm != null) addInfo(informacao, "Devolução", pedido.devolvidoEm);
        if (pedido.recebidoPor != null) addInfo(informacao, "Recebido por", pedido.recebidoPor);

        LinearLayout listaEquipamentos = findViewById(R.id.listDetailEquip);
        listaEquipamentos.removeAllViews();
        for (int i = 0; i < pedido.itens.size(); i++) {
            ItemPedido item = pedido.itens.get(i);
            final int indice = i;
            String corpo = item.equipamento.tipo + " • " + item.equipamento.marca
                    + (item.tipoProblema != null ? "\nProblema: " + item.tipoProblema : "");
            TextView cartao = criarCartao(this,
                    item.equipamento.codigo + " — " + item.equipamento.nome, corpo);
            cartao.setOnClickListener(v -> {
                Intent intencao = new Intent(this, AtividadeDetalheEquipamento.class);
                intencao.putExtra(AtividadeDetalheEquipamento.EXTRA_EQUIPMENT_CODE, item.equipamento.codigo);
                intencao.putExtra(AtividadeDetalheEquipamento.EXTRA_REQUEST_CODE, pedido.codigo);
                intencao.putExtra(AtividadeDetalheEquipamento.EXTRA_ITEM_INDEX, indice);
                startActivity(intencao);
            });
            listaEquipamentos.addView(cartao);
        }

        LinearLayout listaEventos = findViewById(R.id.listDetailEvents);
        listaEventos.removeAllViews();
        if (pedido.eventos.isEmpty()) {
            listaEventos.addView(criarCartao(this, "Sem eventos registados.", ""));
        } else {
            for (String evento : pedido.eventos) {
                TextView tv = new TextView(this);
                tv.setText("•  " + evento);
                tv.setTextColor(ContextCompat.getColor(this, R.color.gk_text));
                tv.setTextSize(13f);
                tv.setBackgroundResource(R.drawable.bg_card);
                tv.setPadding(dp(14), dp(10), dp(14), dp(10));
                LinearLayout.LayoutParams parametros = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                parametros.bottomMargin = dp(8);
                tv.setLayoutParams(parametros);
                listaEventos.addView(tv);
            }
        }

        View btnDevolver = findViewById(R.id.btnDetailDevolver);
        View btnRepassar = findViewById(R.id.btnDetailRepassar);
        View btnReceber = findViewById(R.id.btnDetailReceber);
        View btnQr = findViewById(R.id.btnDetailQr);

        btnDevolver.setVisibility(estado.mostrarDevolver ? View.VISIBLE : View.GONE);
        btnRepassar.setVisibility(estado.mostrarRepassar ? View.VISIBLE : View.GONE);
        btnReceber.setVisibility(estado.mostrarReceber ? View.VISIBLE : View.GONE);
        btnQr.setVisibility(estado.mostrarQr ? View.VISIBLE : View.GONE);

        btnDevolver.setOnClickListener(v -> {
            Intent i = new Intent(this, AtividadeDevolucao.class);
            i.putExtra(AtividadeDevolucao.EXTRA_REQUEST_CODE, pedido.codigo);
            startActivity(i);
        });
        btnRepassar.setOnClickListener(v -> {
            Intent i = new Intent(this, AtividadeRepasse.class);
            i.putExtra(AtividadeRepasse.EXTRA_REQUEST_CODE, pedido.codigo);
            startActivity(i);
        });
        btnReceber.setOnClickListener(v -> {
            Intent i = new Intent(this, AtividadeReceberDevolucao.class);
            i.putExtra(AtividadeReceberDevolucao.EXTRA_REQUEST_CODE, pedido.codigo);
            startActivity(i);
        });
        btnQr.setOnClickListener(v -> {
            Intent i = new Intent(this, AtividadeQrPedido.class);
            i.putExtra(AtividadeQrPedido.EXTRA_REQUEST_CODE, pedido.codigo);
            startActivity(i);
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
