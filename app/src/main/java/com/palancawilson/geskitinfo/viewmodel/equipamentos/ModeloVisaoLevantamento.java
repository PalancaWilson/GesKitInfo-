package com.palancawilson.geskitinfo.viewmodel.equipamentos;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.palancawilson.geskitinfo.data.model.PedidoEmprestimo;
import com.palancawilson.geskitinfo.data.model.Utilizador;
import com.palancawilson.geskitinfo.data.repository.Repositorios;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * ViewModel do ecrã de levantamento de equipamentos (MVVM).
 */
public class ModeloVisaoLevantamento extends ViewModel {

    private final MutableLiveData<EstadoLevantamento> estadoUi = new MutableLiveData<>();

    private PedidoEmprestimo pedido;

    public LiveData<EstadoLevantamento> obterEstado() {
        return estadoUi;
    }

    /** Carrega e valida o pedido a levantar. */
    public void carregar(String codigo) {
        pedido = Repositorios.get().findRequest(codigo);
        if (pedido == null) {
            estadoUi.setValue(new EstadoLevantamento(false, "Pedido não encontrado.", null));
            return;
        }
        if (!pedido.estaPendente()) {
            estadoUi.setValue(new EstadoLevantamento(false, "Este pedido não está pendente.", null));
            return;
        }
        estadoUi.setValue(new EstadoLevantamento(true, null, pedido));
    }

    /**
     * Confirma o levantamento, regista o evento e notifica.
     *
     * @return o pedido atualizado, ou {@code null} se não houver pedido carregado.
     */
    public PedidoEmprestimo confirmarLevantamento() {
        if (pedido == null) return null;
        Utilizador utilizador = Repositorios.get().getCurrentUser();
        pedido.levantadoEm = agora();
        pedido.adicionarEvento("Levantamento confirmado por "
                + (utilizador != null ? utilizador.nome : pedido.nomeRequerente));
        Repositorios.get().updateRequest(pedido);
        Repositorios.get().addNotification("Levantamento do pedido " + pedido.codigo + " confirmado.");
        return pedido;
    }

    /** Cancela/arquiva o pedido em levantamento. */
    public boolean cancelar() {
        if (pedido == null) return false;
        pedido.estado = PedidoEmprestimo.Estado.ARQUIVADO;
        pedido.adicionarEvento("Pedido cancelado no levantamento.");
        Repositorios.get().updateRequest(pedido);
        Repositorios.get().addNotification("Pedido " + pedido.codigo + " cancelado.");
        return true;
    }

    private String agora() {
        return new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date());
    }
}
