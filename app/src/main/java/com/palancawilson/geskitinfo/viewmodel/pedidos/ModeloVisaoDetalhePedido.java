package com.palancawilson.geskitinfo.viewmodel.pedidos;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.palancawilson.geskitinfo.data.model.PedidoEmprestimo;
import com.palancawilson.geskitinfo.data.model.Utilizador;
import com.palancawilson.geskitinfo.data.repository.Repositorios;

/**
 * ViewModel do detalhe de um pedido (MVVM).
 *
 * <p>Carrega o pedido e calcula que ações o utilizador atual pode executar.</p>
 */
public class ModeloVisaoDetalhePedido extends ViewModel {

    private final MutableLiveData<EstadoDetalhePedido> estadoUi = new MutableLiveData<>();

    private String codigoPedido;

    public LiveData<EstadoDetalhePedido> obterEstado() {
        return estadoUi;
    }

    /** Guarda o código do pedido a apresentar. */
    public void carregar(String codigoPedido) {
        this.codigoPedido = codigoPedido;
        atualizar();
    }

    /** Recarrega o pedido a partir do repositório (chamar em onResume). */
    public void atualizar() {
        PedidoEmprestimo pedido = Repositorios.get().findRequest(codigoPedido);
        if (pedido == null) {
            estadoUi.setValue(new EstadoDetalhePedido(false, null, false, false, false, false));
            return;
        }

        Utilizador utilizador = Repositorios.get().getCurrentUser();
        boolean proprietario = utilizador != null
                && (pedido.emailRequerente.equalsIgnoreCase(utilizador.email)
                || (pedido.nomeDestinoRepasse != null && pedido.emailDestinoRepasse != null
                && pedido.emailDestinoRepasse.equalsIgnoreCase(utilizador.email)));
        boolean tecnico = utilizador != null && utilizador.papel == Utilizador.Papel.TECNICO;
        boolean pendente = pedido.estado == PedidoEmprestimo.Estado.PENDENTE;

        boolean mostrarDevolver = proprietario && pedido.estaPendente();
        boolean mostrarRepassar = proprietario && pendente;
        boolean mostrarReceber = tecnico && pedido.estaPendente();
        boolean mostrarQr = pedido.estaPendente() && (proprietario || tecnico);

        estadoUi.setValue(new EstadoDetalhePedido(true, pedido,
                mostrarDevolver, mostrarRepassar, mostrarReceber, mostrarQr));
    }
}
