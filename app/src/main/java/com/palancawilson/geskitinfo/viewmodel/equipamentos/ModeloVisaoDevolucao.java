package com.palancawilson.geskitinfo.viewmodel.equipamentos;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.palancawilson.geskitinfo.data.model.PedidoEmprestimo;
import com.palancawilson.geskitinfo.data.model.Utilizador;
import com.palancawilson.geskitinfo.data.repository.Repositorios;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * ViewModel do ecrã de devolução (MVVM): lista os pedidos pendentes ou mostra um selecionado.
 */
public class ModeloVisaoDevolucao extends ViewModel {

    private final MutableLiveData<EstadoDevolucao> estadoUi = new MutableLiveData<>();

    public LiveData<EstadoDevolucao> obterEstado() {
        return estadoUi;
    }

    /**
     * Se for fornecido um código direto válido, mostra-o; caso contrário lista os pendentes.
     */
    public void carregar(String codigoDireto) {
        if (codigoDireto != null) {
            PedidoEmprestimo pedido = Repositorios.get().findRequest(codigoDireto);
            if (pedido != null) {
                estadoUi.setValue(new EstadoDevolucao(Collections.emptyList(), pedido));
                return;
            }
        }
        listarPendentes();
    }

    /** Mostra o código de um pedido selecionado na lista. */
    public void selecionar(PedidoEmprestimo pedido) {
        estadoUi.setValue(new EstadoDevolucao(Collections.emptyList(), pedido));
    }

    private void listarPendentes() {
        Utilizador utilizador = Repositorios.get().getCurrentUser();
        List<PedidoEmprestimo> pendentes = new ArrayList<>();
        for (PedidoEmprestimo pedido : Repositorios.get().requestsFor(utilizador)) {
            if (pedido.estaPendente()) pendentes.add(pedido);
        }
        estadoUi.setValue(new EstadoDevolucao(pendentes, null));
    }
}
