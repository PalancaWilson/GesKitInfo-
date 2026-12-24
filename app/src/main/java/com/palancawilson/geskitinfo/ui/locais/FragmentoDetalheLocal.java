package com.palancawilson.geskitinfo.ui.locais;

import android.os.Bundle;
import android.view.View;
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
import com.palancawilson.geskitinfo.ui.base.FragmentoBase;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.navigation.fragment.NavHostFragment;
import com.palancawilson.geskitinfo.viewmodel.locais.EstadoDetalheLocal;
import com.palancawilson.geskitinfo.viewmodel.locais.ModeloVisaoDetalheLocal;

/**
 * Detalhe de um local de lembrete, com opções de edição e remoção.
 */
public class FragmentoDetalheLocal extends FragmentoBase {

    public static final String EXTRA_LOCAL_INDEX = "local_index";

    private static final String[] TIPOS = {"GPS", "Wi-Fi"};

    private View raiz;
    private ModeloVisaoDetalheLocal modeloVisao;
    private Local localAtual;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.activity_detalhe_local, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        this.raiz = view;
        super.onViewCreated(view, savedInstanceState);
        vincularCabecalho(view, "Detalhes do local");

        modeloVisao = new ViewModelProvider(this).get(ModeloVisaoDetalheLocal.class);
        modeloVisao.obterEstado().observe(getViewLifecycleOwner(), this::apresentar);

        raiz.findViewById(R.id.btnEditarLocal).setOnClickListener(v -> mostrarEditor());
        raiz.findViewById(R.id.btnExcluirLocal).setOnClickListener(v -> confirmarExclusao());

        modeloVisao.carregar((getArguments() != null ? getArguments().getInt(EXTRA_LOCAL_INDEX, -1) : -1));
    }

    /** Desenha o local a partir do estado fornecido pelo ViewModel. */
    private void apresentar(EstadoDetalheLocal estado) {
        if (!estado.encontrado) {
            mostrarMensagem("Local não encontrado.");
            NavHostFragment.findNavController(this).popBackStack();
            return;
        }
        localAtual = estado.local;
        ((TextView) raiz.findViewById(R.id.tvLocalNome)).setText(estado.titulo);
        ((TextView) raiz.findViewById(R.id.tvLocalDetalhes)).setText(estado.detalhes);
    }

    private void mostrarEditor() {
        if (localAtual == null) return;

        LinearLayout caixa = new LinearLayout(requireContext());
        caixa.setOrientation(LinearLayout.VERTICAL);
        int margem = (int) (16 * getResources().getDisplayMetrics().density);
        caixa.setPadding(margem, margem, margem, 0);

        EditText nome = new EditText(requireContext());
        nome.setHint("Nome do local");
        nome.setInputType(InputType.TYPE_CLASS_TEXT);
        nome.setText(localAtual.nome);
        caixa.addView(nome);

        TextView rotuloTipo = new TextView(requireContext());
        rotuloTipo.setText("Tipo de coordenadas");
        caixa.addView(rotuloTipo);

        Spinner tipo = new Spinner(requireContext());
        ArrayAdapter<String> adaptador = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, TIPOS);
        adaptador.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        tipo.setAdapter(adaptador);
        tipo.setSelection(localAtual.tipo.equals("Wi-Fi") ? 1 : 0);
        caixa.addView(tipo);

        EditText detalhes = new EditText(requireContext());
        detalhes.setHint("GPS: [lat, lon, raio]  |  Wi-Fi: SSIDs separados por vírgula");
        detalhes.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        detalhes.setMinLines(2);
        detalhes.setText(localAtual.detalhes);
        caixa.addView(detalhes);

        new AlertDialog.Builder(requireContext())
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
        new AlertDialog.Builder(requireContext())
                .setTitle("Excluir local")
                .setMessage("Pretende remover este local? Esta ação não pode ser revertida.")
                .setPositiveButton("Excluir", (d, w) -> {
                    modeloVisao.excluir();
                    mostrarMensagem("Local excluído.");
                    NavHostFragment.findNavController(this).popBackStack();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}
