package com.palancawilson.geskitinfo;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.palancawilson.geskitinfo.data.User;
import com.palancawilson.geskitinfo.store.AppState;
import com.palancawilson.geskitinfo.ui.HomeFragment;
import com.palancawilson.geskitinfo.ui.HomeTecnicoFragment;
import com.palancawilson.geskitinfo.ui.LocaisFragment;
import com.palancawilson.geskitinfo.ui.PedidosFragment;
import com.palancawilson.geskitinfo.ui.PerfilFragment;

public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bottomNav = findViewById(R.id.bottomNav);
        User user = AppState.get().currentUser;

        if (user == null) {
            finish();
            return;
        }

        if (user.role == User.Role.TECNICO) {
            bottomNav.getMenu().clear();
            bottomNav.inflateMenu(R.menu.bottom_nav_tecnico);
            bottomNav.getMenu().findItem(R.id.nav_locais).setVisible(true);
            // tecnico menu has 3 items: home,pedidos,perfil; add locais dynamically not in XML above for tecnico? we created both files
        } else {
            bottomNav.getMenu().clear();
            bottomNav.inflateMenu(R.menu.bottom_nav_solicitante);
        }

        // Adjust tecnico menu: replace to include Locais
        if (user.role == User.Role.TECNICO) {
            bottomNav.getMenu().clear();
            bottomNav.getMenu().add(0, R.id.nav_home, 0, "Início").setIcon(android.R.drawable.ic_menu_view);
            bottomNav.getMenu().add(0, R.id.nav_pedidos, 1, "Pedidos").setIcon(android.R.drawable.ic_menu_agenda);
            bottomNav.getMenu().add(0, R.id.nav_locais, 2, "Locais").setIcon(android.R.drawable.ic_menu_mylocation);
            bottomNav.getMenu().add(0, R.id.nav_perfil, 3, "Perfil").setIcon(android.R.drawable.ic_menu_myplaces);
        }

        bottomNav.setOnItemSelectedListener(item -> {
            Fragment f = null;
            int id = item.getItemId();
            if (id == R.id.nav_home) f = (AppState.get().currentUser != null && AppState.get().currentUser.role == User.Role.TECNICO) ? new HomeTecnicoFragment() : new HomeFragment();
            else if (id == R.id.nav_pedidos) f = new PedidosFragment();
            else if (id == R.id.nav_locais) f = new LocaisFragment();
            else if (id == R.id.nav_perfil) f = new PerfilFragment();
            if (f != null) {
                getSupportFragmentManager().beginTransaction().replace(R.id.fragmentContainer, f).commit();
                return true;
            }
            return false;
        });

        bottomNav.setSelectedItemId(R.id.nav_home);
    }
}
