package com.palancawilson.geskitinfo.ui.auth;
import com.palancawilson.geskitinfo.R;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.palancawilson.geskitinfo.data.remote.ConfiguracaoRemota;
import com.palancawilson.geskitinfo.data.remote.RepositorioRemoto;
import com.palancawilson.geskitinfo.data.remote.SessaoRemota;
import com.palancawilson.geskitinfo.data.repository.Repositorios;

/** Ecrã de abertura que apresenta a marca e encaminha para a entrada. */
public class AtividadeAbertura extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);
        SessaoRemota.inicializar(this);
        if (ConfiguracaoRemota.USE_REMOTE && SessaoRemota.obterToken() != null) {
            new Thread(() -> {
                try {
                    ((RepositorioRemoto) Repositorios.get()).sincronizar();
                    Long id = SessaoRemota.obterUserId();
                    if (id != null) {
                        for (var u : Repositorios.get().getUsers()) {
                            if (String.valueOf(u.id).equals(String.valueOf(id))) {
                                Repositorios.get().setCurrentUser(u);
                                break;
                            }
                        }
                    }
                } catch (Exception ignorado) { /* continua sem sessão válida */ }
            }).start();
        }
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            startActivity(new Intent(this, AtividadeEntrada.class));
            finish();
        }, 1200);
    }
}
