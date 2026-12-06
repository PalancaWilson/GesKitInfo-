package com.palancawilson.geskitinfo;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.palancawilson.geskitinfo.data.User;
import com.palancawilson.geskitinfo.data.repository.Repositories;
import com.palancawilson.geskitinfo.ui.HomeFragment;
import com.palancawilson.geskitinfo.ui.HomeTecnicoFragment;
import com.palancawilson.geskitinfo.ui.LocaisFragment;
import com.palancawilson.geskitinfo.ui.NotificacoesFragment;
import com.palancawilson.geskitinfo.ui.PedidosFragment;
import com.palancawilson.geskitinfo.ui.PerfilFragment;

public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bottomNav = findViewById(R.id.bottomNav);
        User user = Repositories.get().getCurrentUser();

        if (user == null) {
            finish();
            return;
        }

        bottomNav.getMenu().clear();
        if (user.role == User.Role.TECNICO) {
            bottomNav.inflateMenu(R.menu.bottom_nav_tecnico);
        } else {
            bottomNav.inflateMenu(R.menu.bottom_nav_solicitante);
        }

        bottomNav.setOnItemSelectedListener(item -> {
            Fragment f = null;
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                f = user.role == User.Role.TECNICO ? new HomeTecnicoFragment() : new HomeFragment();
            } else if (id == R.id.nav_pedidos) {
                f = new PedidosFragment();
            } else if (id == R.id.nav_notificacoes) {
                f = new NotificacoesFragment();
            } else if (id == R.id.nav_locais) {
                f = new LocaisFragment();
            } else if (id == R.id.nav_perfil) {
                f = new PerfilFragment();
            }
            if (f != null) {
                getSupportFragmentManager().beginTransaction().replace(R.id.fragmentContainer, f).commit();
                return true;
            }
            return false;
        });

        bottomNav.setSelectedItemId(R.id.nav_home);
    }

    public void selectTab(int itemId) {
        if (bottomNav != null) bottomNav.setSelectedItemId(itemId);
    }
}
