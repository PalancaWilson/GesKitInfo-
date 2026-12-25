package com.palancawilson.geskitinfo.viewmodel.locais;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.palancawilson.geskitinfo.data.model.Local;
import com.palancawilson.geskitinfo.data.model.Utilizador;
import com.palancawilson.geskitinfo.data.repository.Repositorios;

import java.util.List;

/**
 * ViewModel do detalhe de um local (MVVM).
 */
public class ModeloVisaoDetalheLocal extends ViewModel {

    private final MutableLiveData<EstadoDetalheLocal> estadoUi = new MutableLiveData<>();
    private final MutableLiveData<String> mensagem = new MutableLiveData<>();

    private int indice = -1;

    public LiveData<EstadoDetalheLocal> obterEstado() { return estadoUi; }
    public LiveData<String> obterMensagem() { return mensagem; }

    public void carregar(int indice) {
        this.indice = indice;
        publicar();
    }

    /** Atualiza os dados do local no índice atual e notifica. */
    public boolean guardar(String nome, String tipo, String detalhes) {
        List<Local> locais = Repositorios.get().getLocations();
        if (indice < 0 || indice >= locais.size()) {
            mensagem.setValue("Local não encontrado.");
            return false;
        }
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
        Repositorios.get().saveLocation(indice, local);
        Repositorios.get().addNotification("Local '" + nomeLimpo + "' atualizado por " + autor + ".");
        mensagem.setValue("Local atualizado.");
        publicar();
        return true;
    }

    public void excluir() {
        if (indice >= 0 && indice < Repositorios.get().getLocations().size()) {
            Repositorios.get().deleteLocation(indice);
        }
    }

    public String obterNomeUtilizadorAtual() {
        Utilizador utilizador = Repositorios.get().getCurrentUser();
        return utilizador != null ? utilizador.nome : "DTI";
    }

    private void publicar() {
        List<Local> locais = Repositorios.get().getLocations();
        if (indice < 0 || indice >= locais.size()) {
            estadoUi.setValue(new EstadoDetalheLocal(false, null, indice, null, null));
            return;
        }
        Local local = locais.get(indice);
        String detalhes = "Tipo: " + local.tipo
                + "\nCoordenadas / referência:\n" + local.detalhes
                + "\n\nCriado por: " + local.criador;
        estadoUi.setValue(new EstadoDetalheLocal(true, local, indice, local.nome, detalhes));
    }

    private String texto(String valor) { return valor == null ? "" : valor.trim(); }
}