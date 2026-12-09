package com.palancawilson.geskitinfo.ui.repasse;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.lifecycle.ViewModelProvider;

import com.palancawilson.geskitinfo.R;
import com.palancawilson.geskitinfo.data.model.PedidoEmprestimo;
import com.palancawilson.geskitinfo.data.model.Utilizador;
import com.palancawilson.geskitinfo.ui.base.AtividadeBase;
import com.palancawilson.geskitinfo.ui.common.AtividadeResultado;
import com.palancawilson.geskitinfo.viewmodel.repasse.EstadoRepasse;
import com.palancawilson.geskitinfo.viewmodel.repasse.ModeloVisaoRepasse;

import java.util.ArrayList;
import java.util.List;

/**
 * Geração de um repasse de pedido (modo online ou offline).
 */
public class AtividadeRepasse extends AtividadeBase {

    public static final String EXTRA_REQUEST_CODE = "request_code";

    private ModeloVisaoRepasse modeloVisao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_repassar);
        vincularCabecalho("Repassar pedido");

        modeloVisao = new ViewModelProvider(this).get(ModeloVisaoRepasse.class);
        modeloVisao.obterEstado().observe(this, this::apresentar);

        findViewById(R.id.btnGenerateForward).setOnClickListener(v -> gerarCodigo());
        findViewById(R.id.btnCancelForward).setOnClickListener(v -> finish());

        modeloVisao.carregar(getIntent().getStringExtra(EXTRA_REQUEST_CODE));
    }

    /** Decide a fase a apresentar: lista, formulário ou código gerado. */
    private void apresentar(EstadoRepasse estado) {
        if (estado.selecionado == null) {
            construirLista(estado.disponiveis);
        } else if (estado.codigoGerado == null) {
            mostrarFormulario(estado);
        } else {
            mostrarCodigo(estado);
        }
    }

    private void construirLista(List<PedidoEmprestimo> disponiveis) {
        findViewById(R.id.tvRepassarLabel).setVisibility(View.VISIBLE);
        findViewById(R.id.listRepassarPedidos).setVisibility(View.VISIBLE);
        findViewById(R.id.panelRepassarForm).setVisibility(View.GONE);
        findViewById(R.id.panelForwardCode).setVisibility(View.GONE);

        LinearLayout lista = findViewById(R.id.listRepassarPedidos);
        lista.removeAllViews();

        if (disponiveis.isEmpty()) {
            lista.addView(criarCartao(this, "Sem pedidos para repassar.",
                    "Apenas pedidos pendentes da sua responsabilidade podem ser repassados."));
            return;
        }
        for (PedidoEmprestimo pedido : disponiveis) {
            String corpo = pedido.criadoEm + " • " + pedido.itens.size() + " equipamento(s)"
                    + "\nDevolver até " + pedido.prazoDevolucao;
            TextView cartao = criarCartao(this, pedido.codigo + " — " + pedido.nomeRequerente, corpo);
            cartao.setOnClickListener(v -> modeloVisao.selecionar(pedido));
            lista.addView(cartao);
        }
    }

    private void mostrarFormulario(EstadoRepasse estado) {
        findViewById(R.id.tvRepassarLabel).setVisibility(View.GONE);
        findViewById(R.id.listRepassarPedidos).setVisibility(View.GONE);
        findViewById(R.id.panelForwardCode).setVisibility(View.GONE);
        findViewById(R.id.panelRepassarForm).setVisibility(View.VISIBLE);

        PedidoEmprestimo pedido = estado.selecionado;
        ((TextView) findViewById(R.id.tvRepassarInfo)).setText(
                "Pedido: " + pedido.codigo
                        + "\nResponsável actual: " + pedido.nomeRequerente
                        + "\nDepartamento: " + pedido.departamento
                        + "\nDevolver até: " + pedido.prazoDevolucao);

        Spinner seletor = findViewById(R.id.spinnerRecipient);
        List<String> nomes = new ArrayList<>();
        for (Utilizador utilizador : estado.destinatarios) {
            nomes.add(utilizador.nome + " (" + utilizador.departamento + ")");
        }
        ArrayAdapter<String> adaptador = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, nomes);
        adaptador.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        seletor.setAdapter(adaptador);
    }

    private void mostrarCodigo(EstadoRepasse estado) {
        findViewById(R.id.panelForwardCode).setVisibility(View.VISIBLE);
        findViewById(R.id.panelRepassarForm).setVisibility(View.GONE);

        ((TextView) findViewById(R.id.tvForwardCode)).setText(estado.codigoGerado);
        ((TextView) findViewById(R.id.tvForwardInfo)).setText(
                "Pedido: " + estado.selecionado.codigo
                        + "\nModo: " + estado.modoGerado
                        + "\nPara: " + estado.destinoNome + " (" + estado.destinoDepartamento + ")"
                        + "\nData/hora: " + estado.quandoGerado
                        + "\nLocal: DTI/ISPTEC"
                        + "\n\nO destinatário deve ler este código para confirmar o levantamento.");

        findViewById(R.id.btnConfirmForward).setOnClickListener(v -> {
            PedidoEmprestimo pedido = modeloVisao.confirmarRepasse();
            if (pedido == null) return;

            Intent intencao = new Intent(this, AtividadeResultado.class);
            intencao.putExtra(AtividadeResultado.EXTRA_HEADER, "Repasse");
            intencao.putExtra(AtividadeResultado.EXTRA_TITLE, "Repasse gerado com sucesso");
            intencao.putExtra(AtividadeResultado.EXTRA_MESSAGE, "O código deve ser lido pelo destinatário.");
            intencao.putExtra(AtividadeResultado.EXTRA_LINES, new String[]{
                    "Código de repasse: " + estado.codigoGerado,
                    "Pedido: " + pedido.codigo,
                    "Modo: " + estado.modoGerado,
                    "Para: " + estado.destinoNome + " (" + estado.destinoDepartamento + ")",
                    "Data/hora: " + estado.quandoGerado,
                    "Local: DTI/ISPTEC"
            });
            startActivity(intencao);
            finish();
        });
    }

    private void gerarCodigo() {
        boolean offline = ((RadioButton) findViewById(R.id.rbOffline)).isChecked();
        String modo = offline ? "OFFLINE" : "ONLINE";
        int indice = ((Spinner) findViewById(R.id.spinnerRecipient)).getSelectedItemPosition();
        if (!modeloVisao.gerarCodigo(modo, indice)) {
            mostrarMensagem("Não há destinatários disponíveis.");
        }
    }
}
