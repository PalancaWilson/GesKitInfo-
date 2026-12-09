package com.palancawilson.geskitinfo.viewmodel.main;

/**
 * Estado imutável do ecrã principal (MVVM).
 */
public final class EstadoPrincipal {

    public final boolean sessaoValida;
    public final boolean tecnico;

    public EstadoPrincipal(boolean sessaoValida, boolean tecnico) {
        this.sessaoValida = sessaoValida;
        this.tecnico = tecnico;
    }
}
