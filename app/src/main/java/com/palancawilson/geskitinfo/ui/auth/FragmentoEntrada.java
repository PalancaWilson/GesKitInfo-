package com.palancawilson.geskitinfo.ui.auth;

import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.google.android.material.textfield.TextInputEditText;
import com.palancawilson.geskitinfo.R;
import com.palancawilson.geskitinfo.viewmodel.auth.EstadoAutenticacao;
import com.palancawilson.geskitinfo.viewmodel.auth.ModeloVisaoEntrada;

public class FragmentoEntrada extends Fragment {

    private View raiz;
    private ModeloVisaoEntrada modeloVisao;
    private TextView tvErro;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.activity_login, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        this.raiz = view;
        modeloVisao = new ViewModelProvider(this).get(ModeloVisaoEntrada.class);
        TextInputEditText campoEmail = raiz.findViewById(R.id.etEmail);
        TextInputEditText campoSenha = raiz.findViewById(R.id.etPassword);
        tvErro = raiz.findViewById(R.id.tvLoginError);

        raiz.findViewById(R.id.btnLogin).setOnClickListener(v -> {
            String email = campoEmail.getText() != null ? campoEmail.getText().toString().trim() : "";
            String senha = campoSenha.getText() != null ? campoSenha.getText().toString().trim() : "";
            modeloVisao.autenticar(email, senha);
        });
        raiz.findViewById(R.id.btnGoogle).setOnClickListener(v -> mostrarGoogleIndisponivel());
        raiz.findViewById(R.id.tvGoRegister).setOnClickListener(v -> NavHostFragment.findNavController(this).navigate(R.id.action_login_to_registo));
        raiz.findViewById(R.id.tvForgot).setOnClickListener(v -> recuperarPalavraPasse(campoEmail));

        modeloVisao.obterEstado().observe(getViewLifecycleOwner(), this::apresentar);
        modeloVisao.obterMensagemRecuperacao().observe(getViewLifecycleOwner(), mensagem ->
                new AlertDialog.Builder(requireContext())
                        .setTitle("Recuperação de palavra-passe")
                        .setMessage(mensagem)
                        .setPositiveButton("Fechar", null)
                        .show());
    }

    private void apresentar(EstadoAutenticacao estado) {
        if (estado.sucesso) {
            tvErro.setVisibility(View.GONE);
            NavHostFragment.findNavController(this).navigate(R.id.action_login_to_main);
        } else {
            tvErro.setText(estado.mensagem);
            tvErro.setVisibility(View.VISIBLE);
        }
    }

    private void recuperarPalavraPasse(TextInputEditText campoEmail) {
        EditText entrada = new EditText(requireContext());
        entrada.setHint("Email");
        entrada.setInputType(InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        if (campoEmail.getText() != null) entrada.setText(campoEmail.getText().toString().trim());
        int margem = Math.round(16 * getResources().getDisplayMetrics().density);
        entrada.setPadding(margem, margem, margem, 0);
        new AlertDialog.Builder(requireContext())
                .setTitle("Recuperar palavra-passe")
                .setMessage("Indique o email da conta para receber as instruções.")
                .setView(entrada)
                .setPositiveButton("Enviar", (d, w) -> modeloVisao.recuperarPalavraPasse(entrada.getText().toString()))
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void mostrarGoogleIndisponivel() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Entrar com Google")
                .setMessage("Funcionalidade pendente de configuração pelo DTI.")
                .setPositiveButton("Fechar", null)
                .show();
    }
}
