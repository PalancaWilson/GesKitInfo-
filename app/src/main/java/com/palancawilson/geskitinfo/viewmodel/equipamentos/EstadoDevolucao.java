package com.palancawilson.geskitinfo.viewmodel.equipamentos;

import com.palancawilson.geskitinfo.data.model.PedidoEmprestimo;

import java.util.List;

/**
 * Estado imutável do ecrã de devolução (MVVM).
 *
 * <p>Quando {@link #selecionado} é nulo apresenta a lista; caso contrário mostra o código.</p>
 */
public final class EstadoDevolucao {

    public final List<PedidoEmprestimo> pendentes;
    public final PedidoEmprestimo selecionado;

    public EstadoDevolucao(List<PedidoEmprestimo> pendentes, PedidoEmprestimo selecionado) {
        this.pendentes = pendentes;
        this.selecionado = selecionado;
    }
}
