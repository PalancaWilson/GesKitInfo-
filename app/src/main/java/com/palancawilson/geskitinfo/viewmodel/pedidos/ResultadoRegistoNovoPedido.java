package com.palancawilson.geskitinfo.viewmodel.pedidos;

/**
 * Dados resultantes do registo de um novo pedido, prontos para a revisão (MVVM).
 *
 * <p>Se {@link #erro} não for nulo, a operação não deve prosseguir.</p>
 */
public final class ResultadoRegistoNovoPedido {

    public final String erro;
    public final String emailSolicitante;
    public final String nomeTecnico;
    public final String nomeLocal;
    public final String prazo;
    public final String[] codigosEquipamento;

    private ResultadoRegistoNovoPedido(String erro, String emailSolicitante, String nomeTecnico,
                                       String nomeLocal, String prazo, String[] codigosEquipamento) {
        this.erro = erro;
        this.emailSolicitante = emailSolicitante;
        this.nomeTecnico = nomeTecnico;
        this.nomeLocal = nomeLocal;
        this.prazo = prazo;
        this.codigosEquipamento = codigosEquipamento;
    }

    public static ResultadoRegistoNovoPedido erro(String mensagem) {
        return new ResultadoRegistoNovoPedido(mensagem, null, null, null, null, null);
    }

    public static ResultadoRegistoNovoPedido sucesso(String emailSolicitante, String nomeTecnico,
                                                     String nomeLocal, String prazo,
                                                     String[] codigosEquipamento) {
        return new ResultadoRegistoNovoPedido(null, emailSolicitante, nomeTecnico,
                nomeLocal, prazo, codigosEquipamento);
    }
}
