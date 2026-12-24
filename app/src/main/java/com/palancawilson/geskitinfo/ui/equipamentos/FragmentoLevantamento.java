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
import com.palancawilson.geskitinfo.viewmodel.equipamentos.EstadoLevantamento;
import com.palancawilson.geskitinfo.viewmodel.equipamentos.ModeloVisaoLevantamento;

/**
 * Confirmação do levantamento de equipamentos de um pedido.
 */
public class FragmentoLevantamento extends FragmentoBase {

    private View raiz;
    private ModeloVisaoLevantamento modeloVisao;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.activity_levantar, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        this.raiz = view;
        super.onViewCreated(view, savedInstanceState);
        vincularCabecalho(view, "Levantar equipamento");

        modeloVisao = new ViewModelProvider(this).get(ModeloVisaoLevantamento.class);
        modeloVisao.obterEstado().observe(getViewLifecycleOwner(), this::apresentar);

        raiz.findViewById(R.id.btnScanRequest).setOnClickListener(v -> abrirLeitor());
        raiz.findViewById(R.id.btnConfirmPickup).setOnClickListener(v -> confirmarLevantamento());
        raiz.findViewById(R.id.btnCancelPickup).setOnClickListener(v -> cancelarPedido());
    }

    private void abrirLeitor() {
        Bundle b = new Bundle();
        b.putString("kind", "REQUEST");
        b.putString("title", "Ler c?digo do pedido");
        getParentFragmentManager().setFragmentResultListener("scan_result", getViewLifecycleOwner(), (k, res) -> modeloVisao.carregar(res.getString("scan_result")));
        NavHostFragment.findNavController(this).navigate(R.id.dest_scanner, b);
    }

    /** Desenha o pedido a levantar a partir do estado fornecido pelo ViewModel. */
    private void apresentar(EstadoLevantamento estado) {
        if (estado.erro != null) {
            mostrarMensagem(estado.erro);
            return;
        }
        if (!estado.encontrado) return;

        PedidoEmprestimo pedido = estado.pedido;

        TextView tvInfo = raiz.findViewById(R.id.tvPickupInfo);
        tvInfo.setText("Pedido: " + pedido.codigo
                + "\nSolicitante: " + pedido.nomeRequerente + " (" + pedido.departamento + ")"
                + "\nTécnico: " + pedido.nomeTecnico
                + "\nData/hora do pedido: " + pedido.criadoEm
                + "\nDevolver até: " + pedido.prazoDevolucao
                + "\nLocal de devolução: " + pedido.notaLocal);

        LinearLayout lista = raiz.findViewById(R.id.listPickupEquip);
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

        raiz.findViewById(R.id.panelPickup).setVisibility(View.VISIBLE);
        raiz.findViewById(R.id.btnScanRequest).setEnabled(false);
    }

    private void abrirEquipamento(ItemPedido item, int indice, String codigoPedido) {
        Bundle b = new Bundle();
        b.putString("equipment_code", item.equipamento.codigo);
        b.putString("request_code", codigoPedido);
        b.putInt("item_index", indice);
        NavHostFragment.findNavController(this).navigate(R.id.action_levantamento_to_detalhe_equipamento, b);
    }

    private void confirmarLevantamento() {
        PedidoEmprestimo pedido = modeloVisao.confirmarLevantamento();
        if (pedido == null) return;

        Bundle b = new Bundle();
        b.putString("header", "Levantamento");
        b.putString("title", "Opera??o realizada com sucesso");
        b.putString("message", "Levantamento de equipamento confirmado.");
        b.putStringArray("lines", new String[]{
                "C?digo do pedido: " + pedido.codigo,
                "Devolver at?: " + pedido.prazoDevolucao,
                "Local de devolu??o: " + pedido.notaLocal,
                "T?cnico do DTI: " + pedido.nomeTecnico,
                "Nota: conserve os equipamentos e devolva-os no prazo indicado."
        });
        NavHostFragment.findNavController(this).navigate(R.id.action_levantamento_to_resultado, b);
        NavHostFragment.findNavController(this).popBackStack();
    }

    private void cancelarPedido() {
        if (modeloVisao.cancelar()) {
            mostrarMensagem("Pedido cancelado.");
            NavHostFragment.findNavController(this).popBackStack();
        }
    }
}
