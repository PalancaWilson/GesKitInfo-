package com.palancawilson.geskitinfo.ui;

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

import com.palancawilson.geskitinfo.LoginActivity;
import com.palancawilson.geskitinfo.NotificacoesActivity;
import com.palancawilson.geskitinfo.R;
import com.palancawilson.geskitinfo.data.LoanRequest;
import com.palancawilson.geskitinfo.data.User;
import com.palancawilson.geskitinfo.data.repository.Repositories;

import java.util.List;

public class PerfilFragment extends Fragment {
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_perfil, container, false);
    }

    @Override
    public void onResume() {
        super.onResume();
        render();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        view.findViewById(R.id.rowEditPerfil).setOnClickListener(v ->
                Toast.makeText(getContext(), "Edição de perfil (simulada).", Toast.LENGTH_SHORT).show());
        view.findViewById(R.id.rowAlterarPassword).setOnClickListener(v -> changePassword());
        view.findViewById(R.id.rowLembretes).setOnClickListener(v ->
                startActivity(new Intent(getActivity(), NotificacoesActivity.class)));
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
                    Repositories.get().setCurrentUser(null);
                    startActivity(new Intent(getActivity(), LoginActivity.class));
                    requireActivity().finish();
                })
                .setNegativeButton("Não", null)
                .show());

        render();
    }

    private void changePassword() {
        User user = Repositories.get().getCurrentUser();
        if (user == null) return;
        EditText input = new EditText(requireContext());
        input.setHint("Nova palavra-passe");
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        int pad = Math.round(16 * getResources().getDisplayMetrics().density);
        input.setPadding(pad, pad, pad, 0);
        new AlertDialog.Builder(requireContext())
                .setTitle("Alterar palavra-passe")
                .setView(input)
                .setPositiveButton("Guardar", (d, w) -> {
                    String p = input.getText().toString().trim();
                    if (p.length() < 4) {
                        Toast.makeText(getContext(), "Mínimo de 4 caracteres.", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    user.password = p;
                    Toast.makeText(getContext(), "Palavra-passe actualizada.", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void render() {
        View view = getView();
        if (view == null) return;

        User user = Repositories.get().getCurrentUser();
        if (user == null) return;

        ((TextView) view.findViewById(R.id.tvAvatar)).setText(initials(user.name));
        ((TextView) view.findViewById(R.id.tvProfileName)).setText(user.name);
        ((TextView) view.findViewById(R.id.tvProfileEmail)).setText(user.email);

        TextView role = view.findViewById(R.id.tvProfileRole);
        if (user.role == User.Role.TECNICO) {
            role.setText("Técnico " + user.department + " · ISPTEC");
        } else {
            role.setText("Solicitante · " + user.department);
        }

        List<LoanRequest> list = user.role == User.Role.TECNICO
                ? Repositories.get().getRequests()
                : Repositories.get().requestsFor(user);
        int pendentes = 0, devolvidos = 0;
        for (LoanRequest r : list) {
            if (r.isPending()) pendentes++;
            if (r.status == LoanRequest.Status.DEVOLVIDO || r.status == LoanRequest.Status.ARQUIVADO) devolvidos++;
        }
        ((TextView) view.findViewById(R.id.tvStatPedidos)).setText(String.valueOf(list.size()));
        ((TextView) view.findViewById(R.id.tvStatPendentes)).setText(String.valueOf(pendentes));
        ((TextView) view.findViewById(R.id.tvStatDevolvidos)).setText(String.valueOf(devolvidos));
    }

    private String initials(String name) {
        if (name == null || name.trim().isEmpty()) return "?";
        String[] parts = name.trim().split("\\s+");
        StringBuilder sb = new StringBuilder();
        sb.append(Character.toUpperCase(parts[0].charAt(0)));
        if (parts.length > 1) {
            sb.append(Character.toUpperCase(parts[parts.length - 1].charAt(0)));
        }
        return sb.toString();
    }
}
