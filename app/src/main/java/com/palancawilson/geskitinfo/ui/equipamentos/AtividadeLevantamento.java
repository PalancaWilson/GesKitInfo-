package com.palancawilson.geskitinfo.ui.equipamentos;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.lifecycle.ViewModelProvider;

import com.palancawilson.geskitinfo.R;
import com.palancawilson.geskitinfo.data.model.ItemPedido;
import com.palancawilson.geskitinfo.data.model.PedidoEmprestimo;
import com.palancawilson.geskitinfo.ui.base.AtividadeBase;
import com.palancawilson.geskitinfo.ui.common.AtividadeLeitorCodigo;
import com.palancawilson.geskitinfo.ui.common.AtividadeResultado;
import com.palancawilson.geskitinfo.viewmodel.equipamentos.EstadoLevantamento;
import com.palancawilson.geskitinfo.viewmodel.equipamentos.ModeloVisaoLevantamento;

/**
 * Confirmação do levantamento de equipamentos de um pedido.
 */
public class AtividadeLevantamento extends AtividadeBase {

    private ModeloVisaoLevantamento modeloVisao;
    private ActivityResultLauncher<Intent> leitor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_levantar);
        vincularCabecalho("Levantar equipamento");

        modeloVisao = new ViewModelProvider(this).get(ModeloVisaoLevantamento.class);
        modeloVisao.obterEstado().observe(this, this::apresentar);

        leitor = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                modeloVisao.carregar(result.getData().getStringExtra(AtividadeLeitorCodigo.EXTRA_RESULT));
            }
        });

        findViewById(R.id.btnScanRequest).setOnClickListener(v -> abrirLeitor());
        findViewById(R.id.btnConfirmPickup).setOnClickListener(v -> confirmarLevantamento());
        findViewById(R.id.btnCancelPickup).setOnClickListener(v -> cancelarPedido());
    }

    private void abrirLeitor() {
        Intent intencao = new Intent(this, AtividadeLeitorCodigo.class);
        intencao.putExtra(AtividadeLeitorCodigo.EXTRA_KIND, AtividadeLeitorCodigo.KIND_REQUEST);
        intencao.putExtra(AtividadeLeitorCodigo.EXTRA_TITLE, "Ler código do pedido");
        leitor.launch(intencao);
    }

    /** Desenha o pedido a levantar a partir do estado fornecido pelo ViewModel. */
    private void apresentar(EstadoLevantamento estado) {
        if (estado.erro != null) {
            mostrarMensagem(estado.erro);
            return;
        }
        if (!estado.encontrado) return;

        PedidoEmprestimo pedido = estado.pedido;

        TextView tvInfo = findViewById(R.id.tvPickupInfo);
        tvInfo.setText("Pedido: " + pedido.codigo
                + "\nSolicitante: " + pedido.nomeRequerente + " (" + pedido.departamento + ")"
                + "\nTécnico: " + pedido.nomeTecnico
                + "\nData/hora do pedido: " + pedido.criadoEm
                + "\nDevolver até: " + pedido.prazoDevolucao
                + "\nLocal de devolução: " + pedido.notaLocal);

        LinearLayout lista = findViewById(R.id.listPickupEquip);
        lista.removeAllViews();
        for (int i = 0; i < pedido.itens.size(); i++) {
            ItemPedido item = pedido.itens.get(i);
            final int indice = i;
            TextView cartao = criarCartao(this, item.equipamento.codigo + " — " + item.equipamento.nome,
                    item.equipamento.tipo + " • " + item.equipamento.marca
                            + (item.tipoProblema != null ? "\nProblema: " + item.tipoProblema : ""));
            cartao.setOnClickListener(v -> abrirEquipamento(item, indice, pedido.codigo));
            lista.addView(cartao);
        }

        findViewById(R.id.panelPickup).setVisibility(View.VISIBLE);
        findViewById(R.id.btnScanRequest).setEnabled(false);
    }

    private void abrirEquipamento(ItemPedido item, int indice, String codigoPedido) {
        Intent intencao = new Intent(this, AtividadeDetalheEquipamento.class);
        intencao.putExtra(AtividadeDetalheEquipamento.EXTRA_EQUIPMENT_CODE, item.equipamento.codigo);
        intencao.putExtra(AtividadeDetalheEquipamento.EXTRA_REQUEST_CODE, codigoPedido);
        intencao.putExtra(AtividadeDetalheEquipamento.EXTRA_ITEM_INDEX, indice);
        startActivity(intencao);
    }

    private void confirmarLevantamento() {
        PedidoEmprestimo pedido = modeloVisao.confirmarLevantamento();
        if (pedido == null) return;

        Intent intencao = new Intent(this, AtividadeResultado.class);
        intencao.putExtra(AtividadeResultado.EXTRA_HEADER, "Levantamento");
        intencao.putExtra(AtividadeResultado.EXTRA_TITLE, "Operação realizada com sucesso");
        intencao.putExtra(AtividadeResultado.EXTRA_MESSAGE, "Levantamento de equipamento confirmado.");
        intencao.putExtra(AtividadeResultado.EXTRA_LINES, new String[]{
                "Código do pedido: " + pedido.codigo,
                "Devolver até: " + pedido.prazoDevolucao,
                "Local de devolução: " + pedido.notaLocal,
                "Técnico do DTI: " + pedido.nomeTecnico,
                "Nota: conserve os equipamentos e devolva-os no prazo indicado."
        });
        startActivity(intencao);
        finish();
    }

    private void cancelarPedido() {
        if (modeloVisao.cancelar()) {
            mostrarMensagem("Pedido cancelado.");
            finish();
        }
    }
}
