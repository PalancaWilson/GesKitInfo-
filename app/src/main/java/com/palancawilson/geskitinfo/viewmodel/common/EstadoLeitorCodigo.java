package com.palancawilson.geskitinfo.viewmodel.common;

import java.util.List;

/**
 * Estado imutável do ecrã de leitura de códigos (MVVM).
 */
public final class EstadoLeitorCodigo {

    public final List<SugestaoCodigo> sugestoes;

    public EstadoLeitorCodigo(List<SugestaoCodigo> sugestoes) {
        this.sugestoes = sugestoes;
    }
}
