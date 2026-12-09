package com.palancawilson.geskitinfo.data.model;

/**
 * Local (GPS ou Wi-Fi) associado aos lembretes de devolução.
 */
public class Local {
    public final String nome;
    public final String tipo; // "GPS" or "Wi-Fi"
    public final String detalhes;
    public final String criador;

    public Local(String nome, String tipo, String detalhes, String criador) {
        this.nome = nome;
        this.tipo = tipo;
        this.detalhes = detalhes;
        this.criador = criador;
    }
}
