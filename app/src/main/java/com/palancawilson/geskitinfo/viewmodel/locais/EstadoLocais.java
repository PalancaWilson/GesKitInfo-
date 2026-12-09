package com.palancawilson.geskitinfo.viewmodel.locais;

import com.palancawilson.geskitinfo.data.model.Local;

import java.util.List;

/**
 * Estado imutável do ecrã de Locais (MVVM).
 */
public final class EstadoLocais {

    public final List<Local> locais;

    public EstadoLocais(List<Local> locais) {
        this.locais = locais;
    }
}
