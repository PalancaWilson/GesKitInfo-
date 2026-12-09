package com.palancawilson.geskitinfo.viewmodel.home;

import com.palancawilson.geskitinfo.data.model.PedidoEmprestimo;

import java.util.List;

/**
 * Estado imutável do ecrã Início do solicitante (MVVM).
 */
public final class EstadoInicioSolicitante {

    /** Natureza do aviso a mostrar por baixo do resumo. */
    public enum TipoAviso { NENHUM, ATRASADO, PENDENTE }

    public final String saudacao;
    public final String departamento;
    public final int totalPendentes;
    public final int totalAtrasados;
    public final String textoProximaDevolucao;
    public final TipoAviso aviso;
    public final String textoAviso;
    public final List<PedidoEmprestimo> recentes;

    public EstadoInicioSolicitante(String saudacao, String departamento, int totalPendentes,
                                   int totalAtrasados, String textoProximaDevolucao,
                                   TipoAviso aviso, String textoAviso,
                                   List<PedidoEmprestimo> recentes) {
        this.saudacao = saudacao;
        this.departamento = departamento;
        this.totalPendentes = totalPendentes;
        this.totalAtrasados = totalAtrasados;
        this.textoProximaDevolucao = textoProximaDevolucao;
        this.aviso = aviso;
        this.textoAviso = textoAviso;
        this.recentes = recentes;
    }
}
