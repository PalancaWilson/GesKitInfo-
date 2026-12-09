package com.palancawilson.geskitinfo.viewmodel.pedidos;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.palancawilson.geskitinfo.data.model.PedidoEmprestimo;
import com.palancawilson.geskitinfo.data.repository.Repositorios;

/**
 * ViewModel do ecrã de QR do pedido (MVVM).
 */
public class ModeloVisaoQrPedido extends ViewModel {

    private final MutableLiveData<EstadoQrPedido> estadoUi = new MutableLiveData<>();

    public LiveData<EstadoQrPedido> obterEstado() {
        return estadoUi;
    }

    /** Carrega o pedido a apresentar no QR. */
    public void carregar(String codigo) {
        PedidoEmprestimo pedido = Repositorios.get().findRequest(codigo);
        estadoUi.setValue(new EstadoQrPedido(pedido != null, pedido));
    }
}
