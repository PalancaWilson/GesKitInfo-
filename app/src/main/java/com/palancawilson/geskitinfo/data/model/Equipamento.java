package com.palancawilson.geskitinfo.data.model;

/**
 * Equipamento informático disponível para empréstimo.
 */
public class Equipamento {
    public final String codigo;
    public final String nome;
    public final String tipo;
    public final String categoria;
    public final String marca;
    public final String numeroSerie;
    public final String estadoConservacao;
    public final String observacoes;
    public final String localizacao;
    public final String dataAquisicao;
    public final String fornecedor;
    /** URI da imagem do equipamento (pode ser {@code null}). */
    public final String imagemUri;
    /** Quantidade de unidades disponíveis deste equipamento. */
    public final int quantidade;

    public Equipamento(String codigo, String nome, String tipo, String marca,
                       String estadoConservacao, String observacoes) {
        this(codigo, nome, tipo, marca, estadoConservacao, observacoes, null, 1);
    }

    public Equipamento(String codigo, String nome, String tipo, String marca,
                       String estadoConservacao, String observacoes, String imagemUri) {
        this(codigo, nome, tipo, marca, estadoConservacao, observacoes, imagemUri, 1);
    }

    public Equipamento(String codigo, String nome, String tipo, String marca,
                       String estadoConservacao, String observacoes, String imagemUri,
                       int quantidade) {
        this(codigo, nome, tipo, "—", marca, "—", estadoConservacao, observacoes,
                "—", "—", "—", imagemUri, quantidade);
    }

    public Equipamento(String codigo, String nome, String tipo, String categoria, String marca,
                       String numeroSerie, String estadoConservacao, String observacoes,
                       String localizacao, String dataAquisicao, String fornecedor,
                       String imagemUri, int quantidade) {
        this.codigo = codigo;
        this.nome = nome;
        this.tipo = tipo;
        this.categoria = categoria;
        this.marca = marca;
        this.numeroSerie = numeroSerie;
        this.estadoConservacao = estadoConservacao;
        this.observacoes = observacoes;
        this.localizacao = localizacao;
        this.dataAquisicao = dataAquisicao;
        this.fornecedor = fornecedor;
        this.imagemUri = imagemUri;
        this.quantidade = quantidade;
    }
}
