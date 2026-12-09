package com.palancawilson.geskitinfo.ui.locais;

import android.os.Bundle;
import android.text.InputType;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.lifecycle.ViewModelProvider;

import com.palancawilson.geskitinfo.R;
import com.palancawilson.geskitinfo.data.model.Local;
import com.palancawilson.geskitinfo.ui.base.AtividadeBase;
import com.palancawilson.geskitinfo.viewmodel.locais.EstadoDetalheLocal;
import com.palancawilson.geskitinfo.viewmodel.locais.ModeloVisaoDetalheLocal;

/**
 * Detalhe de um local de lembrete, com opções de edição e remoção.
 */
public class AtividadeDetalheLocal extends AtividadeBase {

    public static final String EXTRA_LOCAL_INDEX = "local_index";

    private static final String[] TIPOS = {"GPS", "Wi-Fi"};

    private ModeloVisaoDetalheLocal modeloVisao;
    private Local localAtual;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detalhe_local);
        vincularCabecalho("Detalhes do local");

        modeloVisao = new ViewModelProvider(this).get(ModeloVisaoDetalheLocal.class);
        modeloVisao.obterEstado().observe(this, this::apresentar);

        findViewById(R.id.btnEditarLocal).setOnClickListener(v -> mostrarEditor());
        findViewById(R.id.btnExcluirLocal).setOnClickListener(v -> confirmarExclusao());

        modeloVisao.carregar(getIntent().getIntExtra(EXTRA_LOCAL_INDEX, -1));
    }

    /** Desenha o local a partir do estado fornecido pelo ViewModel. */
    private void apresentar(EstadoDetalheLocal estado) {
        if (!estado.encontrado) {
            mostrarMensagem("Local não encontrado.");
            finish();
            return;
        }
        localAtual = estado.local;
        ((TextView) findViewById(R.id.tvLocalNome)).setText(estado.titulo);
        ((TextView) findViewById(R.id.tvLocalDetalhes)).setText(estado.detalhes);
    }

    private void mostrarEditor() {
        if (localAtual == null) return;

        LinearLayout caixa = new LinearLayout(this);
        caixa.setOrientation(LinearLayout.VERTICAL);
        int margem = (int) (16 * getResources().getDisplayMetrics().density);
        caixa.setPadding(margem, margem, margem, 0);

        EditText nome = new EditText(this);
        nome.setHint("Nome do local");
        nome.setInputType(InputType.TYPE_CLASS_TEXT);
        nome.setText(localAtual.nome);
        caixa.addView(nome);

        TextView rotuloTipo = new TextView(this);
        rotuloTipo.setText("Tipo de coordenadas");
        caixa.addView(rotuloTipo);

        Spinner tipo = new Spinner(this);
        ArrayAdapter<String> adaptador = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, TIPOS);
        adaptador.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        tipo.setAdapter(adaptador);
        tipo.setSelection(localAtual.tipo.equals("Wi-Fi") ? 1 : 0);
        caixa.addView(tipo);

        EditText detalhes = new EditText(this);
        detalhes.setHint("GPS: [lat, lon, raio]  |  Wi-Fi: SSIDs separados por vírgula");
        detalhes.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        detalhes.setMinLines(2);
        detalhes.setText(localAtual.detalhes);
        caixa.addView(detalhes);

        new AlertDialog.Builder(this)
                .setTitle("Editar local")
                .setView(caixa)
                .setPositiveButton("Guardar", (d, w) -> {
                    String nomeEscrito = nome.getText().toString().trim();
                    String tipoEscolhido = tipo.getSelectedItem().toString();
                    String detalhesEscritos = detalhes.getText().toString().trim();
                    if (nomeEscrito.isEmpty()) {
                        mostrarMensagem("O nome do local é obrigatório.");
                        return;
                    }
                    modeloVisao.guardar(nomeEscrito, tipoEscolhido,
                            detalhesEscritos.isEmpty() ? "—" : detalhesEscritos);
                    mostrarMensagem("Local atualizado.");
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void confirmarExclusao() {
        new AlertDialog.Builder(this)
                .setTitle("Excluir local")
                .setMessage("Pretende remover este local? Esta ação não pode ser revertida.")
                .setPositiveButton("Excluir", (d, w) -> {
                    modeloVisao.excluir();
                    mostrarMensagem("Local excluído.");
                    finish();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}
