package com.palancawilson.geskitinfo.ui.equipamentos;

import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.lifecycle.ViewModelProvider;

import com.palancawilson.geskitinfo.R;
import com.palancawilson.geskitinfo.ui.base.FragmentoBase;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.navigation.fragment.NavHostFragment;
import com.palancawilson.geskitinfo.ui.common.ImagemUtil;
import com.palancawilson.geskitinfo.viewmodel.equipamentos.EstadoDetalheEquipamento;
import com.palancawilson.geskitinfo.viewmodel.equipamentos.ModeloVisaoDetalheEquipamento;

/**
 * Detalhe de um equipamento e comunicação de problemas.
 */
public class FragmentoDetalheEquipamento extends FragmentoBase {

    public static final String EXTRA_EQUIPMENT_CODE = "equipment_code";
    public static final String EXTRA_REQUEST_CODE = "request_code";
    public static final String EXTRA_ITEM_INDEX = "item_index";

    private static final String[] TIPOS_PROBLEMA = {
            "Não liga", "Ecrã danificado", "Bateria com defeito",
            "Falta de acessórios", "Arranhões / danos físicos", "Outro"
    };

    private View raiz;
    private ModeloVisaoDetalheEquipamento modeloVisao;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.activity_equipment_detail, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        this.raiz = view;
        super.onViewCreated(view, savedInstanceState);
        vincularCabecalho(view, "Detalhes do equipamento");

        modeloVisao = new ViewModelProvider(this).get(ModeloVisaoDetalheEquipamento.class);
        modeloVisao.obterEstado().observe(getViewLifecycleOwner(), this::apresentar);

        raiz.findViewById(R.id.btnReportProblem).setOnClickListener(v -> mostrarDialogoProblema());

        modeloVisao.carregar(
                (getArguments() != null ? getArguments().getString(EXTRA_EQUIPMENT_CODE) : null),
                (getArguments() != null ? getArguments().getString(EXTRA_REQUEST_CODE) : null),
                (getArguments() != null ? getArguments().getInt(EXTRA_ITEM_INDEX, -1) : -1));
    }

    /** Desenha o equipamento a partir do estado fornecido pelo ViewModel. */
    private void apresentar(EstadoDetalheEquipamento estado) {
        if (!estado.encontrado) {
            mostrarMensagem("Equipamento não encontrado.");
            NavHostFragment.findNavController(this).popBackStack();
            return;
        }

        ImagemUtil.mostrar((ImageView) raiz.findViewById(R.id.imgEquipImagem), estado.imagemUri);
        ((TextView) raiz.findViewById(R.id.tvEquipName)).setText(estado.titulo);
        ((TextView) raiz.findViewById(R.id.tvEquipDetails)).setText(estado.detalhes);

        TextView tvProblema = raiz.findViewById(R.id.tvEquipProblem);
        if (estado.temProblema) {
            tvProblema.setText(estado.textoProblema);
            tvProblema.setVisibility(View.VISIBLE);
        } else {
            tvProblema.setVisibility(View.GONE);
        }
    }

    private void mostrarDialogoProblema() {
        LinearLayout caixa = new LinearLayout(requireContext());
        caixa.setOrientation(LinearLayout.VERTICAL);
        int margem = (int) (16 * getResources().getDisplayMetrics().density);
        caixa.setPadding(margem, margem, margem, 0);

        TextView rotulo = new TextView(requireContext());
        rotulo.setText("Tipo de problema");
        caixa.addView(rotulo);

        Spinner seletor = new Spinner(requireContext());
        ArrayAdapter<String> adaptador = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, TIPOS_PROBLEMA);
        adaptador.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        seletor.setAdapter(adaptador);
        caixa.addView(seletor);

        EditText descricao = new EditText(requireContext());
        descricao.setHint("Descrição do problema");
        descricao.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        descricao.setMinLines(2);
        caixa.addView(descricao);

        new AlertDialog.Builder(requireContext())
                .setTitle("Relatar problema")
                .setView(caixa)
                .setPositiveButton("Guardar", (d, w) -> {
                    boolean atualizado = modeloVisao.registarProblema(
                            seletor.getSelectedItem().toString(),
                            descricao.getText().toString().trim());
                    mostrarMensagem(atualizado ? "Problema registado."
                            : "Problema registado (sem pedido associado).");
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}
