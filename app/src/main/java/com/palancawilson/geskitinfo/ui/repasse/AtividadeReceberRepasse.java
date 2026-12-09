package com.palancawilson.geskitinfo.ui.repasse;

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
import com.palancawilson.geskitinfo.ui.equipamentos.AtividadeDetalheEquipamento;
import com.palancawilson.geskitinfo.viewmodel.repasse.EstadoReceberRepasse;
import com.palancawilson.geskitinfo.viewmodel.repasse.ModeloVisaoReceberRepasse;

/**
 * Receção de um pedido repassado através do código de repasse.
 */
public class AtividadeReceberRepasse extends AtividadeBase {

    private ModeloVisaoReceberRepasse modeloVisao;
    private ActivityResultLauncher<Intent> leitor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_receber_repasse);
        vincularCabecalho("Receber repasse");

        modeloVisao = new ViewModelProvider(this).get(ModeloVisaoReceberRepasse.class);
        modeloVisao.obterEstado().observe(this, this::apresentar);

        leitor = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                modeloVisao.carregar(result.getData().getStringExtra(AtividadeLeitorCodigo.EXTRA_RESULT));
            }
        });

        findViewById(R.id.btnScanForward).setOnClickListener(v -> abrirLeitor());
        findViewById(R.id.btnConfirmRepasse).setOnClickListener(v -> confirmar());
        findViewById(R.id.btnCancelRepasse).setOnClickListener(v -> finish());
    }

    private void abrirLeitor() {
        Intent intencao = new Intent(this, AtividadeLeitorCodigo.class);
        intencao.putExtra(AtividadeLeitorCodigo.EXTRA_KIND, AtividadeLeitorCodigo.KIND_FORWARD);
        intencao.putExtra(AtividadeLeitorCodigo.EXTRA_TITLE, "Ler código de repasse");
        leitor.launch(intencao);
    }

    /** Desenha o repasse a receber a partir do estado fornecido pelo ViewModel. */
    private void apresentar(EstadoReceberRepasse estado) {
        if (estado.erro != null) {
            mostrarMensagem(estado.erro);
            return;
        }
        if (!estado.encontrado) return;

        PedidoEmprestimo pedido = estado.pedido;

        ((TextView) findViewById(R.id.tvRepasseInfo)).setText(
                "Pedido: " + pedido.codigo
                        + "\nPassante (dono original): " + pedido.nomeRequerente
                        + "\nDepartamento: " + pedido.departamento
                        + "\nDestinatário: " + (pedido.nomeDestinoRepasse != null
                        ? pedido.nomeDestinoRepasse : "—")
                        + "\nModo: " + pedido.modoRepasse
                        + "\nData do repasse: " + pedido.repassadoEm
                        + "\nDevolver até: " + pedido.prazoDevolucao);

        LinearLayout lista = findViewById(R.id.listRepasseEquip);
        lista.removeAllViews();
        for (int i = 0; i < pedido.itens.size(); i++) {
            ItemPedido item = pedido.itens.get(i);
            final int indice = i;
            TextView cartao = criarCartao(this, item.equipamento.codigo + " — " + item.equipamento.nome,
                    item.equipamento.tipo + " • " + item.equipamento.marca);
            cartao.setOnClickListener(v -> abrirEquipamento(item, indice, pedido.codigo));
            lista.addView(cartao);
        }

        findViewById(R.id.panelRepasse).setVisibility(View.VISIBLE);
        findViewById(R.id.btnScanForward).setEnabled(false);
    }

    private void abrirEquipamento(ItemPedido item, int indice, String codigoPedido) {
        Intent intencao = new Intent(this, AtividadeDetalheEquipamento.class);
        intencao.putExtra(AtividadeDetalheEquipamento.EXTRA_EQUIPMENT_CODE, item.equipamento.codigo);
        intencao.putExtra(AtividadeDetalheEquipamento.EXTRA_REQUEST_CODE, codigoPedido);
        intencao.putExtra(AtividadeDetalheEquipamento.EXTRA_ITEM_INDEX, indice);
        startActivity(intencao);
    }

    private void confirmar() {
        PedidoEmprestimo pedido = modeloVisao.confirmarRececao();
        if (pedido == null) return;

        String nome = modeloVisao.obterNomeResponsavelAtual();
        Intent intencao = new Intent(this, AtividadeResultado.class);
        intencao.putExtra(AtividadeResultado.EXTRA_HEADER, "Repasse");
        intencao.putExtra(AtividadeResultado.EXTRA_TITLE, "Repasse recebido com sucesso");
        intencao.putExtra(AtividadeResultado.EXTRA_MESSAGE,
                "Passa a ser responsável pela devolução deste pedido.");
        intencao.putExtra(AtividadeResultado.EXTRA_LINES, new String[]{
                "Pedido: " + pedido.codigo,
                "Passante: " + pedido.nomeRequerente,
                "Novo responsável: " + nome,
                "Devolver até: " + pedido.prazoDevolucao,
                "Local de devolução: " + pedido.notaLocal
        });
        startActivity(intencao);
        finish();
    }
}
