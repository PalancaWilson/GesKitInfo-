package com.palancawilson.geskitinfo.ui.home;

import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.palancawilson.geskitinfo.R;
import com.palancawilson.geskitinfo.data.model.ItemPedido;
import com.palancawilson.geskitinfo.data.model.PedidoEmprestimo;
import com.palancawilson.geskitinfo.ui.equipamentos.AtividadeAdicionarEquipamento;
import com.palancawilson.geskitinfo.ui.equipamentos.AtividadeReceberDevolucao;
import com.palancawilson.geskitinfo.ui.main.AtividadePrincipal;
import com.palancawilson.geskitinfo.ui.notificacoes.AtividadeNotificacoes;
import com.palancawilson.geskitinfo.ui.pedidos.AtividadeDetalhePedido;
import com.palancawilson.geskitinfo.ui.pedidos.AtividadeNovoPedido;
import com.palancawilson.geskitinfo.viewmodel.home.EstadoInicioTecnico;
import com.palancawilson.geskitinfo.viewmodel.home.ModeloVisaoInicioTecnico;

/**
 * Início do técnico: indicadores e gestão de pedidos.
 */
public class FragmentoInicioTecnico extends Fragment {

    private ModeloVisaoInicioTecnico modeloVisao;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home_tecnico, container, false);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (modeloVisao != null) modeloVisao.atualizar();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        modeloVisao = new ViewModelProvider(this).get(ModeloVisaoInicioTecnico.class);

        view.findViewById(R.id.cardRegistar).setOnClickListener(v ->
                startActivity(new Intent(getActivity(), AtividadeNovoPedido.class)));
        view.findViewById(R.id.cardReceber).setOnClickListener(v ->
                startActivity(new Intent(getActivity(), AtividadeReceberDevolucao.class)));
        view.findViewById(R.id.cardAdicionarEquip).setOnClickListener(v ->
                startActivity(new Intent(getActivity(), AtividadeAdicionarEquipamento.class)));
        view.findViewById(R.id.cardGerirLocais).setOnClickListener(v -> selecionarAba(R.id.nav_locais));
        view.findViewById(R.id.cardHistorico).setOnClickListener(v -> selecionarAba(R.id.nav_pedidos));
        view.findViewById(R.id.tvVerTodosTec).setOnClickListener(v -> selecionarAba(R.id.nav_pedidos));
        view.findViewById(R.id.btnHomeNotificacoes).setOnClickListener(v ->
                startActivity(new Intent(getActivity(), AtividadeNotificacoes.class)));

        modeloVisao.obterEstado().observe(getViewLifecycleOwner(), this::apresentar);
    }

    private void selecionarAba(int id) {
        if (getActivity() instanceof AtividadePrincipal) {
            ((AtividadePrincipal) getActivity()).selectTab(id);
        }
    }

    /** Desenha o ecrã a partir do estado imutável fornecido pelo ViewModel. */
    private void apresentar(EstadoInicioTecnico estado) {
        View view = getView();
        if (view == null) return;

        ((TextView) view.findViewById(R.id.tvGreetingTec)).setText(estado.saudacao);
        ((TextView) view.findViewById(R.id.tvDeptTec)).setText(estado.subtitulo);

        ((TextView) view.findViewById(R.id.tvStatPendentes)).setText(String.valueOf(estado.totalPendentes));
        ((TextView) view.findViewById(R.id.tvStatAtrasados)).setText(String.valueOf(estado.totalAtrasados));
        ((TextView) view.findViewById(R.id.tvStatDevolvidos)).setText(String.valueOf(estado.totalDevolvidos));

        LinearLayout lista = view.findViewById(R.id.listRecentTec);
        lista.removeAllViews();

        if (estado.recentes.isEmpty()) {
            TextView vazio = new TextView(requireContext());
            vazio.setText("Ainda não existem pedidos registados.");
            vazio.setTextColor(ContextCompat.getColor(requireContext(), R.color.gk_muted));
            lista.addView(vazio);
            return;
        }

        for (PedidoEmprestimo pedido : estado.recentes) {
            lista.addView(criarCartao(pedido));
        }
    }

    private View criarCartao(PedidoEmprestimo pedido) {
        Context contexto = requireContext();
        LinearLayout cartao = new LinearLayout(contexto);
        cartao.setOrientation(LinearLayout.VERTICAL);
        cartao.setBackgroundResource(R.drawable.bg_card);
        cartao.setPadding(dp(16), dp(14), dp(16), dp(14));
        LinearLayout.LayoutParams parametros = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        parametros.bottomMargin = dp(10);
        cartao.setLayoutParams(parametros);

        LinearLayout topo = new LinearLayout(contexto);
        topo.setOrientation(LinearLayout.HORIZONTAL);
        topo.setGravity(Gravity.CENTER_VERTICAL);

        TextView codigo = new TextView(contexto);
        codigo.setText(pedido.codigo);
        codigo.setTextSize(15f);
        codigo.setTypeface(Typeface.DEFAULT_BOLD);
        codigo.setTextColor(ContextCompat.getColor(contexto, R.color.gk_text));
        codigo.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        topo.addView(codigo);

        TextView etiqueta = new TextView(contexto);
        etiqueta.setTextSize(10f);
        etiqueta.setTypeface(Typeface.DEFAULT_BOLD);
        etiqueta.setPadding(dp(10), dp(4), dp(10), dp(4));
        etiqueta.setBackgroundResource(R.drawable.bg_chip);
        aplicarEtiqueta(etiqueta, pedido);
        topo.addView(etiqueta);
        cartao.addView(topo);

        TextView detalhe = new TextView(contexto);
        detalhe.setText(resumir(pedido) + "\n" + pedido.nomeRequerente + " • " + pedido.departamento);
        detalhe.setTextSize(13f);
        detalhe.setTextColor(ContextCompat.getColor(contexto, R.color.gk_muted));
        detalhe.setPadding(0, dp(6), 0, 0);
        cartao.addView(detalhe);

        cartao.setOnClickListener(v -> {
            Intent intencao = new Intent(getActivity(), AtividadeDetalhePedido.class);
            intencao.putExtra(AtividadeDetalhePedido.EXTRA_REQUEST_CODE, pedido.codigo);
            startActivity(intencao);
        });
        return cartao;
    }

    private String resumir(PedidoEmprestimo pedido) {
        StringBuilder texto = new StringBuilder();
        for (ItemPedido item : pedido.itens) {
            if (texto.length() > 0) texto.append(", ");
            texto.append(item.equipamento.nome);
        }
        return texto.length() == 0 ? "Sem equipamentos" : texto.toString();
    }

    private void aplicarEtiqueta(TextView etiqueta, PedidoEmprestimo pedido) {
        int fundo;
        int cor;
        if (pedido.atrasada && pedido.estaPendente()) {
            fundo = R.color.gk_atrasada_bg;
            cor = R.color.gk_atrasada;
        } else {
            switch (pedido.estado) {
                case DEVOLVIDO:
                    fundo = R.color.gk_devolvido_bg;
                    cor = R.color.gk_devolvido;
                    break;
                case REPASSADO:
                    fundo = R.color.gk_repassado_bg;
                    cor = R.color.gk_repassado;
                    break;
                case ARQUIVADO:
                    fundo = R.color.gk_arquivado_bg;
                    cor = R.color.gk_arquivado;
                    break;
                default:
                    fundo = R.color.gk_pendente_bg;
                    cor = R.color.gk_pendente;
            }
        }
        etiqueta.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(requireContext(), fundo)));
        etiqueta.setTextColor(ContextCompat.getColor(requireContext(), cor));
        etiqueta.setText(pedido.atrasada && pedido.estaPendente() ? "ATRASADO" : String.valueOf(pedido.estado));
    }

    private int dp(int valor) {
        return Math.round(valor * getResources().getDisplayMetrics().density);
    }
}
