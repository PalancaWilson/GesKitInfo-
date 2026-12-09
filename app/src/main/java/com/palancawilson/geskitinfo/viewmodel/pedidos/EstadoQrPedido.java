package com.palancawilson.geskitinfo.viewmodel.pedidos;

import com.palancawilson.geskitinfo.data.model.PedidoEmprestimo;

/**
 * Estado imutável do ecrã de QR do pedido (MVVM).
 */
public final class EstadoQrPedido {

    public final boolean encontrado;
    public final PedidoEmprestimo pedido;

    public EstadoQrPedido(boolean encontrado, PedidoEmprestimo pedido) {
        this.encontrado = encontrado;
        this.pedido = pedido;
    }
}
