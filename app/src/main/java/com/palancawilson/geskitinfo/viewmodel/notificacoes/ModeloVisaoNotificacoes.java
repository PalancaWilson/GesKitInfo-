package com.palancawilson.geskitinfo.viewmodel.notificacoes;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.palancawilson.geskitinfo.data.model.PedidoEmprestimo;
import com.palancawilson.geskitinfo.data.model.Utilizador;
import com.palancawilson.geskitinfo.data.repository.Repositorios;

/**
 * ViewModel do ecrã de Notificações (padrão MVVM).
 *
 * <p>Expõe a lista de mensagens e concentra as ações de marcar como lidas e de simular
 * a chegada por localização.</p>
 */
public class ModeloVisaoNotificacoes extends ViewModel {

    private final MutableLiveData<EstadoNotificacoes> estadoUi = new MutableLiveData<>();

    public LiveData<EstadoNotificacoes> obterEstado() {
        return estadoUi;
    }

    /** Recalcula o estado a partir do repositório (chamar em onResume para refletir alterações). */
    public void atualizar() {
        estadoUi.setValue(new EstadoNotificacoes(Repositorios.get().getNotifications()));
    }

    /** Limpa todas as notificações. */
    public void marcarTodasComoLidas() {
        Repositorios.get().clearNotifications();
        atualizar();
    }

    /**
     * Gera uma notificação a simular a chegada ao ISPTEC por GPS/Wi-Fi.
     *
     * @return mensagem de confirmação para mostrar ao utilizador.
     */
    public String simularChegada() {
        Utilizador utilizador = Repositorios.get().getCurrentUser();
        if (utilizador == null) return "Notificação de localização gerada.";

        PedidoEmprestimo alvo = null;
        for (PedidoEmprestimo pedido : Repositorios.get().requestsFor(utilizador)) {
            if (pedido.estaPendente()) {
                alvo = pedido;
                break;
            }
        }

        if (alvo == null) {
            Repositorios.get().addNotification(
                    "Encontra-se no ISPTEC. Não tem equipamentos por devolver.");
        } else {
            Repositorios.get().addNotification(
                    "Encontra-se no ISPTEC (GPS/Wi-Fi): devolva " + alvo.codigo
                            + " no DTI até " + alvo.prazoDevolucao + ".");
        }
        atualizar();
        return "Notificação de localização gerada.";
    }
}
