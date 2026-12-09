package com.palancawilson.geskitinfo.viewmodel.auth;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.palancawilson.geskitinfo.data.model.Utilizador;
import com.palancawilson.geskitinfo.data.repository.Repositorios;

/**
 * ViewModel do ecrã de entrada (login), segundo o padrão MVVM.
 *
 * <p>Valida as credenciais e, em caso de sucesso, inicia a sessão no repositório.</p>
 */
public class ModeloVisaoEntrada extends ViewModel {

    private final MutableLiveData<EstadoAutenticacao> estadoUi = new MutableLiveData<>();

    public LiveData<EstadoAutenticacao> obterEstado() {
        return estadoUi;
    }

    /** Valida as credenciais e inicia sessão, publicando o resultado no estado. */
    public void autenticar(String email, String palavraPasse) {
        if (email == null || email.isEmpty() || palavraPasse == null || palavraPasse.isEmpty()) {
            estadoUi.setValue(new EstadoAutenticacao(false, "Preencha email e palavra-passe."));
            return;
        }

        Utilizador utilizador = Repositorios.get().findUserByEmail(email);
        if (utilizador == null || !palavraPasse.equals(utilizador.palavraPasse)) {
            estadoUi.setValue(new EstadoAutenticacao(false,
                    "Credenciais inválidas. Verifique o email e a palavra-passe."));
            return;
        }

        Repositorios.get().setCurrentUser(utilizador);
        estadoUi.setValue(new EstadoAutenticacao(true, null));
    }
}
