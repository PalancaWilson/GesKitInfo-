package com.palancawilson.geskitinfo.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.palancawilson.geskitinfo.LoginActivity;
import com.palancawilson.geskitinfo.R;
import com.palancawilson.geskitinfo.store.AppState;

public class PerfilFragment extends Fragment {
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_perfil, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        TextView tvInfo = view.findViewById(R.id.tvProfileInfo);
        var user = AppState.get().currentUser;
        if (user != null) {
            tvInfo.setText("Nome: " + user.name + "\nEmail: " + user.email + "\nDepartamento: " + user.department + "\nPerfil: " + user.role);
        }
        view.findViewById(R.id.btnLogout).setOnClickListener(v -> new AlertDialog.Builder(requireContext())
                .setTitle("Terminar sessão")
                .setMessage("Deseja terminar a sessão?")
                .setPositiveButton("Sim", (d, w) -> {
                    AppState.get().currentUser = null;
                    startActivity(new Intent(getActivity(), LoginActivity.class));
                    requireActivity().finish();
                })
                .setNegativeButton("Não", null)
                .show());
        view.findViewById(R.id.btnDemoNotifs).setOnClickListener(v ->
                new AlertDialog.Builder(requireContext())
                        .setTitle("Notificação (simulada)")
                        .setMessage("Simular chegada ao ISPTEC (GPS/Wi-Fi)\n\n🔔 Heads-up: Dirija-se ao DTI/ISPTEC para devolver o equipamento.")
                        .setPositiveButton("OK", null)
                        .show());
    }
}
