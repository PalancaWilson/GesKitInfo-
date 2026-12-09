package com.palancawilson.geskitinfo.ui.main;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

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

/**
 * Ecrã principal com navegação inferior; monta o início conforme o perfil.
 */
public class AtividadePrincipal extends AppCompatActivity {

    private BottomNavigationView barraInferior;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        barraInferior = findViewById(R.id.bottomNav);

        ModeloVisaoPrincipal modeloVisao = new ViewModelProvider(this).get(ModeloVisaoPrincipal.class);
        modeloVisao.obterEstado().observe(this, this::configurar);
        modeloVisao.verificarSessao();
    }

    /** Configura menu e navegação a partir do estado fornecido pelo ViewModel. */
    private void configurar(EstadoPrincipal estado) {
        if (!estado.sessaoValida) {
            finish();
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
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragmentContainer, fragmento).commit();
                return true;
            }
            return false;
        });

        barraInferior.setSelectedItemId(R.id.nav_home);
    }

    public void selectTab(int itemId) {
        if (barraInferior != null) barraInferior.setSelectedItemId(itemId);
    }
}
