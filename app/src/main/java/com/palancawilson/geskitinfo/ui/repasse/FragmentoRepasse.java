package com.palancawilson.geskitinfo.ui.repasse;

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
import com.palancawilson.geskitinfo.ui.base.FragmentoBase;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.navigation.fragment.NavHostFragment;
import com.palancawilson.geskitinfo.viewmodel.repasse.EstadoRepasse;
import com.palancawilson.geskitinfo.viewmodel.repasse.ModeloVisaoRepasse;

import java.util.ArrayList;
import java.util.List;

/**
 * Geração de um repasse de pedido (modo online ou offline).
 */
public class FragmentoRepasse extends FragmentoBase {

    public static final String EXTRA_REQUEST_CODE = "request_code";

    private View raiz;
    private ModeloVisaoRepasse modeloVisao;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.activity_repassar, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        this.raiz = view;
        super.onViewCreated(view, savedInstanceState);
        vincularCabecalho(view, "Repassar pedido");

        modeloVisao = new ViewModelProvider(this).get(ModeloVisaoRepasse.class);
        modeloVisao.obterEstado().observe(getViewLifecycleOwner(), this::apresentar);

        raiz.findViewById(R.id.btnGenerateForward).setOnClickListener(v -> gerarCodigo());
        raiz.findViewById(R.id.btnCancelForward).setOnClickListener(v -> NavHostFragment.findNavController(this).popBackStack());

        modeloVisao.carregar((getArguments() != null ? getArguments().getString(EXTRA_REQUEST_CODE) : null));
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
        raiz.findViewById(R.id.tvRepassarLabel).setVisibility(View.VISIBLE);
        raiz.findViewById(R.id.listRepassarPedidos).setVisibility(View.VISIBLE);
        raiz.findViewById(R.id.panelRepassarForm).setVisibility(View.GONE);
        raiz.findViewById(R.id.panelForwardCode).setVisibility(View.GONE);

        LinearLayout lista = raiz.findViewById(R.id.listRepassarPedidos);
        lista.removeAllViews();

        if (disponiveis.isEmpty()) {
            lista.addView(criarCartao(requireContext(), "Sem pedidos para repassar.",
                    "Apenas pedidos pendentes da sua responsabilidade podem ser repassados."));
            return;
        }
        for (PedidoEmprestimo pedido : disponiveis) {
            String corpo = pedido.criadoEm + " • " + pedido.itens.size() + " equipamento(s)"
                    + "\nDevolver até " + pedido.prazoDevolucao;
            TextView cartao = criarCartao(requireContext(), pedido.codigo + " — " + pedido.nomeRequerente, corpo);
            cartao.setOnClickListener(v -> modeloVisao.selecionar(pedido));
            lista.addView(cartao);
        }
    }

    private void mostrarFormulario(EstadoRepasse estado) {
        raiz.findViewById(R.id.tvRepassarLabel).setVisibility(View.GONE);
        raiz.findViewById(R.id.listRepassarPedidos).setVisibility(View.GONE);
        raiz.findViewById(R.id.panelForwardCode).setVisibility(View.GONE);
        raiz.findViewById(R.id.panelRepassarForm).setVisibility(View.VISIBLE);

        PedidoEmprestimo pedido = estado.selecionado;
        ((TextView) raiz.findViewById(R.id.tvRepassarInfo)).setText(
                "Pedido: " + pedido.codigo
                        + "\nResponsável actual: " + pedido.nomeRequerente
                        + "\nDepartamento: " + pedido.departamento
                        + "\nDevolver até: " + pedido.prazoDevolucao);

        Spinner seletor = raiz.findViewById(R.id.spinnerRecipient);
        List<String> nomes = new ArrayList<>();
        for (Utilizador utilizador : estado.destinatarios) {
            nomes.add(utilizador.nome + " (" + utilizador.departamento + ")");
        }
        ArrayAdapter<String> adaptador = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, nomes);
        adaptador.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        seletor.setAdapter(adaptador);
    }

    private void mostrarCodigo(EstadoRepasse estado) {
        raiz.findViewById(R.id.panelForwardCode).setVisibility(View.VISIBLE);
        raiz.findViewById(R.id.panelRepassarForm).setVisibility(View.GONE);

        ((TextView) raiz.findViewById(R.id.tvForwardCode)).setText(estado.codigoGerado);
        ((TextView) raiz.findViewById(R.id.tvForwardInfo)).setText(
                "Pedido: " + estado.selecionado.codigo
                        + "\nModo: " + estado.modoGerado
                        + "\nPara: " + estado.destinoNome + " (" + estado.destinoDepartamento + ")"
                        + "\nData/hora: " + estado.quandoGerado
                        + "\nLocal: DTI/ISPTEC"
                        + "\n\nO destinatário deve ler este código para confirmar o levantamento.");

        raiz.findViewById(R.id.btnConfirmForward).setOnClickListener(v -> {
            PedidoEmprestimo pedido = modeloVisao.confirmarRepasse();
            if (pedido == null) return;

            Bundle b = new Bundle();
            b.putString("header", "Repasse");
            b.putString("title", "Repasse gerado com sucesso");
            b.putString("message", "O c?digo deve ser lido pelo destinat?rio.");
            b.putStringArray("lines", new String[]{
                    "C?digo de repasse: " + estado.codigoGerado,
                    "Pedido: " + pedido.codigo,
                    "Modo: " + estado.modoGerado,
                    "Para: " + estado.destinoNome + " (" + estado.destinoDepartamento + ")",
                    "Data/hora: " + estado.quandoGerado,
                    "Local: DTI/ISPTEC"
            });
            NavHostFragment.findNavController(this).navigate(R.id.action_repasse_to_resultado, b);
            NavHostFragment.findNavController(this).popBackStack();
        });
    }

    private void gerarCodigo() {
        boolean offline = ((RadioButton) raiz.findViewById(R.id.rbOffline)).isChecked();
        String modo = offline ? "OFFLINE" : "ONLINE";
        int indice = ((Spinner) raiz.findViewById(R.id.spinnerRecipient)).getSelectedItemPosition();
        if (!modeloVisao.gerarCodigo(modo, indice)) {
            mostrarMensagem("Não há destinatários disponíveis.");
        }
    }
}
