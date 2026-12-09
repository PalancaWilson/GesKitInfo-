package com.palancawilson.geskitinfo.viewmodel.auth;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.palancawilson.geskitinfo.data.model.Utilizador;
import com.palancawilson.geskitinfo.data.repository.Repositorios;

import java.util.List;

/**
 * ViewModel do ecrã de registo de novos solicitantes (MVVM).
 *
 * <p>Valida os dados, cria a conta, inicia sessão e regista uma notificação de boas-vindas.</p>
 */
public class ModeloVisaoRegisto extends ViewModel {

    private final MutableLiveData<EstadoAutenticacao> estadoUi = new MutableLiveData<>();

    public LiveData<EstadoAutenticacao> obterEstado() {
        return estadoUi;
    }

    /** Departamentos disponíveis para o seletor do formulário. */
    public List<String> obterDepartamentos() {
        return Repositorios.get().getDepartments();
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
        if (Repositorios.get().emailExists(email)) {
            estadoUi.setValue(new EstadoAutenticacao(false, "Este email já está registado."));
            return;
        }

        Utilizador utilizador = Repositorios.get().addUser(nome, email, departamento, palavraPasse);
        Repositorios.get().setCurrentUser(utilizador);
        Repositorios.get().addNotification("Conta criada para " + nome + " (" + departamento + ").");
        estadoUi.setValue(new EstadoAutenticacao(true, "Registo efectuado com sucesso."));
    }
}
