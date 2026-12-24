package com.palancawilson.geskitinfo;

import android.app.Application;

import com.palancawilson.geskitinfo.data.remote.SessaoRemota;

/** Inicializa a sessão remota logo ao arrancar o processo da app. */
public class AplicacaoGesKit extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        SessaoRemota.inicializar(this);
    }
}
