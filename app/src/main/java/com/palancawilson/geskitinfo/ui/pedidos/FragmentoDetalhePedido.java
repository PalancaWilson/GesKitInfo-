package com.palancawilson.geskitinfo.ui.pedidos;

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
import com.palancawilson.geskitinfo.ui.base.FragmentoBase;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.navigation.fragment.NavHostFragment;
import com.palancawilson.geskitinfo.viewmodel.pedidos.EstadoDetalhePedido;
import com.palancawilson.geskitinfo.viewmodel.pedidos.ModeloVisaoDetalhePedido;

/**
 * Detalhe completo de um pedido e respetivas ações.
 */
public class FragmentoDetalhePedido extends FragmentoBase {

    public static final String EXTRA_REQUEST_CODE = "request_code";

    private View raiz;
    private ModeloVisaoDetalhePedido modeloVisao;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.activity_request_detail, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        this.raiz = view;
        super.onViewCreated(view, savedInstanceState);
        vincularCabecalho(view, "Detalhes do pedido");

        modeloVisao = new ViewModelProvider(this).get(ModeloVisaoDetalhePedido.class);
        modeloVisao.obterEstado().observe(getViewLifecycleOwner(), this::apresentar);
        modeloVisao.carregar((getArguments() != null ? getArguments().getString(EXTRA_REQUEST_CODE) : null));
    }

    @Override
    public void onResume() {
        super.onResume();
        if (modeloVisao != null) modeloVisao.atualizar();
    }

    /** Desenha o pedido e as ações permitidas a partir do estado do ViewModel. */
    private void apresentar(EstadoDetalhePedido estado) {
        if (!estado.encontrado) {
            mostrarMensagem("Pedido não encontrado.");
            NavHostFragment.findNavController(this).popBackStack();
            return;
        }

        PedidoEmprestimo pedido = estado.pedido;

        ((TextView) raiz.findViewById(R.id.tvDetailCode)).setText("Pedido " + pedido.codigo);

        TextView tvEstado = raiz.findViewById(R.id.tvDetailStatus);
        tvEstado.setBackgroundResource(R.drawable.bg_chip);
        aplicarEstado(tvEstado, pedido);

        TextView tvNormal = raiz.findViewById(R.id.tvDetailNormal);
        tvNormal.setBackgroundResource(R.drawable.bg_chip);
        int fundoNormal = pedido.atrasada ? R.color.gk_atrasada_bg : R.color.gk_normal_bg;
        int corNormal = pedido.atrasada ? R.color.gk_atrasada : R.color.gk_normal;
        tvNormal.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(requireContext(), fundoNormal)));
        tvNormal.setTextColor(ContextCompat.getColor(requireContext(), corNormal));
        tvNormal.setText(pedido.atrasada ? "ATRASADA" : "NORMAL");

        LinearLayout informacao = raiz.findViewById(R.id.listDetailInfo);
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

        LinearLayout listaEquipamentos = raiz.findViewById(R.id.listDetailEquip);
        listaEquipamentos.removeAllViews();
        for (int i = 0; i < pedido.itens.size(); i++) {
            ItemPedido item = pedido.itens.get(i);
            final int indice = i;
            String corpo = item.equipamento.tipo + " • " + item.equipamento.marca
                    + (item.tipoProblema != null ? "\nProblema: " + item.tipoProblema : "");
            TextView cartao = criarCartao(requireContext(),
                    item.equipamento.codigo + " — " + item.equipamento.nome, corpo);
            cartao.setOnClickListener(v -> {
                Bundle b = new Bundle();
                b.putString("equipment_code", item.equipamento.codigo);
                b.putString("request_code", pedido.codigo);
                b.putInt("item_index", indice);
                NavHostFragment.findNavController(this).navigate(R.id.action_detalhe_to_equipamento, b);
            });
            listaEquipamentos.addView(cartao);
        }

        LinearLayout listaEventos = raiz.findViewById(R.id.listDetailEvents);
        listaEventos.removeAllViews();
        if (pedido.eventos.isEmpty()) {
            listaEventos.addView(criarCartao(requireContext(), "Sem eventos registados.", ""));
        } else {
            for (String evento : pedido.eventos) {
                TextView tv = new TextView(requireContext());
                tv.setText("•  " + evento);
                tv.setTextColor(ContextCompat.getColor(requireContext(), R.color.gk_text));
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

        View btnDevolver = raiz.findViewById(R.id.btnDetailDevolver);
        View btnRepassar = raiz.findViewById(R.id.btnDetailRepassar);
        View btnReceber = raiz.findViewById(R.id.btnDetailReceber);
        View btnQr = raiz.findViewById(R.id.btnDetailQr);

        btnDevolver.setVisibility(estado.mostrarDevolver ? View.VISIBLE : View.GONE);
        btnRepassar.setVisibility(estado.mostrarRepassar ? View.VISIBLE : View.GONE);
        btnReceber.setVisibility(estado.mostrarReceber ? View.VISIBLE : View.GONE);
        btnQr.setVisibility(estado.mostrarQr ? View.VISIBLE : View.GONE);

        btnDevolver.setOnClickListener(v -> {
            Bundle b = new Bundle();
            b.putString("request_code", pedido.codigo);
            NavHostFragment.findNavController(this).navigate(R.id.action_detalhe_to_devolucao, b);
        });
        btnRepassar.setOnClickListener(v -> {
            Bundle b = new Bundle();
            b.putString("request_code", pedido.codigo);
            NavHostFragment.findNavController(this).navigate(R.id.action_detalhe_to_repasse, b);
        });
        btnReceber.setOnClickListener(v -> {
            Bundle b = new Bundle();
            b.putString("request_code", pedido.codigo);
            NavHostFragment.findNavController(this).navigate(R.id.action_detalhe_to_receber_devolucao, b);
        });
        btnQr.setOnClickListener(v -> {
            Bundle b = new Bundle();
            b.putString("request_code", pedido.codigo);
            NavHostFragment.findNavController(this).navigate(R.id.action_detalhe_to_qr, b);
        });
    }

    private void addInfo(LinearLayout pai, String rotulo, String valor) {
        TextView tv = new TextView(requireContext());
        SpannableStringBuilder texto = new SpannableStringBuilder();
        int inicio = texto.length();
        texto.append(rotulo);
        texto.setSpan(new StyleSpan(Typeface.BOLD), inicio, texto.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        texto.append("\n").append(valor == null ? "—" : valor);
        tv.setText(texto);
        tv.setTextSize(13f);
        tv.setTextColor(ContextCompat.getColor(requireContext(), R.color.gk_muted));
        tv.setPadding(0, dp(6), 0, dp(6));
        pai.addView(tv);
    }
}
