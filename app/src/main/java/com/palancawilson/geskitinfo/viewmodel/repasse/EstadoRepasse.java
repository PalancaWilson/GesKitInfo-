package com.palancawilson.geskitinfo.viewmodel.repasse;

import com.palancawilson.geskitinfo.data.model.PedidoEmprestimo;
import com.palancawilson.geskitinfo.data.model.Utilizador;

import java.util.List;

/**
 * Estado imutável do ecrã de repasse (MVVM).
 *
 * <p>Fases: lista ({@link #selecionado} nulo), formulário ({@link #codigoGerado} nulo)
 * e código gerado (ambos preenchidos).</p>
 */
public final class EstadoRepasse {

    public final List<PedidoEmprestimo> disponiveis;
    public final PedidoEmprestimo selecionado;
    public final List<Utilizador> destinatarios;
    public final String codigoGerado;
    public final String modoGerado;
    public final String destinoNome;
    public final String destinoDepartamento;
    public final String quandoGerado;

    public EstadoRepasse(List<PedidoEmprestimo> disponiveis, PedidoEmprestimo selecionado,
                         List<Utilizador> destinatarios, String codigoGerado, String modoGerado,
                         String destinoNome, String destinoDepartamento, String quandoGerado) {
        this.disponiveis = disponiveis;
        this.selecionado = selecionado;
        this.destinatarios = destinatarios;
        this.codigoGerado = codigoGerado;
        this.modoGerado = modoGerado;
        this.destinoNome = destinoNome;
        this.destinoDepartamento = destinoDepartamento;
        this.quandoGerado = quandoGerado;
    }
}
