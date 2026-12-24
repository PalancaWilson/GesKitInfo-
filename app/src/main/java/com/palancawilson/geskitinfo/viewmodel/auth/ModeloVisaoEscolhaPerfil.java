package com.palancawilson.geskitinfo.viewmodel.auth;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.palancawilson.geskitinfo.data.model.Utilizador;
import com.palancawilson.geskitinfo.data.repository.Repositorios;

/** ViewModel do ecrã de escolha de perfil (Solicitante ou Técnico). */
public class ModeloVisaoEscolhaPerfil extends ViewModel {

    private final MutableLiveData<EstadoAutenticacao> estadoUi = new MutableLiveData<>();

    public LiveData<EstadoAutenticacao> obterEstado() {
        return estadoUi;
    }

    /** Inicia sessão com o perfil escolhido, publicando o resultado no estado. */
    public void confirmar(boolean tecnico) {
        Utilizador.Papel papel = tecnico ? Utilizador.Papel.TECNICO : Utilizador.Papel.SOLICITANTE;
        Utilizador escolhido = null;
        for (Utilizador u : Repositorios.get().getUsers()) {
            if (u.papel == papel) { escolhido = u; break; }
        }
        if (escolhido == null) {
            estadoUi.setValue(new EstadoAutenticacao(false, "Perfil indisponível."));
            return;
        }
        Repositorios.get().setCurrentUser(escolhido);
        estadoUi.setValue(new EstadoAutenticacao(true, null));
    }
}
