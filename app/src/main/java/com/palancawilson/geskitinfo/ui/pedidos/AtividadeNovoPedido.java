package com.palancawilson.geskitinfo.ui.pedidos;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.lifecycle.ViewModelProvider;

import com.palancawilson.geskitinfo.R;
import com.palancawilson.geskitinfo.data.model.Equipamento;
import com.palancawilson.geskitinfo.data.model.Local;
import com.palancawilson.geskitinfo.data.model.Utilizador;
import com.palancawilson.geskitinfo.ui.base.AtividadeBase;
import com.palancawilson.geskitinfo.ui.common.AtividadeLeitorCodigo;
import com.palancawilson.geskitinfo.ui.equipamentos.AtividadeDetalheEquipamento;
import com.palancawilson.geskitinfo.viewmodel.pedidos.EstadoNovoPedido;
import com.palancawilson.geskitinfo.viewmodel.pedidos.ModeloVisaoNovoPedido;
import com.palancawilson.geskitinfo.viewmodel.pedidos.ResultadoRegistoNovoPedido;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

/**
 * Registo de um novo pedido de empréstimo de equipamentos.
 */
public class AtividadeNovoPedido extends AtividadeBase {

    private ModeloVisaoNovoPedido modeloVisao;
    private ActivityResultLauncher<Intent> leitor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_novo_pedido);
        vincularCabecalho("Novo pedido");

        modeloVisao = new ViewModelProvider(this).get(ModeloVisaoNovoPedido.class);

        leitor = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                String mensagem = modeloVisao.adicionarEquipamento(
                        result.getData().getStringExtra(AtividadeLeitorCodigo.EXTRA_RESULT));
                if (mensagem != null) mostrarMensagem(mensagem);
            }
        });

        configurarSolicitantes();
        configurarLocais();
        atualizarPrazo();

        findViewById(R.id.btnScanEquipment).setOnClickListener(v -> abrirLeitor());
        findViewById(R.id.btnRegisterRequest).setOnClickListener(v -> registar());
        findViewById(R.id.cbSelfLoan).setOnClickListener(v ->
                findViewById(R.id.spinnerRequester)
                        .setVisibility(((CheckBox) v).isChecked() ? View.GONE : View.VISIBLE));

        modeloVisao.obterEstado().observe(this, this::apresentarEquipamentos);
        modeloVisao.carregar();
    }

    private void configurarSolicitantes() {
        Spinner seletor = findViewById(R.id.spinnerRequester);
        List<String> nomes = new ArrayList<>();
        for (Utilizador utilizador : modeloVisao.obterSolicitantes()) {
            nomes.add(utilizador.nome + " (" + utilizador.departamento + ")");
        }
        ArrayAdapter<String> adaptador = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, nomes);
        adaptador.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        seletor.setAdapter(adaptador);
    }

    private void configurarLocais() {
        Spinner seletor = findViewById(R.id.spinnerLoanLocation);
        List<String> nomes = new ArrayList<>();
        for (Local local : modeloVisao.obterLocais()) {
            nomes.add(local.nome);
        }
        ArrayAdapter<String> adaptador = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, nomes);
        adaptador.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        seletor.setAdapter(adaptador);
    }

    private void atualizarPrazo() {
        Calendar calendario = Calendar.getInstance();
        calendario.add(Calendar.DAY_OF_MONTH, 2);
        String prazo = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                .format(calendario.getTime());
        ((TextView) findViewById(R.id.tvLoanDeadline))
                .setText("Prazo de devolução: " + prazo + "\n(2 dias após o levantamento)");
    }

    private void abrirLeitor() {
        Intent intencao = new Intent(this, AtividadeLeitorCodigo.class);
        intencao.putExtra(AtividadeLeitorCodigo.EXTRA_KIND, AtividadeLeitorCodigo.KIND_EQUIPMENT);
        intencao.putExtra(AtividadeLeitorCodigo.EXTRA_TITLE, "Ler equipamento");
        leitor.launch(intencao);
    }

    /** Desenha os equipamentos selecionados a partir do estado do ViewModel. */
    private void apresentarEquipamentos(EstadoNovoPedido estado) {
        LinearLayout lista = findViewById(R.id.listNewPedidoEquip);
        lista.removeAllViews();
        if (estado.selecionados.isEmpty()) {
            lista.addView(criarCartao(this, "Nenhum equipamento adicionado.",
                    "Leia o código de um equipamento para o adicionar ao pedido."));
            return;
        }
        for (Equipamento equipamento : estado.selecionados) {
            LinearLayout linha = new LinearLayout(this);
            linha.setOrientation(LinearLayout.HORIZONTAL);
            linha.setGravity(Gravity.CENTER_VERTICAL);
            linha.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            TextView cartao = criarCartao(this, equipamento.codigo + " — " + equipamento.nome,
                    equipamento.tipo + " • " + equipamento.marca + " • " + equipamento.estadoConservacao
                            + " • Qtd: " + equipamento.quantidade);
            LinearLayout.LayoutParams parametros = (LinearLayout.LayoutParams) cartao.getLayoutParams();
            parametros.weight = 1;
            parametros.width = 0;
            cartao.setLayoutParams(parametros);
            cartao.setOnClickListener(v -> {
                Intent intencao = new Intent(this, AtividadeDetalheEquipamento.class);
                intencao.putExtra(AtividadeDetalheEquipamento.EXTRA_EQUIPMENT_CODE, equipamento.codigo);
                startActivity(intencao);
            });
            linha.addView(cartao);

            Button remover = new Button(this);
            remover.setText("✕");
            remover.setOnClickListener(v -> modeloVisao.removerEquipamento(equipamento));
            linha.addView(remover);
            lista.addView(linha);
        }
    }

    private void registar() {
        boolean proprio = ((CheckBox) findViewById(R.id.cbSelfLoan)).isChecked();
        Spinner seletorSolicitante = findViewById(R.id.spinnerRequester);
        Spinner seletorLocal = findViewById(R.id.spinnerLoanLocation);

        ResultadoRegistoNovoPedido resultado = modeloVisao.prepararRegisto(
                proprio, seletorSolicitante.getSelectedItemPosition(),
                seletorLocal.getSelectedItemPosition());
        if (resultado.erro != null) {
            mostrarMensagem(resultado.erro);
            return;
        }

        Intent intencao = new Intent(this, AtividadeReverPedido.class);
        intencao.putExtra(AtividadeReverPedido.EXTRA_REQUESTER_EMAIL, resultado.emailSolicitante);
        intencao.putExtra(AtividadeReverPedido.EXTRA_TECHNICIAN, resultado.nomeTecnico);
        intencao.putExtra(AtividadeReverPedido.EXTRA_LOCATION, resultado.nomeLocal);
        intencao.putExtra(AtividadeReverPedido.EXTRA_DEADLINE, resultado.prazo);
        intencao.putExtra(AtividadeReverPedido.EXTRA_EQUIPMENT_CODES, resultado.codigosEquipamento);
        startActivity(intencao);
    }
}
