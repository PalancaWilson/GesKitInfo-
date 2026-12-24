package com.palancawilson.geskitinfo.ui.auth;

import android.os.Bundle;
import android.widget.Toast;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.google.android.material.textfield.TextInputEditText;
import com.palancawilson.geskitinfo.R;
import com.palancawilson.geskitinfo.viewmodel.auth.EstadoAutenticacao;
import com.palancawilson.geskitinfo.viewmodel.auth.ModeloVisaoRegisto;

public class FragmentoRegisto extends Fragment {

    private View raiz;
    private ModeloVisaoRegisto modeloVisao;
    private TextView tvErro;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.activity_register, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        this.raiz = view;
        raiz.findViewById(R.id.btnBack).setOnClickListener(v -> NavHostFragment.findNavController(this).popBackStack());
        ((TextView) raiz.findViewById(R.id.tvToolbarTitle)).setText("Registo de utilizador");
        modeloVisao = new ViewModelProvider(this).get(ModeloVisaoRegisto.class);

        Spinner seletor = raiz.findViewById(R.id.spinnerDepartment);
        ArrayAdapter<String> adaptador = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, modeloVisao.obterDepartamentos());
        adaptador.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        seletor.setAdapter(adaptador);

        TextInputEditText campoNome = raiz.findViewById(R.id.etRegName);
        TextInputEditText campoEmail = raiz.findViewById(R.id.etRegEmail);
        TextInputEditText campoSenha = raiz.findViewById(R.id.etRegPassword);
        TextInputEditText campoConfirmacao = raiz.findViewById(R.id.etRegPassword2);
        tvErro = raiz.findViewById(R.id.tvRegError);

        raiz.findViewById(R.id.btnRegister).setOnClickListener(v -> {
            String nome = texto(campoNome);
            String email = texto(campoEmail);
            String senha = campoSenha.getText() != null ? campoSenha.getText().toString() : "";
            String confirmacao = campoConfirmacao.getText() != null ? campoConfirmacao.getText().toString() : "";
            String departamento = seletor.getSelectedItem() != null ? seletor.getSelectedItem().toString() : "";
            modeloVisao.registar(nome, email, senha, confirmacao, departamento);
        });
        raiz.findViewById(R.id.btnRegisterGoogle).setOnClickListener(v ->
                new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                        .setTitle("Registo com Google")
                        .setMessage("Funcionalidade pendente de configuração pelo DTI.")
                        .setPositiveButton("Fechar", null)
                        .show());
        raiz.findViewById(R.id.tvGoLogin).setOnClickListener(v -> NavHostFragment.findNavController(this).popBackStack());
        modeloVisao.obterEstado().observe(getViewLifecycleOwner(), this::apresentar);
    }

    private void apresentar(EstadoAutenticacao estado) {
        if (estado.sucesso) {
            android.widget.Toast.makeText(getContext(), estado.mensagem, Toast.LENGTH_SHORT).show();
            NavHostFragment.findNavController(this).navigate(R.id.action_registo_to_main);
        } else {
            tvErro.setText(estado.mensagem);
            tvErro.setVisibility(View.VISIBLE);
        }
    }

    private String texto(TextInputEditText campo) {
        return campo.getText() != null ? campo.getText().toString().trim() : "";
    }
}
