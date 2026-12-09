package com.palancawilson.geskitinfo.viewmodel.equipamentos;

/**
 * Estado imutável do detalhe de um equipamento (MVVM).
 */
public final class EstadoDetalheEquipamento {

    public final boolean encontrado;
    public final String titulo;
    public final String detalhes;
    public final String imagemUri;
    public final boolean temProblema;
    public final String textoProblema;
    public final boolean temPedidoAssociado;

    public EstadoDetalheEquipamento(boolean encontrado, String titulo, String detalhes,
                                    String imagemUri, boolean temProblema, String textoProblema,
                                    boolean temPedidoAssociado) {
        this.encontrado = encontrado;
        this.titulo = titulo;
        this.detalhes = detalhes;
        this.imagemUri = imagemUri;
        this.temProblema = temProblema;
        this.textoProblema = textoProblema;
        this.temPedidoAssociado = temPedidoAssociado;
    }
}
