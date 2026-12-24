package com.palancawilson.geskitinfo.ui.pedidos;

import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.StyleSpan;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;

import com.palancawilson.geskitinfo.R;
import com.palancawilson.geskitinfo.data.model.Equipamento;
import com.palancawilson.geskitinfo.ui.base.FragmentoBase;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.navigation.fragment.NavHostFragment;
import com.palancawilson.geskitinfo.viewmodel.pedidos.EstadoReverPedido;
import com.palancawilson.geskitinfo.viewmodel.pedidos.ModeloVisaoReverPedido;

/**
 * Revisão de um pedido antes da confirmação.
 */
public class FragmentoReverPedido extends FragmentoBase {

    public static final String EXTRA_REQUESTER_EMAIL = "requester_email";
    public static final String EXTRA_TECHNICIAN = "technician";
    public static final String EXTRA_LOCATION = "local";
    public static final String EXTRA_DEADLINE = "deadline";
    public static final String EXTRA_EQUIPMENT_CODES = "equipment_codes";

    private View raiz;
    private ModeloVisaoReverPedido modeloVisao;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.activity_rever_pedido, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        this.raiz = view;
        super.onViewCreated(view, savedInstanceState);
        vincularCabecalho(view, "Rever pedido");

        modeloVisao = new ViewModelProvider(this).get(ModeloVisaoReverPedido.class);
        modeloVisao.obterEstado().observe(getViewLifecycleOwner(), this::apresentar);

        raiz.findViewById(R.id.btnBackEdit).setOnClickListener(v -> NavHostFragment.findNavController(this).popBackStack());
        raiz.findViewById(R.id.btnConfirmRever).setOnClickListener(v -> confirmar());

        modeloVisao.carregar(
                (getArguments() != null ? getArguments().getString(EXTRA_REQUESTER_EMAIL) : null),
                (getArguments() != null ? getArguments().getString(EXTRA_TECHNICIAN) : null),
                (getArguments() != null ? getArguments().getString(EXTRA_LOCATION) : null),
                (getArguments() != null ? getArguments().getString(EXTRA_DEADLINE) : null),
                (getArguments() != null ? getArguments().getStringArray(EXTRA_EQUIPMENT_CODES) : null));
    }

    /** Desenha o resumo da revisão a partir do estado do ViewModel. */
    private void apresentar(EstadoReverPedido estado) {
        if (!estado.valido) {
            mostrarMensagem("Dados do pedido incompletos.");
            NavHostFragment.findNavController(this).popBackStack();
            return;
        }

        LinearLayout informacao = raiz.findViewById(R.id.listReverInfo);
        informacao.removeAllViews();
        addInfo(informacao, "Solicitante",
                estado.requerente.nome + " (" + estado.requerente.departamento + ")");
        addInfo(informacao, "Email", estado.requerente.email);
        addInfo(informacao, "Técnico", estado.tecnico);
        addInfo(informacao, "Local", estado.local);
        addInfo(informacao, "Devolver até", estado.prazo);

        LinearLayout lista = raiz.findViewById(R.id.listReverEquip);
        lista.removeAllViews();
        for (Equipamento equipamento : estado.equipamentos) {
            lista.addView(criarCartao(requireContext(), equipamento.codigo + " — " + equipamento.nome,
                    equipamento.tipo + " • " + equipamento.marca + " • " + equipamento.estadoConservacao));
        }
    }

    private void confirmar() {
        String codigo = modeloVisao.confirmar();
        if (codigo == null) return;

        Bundle b = new Bundle();
        b.putString("request_code", codigo);
        NavHostFragment.findNavController(this).navigate(R.id.action_rever_to_qr, b);
    }

    private void addInfo(LinearLayout pai, String rotulo, String valor) {
        TextView tv = new TextView(requireContext());
        SpannableStringBuilder texto = new SpannableStringBuilder();
        int inicio = texto.length();
        texto.append(rotulo);
        texto.setSpan(new StyleSpan(Typeface.BOLD), inicio, texto.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        texto.append("\n").append(valor == null ? "—" : valor);
        tv.setText(texto);
        tv.setTextSize(13f);
        tv.setTextColor(ContextCompat.getColor(requireContext(), R.color.gk_muted));
        tv.setPadding(0, dp(6), 0, dp(6));
        pai.addView(tv);
    }
}
