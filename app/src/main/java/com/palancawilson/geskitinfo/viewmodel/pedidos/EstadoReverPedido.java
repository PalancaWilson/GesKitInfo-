package com.palancawilson.geskitinfo.viewmodel.pedidos;

import com.palancawilson.geskitinfo.data.model.Equipamento;
import com.palancawilson.geskitinfo.data.model.Utilizador;

import java.util.List;

/**
 * Estado imutável do ecrã de revisão de pedido (MVVM).
 */
public final class EstadoReverPedido {

    public final boolean valido;
    public final Utilizador requerente;
    public final String tecnico;
    public final String local;
    public final String prazo;
    public final List<Equipamento> equipamentos;

    public EstadoReverPedido(boolean valido, Utilizador requerente, String tecnico,
                             String local, String prazo, List<Equipamento> equipamentos) {
        this.valido = valido;
        this.requerente = requerente;
        this.tecnico = tecnico;
        this.local = local;
        this.prazo = prazo;
        this.equipamentos = equipamentos;
    }
}
