package com.palancawilson.geskitinfo.viewmodel.auth;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.palancawilson.geskitinfo.data.model.Utilizador;
import com.palancawilson.geskitinfo.data.repository.Repositorios;
import com.palancawilson.geskitinfo.util.ValidacaoCredenciais;

/** ViewModel do ecrã de entrada (login). */
public class ModeloVisaoEntrada extends ViewModel {

    private final MutableLiveData<EstadoAutenticacao> estadoUi = new MutableLiveData<>();
    private final MutableLiveData<String> mensagemRecuperacao = new MutableLiveData<>();

    public LiveData<EstadoAutenticacao> obterEstado() {
        return estadoUi;
    }

    public LiveData<String> obterMensagemRecuperacao() {
        return mensagemRecuperacao;
    }

    /** Valida as credenciais e inicia sessão, publicando o resultado no estado. */
    public void autenticar(String email, String palavraPasse) {
        String emailNormalizado = email == null ? "" : email.trim();
        String senha = palavraPasse == null ? "" : palavraPasse;
        if (emailNormalizado.isEmpty() || senha.isEmpty()) {
            estadoUi.setValue(new EstadoAutenticacao(false, "Preencha email e palavra-passe."));
            return;
        }
        if (!ValidacaoCredenciais.emailValido(emailNormalizado)) {
            estadoUi.setValue(new EstadoAutenticacao(false, ValidacaoCredenciais.MENSAGEM_EMAIL));
            return;
        }
        new Thread(() -> {
            try {
                Utilizador utilizador = Repositorios.get().login(emailNormalizado, senha);
                if (utilizador == null) {
                    estadoUi.postValue(new EstadoAutenticacao(false,
                            "Credenciais inválidas. Verifique o email e a palavra-passe."));
                    return;
                }
                estadoUi.postValue(new EstadoAutenticacao(true, null));
            } catch (RuntimeException e) {
                estadoUi.postValue(new EstadoAutenticacao(false,
                        e.getMessage() != null ? e.getMessage() : "Não foi possível autenticar."));
            }
        }).start();
    }

    /** Autentica com o ID token devolvido pelo Google (desativado até configuração do servidor). */
    public void autenticarGoogle(String idToken) {
        if (idToken == null || idToken.isEmpty()) {
            estadoUi.setValue(new EstadoAutenticacao(false, "Não foi possível obter a identidade Google."));
            return;
        }
        new Thread(() -> {
            try {
                Utilizador utilizador = Repositorios.get().loginGoogle(idToken);
                estadoUi.postValue(utilizador != null
                        ? new EstadoAutenticacao(true, null)
                        : new EstadoAutenticacao(false, "Não foi possível autenticar com Google."));
            } catch (RuntimeException e) {
                estadoUi.postValue(new EstadoAutenticacao(false,
                        e.getMessage() != null ? e.getMessage() : "Não foi possível autenticar com Google."));
            }
        }).start();
    }

    /** Solicita a recuperação de palavra-passe ao servidor. */
    public void recuperarPalavraPasse(String email) {
        String emailNormalizado = email == null ? "" : email.trim();
        if (emailNormalizado.isEmpty()) {
            mensagemRecuperacao.setValue("Indique o seu email institucional.");
            return;
        }
        if (!ValidacaoCredenciais.emailValido(emailNormalizado)) {
            mensagemRecuperacao.setValue(ValidacaoCredenciais.MENSAGEM_EMAIL);
            return;
        }
        new Thread(() -> {
            try {
                Repositorios.get().recuperarPalavraPasse(emailNormalizado);
                mensagemRecuperacao.postValue("Se o email existir, foi enviado um link de recuperação.");
            } catch (RuntimeException e) {
                mensagemRecuperacao.postValue(
                        e.getMessage() != null ? e.getMessage() : "Não foi possível processar o pedido.");
            }
        }).start();
    }
}
