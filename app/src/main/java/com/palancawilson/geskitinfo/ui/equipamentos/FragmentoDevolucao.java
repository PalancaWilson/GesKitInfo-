package com.palancawilson.geskitinfo.ui.equipamentos;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.lifecycle.ViewModelProvider;

import com.palancawilson.geskitinfo.R;
import com.palancawilson.geskitinfo.data.model.PedidoEmprestimo;
import com.palancawilson.geskitinfo.ui.base.FragmentoBase;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.navigation.fragment.NavHostFragment;
import com.palancawilson.geskitinfo.viewmodel.equipamentos.EstadoDevolucao;
import com.palancawilson.geskitinfo.viewmodel.equipamentos.ModeloVisaoDevolucao;

/**
 * Devolução de equipamentos e apresentação do código do pedido.
 */
public class FragmentoDevolucao extends FragmentoBase {

    public static final String EXTRA_REQUEST_CODE = "request_code";

    private View raiz;
    private ModeloVisaoDevolucao modeloVisao;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.activity_devolver, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        this.raiz = view;
        super.onViewCreated(view, savedInstanceState);
        vincularCabecalho(view, "Devolver equipamento");

        modeloVisao = new ViewModelProvider(this).get(ModeloVisaoDevolucao.class);
        modeloVisao.obterEstado().observe(getViewLifecycleOwner(), this::apresentar);
        modeloVisao.carregar((getArguments() != null ? getArguments().getString(EXTRA_REQUEST_CODE) : null));
    }

    /** Decide entre mostrar o código de um pedido ou a lista de pendentes. */
    private void apresentar(EstadoDevolucao estado) {
        if (estado.selecionado != null) {
            mostrarCodigo(estado.selecionado);
        } else {
            construirLista(estado.pendentes);
        }
    }

    private void construirLista(java.util.List<PedidoEmprestimo> pendentes) {
        LinearLayout lista = raiz.findViewById(R.id.listDevolverPedidos);
        lista.removeAllViews();

        if (pendentes.isEmpty()) {
            lista.addView(criarCartao(requireContext(), "Sem pedidos pendentes.", "Não tem equipamentos por devolver."));
            return;
        }

        for (PedidoEmprestimo pedido : pendentes) {
            String corpo = pedido.criadoEm + " • " + pedido.itens.size() + " equipamento(s)"
                    + "\nDevolver até " + pedido.prazoDevolucao + (pedido.atrasada ? " (ATRASADA)" : "");
            TextView cartao = criarCartao(requireContext(), pedido.codigo + " — " + pedido.estado, corpo);
            cartao.setOnClickListener(v -> modeloVisao.selecionar(pedido));
            lista.addView(cartao);
        }
    }

    private void mostrarCodigo(PedidoEmprestimo pedido) {
        raiz.findViewById(R.id.panelDevolverCode).setVisibility(View.VISIBLE);
        raiz.findViewById(R.id.tvDevolverSelectedLabel).setVisibility(View.GONE);
        raiz.findViewById(R.id.listDevolverPedidos).setVisibility(View.GONE);

        ((TextView) raiz.findViewById(R.id.tvDevolverCode)).setText(pedido.codigo);
        TextView qr = raiz.findViewById(R.id.tvDevolverQR);
        qr.setText("▦");
        ((TextView) raiz.findViewById(R.id.tvDevolverInfo)).setText(
                "Solicitante: " + pedido.nomeRequerente
                        + "\nDepartamento: " + pedido.departamento
                        + "\nLocal de devolução: " + pedido.notaLocal
                        + "\nEstado: " + pedido.estado + (pedido.atrasada ? " • ATRASADA" : " • NORMAL"));
    }
}
