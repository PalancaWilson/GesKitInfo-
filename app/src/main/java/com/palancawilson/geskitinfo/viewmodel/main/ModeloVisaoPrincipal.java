package com.palancawilson.geskitinfo.viewmodel.main;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.palancawilson.geskitinfo.data.model.Utilizador;
import com.palancawilson.geskitinfo.data.repository.Repositorios;

/**
 * ViewModel do ecrã principal (MVVM): decide o menu e o início conforme o perfil.
 */
public class ModeloVisaoPrincipal extends ViewModel {

    private final MutableLiveData<EstadoPrincipal> estadoUi = new MutableLiveData<>();

    public LiveData<EstadoPrincipal> obterEstado() {
        return estadoUi;
    }

    /** Verifica a sessão atual e publica o estado (perfil técnico ou solicitante). */
    public void verificarSessao() {
        Utilizador utilizador = Repositorios.get().getCurrentUser();
        if (utilizador == null) {
            estadoUi.setValue(new EstadoPrincipal(false, false));
            return;
        }
        boolean tecnico = utilizador.papel == Utilizador.Papel.TECNICO;
        estadoUi.setValue(new EstadoPrincipal(true, tecnico));
    }
}
