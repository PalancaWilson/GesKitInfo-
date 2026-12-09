package com.palancawilson.geskitinfo.viewmodel.locais;

import com.palancawilson.geskitinfo.data.model.Local;

/**
 * Estado imutável do ecrã de detalhe de um local (MVVM).
 */
public final class EstadoDetalheLocal {

    public final boolean encontrado;
    public final Local local;
    public final int indice;
    public final String titulo;
    public final String detalhes;

    public EstadoDetalheLocal(boolean encontrado, Local local, int indice,
                              String titulo, String detalhes) {
        this.encontrado = encontrado;
        this.local = local;
        this.indice = indice;
        this.titulo = titulo;
        this.detalhes = detalhes;
    }
}
