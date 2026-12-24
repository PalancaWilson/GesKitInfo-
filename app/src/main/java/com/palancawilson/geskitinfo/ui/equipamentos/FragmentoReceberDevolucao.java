package com.palancawilson.geskitinfo.ui.equipamentos;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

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
import com.palancawilson.geskitinfo.viewmodel.equipamentos.EstadoReceberDevolucao;
import com.palancawilson.geskitinfo.viewmodel.equipamentos.ModeloVisaoReceberDevolucao;

/**
 * Receção da devolução de equipamentos por parte do técnico.
 */
public class FragmentoReceberDevolucao extends FragmentoBase {

    public static final String EXTRA_REQUEST_CODE = "request_code";

    private View raiz;
    private ModeloVisaoReceberDevolucao modeloVisao;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.activity_receber_devolucao, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        this.raiz = view;
        super.onViewCreated(view, savedInstanceState);
        vincularCabecalho(view, "Receber equipamento");

        modeloVisao = new ViewModelProvider(this).get(ModeloVisaoReceberDevolucao.class);
        modeloVisao.obterEstado().observe(getViewLifecycleOwner(), this::apresentar);

        raiz.findViewById(R.id.btnScanReturn).setOnClickListener(v -> abrirLeitor());
        raiz.findViewById(R.id.btnConfirmReturn).setOnClickListener(v -> confirmar());
        raiz.findViewById(R.id.btnCancelReturn).setOnClickListener(v -> NavHostFragment.findNavController(this).popBackStack());

        String direto = (getArguments() != null ? getArguments().getString(EXTRA_REQUEST_CODE) : null);
        if (direto != null) modeloVisao.carregar(direto);
    }

    private void abrirLeitor() {
        Bundle b = new Bundle();
        b.putString("kind", "REQUEST");
        b.putString("title", "Ler c?digo do pedido");
        getParentFragmentManager().setFragmentResultListener("scan_result", getViewLifecycleOwner(), (k, res) -> modeloVisao.carregar(res.getString("scan_result")));
        NavHostFragment.findNavController(this).navigate(R.id.dest_scanner, b);
    }

    /** Desenha o pedido a receber a partir do estado fornecido pelo ViewModel. */
    private void apresentar(EstadoReceberDevolucao estado) {
        if (estado.erro != null) {
            mostrarMensagem(estado.erro);
            return;
        }
        if (!estado.encontrado) return;

        PedidoEmprestimo pedido = estado.pedido;
        String estadoEntrega = pedido.atrasada ? "ATRASADA" : "NORMAL";

        ((TextView) raiz.findViewById(R.id.tvReturnInfo)).setText(
                "Pedido: " + pedido.codigo
                        + "\nSolicitante: " + pedido.nomeRequerente
                        + "\nDepartamento: " + pedido.departamento
                        + "\nData/hora do pedido: " + pedido.criadoEm
                        + "\nDevolver até: " + pedido.prazoDevolucao
                        + "\nEstado da entrega: " + estadoEntrega
                        + (pedido.nomeDestinoRepasse != null
                        ? "\nRepassado a: " + pedido.nomeDestinoRepasse : ""));

        LinearLayout lista = raiz.findViewById(R.id.listReturnEquip);
        lista.removeAllViews();
        for (int i = 0; i < pedido.itens.size(); i++) {
            ItemPedido item = pedido.itens.get(i);
            final int indice = i;
            TextView cartao = criarCartao(requireContext(), item.equipamento.codigo + " — " + item.equipamento.nome,
                    item.equipamento.tipo + " • " + item.equipamento.marca
                            + (item.tipoProblema != null ? "\nProblema: " + item.tipoProblema : ""));
            cartao.setOnClickListener(v -> abrirEquipamento(item, indice, pedido.codigo));
            lista.addView(cartao);
        }

        raiz.findViewById(R.id.panelReturn).setVisibility(View.VISIBLE);
        raiz.findViewById(R.id.btnScanReturn).setEnabled(false);
    }

    private void abrirEquipamento(ItemPedido item, int indice, String codigoPedido) {
        Bundle b = new Bundle();
        b.putString("equipment_code", item.equipamento.codigo);
        b.putString("request_code", codigoPedido);
        b.putInt("item_index", indice);
        NavHostFragment.findNavController(this).navigate(R.id.action_levantamento_to_detalhe_equipamento, b);
    }

    private void confirmar() {
        PedidoEmprestimo pedido = modeloVisao.confirmarDevolucao();
        if (pedido == null) return;

        Bundle b = new Bundle();
        b.putString("header", "Receber devolu??o");
        b.putString("title", "Devolu??o confirmada");
        b.putString("message", "A devolu??o foi registada com sucesso.");
        b.putStringArray("lines", new String[]{
                "C?digo do pedido: " + pedido.codigo,
                "Estado: DEVOLVIDO" + (pedido.atrasada ? " (atrasado)" : ""),
                "Data/hora da devolu??o: " + pedido.devolvidoEm,
                "Recebido por: " + pedido.recebidoPor,
                "Local: " + pedido.notaLocal
        });
        NavHostFragment.findNavController(this).navigate(R.id.action_receber_dev_to_resultado, b);
        NavHostFragment.findNavController(this).popBackStack();
    }
}
