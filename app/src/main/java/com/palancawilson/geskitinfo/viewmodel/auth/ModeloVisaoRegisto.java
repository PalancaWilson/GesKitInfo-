package com.palancawilson.geskitinfo.viewmodel.auth;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.palancawilson.geskitinfo.data.model.Utilizador;
import com.palancawilson.geskitinfo.data.repository.Repositorios;

import java.util.List;

/** ViewModel do ecrã de registo de novos solicitantes (MVVM). */
public class ModeloVisaoRegisto extends ViewModel {

    private final MutableLiveData<EstadoAutenticacao> estadoUi = new MutableLiveData<>();

    public LiveData<EstadoAutenticacao> obterEstado() {
        return estadoUi;
    }

    /** Departamentos disponíveis para o seletor do formulário. */
    public List<String> obterDepartamentos() {
        return Repositorios.get().getDepartments();
    }

    /** Resultado da autenticação Google (desativada até configuração do servidor). */
    public void autenticarGoogle(String idToken) {
        if (idToken == null || idToken.isEmpty()) {
            estadoUi.setValue(new EstadoAutenticacao(false, "Não foi possível obter a identidade Google."));
            return;
        }
        new Thread(() -> {
            try {
                Utilizador u = Repositorios.get().loginGoogle(idToken);
                estadoUi.postValue(u != null
                        ? new EstadoAutenticacao(true, "Registo/entrada com Google efectuado.")
                        : new EstadoAutenticacao(false, "Não foi possível autenticar com Google."));
            } catch (RuntimeException e) {
                estadoUi.postValue(new EstadoAutenticacao(false,
                        e.getMessage() != null ? e.getMessage() : "Não foi possível autenticar com Google."));
            }
        }).start();
    }

    /** Valida e efetua o registo, publicando o resultado no estado. */
    public void registar(String nome, String email, String palavraPasse, String confirmacao,
                         String departamento) {
        if (nome.isEmpty() || email.isEmpty() || palavraPasse.isEmpty()) {
            estadoUi.setValue(new EstadoAutenticacao(false, "Preencha nome, email e palavra-passe."));
            return;
        }
        if (!email.contains("@")) {
            estadoUi.setValue(new EstadoAutenticacao(false, "Introduza um email válido."));
            return;
        }
        if (!palavraPasse.equals(confirmacao)) {
            estadoUi.setValue(new EstadoAutenticacao(false, "As palavras-passe não coincidem."));
            return;
        }
        new Thread(() -> {
            try {
                if (Repositorios.get().emailExists(email.trim())) {
                    estadoUi.postValue(new EstadoAutenticacao(false, "Este email já está registado."));
                    return;
                }
                Utilizador utilizador = Repositorios.get().addUser(nome.trim(), email.trim(), departamento, palavraPasse);
                Repositorios.get().setCurrentUser(utilizador);
                Repositorios.get().addNotification("Conta criada para " + nome + " (" + departamento + ").");
                estadoUi.postValue(new EstadoAutenticacao(true, "Registo efectuado com sucesso."));
            } catch (RuntimeException e) {
                estadoUi.postValue(new EstadoAutenticacao(false,
                        e.getMessage() != null ? e.getMessage() : "Não foi possível concluir o registo."));
            }
        }).start();
    }
}
