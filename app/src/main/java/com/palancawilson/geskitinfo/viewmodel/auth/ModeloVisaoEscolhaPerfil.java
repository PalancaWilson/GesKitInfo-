package com.palancawilson.geskitinfo.viewmodel.auth;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.palancawilson.geskitinfo.data.model.Utilizador;
import com.palancawilson.geskitinfo.data.repository.Repositorios;

/**
 * ViewModel do ecrã de escolha de perfil (Solicitante ou Técnico), segundo o padrão MVVM.
 */
public class ModeloVisaoEscolhaPerfil extends ViewModel {

    private static final String EMAIL_TECNICO = "joao.pedro@isptec.co.ao";
    private static final String EMAIL_SOLICITANTE = "maria.santos@isptec.co.ao";

    private final MutableLiveData<EstadoAutenticacao> estadoUi = new MutableLiveData<>();

    public LiveData<EstadoAutenticacao> obterEstado() {
        return estadoUi;
    }

    /** Inicia sessão com o perfil escolhido, publicando o resultado no estado. */
    public void confirmar(boolean tecnico) {
        String email = tecnico ? EMAIL_TECNICO : EMAIL_SOLICITANTE;
        Utilizador utilizador = Repositorios.get().findUserByEmail(email);
        if (utilizador == null) {
            estadoUi.setValue(new EstadoAutenticacao(false, "Perfil indisponível."));
            return;
        }
        Repositorios.get().setCurrentUser(utilizador);
        estadoUi.setValue(new EstadoAutenticacao(true, null));
    }
}
