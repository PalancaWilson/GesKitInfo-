package com.palancawilson.geskitinfo.viewmodel.auth;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.palancawilson.geskitinfo.data.model.Utilizador;
import com.palancawilson.geskitinfo.data.repository.Repositorios;
import com.palancawilson.geskitinfo.util.ValidacaoCredenciais;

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
        String nomeLimpo = nome == null ? "" : nome.trim();
        String emailNormalizado = email == null ? "" : email.trim().toLowerCase();
        String senha = palavraPasse == null ? "" : palavraPasse;
        String confirmacaoSenha = confirmacao == null ? "" : confirmacao;
        String departamentoLimpo = departamento == null ? "" : departamento.trim();
        if (nomeLimpo.isEmpty() || emailNormalizado.isEmpty() || senha.isEmpty() || departamentoLimpo.isEmpty()) {
            estadoUi.setValue(new EstadoAutenticacao(false, "Preencha todos os campos."));
            return;
        }
        if (!ValidacaoCredenciais.emailValido(emailNormalizado)) {
            estadoUi.setValue(new EstadoAutenticacao(false, ValidacaoCredenciais.MENSAGEM_EMAIL));
            return;
        }
        if (!ValidacaoCredenciais.palavraPasseForte(senha)) {
            estadoUi.setValue(new EstadoAutenticacao(false, ValidacaoCredenciais.MENSAGEM_PALAVRA_PASSE));
            return;
        }
        if (!senha.equals(confirmacaoSenha)) {
            estadoUi.setValue(new EstadoAutenticacao(false, "As palavras-passe não coincidem."));
            return;
        }
        new Thread(() -> {
            try {
                if (Repositorios.get().emailExists(emailNormalizado)) {
                    estadoUi.postValue(new EstadoAutenticacao(false, "Este email já está registado."));
                    return;
                }
                Utilizador utilizador = Repositorios.get().addUser(nomeLimpo, emailNormalizado, departamentoLimpo, senha);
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
