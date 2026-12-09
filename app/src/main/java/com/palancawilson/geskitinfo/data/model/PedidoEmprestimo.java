package com.palancawilson.geskitinfo.data.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Pedido de empréstimo de equipamentos e respetivo ciclo de vida.
 */
public class PedidoEmprestimo {
    public enum Estado { PENDENTE, DEVOLVIDO, REPASSADO, ARQUIVADO }

    public final String codigo;
    public final String nomeRequerente;
    public final String emailRequerente;
    public final String departamento;
    public final String nomeTecnico;
    public final String criadoEm; // dd/MM/yyyy HH:mm
    public final String prazoDevolucao; // dd/MM/yyyy HH:mm
    public Estado estado;
    public boolean atrasada;
    public final List<ItemPedido> itens = new ArrayList<>();
    public final List<String> eventos = new ArrayList<>();
    public String devolvidoEm;
    public String recebidoPor;
    public String notaLocal;

    // Levantamento
    public String levantadoEm;

    // Repasse
    public String codigoRepasse;
    public String nomeDestinoRepasse;
    public String emailDestinoRepasse;
    public String repassadoEm;
    public String modoRepasse; // ONLINE / OFFLINE

    public PedidoEmprestimo(String codigo, String nomeRequerente, String emailRequerente, String departamento,
                       String nomeTecnico, String criadoEm, String prazoDevolucao, Estado estado, boolean atrasada) {
        this.codigo = codigo;
        this.nomeRequerente = nomeRequerente;
        this.emailRequerente = emailRequerente;
        this.departamento = departamento;
        this.nomeTecnico = nomeTecnico;
        this.criadoEm = criadoEm;
        this.prazoDevolucao = prazoDevolucao;
        this.estado = estado;
        this.atrasada = atrasada;
        this.notaLocal = "DTI/ISPTEC";
    }

    public void adicionarEvento(String descricao) {
        eventos.add(descricao);
    }

    public boolean estaPendente() {
        return estado == Estado.PENDENTE || estado == Estado.REPASSADO;
    }
}
