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
 *
 * <p>Carrega o local pelo índice, permite editá-lo e removê-lo.</p>
 */
public class ModeloVisaoDetalheLocal extends ViewModel {

    private final MutableLiveData<EstadoDetalheLocal> estadoUi = new MutableLiveData<>();

    private int indice = -1;

    public LiveData<EstadoDetalheLocal> obterEstado() {
        return estadoUi;
    }

    /** Carrega o local no índice indicado. */
    public void carregar(int indice) {
        this.indice = indice;
        publicar();
    }

    /** Atualiza os dados do local no índice atual e notifica. */
    public void guardar(String nome, String tipo, String detalhes) {
        List<Local> locais = Repositorios.get().getLocations();
        if (indice < 0 || indice >= locais.size()) return;

        String autor = obterNomeUtilizadorAtual();
        Local local = new Local(nome, tipo, detalhes, autor);
        Repositorios.get().saveLocation(indice, local);
        Repositorios.get().addNotification("Local '" + nome + "' atualizado por " + autor + ".");
        publicar();
    }

    /** Remove o local no índice atual. */
    public void excluir() {
        if (indice >= 0 && indice < Repositorios.get().getLocations().size()) {
            Repositorios.get().deleteLocation(indice);
        }
    }

    /** Nome do utilizador atual, usado como autor (ou "DTI" como valor por omissão). */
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
}
