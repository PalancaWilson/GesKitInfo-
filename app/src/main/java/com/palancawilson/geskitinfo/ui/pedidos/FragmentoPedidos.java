package com.palancawilson.geskitinfo.ui.pedidos;

import android.content.Context;
import android.os.Bundle;
import androidx.navigation.fragment.NavHostFragment;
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
import com.palancawilson.geskitinfo.data.model.PedidoEmprestimo;
import com.palancawilson.geskitinfo.data.model.ItemPedido;
import com.palancawilson.geskitinfo.viewmodel.pedidos.EstadoInterfacePedidos;
import com.palancawilson.geskitinfo.viewmodel.pedidos.ModeloVisaoPedidos;

/**
 * Lista de pedidos com filtros (todos, pendentes, devolvidos, repassados).
 */
public class FragmentoPedidos extends Fragment {

    private View raiz;
    private ModeloVisaoPedidos modeloVisao;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_pedidos, container, false);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (modeloVisao != null) modeloVisao.atualizar();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        this.raiz = view;
        super.onViewCreated(view, savedInstanceState);

        modeloVisao = new ViewModelProvider(this).get(ModeloVisaoPedidos.class);

        raiz.findViewById(R.id.chipTodos).setOnClickListener(v ->
                modeloVisao.definirFiltro(ModeloVisaoPedidos.FILTRO_TODOS));
        raiz.findViewById(R.id.chipPendentes).setOnClickListener(v ->
                modeloVisao.definirFiltro(ModeloVisaoPedidos.FILTRO_PENDENTES));
        raiz.findViewById(R.id.chipDevolvidos).setOnClickListener(v ->
                modeloVisao.definirFiltro(ModeloVisaoPedidos.FILTRO_DEVOLVIDOS));
        raiz.findViewById(R.id.chipRepassado).setOnClickListener(v ->
                modeloVisao.definirFiltro(ModeloVisaoPedidos.FILTRO_REPASSADOS));

        modeloVisao.obterEstado().observe(getViewLifecycleOwner(), this::apresentar);
    }

    /** Desenha o ecrã a partir do estado imutável fornecido pelo ViewModel. */
    private void apresentar(EstadoInterfacePedidos estado) {
        View view = getView();
        if (view == null) return;

        ((TextView) raiz.findViewById(R.id.tvPedidosTitle)).setText(estado.titulo);
        ((TextView) raiz.findViewById(R.id.tvPedidosSubtitle)).setText(estado.subtitulo);

        ((TextView) raiz.findViewById(R.id.chipTodos)).setText("Todos " + estado.totalTodos);
        ((TextView) raiz.findViewById(R.id.chipPendentes)).setText("Pendentes " + estado.totalPendentes);
        ((TextView) raiz.findViewById(R.id.chipDevolvidos)).setText("Devolvidos " + estado.totalDevolvidos);
        ((TextView) raiz.findViewById(R.id.chipRepassado)).setText("Repassado " + estado.totalRepassados);

        estilizarEtiqueta(raiz.findViewById(R.id.chipTodos),
                estado.filtro == ModeloVisaoPedidos.FILTRO_TODOS);
        estilizarEtiqueta(raiz.findViewById(R.id.chipPendentes),
                estado.filtro == ModeloVisaoPedidos.FILTRO_PENDENTES);
        estilizarEtiqueta(raiz.findViewById(R.id.chipDevolvidos),
                estado.filtro == ModeloVisaoPedidos.FILTRO_DEVOLVIDOS);
        estilizarEtiqueta(raiz.findViewById(R.id.chipRepassado),
                estado.filtro == ModeloVisaoPedidos.FILTRO_REPASSADOS);

        LinearLayout lista = raiz.findViewById(R.id.listPedidos);
        lista.removeAllViews();

        if (estado.visiveis.isEmpty()) {
            TextView vazio = new TextView(requireContext());
            vazio.setText("Sem pedidos para este filtro.");
            vazio.setTextColor(ContextCompat.getColor(requireContext(), R.color.gk_muted));
            vazio.setBackgroundResource(R.drawable.bg_card);
            vazio.setPadding(dp(16), dp(16), dp(16), dp(16));
            lista.addView(vazio);
            return;
        }

        for (PedidoEmprestimo pedido : estado.visiveis) {
            lista.addView(criarCartao(pedido));
        }
    }

    private void estilizarEtiqueta(TextView etiqueta, boolean selecionada) {
        if (selecionada) {
            etiqueta.setBackgroundResource(R.drawable.bg_chip);
            etiqueta.setBackgroundTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(requireContext(), R.color.gk_primary)));
            etiqueta.setTextColor(ContextCompat.getColor(requireContext(), android.R.color.white));
        } else {
            etiqueta.setBackgroundResource(R.drawable.bg_chip_outline);
            etiqueta.setBackgroundTintList(null);
            etiqueta.setTextColor(ContextCompat.getColor(requireContext(), R.color.gk_muted));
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
        detalhe.setText(resumir(pedido) + "\n" + pedido.nomeRequerente + " • " + pedido.departamento
                + "\nDevolver até " + pedido.prazoDevolucao
                + (pedido.nomeDestinoRepasse != null ? " · Repassado a " + pedido.nomeDestinoRepasse : ""));
        detalhe.setTextSize(13f);
        detalhe.setTextColor(ContextCompat.getColor(contexto, R.color.gk_muted));
        detalhe.setPadding(0, dp(6), 0, 0);
        cartao.addView(detalhe);

        cartao.setOnClickListener(v -> {
            Bundle b = new Bundle();
            b.putString("request_code", pedido.codigo);
            NavHostFragment.findNavController(this).navigate(R.id.action_global_detalhe_pedido, b);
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
