package com.palancawilson.geskitinfo.ui.perfil;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.palancawilson.geskitinfo.R;
import com.palancawilson.geskitinfo.ui.auth.AtividadeEntrada;
import com.palancawilson.geskitinfo.ui.notificacoes.AtividadeNotificacoes;
import com.palancawilson.geskitinfo.viewmodel.perfil.EstadoPerfil;
import com.palancawilson.geskitinfo.viewmodel.perfil.ModeloVisaoPerfil;

/**
 * Perfil do utilizador, estatísticas e terminar sessão.
 */
public class FragmentoPerfil extends Fragment {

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
        super.onViewCreated(view, savedInstanceState);

        modeloVisao = new ViewModelProvider(this).get(ModeloVisaoPerfil.class);

        view.findViewById(R.id.rowEditPerfil).setOnClickListener(v ->
                Toast.makeText(getContext(), "Edição de perfil (simulada).", Toast.LENGTH_SHORT).show());
        view.findViewById(R.id.rowAlterarPassword).setOnClickListener(v -> alterarPalavraPasse());
        view.findViewById(R.id.rowLembretes).setOnClickListener(v ->
                startActivity(new Intent(getActivity(), AtividadeNotificacoes.class)));
        view.findViewById(R.id.rowSobre).setOnClickListener(v -> new AlertDialog.Builder(requireContext())
                .setTitle("Sobre o GesKitInfo")
                .setMessage("GesKitInfo · Gestão de empréstimo de equipamentos informáticos do ISPTEC.\n\n"
                        + "Versão 1.0 — protótipo académico (dados simulados).")
                .setPositiveButton("Fechar", null)
                .show());
        view.findViewById(R.id.rowLogout).setOnClickListener(v -> new AlertDialog.Builder(requireContext())
                .setTitle("Terminar sessão")
                .setMessage("Deseja terminar a sessão?")
                .setPositiveButton("Sim", (d, w) -> {
                    modeloVisao.terminarSessao();
                    startActivity(new Intent(getActivity(), AtividadeEntrada.class));
                    requireActivity().finish();
                })
                .setNegativeButton("Não", null)
                .show());

        modeloVisao.obterEstado().observe(getViewLifecycleOwner(), this::apresentar);
    }

    /** Desenha o perfil a partir do estado fornecido pelo ViewModel. */
    private void apresentar(EstadoPerfil estado) {
        View view = getView();
        if (view == null || !estado.temUtilizador) return;

        ((TextView) view.findViewById(R.id.tvAvatar)).setText(estado.iniciais);
        ((TextView) view.findViewById(R.id.tvProfileName)).setText(estado.nome);
        ((TextView) view.findViewById(R.id.tvProfileEmail)).setText(estado.email);
        ((TextView) view.findViewById(R.id.tvProfileRole)).setText(estado.textoPapel);

        ((TextView) view.findViewById(R.id.tvStatPedidos)).setText(String.valueOf(estado.totalPedidos));
        ((TextView) view.findViewById(R.id.tvStatPendentes)).setText(String.valueOf(estado.totalPendentes));
        ((TextView) view.findViewById(R.id.tvStatDevolvidos)).setText(String.valueOf(estado.totalDevolvidos));
    }

    private void alterarPalavraPasse() {
        EditText entrada = new EditText(requireContext());
        entrada.setHint("Nova palavra-passe");
        entrada.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        int margem = Math.round(16 * getResources().getDisplayMetrics().density);
        entrada.setPadding(margem, margem, margem, 0);
        new AlertDialog.Builder(requireContext())
                .setTitle("Alterar palavra-passe")
                .setView(entrada)
                .setPositiveButton("Guardar", (d, w) -> {
                    boolean aceite = modeloVisao.alterarPalavraPasse(entrada.getText().toString());
                    Toast.makeText(getContext(),
                            aceite ? "Palavra-passe actualizada." : "Mínimo de 4 caracteres.",
                            Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}
