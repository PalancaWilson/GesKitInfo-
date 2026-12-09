package com.palancawilson.geskitinfo.ui.equipamentos;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;

import java.util.Calendar;
import java.util.Locale;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.lifecycle.ViewModelProvider;

import com.palancawilson.geskitinfo.R;
import com.palancawilson.geskitinfo.ui.base.AtividadeBase;
import com.palancawilson.geskitinfo.ui.common.ImagemUtil;
import com.palancawilson.geskitinfo.viewmodel.equipamentos.EstadoAdicionarEquipamento;
import com.palancawilson.geskitinfo.viewmodel.equipamentos.ModeloVisaoAdicionarEquipamento;

/**
 * Ecrã de adição de equipamento ao inventário (Gestor DTI / Técnico).
 */
public class AtividadeAdicionarEquipamento extends AtividadeBase {

    private static final String[] ESTADOS = {"Bom", "Regular", "Mau"};

    private ModeloVisaoAdicionarEquipamento modeloVisao;
    private ActivityResultLauncher<String> escolherImagem;
    private String imagemUri;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_adicionar_equipamento);
        vincularCabecalho("Adicionar equipamento");

        modeloVisao = new ViewModelProvider(this).get(ModeloVisaoAdicionarEquipamento.class);
        modeloVisao.obterEstado().observe(this, this::apresentar);

        Spinner estados = findViewById(R.id.spinnerEquipEstado);
        ArrayAdapter<String> adaptador = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, ESTADOS);
        adaptador.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        estados.setAdapter(adaptador);

        escolherImagem = registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
            if (uri != null) {
                imagemUri = uri.toString();
                ImagemUtil.mostrar((ImageView) findViewById(R.id.imgEquipPreview), imagemUri);
            }
        });

        findViewById(R.id.btnEscolherImagem).setOnClickListener(v ->
                escolherImagem.launch("image/*"));
        findViewById(R.id.btnGuardarEquipamento).setOnClickListener(v -> guardar());
        configurarDataAquisicao();

        modeloVisao.carregar();
    }

    /** Atualiza o ecrã a partir do estado do ViewModel. */
    private void apresentar(EstadoAdicionarEquipamento estado) {
        ((TextView) findViewById(R.id.tvAddEquipCodigo))
                .setText("Código: " + estado.codigoSugerido);

        if (estado.erro != null) {
            mostrarMensagem(estado.erro);
        }
        if (estado.gravado) {
            mostrarMensagem("Equipamento " + estado.codigoCriado + " adicionado.");
            finish();
        }
    }

    private void configurarDataAquisicao() {
        EditText campo = findViewById(R.id.etEquipDataAquisicao);
        campo.setOnClickListener(v -> {
            Calendar calendario = Calendar.getInstance();
            new DatePickerDialog(this, (view, ano, mes, dia) ->
                    campo.setText(String.format(Locale.getDefault(),
                            "%02d/%02d/%04d", dia, mes + 1, ano)),
                    calendario.get(Calendar.YEAR), calendario.get(Calendar.MONTH),
                    calendario.get(Calendar.DAY_OF_MONTH)).show();
        });
    }

    private void guardar() {
        String nome = ((EditText) findViewById(R.id.etEquipNome)).getText().toString();
        String tipo = ((EditText) findViewById(R.id.etEquipTipo)).getText().toString();
        String categoria = ((EditText) findViewById(R.id.etEquipCategoria)).getText().toString();
        String marca = ((EditText) findViewById(R.id.etEquipMarca)).getText().toString();
        String numeroSerie = ((EditText) findViewById(R.id.etEquipModeloNumeroSerie)).getText().toString();
        String localizacao = ((EditText) findViewById(R.id.etEquipLocalizacao)).getText().toString();
        String dataAquisicao = ((EditText) findViewById(R.id.etEquipDataAquisicao)).getText().toString();
        String fornecedor = ((EditText) findViewById(R.id.etEquipFornecedor)).getText().toString();
        String observacoes = ((EditText) findViewById(R.id.etEquipObservacoes)).getText().toString();
        String estadoConservacao = ((Spinner) findViewById(R.id.spinnerEquipEstado))
                .getSelectedItem().toString();
        int quantidade = lerQuantidade();

        modeloVisao.guardar(nome, tipo, categoria, marca, numeroSerie, estadoConservacao,
                observacoes, localizacao, dataAquisicao, fornecedor, imagemUri, quantidade);
    }

    private int lerQuantidade() {
        String texto = ((EditText) findViewById(R.id.etEquipQuantidade)).getText().toString().trim();
        if (texto.isEmpty()) return 1;
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            return 1;
        }
    }
}
