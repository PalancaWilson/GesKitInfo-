package com.palancawilson.geskitinfo.viewmodel.equipamentos;

import com.palancawilson.geskitinfo.data.model.PedidoEmprestimo;

/**
 * Estado imutável do ecrã de receção de devolução (MVVM).
 */
public final class EstadoReceberDevolucao {

    public final boolean encontrado;
    public final String erro;
    public final PedidoEmprestimo pedido;

    public EstadoReceberDevolucao(boolean encontrado, String erro, PedidoEmprestimo pedido) {
        this.encontrado = encontrado;
        this.erro = erro;
        this.pedido = pedido;
    }
}
