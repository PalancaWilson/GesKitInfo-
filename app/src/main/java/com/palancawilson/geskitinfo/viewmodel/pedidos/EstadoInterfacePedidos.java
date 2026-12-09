package com.palancawilson.geskitinfo.viewmodel.pedidos;

import com.palancawilson.geskitinfo.data.model.PedidoEmprestimo;

import java.util.List;

/**
 * Estado imutável exposto pelo {@link ModeloVisaoPedidos} à View (MVVM).
 *
 * <p>A View apenas lê estes campos para se desenhar; nunca consulta o repositório diretamente.</p>
 */
public final class EstadoInterfacePedidos {

    public final boolean tecnico;
    public final int filtro;
    public final String titulo;
    public final String subtitulo;
    public final int totalTodos;
    public final int totalPendentes;
    public final int totalDevolvidos;
    public final int totalRepassados;
    public final List<PedidoEmprestimo> visiveis;

    public EstadoInterfacePedidos(boolean tecnico, int filtro, String titulo, String subtitulo,
                                  int totalTodos, int totalPendentes, int totalDevolvidos,
                                  int totalRepassados, List<PedidoEmprestimo> visiveis) {
        this.tecnico = tecnico;
        this.filtro = filtro;
        this.titulo = titulo;
        this.subtitulo = subtitulo;
        this.totalTodos = totalTodos;
        this.totalPendentes = totalPendentes;
        this.totalDevolvidos = totalDevolvidos;
        this.totalRepassados = totalRepassados;
        this.visiveis = visiveis;
    }
}
