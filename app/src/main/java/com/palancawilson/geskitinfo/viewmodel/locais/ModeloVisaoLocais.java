package com.palancawilson.geskitinfo.viewmodel.locais;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.palancawilson.geskitinfo.data.model.Local;
import com.palancawilson.geskitinfo.data.model.Utilizador;
import com.palancawilson.geskitinfo.data.repository.Repositorios;

import java.util.List;

/**
 * ViewModel do ecrã de Locais (padrão MVVM).
 */
public class ModeloVisaoLocais extends ViewModel {

    private final MutableLiveData<EstadoLocais> estadoUi = new MutableLiveData<>();
    private final MutableLiveData<String> mensagem = new MutableLiveData<>();

    public LiveData<EstadoLocais> obterEstado() { return estadoUi; }
    public LiveData<String> obterMensagem() { return mensagem; }

    public void atualizar() {
        estadoUi.setValue(new EstadoLocais(Repositorios.get().getLocations()));
    }

    public String obterNomeUtilizadorAtual() {
        Utilizador utilizador = Repositorios.get().getCurrentUser();
        return utilizador != null ? utilizador.nome : "DTI";
    }

    /** Cria ou atualiza um local e regista uma notificação. */
    public boolean guardar(int indice, String nome, String tipo, String detalhes) {
        String nomeLimpo = texto(nome);
        String tipoLimpo = texto(tipo);
        String detalhesLimpos = texto(detalhes);
        if (nomeLimpo.length() < 2 || nomeLimpo.length() > 120) {
            mensagem.setValue("Nome do local deve ter entre 2 e 120 caracteres.");
            return false;
        }
        if (!"GPS".equalsIgnoreCase(tipoLimpo) && !"Wi-Fi".equalsIgnoreCase(tipoLimpo)) {
            mensagem.setValue("Tipo de local inválido.");
            return false;
        }
        if (detalhesLimpos.length() > 500) {
            mensagem.setValue("Detalhes devem ter no máximo 500 caracteres.");
            return false;
        }
        String autor = obterNomeUtilizadorAtual();
        Local local = new Local(nomeLimpo, "Wi-Fi".equalsIgnoreCase(tipoLimpo) ? "Wi-Fi" : "GPS",
                detalhesLimpos.isEmpty() ? "-" : detalhesLimpos, autor);
        List<Local> locais = Repositorios.get().getLocations();
        if (indice < 0 || indice >= locais.size()) {
            Repositorios.get().saveLocation(-1, local);
        } else {
            Repositorios.get().saveLocation(indice, local);
        }
        Repositorios.get().addNotification("Local '" + nomeLimpo + "' guardado por " + autor + ".");
        mensagem.setValue("Local guardado.");
        atualizar();
        return true;
    }

    public void excluir(int indice) {
        if (indice >= 0 && indice < Repositorios.get().getLocations().size()) {
            Repositorios.get().deleteLocation(indice);
            mensagem.setValue("Local excluído.");
            atualizar();
        }
    }

    private String texto(String valor) { return valor == null ? "" : valor.trim(); }
}