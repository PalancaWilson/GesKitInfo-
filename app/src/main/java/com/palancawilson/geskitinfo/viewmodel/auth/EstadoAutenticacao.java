package com.palancawilson.geskitinfo.viewmodel.auth;

/**
 * Estado imutável de uma operação de autenticação/registo/perfil (MVVM).
 *
 * <p>Quando {@link #sucesso} é falso, {@link #mensagem} contém o motivo a apresentar.</p>
 */
public final class EstadoAutenticacao {

    public final boolean sucesso;
    public final String mensagem;

    public EstadoAutenticacao(boolean sucesso, String mensagem) {
        this.sucesso = sucesso;
        this.mensagem = mensagem;
    }
}
