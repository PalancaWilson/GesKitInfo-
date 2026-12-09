package com.palancawilson.geskitinfo.data.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Linha de um pedido: equipamento e eventual problema reportado.
 */
public class ItemPedido {
    public final Equipamento equipamento;
    public String tipoProblema; // null if none
    public String descricaoProblema;

    public ItemPedido(Equipamento equipamento) {
        this.equipamento = equipamento;
        this.tipoProblema = null;
        this.descricaoProblema = null;
    }
}
