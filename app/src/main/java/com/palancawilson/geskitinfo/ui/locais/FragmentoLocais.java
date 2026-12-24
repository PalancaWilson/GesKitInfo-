package com.palancawilson.geskitinfo.ui.locais;

import android.os.Bundle;
import android.widget.Toast;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;
import androidx.lifecycle.ViewModelProvider;

import com.palancawilson.geskitinfo.R;
import com.palancawilson.geskitinfo.data.model.Local;
import com.palancawilson.geskitinfo.viewmodel.locais.EstadoLocais;
import com.palancawilson.geskitinfo.viewmodel.locais.ModeloVisaoLocais;

/**
 * Gestão de locais usados nos lembretes de devolução.
 */
public class FragmentoLocais extends Fragment {

    private static final String[] TIPOS = {"GPS", "Wi-Fi"};

    private View raiz;
    private ModeloVisaoLocais modeloVisao;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_locais, container, false);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (modeloVisao != null) modeloVisao.atualizar();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        this.raiz = view;
        super.onViewCreated(view, savedInstanceState);

        modeloVisao = new ViewModelProvider(this).get(ModeloVisaoLocais.class);

        raiz.findViewById(R.id.btnAddLocal).setOnClickListener(v -> mostrarEditor(null, -1));

        modeloVisao.obterEstado().observe(getViewLifecycleOwner(), this::apresentar);
    }

    /** Desenha a lista de locais a partir do estado fornecido pelo ViewModel. */
    private void apresentar(EstadoLocais estado) {
        View view = getView();
        if (view == null) return;

        LinearLayout lista = raiz.findViewById(R.id.listLocais);
        lista.removeAllViews();
        if (estado.locais.isEmpty()) {
            lista.addView(criarCartao("Sem locais registados.",
                    "Adicione locais para activar lembretes."));
            return;
        }

        for (int i = 0; i < estado.locais.size(); i++) {
            Local local = estado.locais.get(i);
            final int indice = i;
            String corpo = "Tipo: " + local.tipo + " • " + local.detalhes
                    + "\nCriado por: " + local.criador;
            TextView cartao = criarCartao(local.nome, corpo);
            cartao.setOnClickListener(v -> abrirDetalhe(indice));
            lista.addView(cartao);
        }
    }

    private void abrirDetalhe(int indice) {
        Bundle b = new Bundle();
        b.putInt("location_index", indice);
        androidx.navigation.fragment.NavHostFragment.findNavController(this).navigate(R.id.action_global_detalhe_local, b);
    }

    private void mostrarEditor(@Nullable Local existente, int indice) {
        LinearLayout caixa = new LinearLayout(requireContext());
        caixa.setOrientation(LinearLayout.VERTICAL);
        int margem = (int) (16 * getResources().getDisplayMetrics().density);
        caixa.setPadding(margem, margem, margem, 0);

        EditText nome = new EditText(requireContext());
        nome.setHint("Nome do local");
        nome.setInputType(InputType.TYPE_CLASS_TEXT);
        caixa.addView(nome);

        TextView rotuloTipo = new TextView(requireContext());
        rotuloTipo.setText("Tipo de coordenadas");
        caixa.addView(rotuloTipo);

        Spinner tipo = new Spinner(requireContext());
        ArrayAdapter<String> adaptador = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, TIPOS);
        adaptador.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        tipo.setAdapter(adaptador);
        caixa.addView(tipo);

        EditText detalhes = new EditText(requireContext());
        detalhes.setHint("GPS: [lat, lon, raio]  |  Wi-Fi: SSIDs separados por vírgula");
        detalhes.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        detalhes.setMinLines(2);
        caixa.addView(detalhes);

        if (existente != null) {
            nome.setText(existente.nome);
            tipo.setSelection(existente.tipo.equals("Wi-Fi") ? 1 : 0);
            detalhes.setText(existente.detalhes);
        }

                AlertDialog.Builder construtor = new AlertDialog.Builder(requireContext())
                .setTitle(existente == null ? "Adicionar local" : "Editar local")
                .setView(caixa)
                .setPositiveButton("Guardar", (d, w) -> {
                    String nomeEscrito = nome.getText().toString().trim();
                    String tipoEscolhido = tipo.getSelectedItem().toString();
                    String detalhesEscritos = detalhes.getText().toString().trim();
                    if (nomeEscrito.isEmpty()) {
                        avisar("O nome do local ? obrigat?rio.");
                        return;
                    }
                    String autor = modeloVisao.obterNomeUtilizadorAtual();
                    Local local = new Local(nomeEscrito, tipoEscolhido,
                            detalhesEscritos.isEmpty() ? "-" : detalhesEscritos, autor);
                    modeloVisao.guardar(indice, local, autor);
                    Bundle b = new Bundle();
                    b.putString("local_message", "Local de devolu??o atualizado.");
                    androidx.navigation.fragment.NavHostFragment.findNavController(this).navigate(R.id.action_global_local_atualizado, b);
                })
                .setNegativeButton("Cancelar", null);

        if (existente != null) {
            construtor.setNeutralButton("Excluir", (d, w) -> {
                modeloVisao.excluir(indice);
                avisar("Local excluído.");
            });
        }
        construtor.show();
    }

    private TextView criarCartao(String titulo, String corpo) {
        TextView texto = new TextView(getContext());
        android.text.SpannableStringBuilder construtor = new android.text.SpannableStringBuilder();
        int inicio = construtor.length();
        construtor.append(titulo);
        construtor.setSpan(new android.text.style.StyleSpan(android.graphics.Typeface.BOLD),
                inicio, construtor.length(), android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        construtor.append("\n").append(corpo);
        texto.setText(construtor);
        int margem = (int) (16 * getResources().getDisplayMetrics().density);
        texto.setPadding(margem, margem, margem, margem);
        texto.setTextColor(getResources().getColor(R.color.gk_text, null));
        texto.setTextSize(14f);
        texto.setLineSpacing(4f, 1f);
        texto.setBackgroundResource(R.drawable.bg_card);
        LinearLayout.LayoutParams parametros = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        parametros.bottomMargin = (int) (10 * getResources().getDisplayMetrics().density);
        texto.setLayoutParams(parametros);
        return texto;
    }

    private void avisar(String mensagem) {
        android.widget.Toast.makeText(requireContext(), mensagem, android.widget.Toast.LENGTH_SHORT).show();
    }
}
