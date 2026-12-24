package com.palancawilson.geskitinfo.viewmodel.perfil;

/** Estado imutável do ecrã de Perfil (MVVM). */
public final class EstadoPerfil {

    public final boolean temUtilizador;
    public final String iniciais;
    public final String nome;
    public final String email;
    public final String departamento;
    public final String textoPapel;
    public final int totalPedidos;
    public final int totalPendentes;
    public final int totalDevolvidos;

    public EstadoPerfil(boolean temUtilizador, String iniciais, String nome, String email,
                        String departamento, String textoPapel, int totalPedidos,
                        int totalPendentes, int totalDevolvidos) {
        this.temUtilizador = temUtilizador;
        this.iniciais = iniciais;
        this.nome = nome;
        this.email = email;
        this.departamento = departamento;
        this.textoPapel = textoPapel;
        this.totalPedidos = totalPedidos;
        this.totalPendentes = totalPendentes;
        this.totalDevolvidos = totalDevolvidos;
    }
}
