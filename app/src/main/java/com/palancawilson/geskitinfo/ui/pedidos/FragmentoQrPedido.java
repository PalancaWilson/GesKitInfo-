package com.palancawilson.geskitinfo.ui.pedidos;


import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.StyleSpan;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;

import com.palancawilson.geskitinfo.R;
import com.palancawilson.geskitinfo.data.model.PedidoEmprestimo;
import com.palancawilson.geskitinfo.ui.base.FragmentoBase;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.navigation.fragment.NavHostFragment;
import com.palancawilson.geskitinfo.viewmodel.pedidos.EstadoQrPedido;
import com.palancawilson.geskitinfo.viewmodel.pedidos.ModeloVisaoQrPedido;

/**
 * Apresentação do código QR do pedido para leitura.
 */
public class FragmentoQrPedido extends FragmentoBase {

    public static final String EXTRA_REQUEST_CODE = "request_code";

    private View raiz;
    private ModeloVisaoQrPedido modeloVisao;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.activity_qr_pedido, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        this.raiz = view;
        super.onViewCreated(view, savedInstanceState);
        vincularCabecalho(view, "QR do pedido");

        modeloVisao = new ViewModelProvider(this).get(ModeloVisaoQrPedido.class);
        modeloVisao.obterEstado().observe(getViewLifecycleOwner(), this::apresentar);
        modeloVisao.carregar((getArguments() != null ? getArguments().getString(EXTRA_REQUEST_CODE) : null));
    }

    /** Desenha o QR a partir do estado fornecido pelo ViewModel. */
    private void apresentar(EstadoQrPedido estado) {
        if (!estado.encontrado) {
            mostrarMensagem("Pedido não encontrado.");
            NavHostFragment.findNavController(this).popBackStack();
            return;
        }

        PedidoEmprestimo pedido = estado.pedido;

        ((TextView) raiz.findViewById(R.id.tvQrCode)).setText(pedido.codigo);
        ((TextView) raiz.findViewById(R.id.tvQrRequester))
                .setText(pedido.nomeRequerente + " · " + pedido.departamento);

        LinearLayout informacao = raiz.findViewById(R.id.listQrInfo);
        informacao.removeAllViews();
        addInfo(informacao, "Técnico", pedido.nomeTecnico);
        addInfo(informacao, "Local", pedido.notaLocal);
        addInfo(informacao, "Devolver até", pedido.prazoDevolucao);
        addInfo(informacao, "Equipamentos", String.valueOf(pedido.itens.size()));

        raiz.findViewById(R.id.btnQrConcluir).setOnClickListener(v -> {
            NavHostFragment.findNavController(this).navigate(R.id.action_qr_to_main);
            NavHostFragment.findNavController(this).popBackStack();
        });
        raiz.findViewById(R.id.btnQrDetalhes).setOnClickListener(v -> {
            Bundle b = new Bundle();
            b.putString("request_code", pedido.codigo);
            NavHostFragment.findNavController(this).navigate(R.id.action_global_detalhe_pedido, b);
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
