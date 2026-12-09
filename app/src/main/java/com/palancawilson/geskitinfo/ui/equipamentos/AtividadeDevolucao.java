package com.palancawilson.geskitinfo.ui.equipamentos;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.lifecycle.ViewModelProvider;

import com.palancawilson.geskitinfo.R;
import com.palancawilson.geskitinfo.data.model.PedidoEmprestimo;
import com.palancawilson.geskitinfo.ui.base.AtividadeBase;
import com.palancawilson.geskitinfo.viewmodel.equipamentos.EstadoDevolucao;
import com.palancawilson.geskitinfo.viewmodel.equipamentos.ModeloVisaoDevolucao;

/**
 * Devolução de equipamentos e apresentação do código do pedido.
 */
public class AtividadeDevolucao extends AtividadeBase {

    public static final String EXTRA_REQUEST_CODE = "request_code";

    private ModeloVisaoDevolucao modeloVisao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_devolver);
        vincularCabecalho("Devolver equipamento");

        modeloVisao = new ViewModelProvider(this).get(ModeloVisaoDevolucao.class);
        modeloVisao.obterEstado().observe(this, this::apresentar);
        modeloVisao.carregar(getIntent().getStringExtra(EXTRA_REQUEST_CODE));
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
        LinearLayout lista = findViewById(R.id.listDevolverPedidos);
        lista.removeAllViews();

        if (pendentes.isEmpty()) {
            lista.addView(criarCartao(this, "Sem pedidos pendentes.", "Não tem equipamentos por devolver."));
            return;
        }

        for (PedidoEmprestimo pedido : pendentes) {
            String corpo = pedido.criadoEm + " • " + pedido.itens.size() + " equipamento(s)"
                    + "\nDevolver até " + pedido.prazoDevolucao + (pedido.atrasada ? " (ATRASADA)" : "");
            TextView cartao = criarCartao(this, pedido.codigo + " — " + pedido.estado, corpo);
            cartao.setOnClickListener(v -> modeloVisao.selecionar(pedido));
            lista.addView(cartao);
        }
    }

    private void mostrarCodigo(PedidoEmprestimo pedido) {
        findViewById(R.id.panelDevolverCode).setVisibility(View.VISIBLE);
        findViewById(R.id.tvDevolverSelectedLabel).setVisibility(View.GONE);
        findViewById(R.id.listDevolverPedidos).setVisibility(View.GONE);

        ((TextView) findViewById(R.id.tvDevolverCode)).setText(pedido.codigo);
        TextView qr = findViewById(R.id.tvDevolverQR);
        qr.setText("▦");
        ((TextView) findViewById(R.id.tvDevolverInfo)).setText(
                "Solicitante: " + pedido.nomeRequerente
                        + "\nDepartamento: " + pedido.departamento
                        + "\nLocal de devolução: " + pedido.notaLocal
                        + "\nEstado: " + pedido.estado + (pedido.atrasada ? " • ATRASADA" : " • NORMAL"));
    }
}
