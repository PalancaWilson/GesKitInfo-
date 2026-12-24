package com.palancawilson.geskitinfo.ui.equipamentos;

import android.app.DatePickerDialog;
import android.os.Bundle;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;

import java.util.Calendar;
import java.util.Locale;

import androidx.lifecycle.ViewModelProvider;

import com.palancawilson.geskitinfo.R;
import com.palancawilson.geskitinfo.ui.base.FragmentoBase;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.navigation.fragment.NavHostFragment;
import com.palancawilson.geskitinfo.ui.common.ImagemUtil;
import com.palancawilson.geskitinfo.viewmodel.equipamentos.EstadoAdicionarEquipamento;
import com.palancawilson.geskitinfo.viewmodel.equipamentos.ModeloVisaoAdicionarEquipamento;

/**
 * Ecrã de adição de equipamento ao inventário (Gestor DTI / Técnico).
 */
public class FragmentoAdicionarEquipamento extends FragmentoBase {

    private static final String[] ESTADOS = {"Bom", "Regular", "Mau"};

    private View raiz;
    private ModeloVisaoAdicionarEquipamento modeloVisao;
    private ActivityResultLauncher<String> escolherImagem;
    private String imagemUri;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.activity_adicionar_equipamento, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        this.raiz = view;
        super.onViewCreated(view, savedInstanceState);
        vincularCabecalho(view, "Adicionar equipamento");

        modeloVisao = new ViewModelProvider(this).get(ModeloVisaoAdicionarEquipamento.class);
        modeloVisao.obterEstado().observe(getViewLifecycleOwner(), this::apresentar);

        Spinner estados = raiz.findViewById(R.id.spinnerEquipEstado);
        ArrayAdapter<String> adaptador = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, ESTADOS);
        adaptador.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        estados.setAdapter(adaptador);

        escolherImagem = registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
            if (uri != null) {
                imagemUri = uri.toString();
                ImagemUtil.mostrar((ImageView) raiz.findViewById(R.id.imgEquipPreview), imagemUri);
            }
        });

        raiz.findViewById(R.id.btnEscolherImagem).setOnClickListener(v ->
                escolherImagem.launch("image/*"));
        raiz.findViewById(R.id.btnGuardarEquipamento).setOnClickListener(v -> guardar());
        configurarDataAquisicao();

        modeloVisao.carregar();
    }

    /** Atualiza o ecrã a partir do estado do ViewModel. */
    private void apresentar(EstadoAdicionarEquipamento estado) {
        ((TextView) raiz.findViewById(R.id.tvAddEquipCodigo))
                .setText("Código: " + estado.codigoSugerido);

        if (estado.erro != null) {
            mostrarMensagem(estado.erro);
        }
        if (estado.gravado) {
            mostrarMensagem("Equipamento " + estado.codigoCriado + " adicionado.");
            NavHostFragment.findNavController(this).popBackStack();
        }
    }

    private void configurarDataAquisicao() {
        EditText campo = raiz.findViewById(R.id.etEquipDataAquisicao);
        campo.setOnClickListener(v -> {
            Calendar calendario = Calendar.getInstance();
            new DatePickerDialog(requireContext(), (view, ano, mes, dia) ->
                    campo.setText(String.format(Locale.getDefault(),
                            "%02d/%02d/%04d", dia, mes + 1, ano)),
                    calendario.get(Calendar.YEAR), calendario.get(Calendar.MONTH),
                    calendario.get(Calendar.DAY_OF_MONTH)).show();
        });
    }

    private void guardar() {
        String nome = ((EditText) raiz.findViewById(R.id.etEquipNome)).getText().toString();
        String tipo = ((EditText) raiz.findViewById(R.id.etEquipTipo)).getText().toString();
        String categoria = ((EditText) raiz.findViewById(R.id.etEquipCategoria)).getText().toString();
        String marca = ((EditText) raiz.findViewById(R.id.etEquipMarca)).getText().toString();
        String numeroSerie = ((EditText) raiz.findViewById(R.id.etEquipModeloNumeroSerie)).getText().toString();
        String localizacao = ((EditText) raiz.findViewById(R.id.etEquipLocalizacao)).getText().toString();
        String dataAquisicao = ((EditText) raiz.findViewById(R.id.etEquipDataAquisicao)).getText().toString();
        String fornecedor = ((EditText) raiz.findViewById(R.id.etEquipFornecedor)).getText().toString();
        String observacoes = ((EditText) raiz.findViewById(R.id.etEquipObservacoes)).getText().toString();
        String estadoConservacao = ((Spinner) raiz.findViewById(R.id.spinnerEquipEstado))
                .getSelectedItem().toString();
        int quantidade = lerQuantidade();

        modeloVisao.guardar(nome, tipo, categoria, marca, numeroSerie, estadoConservacao,
                observacoes, localizacao, dataAquisicao, fornecedor, imagemUri, quantidade);
    }

    private int lerQuantidade() {
        String texto = ((EditText) raiz.findViewById(R.id.etEquipQuantidade)).getText().toString().trim();
        if (texto.isEmpty()) return 1;
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            return 1;
        }
    }
}
