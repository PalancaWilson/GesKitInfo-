package com.palancawilson.geskitinfo.viewmodel.equipamentos;

/**
 * Estado imutável do ecrã de adição de equipamento (MVVM).
 */
public final class EstadoAdicionarEquipamento {

    public final String codigoSugerido;
    public final boolean gravado;
    public final String erro;
    public final String codigoCriado;

    public EstadoAdicionarEquipamento(String codigoSugerido, boolean gravado,
                                      String erro, String codigoCriado) {
        this.codigoSugerido = codigoSugerido;
        this.gravado = gravado;
        this.erro = erro;
        this.codigoCriado = codigoCriado;
    }
}
