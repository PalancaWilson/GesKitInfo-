package com.palancawilson.geskitinfo.ui.main;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.palancawilson.geskitinfo.R;
import com.palancawilson.geskitinfo.ui.home.FragmentoInicioSolicitante;
import com.palancawilson.geskitinfo.ui.home.FragmentoInicioTecnico;
import com.palancawilson.geskitinfo.ui.locais.FragmentoLocais;
import com.palancawilson.geskitinfo.ui.notificacoes.FragmentoNotificacoes;
import com.palancawilson.geskitinfo.ui.pedidos.FragmentoPedidos;
import com.palancawilson.geskitinfo.ui.perfil.FragmentoPerfil;
import com.palancawilson.geskitinfo.viewmodel.main.EstadoPrincipal;
import com.palancawilson.geskitinfo.viewmodel.main.ModeloVisaoPrincipal;

public class FragmentoPrincipal extends Fragment {

    private BottomNavigationView barraInferior;
    private View raiz;
    private ModeloVisaoPrincipal modeloVisao;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_principal, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        this.raiz = view;
        super.onViewCreated(view, savedInstanceState);
        barraInferior = raiz.findViewById(R.id.bottomNav);
        modeloVisao = new ViewModelProvider(this).get(ModeloVisaoPrincipal.class);
        modeloVisao.obterEstado().observe(getViewLifecycleOwner(), this::configurar);
        modeloVisao.verificarSessao();
    }

    private void configurar(EstadoPrincipal estado) {
        if (!estado.sessaoValida) {
            NavHostFragment.findNavController(this).navigate(R.id.dest_login);
            return;
        }
        barraInferior.getMenu().clear();
        if (estado.tecnico) {
            barraInferior.inflateMenu(R.menu.bottom_nav_tecnico);
        } else {
            barraInferior.inflateMenu(R.menu.bottom_nav_solicitante);
        }
        barraInferior.setOnItemSelectedListener(item -> {
            Fragment fragmento = null;
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                fragmento = estado.tecnico ? new FragmentoInicioTecnico() : new FragmentoInicioSolicitante();
            } else if (id == R.id.nav_pedidos) {
                fragmento = new FragmentoPedidos();
            } else if (id == R.id.nav_notificacoes) {
                fragmento = new FragmentoNotificacoes();
            } else if (id == R.id.nav_locais) {
                fragmento = new FragmentoLocais();
            } else if (id == R.id.nav_perfil) {
                fragmento = new FragmentoPerfil();
            }
            if (fragmento != null) {
                getChildFragmentManager().beginTransaction()
                        .replace(R.id.fragmentContainer, fragmento).commit();
                return true;
            }
            return false;
        });
        if (barraInferior.getSelectedItemId() != R.id.nav_home) {
            barraInferior.setSelectedItemId(R.id.nav_home);
        } else {
            Fragment inicio = estado.tecnico ? new FragmentoInicioTecnico() : new FragmentoInicioSolicitante();
            getChildFragmentManager().beginTransaction().replace(R.id.fragmentContainer, inicio).commit();
        }
    }

    public void selectTab(int itemId) {
        if (barraInferior != null) barraInferior.setSelectedItemId(itemId);
    }
}
