package com.palancawilson.geskitinfo.viewmodel.pedidos;

import com.palancawilson.geskitinfo.data.model.PedidoEmprestimo;

/**
 * Estado imutável do detalhe de um pedido (MVVM).
 *
 * <p>Além do pedido, expõe as permissões de ação já calculadas para o utilizador atual.</p>
 */
public final class EstadoDetalhePedido {

    public final boolean encontrado;
    public final PedidoEmprestimo pedido;
    public final boolean mostrarDevolver;
    public final boolean mostrarRepassar;
    public final boolean mostrarReceber;
    public final boolean mostrarQr;

    public EstadoDetalhePedido(boolean encontrado, PedidoEmprestimo pedido,
                               boolean mostrarDevolver, boolean mostrarRepassar,
                               boolean mostrarReceber, boolean mostrarQr) {
        this.encontrado = encontrado;
        this.pedido = pedido;
        this.mostrarDevolver = mostrarDevolver;
        this.mostrarRepassar = mostrarRepassar;
        this.mostrarReceber = mostrarReceber;
        this.mostrarQr = mostrarQr;
    }
}
