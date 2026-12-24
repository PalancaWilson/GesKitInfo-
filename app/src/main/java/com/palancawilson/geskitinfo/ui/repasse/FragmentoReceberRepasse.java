package com.palancawilson.geskitinfo.ui.repasse;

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
import com.palancawilson.geskitinfo.viewmodel.repasse.EstadoReceberRepasse;
import com.palancawilson.geskitinfo.viewmodel.repasse.ModeloVisaoReceberRepasse;

/**
 * Receção de um pedido repassado através do código de repasse.
 */
public class FragmentoReceberRepasse extends FragmentoBase {

    private View raiz;
    private ModeloVisaoReceberRepasse modeloVisao;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.activity_receber_repasse, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        this.raiz = view;
        super.onViewCreated(view, savedInstanceState);
        vincularCabecalho(view, "Receber repasse");

        modeloVisao = new ViewModelProvider(this).get(ModeloVisaoReceberRepasse.class);
        modeloVisao.obterEstado().observe(getViewLifecycleOwner(), this::apresentar);

        raiz.findViewById(R.id.btnScanForward).setOnClickListener(v -> abrirLeitor());
        raiz.findViewById(R.id.btnConfirmRepasse).setOnClickListener(v -> confirmar());
        raiz.findViewById(R.id.btnCancelRepasse).setOnClickListener(v -> NavHostFragment.findNavController(this).popBackStack());
    }

    private void abrirLeitor() {
        Bundle b = new Bundle();
        b.putString("kind", "FORWARD");
        b.putString("title", "Ler c?digo de repasse");
        getParentFragmentManager().setFragmentResultListener("scan_result", getViewLifecycleOwner(), (k, res) -> modeloVisao.carregar(res.getString("scan_result")));
        NavHostFragment.findNavController(this).navigate(R.id.dest_scanner, b);
    }

    /** Desenha o repasse a receber a partir do estado fornecido pelo ViewModel. */
    private void apresentar(EstadoReceberRepasse estado) {
        if (estado.erro != null) {
            mostrarMensagem(estado.erro);
            return;
        }
        if (!estado.encontrado) return;

        PedidoEmprestimo pedido = estado.pedido;

        ((TextView) raiz.findViewById(R.id.tvRepasseInfo)).setText(
                "Pedido: " + pedido.codigo
                        + "\nPassante (dono original): " + pedido.nomeRequerente
                        + "\nDepartamento: " + pedido.departamento
                        + "\nDestinatário: " + (pedido.nomeDestinoRepasse != null
                        ? pedido.nomeDestinoRepasse : "—")
                        + "\nModo: " + pedido.modoRepasse
                        + "\nData do repasse: " + pedido.repassadoEm
                        + "\nDevolver até: " + pedido.prazoDevolucao);

        LinearLayout lista = raiz.findViewById(R.id.listRepasseEquip);
        lista.removeAllViews();
        for (int i = 0; i < pedido.itens.size(); i++) {
            ItemPedido item = pedido.itens.get(i);
            final int indice = i;
            TextView cartao = criarCartao(requireContext(), item.equipamento.codigo + " — " + item.equipamento.nome,
                    item.equipamento.tipo + " • " + item.equipamento.marca);
            cartao.setOnClickListener(v -> abrirEquipamento(item, indice, pedido.codigo));
            lista.addView(cartao);
        }

        raiz.findViewById(R.id.panelRepasse).setVisibility(View.VISIBLE);
        raiz.findViewById(R.id.btnScanForward).setEnabled(false);
    }

    private void abrirEquipamento(ItemPedido item, int indice, String codigoPedido) {
        Bundle b = new Bundle();
        b.putString("equipment_code", item.equipamento.codigo);
        b.putString("request_code", codigoPedido);
        b.putInt("item_index", indice);
        NavHostFragment.findNavController(this).navigate(R.id.action_levantamento_to_detalhe_equipamento, b);
    }

    private void confirmar() {
        PedidoEmprestimo pedido = modeloVisao.confirmarRececao();
        if (pedido == null) return;

        String nome = modeloVisao.obterNomeResponsavelAtual();
        Bundle b = new Bundle();
        b.putString("header", "Receber repasse");
        b.putString("title", "Responsabilidade assumida");
        b.putString("message", "O repasse foi confirmado com sucesso.");
        b.putStringArray("lines", new String[]{
                "Pedido: " + pedido.codigo,
                "Novo respons?vel: " + pedido.nomeRequerente,
                "Departamento: " + pedido.departamento,
                "Prazo de devolu??o: " + pedido.prazoDevolucao,
                "Local de devolu??o: " + pedido.notaLocal,
                "Modo: " + (pedido.modoRepasse != null ? pedido.modoRepasse : "?")
        });
        NavHostFragment.findNavController(this).navigate(R.id.action_receber_repasse_to_resultado, b);
        NavHostFragment.findNavController(this).popBackStack();
    }
}
