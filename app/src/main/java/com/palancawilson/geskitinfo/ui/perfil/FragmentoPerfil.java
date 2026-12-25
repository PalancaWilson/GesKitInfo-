package com.palancawilson.geskitinfo.ui.perfil;

import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.palancawilson.geskitinfo.R;
import com.palancawilson.geskitinfo.util.ValidacaoCredenciais;
import com.palancawilson.geskitinfo.viewmodel.perfil.EstadoPerfil;
import com.palancawilson.geskitinfo.viewmodel.perfil.ModeloVisaoPerfil;

/** Perfil do utilizador, estatísticas e terminar sessão. */
public class FragmentoPerfil extends Fragment {

    private View raiz;
    private ModeloVisaoPerfil modeloVisao;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_perfil, container, false);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (modeloVisao != null) modeloVisao.atualizar();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        this.raiz = view;
        modeloVisao = new ViewModelProvider(this).get(ModeloVisaoPerfil.class);

        raiz.findViewById(R.id.rowEditPerfil).setOnClickListener(v -> editarPerfil());
        raiz.findViewById(R.id.rowAlterarPassword).setOnClickListener(v -> alterarPalavraPasse());
        raiz.findViewById(R.id.rowLembretes).setOnClickListener(v ->
                NavHostFragment.findNavController(this).navigate(R.id.action_global_notificacoes));
        raiz.findViewById(R.id.rowSobre).setOnClickListener(v -> new AlertDialog.Builder(requireContext())
                .setTitle("Sobre o GesKitInfo")
                .setMessage("GesKitInfo · Gestão de empréstimo de equipamentos informáticos do ISPTEC.\n\n"
                        + "Versão 1.0 — ligado ao servidor GesKitInfo.")
                .setPositiveButton("Fechar", null)
                .show());
        raiz.findViewById(R.id.rowLogout).setOnClickListener(v -> new AlertDialog.Builder(requireContext())
                .setTitle("Terminar sessão")
                .setMessage("Deseja terminar a sessão?")
                .setPositiveButton("Sim", (d, w) -> {
                    modeloVisao.terminarSessao();
                    NavHostFragment.findNavController(this).navigate(R.id.action_global_login);
                })
                .setNegativeButton("Não", null)
                .show());

        modeloVisao.obterEstado().observe(getViewLifecycleOwner(), this::apresentar);
    }

    private void apresentar(EstadoPerfil estado) {
        View view = getView();
        if (view == null || !estado.temUtilizador) return;
        ((TextView) raiz.findViewById(R.id.tvAvatar)).setText(estado.iniciais);
        ((TextView) raiz.findViewById(R.id.tvProfileName)).setText(estado.nome);
        ((TextView) raiz.findViewById(R.id.tvProfileEmail)).setText(estado.email);
        ((TextView) raiz.findViewById(R.id.tvProfileRole)).setText(estado.textoPapel);
        ((TextView) raiz.findViewById(R.id.tvStatPedidos)).setText(String.valueOf(estado.totalPedidos));
        ((TextView) raiz.findViewById(R.id.tvStatPendentes)).setText(String.valueOf(estado.totalPendentes));
        ((TextView) raiz.findViewById(R.id.tvStatDevolvidos)).setText(String.valueOf(estado.totalDevolvidos));
    }

    private void editarPerfil() {
        EstadoPerfil estado = modeloVisao.obterEstado().getValue();
        if (estado == null || !estado.temUtilizador) return;

        int margem = Math.round(16 * getResources().getDisplayMetrics().density);
        LinearLayout painel = new LinearLayout(requireContext());
        painel.setOrientation(LinearLayout.VERTICAL);
        painel.setPadding(margem, margem, margem, 0);

        EditText campoNome = new EditText(requireContext());
        campoNome.setHint("Nome");
        campoNome.setText(estado.nome);
        painel.addView(campoNome);

        Spinner seletor = new Spinner(requireContext());
        ArrayAdapter<String> adaptador = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, modeloVisao.obterDepartamentos());
        adaptador.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        seletor.setAdapter(adaptador);
        for (int i = 0; i < adaptador.getCount(); i++) {
            if (adaptador.getItem(i).equalsIgnoreCase(estado.departamento)) { seletor.setSelection(i); break; }
        }
        painel.addView(seletor);

        new AlertDialog.Builder(requireContext())
                .setTitle("Editar perfil")
                .setView(painel)
                .setPositiveButton("Guardar", (d, w) -> {
                    String nome = campoNome.getText().toString().trim();
                    String departamento = seletor.getSelectedItem() != null ? seletor.getSelectedItem().toString() : "";
                    if (nome.length() < 2 || nome.length() > 100) {
                        Toast.makeText(getContext(), "Nome deve ter entre 2 e 100 caracteres.", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (departamento.trim().isEmpty()) {
                        Toast.makeText(getContext(), "Seleccione um departamento.", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    try {
                        boolean ok = modeloVisao.atualizarPerfil(nome, departamento);
                        Toast.makeText(getContext(), ok ? "Perfil actualizado." : "Dados inválidos.", Toast.LENGTH_SHORT).show();
                        if (ok) modeloVisao.atualizar();
                    } catch (RuntimeException e) {
                        Toast.makeText(getContext(), e.getMessage() != null ? e.getMessage() : "Não foi possível actualizar o perfil.", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void alterarPalavraPasse() {
        int margem = Math.round(16 * getResources().getDisplayMetrics().density);
        LinearLayout painel = new LinearLayout(requireContext());
        painel.setOrientation(LinearLayout.VERTICAL);
        painel.setPadding(margem, margem, margem, 0);

        EditText campoAtual = new EditText(requireContext());
        campoAtual.setHint("Palavra-passe atual");
        campoAtual.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        painel.addView(campoAtual);

        EditText campoNova = new EditText(requireContext());
        campoNova.setHint("Nova palavra-passe");
        campoNova.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        painel.addView(campoNova);

        new AlertDialog.Builder(requireContext())
                .setTitle("Alterar palavra-passe")
                .setView(painel)
                .setPositiveButton("Guardar", (d, w) -> {
                    String atual = campoAtual.getText().toString();
                    String nova = campoNova.getText().toString();
                    if (atual.isEmpty()) {
                        Toast.makeText(getContext(), "Indique a palavra-passe atual.", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (!ValidacaoCredenciais.palavraPasseForte(nova)) {
                        Toast.makeText(getContext(), ValidacaoCredenciais.MENSAGEM_PALAVRA_PASSE, Toast.LENGTH_LONG).show();
                        return;
                    }
                    try {
                        boolean aceite = modeloVisao.alterarPalavraPasse(atual, nova);
                        if (!aceite) {
                            Toast.makeText(getContext(), ValidacaoCredenciais.MENSAGEM_PALAVRA_PASSE, Toast.LENGTH_LONG).show();
                            return;
                        }
                        Toast.makeText(getContext(), "Palavra-passe actualizada. Inicie sessão novamente.", Toast.LENGTH_SHORT).show();
                        modeloVisao.terminarSessao();
                        NavHostFragment.findNavController(this).navigate(R.id.action_global_login);
                    } catch (RuntimeException e) {
                        Toast.makeText(getContext(), e.getMessage() != null ? e.getMessage() : "Não foi possível alterar a palavra-passe.", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}