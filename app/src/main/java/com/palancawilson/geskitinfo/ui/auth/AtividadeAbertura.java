package com.palancawilson.geskitinfo.ui.auth;
import com.palancawilson.geskitinfo.R;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Ecrã de abertura que apresenta a marca e encaminha para a entrada.
 */
public class AtividadeAbertura extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            startActivity(new Intent(this, AtividadeEntrada.class));
            finish();
        }, 1200);
    }
}
