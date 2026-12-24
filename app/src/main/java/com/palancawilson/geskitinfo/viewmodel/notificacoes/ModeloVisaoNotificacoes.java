package com.palancawilson.geskitinfo.viewmodel.notificacoes;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.palancawilson.geskitinfo.data.repository.Repositorios;

/** ViewModel do ecrã de Notificações (padrão MVVM). */
public class ModeloVisaoNotificacoes extends ViewModel {

    private final MutableLiveData<EstadoNotificacoes> estadoUi = new MutableLiveData<>();

    public LiveData<EstadoNotificacoes> obterEstado() {
        return estadoUi;
    }

    /** Recalcula o estado a partir do repositório (chamar em onResume para refletir alterações). */
    public void atualizar() {
        estadoUi.setValue(new EstadoNotificacoes(Repositorios.get().getNotifications()));
    }

    /** Marca todas as notificações como lidas no servidor. */
    public void marcarTodasComoLidas() {
        Repositorios.get().clearNotifications();
        atualizar();
    }

    /**
     * Verifica a chegada ao ISPTEC e pede ao servidor o lembrete correspondente.
     *
     * @return mensagem devolvida pelo servidor ou mensagem de erro.
     */
    public String verificarChegada(String local, String latitude, String longitude) {
        try {
            String mensagem = Repositorios.get().verificarChegada(local, latitude, longitude);
            atualizar();
            return mensagem;
        } catch (RuntimeException e) {
            return e.getMessage() != null ? e.getMessage() : "Não foi possível verificar a localização.";
        }
    }
}
