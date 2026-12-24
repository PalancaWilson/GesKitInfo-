package com.palancawilson.geskitinfo.data.model;

/**
 * Utilizador do sistema (solicitante ou técnico).
 */
public class Utilizador {
    public final String id;
    public final String nome;
    public final String email;
    public final String departamento;
    public final Papel papel;
    public String palavraPasse;

    public enum Papel { SOLICITANTE, TECNICO, AJUDANTE }

    public Utilizador(String id, String nome, String email, String departamento, Papel papel) {
        this(id, nome, email, departamento, papel, "123456");
    }

    public Utilizador(String id, String nome, String email, String departamento, Papel papel, String palavraPasse) {
        this.id = id;
        this.nome = nome;
        this.email = email;
        this.departamento = departamento;
        this.papel = papel;
        this.palavraPasse = palavraPasse;
    }
}
