package com.palancawilson.geskitinfo.viewmodel.home;

import com.palancawilson.geskitinfo.data.model.PedidoEmprestimo;

import java.util.List;

/**
 * Estado imutável do ecrã Início do técnico (MVVM).
 */
public final class EstadoInicioTecnico {

    public final String saudacao;
    public final String subtitulo;
    public final int totalPendentes;
    public final int totalAtrasados;
    public final int totalDevolvidos;
    public final List<PedidoEmprestimo> recentes;

    public EstadoInicioTecnico(String saudacao, String subtitulo, int totalPendentes,
                               int totalAtrasados, int totalDevolvidos,
                               List<PedidoEmprestimo> recentes) {
        this.saudacao = saudacao;
        this.subtitulo = subtitulo;
        this.totalPendentes = totalPendentes;
        this.totalAtrasados = totalAtrasados;
        this.totalDevolvidos = totalDevolvidos;
        this.recentes = recentes;
    }
}
