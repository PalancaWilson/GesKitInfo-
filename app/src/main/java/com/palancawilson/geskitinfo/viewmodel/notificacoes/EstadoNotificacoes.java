package com.palancawilson.geskitinfo.viewmodel.notificacoes;

import java.util.List;

/**
 * Estado imutável do ecrã de Notificações (MVVM).
 */
public final class EstadoNotificacoes {

    public final List<String> mensagens;

    public EstadoNotificacoes(List<String> mensagens) {
        this.mensagens = mensagens;
    }

    public boolean estaVazio() {
        return mensagens.isEmpty();
    }
}
