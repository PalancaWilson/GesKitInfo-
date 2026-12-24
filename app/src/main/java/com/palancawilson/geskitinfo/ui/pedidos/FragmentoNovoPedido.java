package com.palancawilson.geskitinfo.ui.pedidos;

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

import androidx.lifecycle.ViewModelProvider;

import com.palancawilson.geskitinfo.R;
import com.palancawilson.geskitinfo.data.model.Equipamento;
import com.palancawilson.geskitinfo.data.model.Local;
import com.palancawilson.geskitinfo.data.model.Utilizador;
import com.palancawilson.geskitinfo.ui.base.FragmentoBase;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.navigation.fragment.NavHostFragment;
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
public class FragmentoNovoPedido extends FragmentoBase {

    private View raiz;
    private ModeloVisaoNovoPedido modeloVisao;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.activity_novo_pedido, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        this.raiz = view;
        super.onViewCreated(view, savedInstanceState);
        vincularCabecalho(view, "Novo pedido");

        modeloVisao = new ViewModelProvider(this).get(ModeloVisaoNovoPedido.class);

        configurarSolicitantes();
        configurarLocais();
        atualizarPrazo();

        raiz.findViewById(R.id.btnScanEquipment).setOnClickListener(v -> abrirLeitor());
        raiz.findViewById(R.id.btnRegisterRequest).setOnClickListener(v -> registar());
        raiz.findViewById(R.id.cbSelfLoan).setOnClickListener(v ->
                raiz.findViewById(R.id.spinnerRequester)
                        .setVisibility(((CheckBox) v).isChecked() ? View.GONE : View.VISIBLE));

        modeloVisao.obterEstado().observe(getViewLifecycleOwner(), this::apresentarEquipamentos);
        modeloVisao.carregar();
    }

    private void configurarSolicitantes() {
        Spinner seletor = raiz.findViewById(R.id.spinnerRequester);
        List<String> nomes = new ArrayList<>();
        for (Utilizador utilizador : modeloVisao.obterSolicitantes()) {
            nomes.add(utilizador.nome + " (" + utilizador.departamento + ")");
        }
        ArrayAdapter<String> adaptador = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, nomes);
        adaptador.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        seletor.setAdapter(adaptador);
    }

    private void configurarLocais() {
        Spinner seletor = raiz.findViewById(R.id.spinnerLoanLocation);
        List<String> nomes = new ArrayList<>();
        for (Local local : modeloVisao.obterLocais()) {
            nomes.add(local.nome);
        }
        ArrayAdapter<String> adaptador = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, nomes);
        adaptador.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        seletor.setAdapter(adaptador);
    }

    private void atualizarPrazo() {
        Calendar calendario = Calendar.getInstance();
        calendario.add(Calendar.DAY_OF_MONTH, 2);
        String prazo = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                .format(calendario.getTime());
        ((TextView) raiz.findViewById(R.id.tvLoanDeadline))
                .setText("Prazo de devolução: " + prazo + "\n(2 dias após o levantamento)");
    }

    private void abrirLeitor() {
        Bundle b = new Bundle();
        b.putString("kind", "EQUIPMENT");
        b.putString("title", "Ler equipamento");
        getParentFragmentManager().setFragmentResultListener("scan_result", getViewLifecycleOwner(), (k, res) -> {
            String msg = modeloVisao.adicionarEquipamento(res.getString("scan_result"));
            if (msg != null) mostrarMensagem(msg);
        });
        NavHostFragment.findNavController(this).navigate(R.id.dest_scanner, b);
    }

    /** Desenha os equipamentos selecionados a partir do estado do ViewModel. */
    private void apresentarEquipamentos(EstadoNovoPedido estado) {
        LinearLayout lista = raiz.findViewById(R.id.listNewPedidoEquip);
        lista.removeAllViews();
        if (estado.selecionados.isEmpty()) {
            lista.addView(criarCartao(requireContext(), "Nenhum equipamento adicionado.",
                    "Leia o código de um equipamento para o adicionar ao pedido."));
            return;
        }
        for (Equipamento equipamento : estado.selecionados) {
            LinearLayout linha = new LinearLayout(requireContext());
            linha.setOrientation(LinearLayout.HORIZONTAL);
            linha.setGravity(Gravity.CENTER_VERTICAL);
            linha.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            TextView cartao = criarCartao(requireContext(), equipamento.codigo + " — " + equipamento.nome,
                    equipamento.tipo + " • " + equipamento.marca + " • " + equipamento.estadoConservacao
                            + " • Qtd: " + equipamento.quantidade);
            LinearLayout.LayoutParams parametros = (LinearLayout.LayoutParams) cartao.getLayoutParams();
            parametros.weight = 1;
            parametros.width = 0;
            cartao.setLayoutParams(parametros);
            cartao.setOnClickListener(v -> {
                Bundle b = new Bundle();
                b.putString("equipment_code", equipamento.codigo);
                NavHostFragment.findNavController(this).navigate(R.id.action_novo_to_detalhe_equipamento, b);
            });
            linha.addView(cartao);

            Button remover = new Button(requireContext());
            remover.setText("✕");
            remover.setOnClickListener(v -> modeloVisao.removerEquipamento(equipamento));
            linha.addView(remover);
            lista.addView(linha);
        }
    }

    private void registar() {
        boolean proprio = ((CheckBox) raiz.findViewById(R.id.cbSelfLoan)).isChecked();
        Spinner seletorSolicitante = raiz.findViewById(R.id.spinnerRequester);
        Spinner seletorLocal = raiz.findViewById(R.id.spinnerLoanLocation);

        ResultadoRegistoNovoPedido resultado = modeloVisao.prepararRegisto(
                proprio, seletorSolicitante.getSelectedItemPosition(),
                seletorLocal.getSelectedItemPosition());
        if (resultado.erro != null) {
            mostrarMensagem(resultado.erro);
            return;
        }

        Bundle b = new Bundle();
        b.putString("requester_email", resultado.emailSolicitante);
        b.putString("technician", resultado.nomeTecnico);
        b.putString("local", resultado.nomeLocal);
        b.putString("deadline", resultado.prazo);
        b.putStringArray("equipment_codes", resultado.codigosEquipamento);
        NavHostFragment.findNavController(this).navigate(R.id.action_novo_to_rever, b);
    }
}
