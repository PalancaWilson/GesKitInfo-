package com.palancawilson.geskitinfo.ui.common;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;

import androidx.lifecycle.ViewModelProvider;

import com.palancawilson.geskitinfo.R;
import com.palancawilson.geskitinfo.ui.base.FragmentoBase;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.navigation.fragment.NavHostFragment;
import com.palancawilson.geskitinfo.viewmodel.common.EstadoLeitorCodigo;
import com.palancawilson.geskitinfo.viewmodel.common.ModeloVisaoLeitorCodigo;
import com.palancawilson.geskitinfo.viewmodel.common.SugestaoCodigo;

/**
 * Leitura/inserção manual de códigos de pedido, equipamento ou repasse.
 */
public class FragmentoLeitorCodigo extends FragmentoBase {

    public static final String EXTRA_KIND = "kind";
    public static final String EXTRA_TITLE = "title";
    public static final String EXTRA_RESULT = "scan_result";

    public static final String KIND_REQUEST = "REQUEST";
    public static final String KIND_EQUIPMENT = "EQUIPMENT";
    public static final String KIND_FORWARD = "FORWARD";
    public static final String KIND_ANY = "ANY";

    private EditText campoCodigo;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.activity_scanner, container, false);
    }

    @Override
        public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        String titulo = getArguments() != null ? getArguments().getString(EXTRA_TITLE) : null;
        vincularCabecalho(view, titulo != null ? titulo : "Ler c?digo");
        campoCodigo = view.findViewById(R.id.etScanCode);
        view.findViewById(R.id.btnScanConfirm).setOnClickListener(v -> confirmar());
        ModeloVisaoLeitorCodigo modeloVisao = new ViewModelProvider(this).get(ModeloVisaoLeitorCodigo.class);
        modeloVisao.obterEstado().observe(getViewLifecycleOwner(), this::apresentar);
        modeloVisao.carregar(getArguments() != null ? getArguments().getString(EXTRA_KIND) : null);
    }

    /** Desenha as sugestões de código fornecidas pelo ViewModel. */
    private void apresentar(EstadoLeitorCodigo estado) {
        LinearLayout lista = requireView().findViewById(R.id.listSuggestions);
        lista.removeAllViews();
        for (SugestaoCodigo sugestao : estado.sugestoes) {
            android.widget.TextView cartao = criarCartao(requireContext(), sugestao.rotulo, "Código: " + sugestao.codigo);
            cartao.setOnClickListener(v -> {
                campoCodigo.setText(sugestao.codigo);
                confirmar();
            });
            lista.addView(cartao);
        }
    }

    private void confirmar() {
        String codigo = campoCodigo.getText() != null ? campoCodigo.getText().toString().trim() : "";
        if (codigo.isEmpty()) {
            mostrarMensagem("Introduza ou seleccione um código.");
            return;
        }
        Bundle b = new Bundle();
        b.putString(EXTRA_RESULT, codigo);
        getParentFragmentManager().setFragmentResult("scan_result", b);
        NavHostFragment.findNavController(this).popBackStack();
    }
}
