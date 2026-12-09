package com.palancawilson.geskitinfo.viewmodel.repasse;

import com.palancawilson.geskitinfo.data.model.PedidoEmprestimo;

/**
 * Estado imutável do ecrã de receção de repasse (MVVM).
 */
public final class EstadoReceberRepasse {

    public final boolean encontrado;
    public final String erro;
    public final PedidoEmprestimo pedido;

    public EstadoReceberRepasse(boolean encontrado, String erro, PedidoEmprestimo pedido) {
        this.encontrado = encontrado;
        this.erro = erro;
        this.pedido = pedido;
    }
}
