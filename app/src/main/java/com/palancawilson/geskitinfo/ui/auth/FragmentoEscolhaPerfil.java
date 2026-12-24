package com.palancawilson.geskitinfo.ui.auth;

import android.os.Bundle;
import android.widget.Toast;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.palancawilson.geskitinfo.R;
import com.palancawilson.geskitinfo.viewmodel.auth.EstadoAutenticacao;
import com.palancawilson.geskitinfo.viewmodel.auth.ModeloVisaoEscolhaPerfil;

public class FragmentoEscolhaPerfil extends Fragment {

    private View raiz;
    private ModeloVisaoEscolhaPerfil modeloVisao;
    private boolean tecnico = false;
    private View cartaoSolicitante, cartaoTecnico;
    private TextView marcaSolicitante, marcaTecnico;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.activity_escolha_perfil, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        this.raiz = view;
        raiz.findViewById(R.id.btnBack).setOnClickListener(v -> NavHostFragment.findNavController(this).popBackStack());
        ((TextView) raiz.findViewById(R.id.tvToolbarTitle)).setText("Escolha do perfil");
        modeloVisao = new ViewModelProvider(this).get(ModeloVisaoEscolhaPerfil.class);
        cartaoSolicitante = raiz.findViewById(R.id.cardSolicitante);
        cartaoTecnico = raiz.findViewById(R.id.cardTecnico);
        marcaSolicitante = raiz.findViewById(R.id.tvCheckSolicitante);
        marcaTecnico = raiz.findViewById(R.id.tvCheckTecnico);
        cartaoSolicitante.setOnClickListener(v -> selecionar(false));
        cartaoTecnico.setOnClickListener(v -> selecionar(true));
        raiz.findViewById(R.id.btnContinuarPerfil).setOnClickListener(v -> modeloVisao.confirmar(tecnico));
        selecionar(false);
        modeloVisao.obterEstado().observe(getViewLifecycleOwner(), this::apresentar);
    }

    private void selecionar(boolean ehTecnico) {
        this.tecnico = ehTecnico;
        cartaoSolicitante.setBackgroundResource(ehTecnico ? R.drawable.bg_card : R.drawable.bg_card_selected);
        cartaoTecnico.setBackgroundResource(ehTecnico ? R.drawable.bg_card_selected : R.drawable.bg_card);
        marcaSolicitante.setText(ehTecnico ? "O" : "*");
        marcaSolicitante.setTextColor(requireContext().getColor(ehTecnico ? R.color.gk_subtle : R.color.gk_primary));
        marcaTecnico.setText(ehTecnico ? "*" : "O");
        marcaTecnico.setTextColor(requireContext().getColor(ehTecnico ? R.color.gk_primary : R.color.gk_subtle));
    }

    private void apresentar(EstadoAutenticacao estado) {
        if (!estado.sucesso) {
            android.widget.Toast.makeText(getContext(), estado.mensagem, Toast.LENGTH_SHORT).show();
            return;
        }
        NavHostFragment.findNavController(this).navigate(R.id.action_escolha_to_main);
    }
}
