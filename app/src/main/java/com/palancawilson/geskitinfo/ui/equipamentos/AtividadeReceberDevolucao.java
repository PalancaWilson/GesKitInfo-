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
import com.palancawilson.geskitinfo.viewmodel.equipamentos.EstadoReceberDevolucao;
import com.palancawilson.geskitinfo.viewmodel.equipamentos.ModeloVisaoReceberDevolucao;

/**
 * Receção da devolução de equipamentos por parte do técnico.
 */
public class AtividadeReceberDevolucao extends AtividadeBase {

    public static final String EXTRA_REQUEST_CODE = "request_code";

    private ModeloVisaoReceberDevolucao modeloVisao;
    private ActivityResultLauncher<Intent> leitor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_receber_devolucao);
        vincularCabecalho("Receber equipamento");

        modeloVisao = new ViewModelProvider(this).get(ModeloVisaoReceberDevolucao.class);
        modeloVisao.obterEstado().observe(this, this::apresentar);

        leitor = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                modeloVisao.carregar(result.getData().getStringExtra(AtividadeLeitorCodigo.EXTRA_RESULT));
            }
        });

        findViewById(R.id.btnScanReturn).setOnClickListener(v -> abrirLeitor());
        findViewById(R.id.btnConfirmReturn).setOnClickListener(v -> confirmar());
        findViewById(R.id.btnCancelReturn).setOnClickListener(v -> finish());

        String direto = getIntent().getStringExtra(EXTRA_REQUEST_CODE);
        if (direto != null) modeloVisao.carregar(direto);
    }

    private void abrirLeitor() {
        Intent intencao = new Intent(this, AtividadeLeitorCodigo.class);
        intencao.putExtra(AtividadeLeitorCodigo.EXTRA_KIND, AtividadeLeitorCodigo.KIND_REQUEST);
        intencao.putExtra(AtividadeLeitorCodigo.EXTRA_TITLE, "Ler código do pedido");
        leitor.launch(intencao);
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

        ((TextView) findViewById(R.id.tvReturnInfo)).setText(
                "Pedido: " + pedido.codigo
                        + "\nSolicitante: " + pedido.nomeRequerente
                        + "\nDepartamento: " + pedido.departamento
                        + "\nData/hora do pedido: " + pedido.criadoEm
                        + "\nDevolver até: " + pedido.prazoDevolucao
                        + "\nEstado da entrega: " + estadoEntrega
                        + (pedido.nomeDestinoRepasse != null
                        ? "\nRepassado a: " + pedido.nomeDestinoRepasse : ""));

        LinearLayout lista = findViewById(R.id.listReturnEquip);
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

        findViewById(R.id.panelReturn).setVisibility(View.VISIBLE);
        findViewById(R.id.btnScanReturn).setEnabled(false);
    }

    private void abrirEquipamento(ItemPedido item, int indice, String codigoPedido) {
        Intent intencao = new Intent(this, AtividadeDetalheEquipamento.class);
        intencao.putExtra(AtividadeDetalheEquipamento.EXTRA_EQUIPMENT_CODE, item.equipamento.codigo);
        intencao.putExtra(AtividadeDetalheEquipamento.EXTRA_REQUEST_CODE, codigoPedido);
        intencao.putExtra(AtividadeDetalheEquipamento.EXTRA_ITEM_INDEX, indice);
        startActivity(intencao);
    }

    private void confirmar() {
        PedidoEmprestimo pedido = modeloVisao.confirmarDevolucao();
        if (pedido == null) return;

        Intent intencao = new Intent(this, AtividadeResultado.class);
        intencao.putExtra(AtividadeResultado.EXTRA_HEADER, "Devolução");
        intencao.putExtra(AtividadeResultado.EXTRA_TITLE, "Recepção realizada com sucesso.");
        intencao.putExtra(AtividadeResultado.EXTRA_MESSAGE, "Os equipamentos foram recebidos pelo DTI.");
        intencao.putExtra(AtividadeResultado.EXTRA_LINES, new String[]{
                "Pedido: " + pedido.codigo,
                "Solicitante: " + pedido.nomeRequerente,
                "Recebido por: " + pedido.recebidoPor,
                "Data/hora: " + pedido.devolvidoEm,
                "Novo estado: " + pedido.estado
        });
        startActivity(intencao);
        finish();
    }
}
