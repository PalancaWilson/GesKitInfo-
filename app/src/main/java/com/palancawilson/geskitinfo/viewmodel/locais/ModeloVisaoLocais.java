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
 *
 * <p>Expõe a lista de locais e concentra as operações de escrita (guardar/excluir), mantendo
 * a View apenas responsável pelos diálogos e pela apresentação.</p>
 */
public class ModeloVisaoLocais extends ViewModel {

    private final MutableLiveData<EstadoLocais> estadoUi = new MutableLiveData<>();

    public LiveData<EstadoLocais> obterEstado() {
        return estadoUi;
    }

    /** Recalcula o estado a partir do repositório (chamar em onResume para refletir alterações). */
    public void atualizar() {
        estadoUi.setValue(construirEstado());
    }

    /** Nome do utilizador atual, usado como autor do local (ou "DTI" como valor por omissão). */
    public String obterNomeUtilizadorAtual() {
        Utilizador utilizador = Repositorios.get().getCurrentUser();
        return utilizador != null ? utilizador.nome : "DTI";
    }

    /**
     * Cria ou atualiza um local e regista uma notificação.
     *
     * @param indice índice a substituir, ou valor negativo para adicionar um novo local.
     */
    public void guardar(int indice, Local local, String autor) {
        if (indice < 0) {
            Repositorios.get().saveLocation(-1, local);
        } else if (indice < Repositorios.get().getLocations().size()) {
            Repositorios.get().saveLocation(indice, local);
        }
        Repositorios.get().addNotification("Local '" + local.nome + "' guardado por " + autor + ".");
        atualizar();
    }

    /** Remove o local no índice indicado, se existir. */
    public void excluir(int indice) {
        if (indice >= 0 && indice < Repositorios.get().getLocations().size()) {
            Repositorios.get().deleteLocation(indice);
            atualizar();
        }
    }

    private EstadoLocais construirEstado() {
        List<Local> locais = Repositorios.get().getLocations();
        return new EstadoLocais(locais);
    }
}
