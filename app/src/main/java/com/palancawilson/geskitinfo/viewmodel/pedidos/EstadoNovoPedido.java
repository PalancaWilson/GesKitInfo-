package com.palancawilson.geskitinfo.viewmodel.pedidos;

import com.palancawilson.geskitinfo.data.model.Equipamento;

import java.util.List;

/**
 * Estado imutável do ecrã de novo pedido (MVVM).
 */
public final class EstadoNovoPedido {

    public final List<Equipamento> selecionados;

    public EstadoNovoPedido(List<Equipamento> selecionados) {
        this.selecionados = selecionados;
    }
}
