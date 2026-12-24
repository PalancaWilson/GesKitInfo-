package com.palancawilson.geskitinfo.data.local;

import com.palancawilson.geskitinfo.data.model.Local;
import com.palancawilson.geskitinfo.data.model.Equipamento;
import com.palancawilson.geskitinfo.data.model.PedidoEmprestimo;
import com.palancawilson.geskitinfo.data.model.Utilizador;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Cache em memória dos dados sincronizados com o backend (sem dados simulados). */
public class EstadoAplicacao {
    private static EstadoAplicacao instance;

    public static final List<String> DEPARTMENTS = Arrays.asList(
            "Direcção Académica", "Biblioteca", "DTI", "Secretaria", "Recursos Humanos",
            "Departamento de Engenharias e Tecnologias", "Departamento de Gestão",
            "Departamento de Ciências Sociais");

    public Utilizador utilizadorAtual;
    public final List<Utilizador> utilizadores = new ArrayList<>();
    public final List<Equipamento> listaEquipamentos = new ArrayList<>();
    public final List<PedidoEmprestimo> pedidos = new ArrayList<>();
    public final List<Local> locais = new ArrayList<>();
    public final List<String> notificacoes = new ArrayList<>();

    private int userSeq = 0;

    private EstadoAplicacao() {
    }

    public static EstadoAplicacao get() {
        if (instance == null) instance = new EstadoAplicacao();
        return instance;
    }

    public Utilizador findUserByEmail(String email) {
        if (email == null) return null;
        for (Utilizador u : utilizadores) if (u.email.equalsIgnoreCase(email.trim())) return u;
        return null;
    }

    public Equipamento findEquipment(String codigo) {
        if (codigo == null) return null;
        for (Equipamento e : listaEquipamentos) if (e.codigo.equalsIgnoreCase(codigo.trim())) return e;
        return null;
    }

    public PedidoEmprestimo findRequest(String codigo) {
        if (codigo == null) return null;
        for (PedidoEmprestimo r : pedidos) if (r.codigo.equalsIgnoreCase(codigo.trim())) return r;
        return null;
    }

    public PedidoEmprestimo findRequestByForwardingCode(String codigo) {
        if (codigo == null) return null;
        for (PedidoEmprestimo r : pedidos) if (r.codigoRepasse != null && r.codigoRepasse.equalsIgnoreCase(codigo.trim())) return r;
        return null;
    }

    public boolean emailExists(String email) {
        return findUserByEmail(email) != null;
    }

    public void addEquipment(Equipamento equipamento) {
        listaEquipamentos.add(equipamento);
    }

    public String nextEquipmentCode() {
        int n = listaEquipamentos.size() + 1;
        String codigo;
        do {
            codigo = String.format("EQ-%03d", n++);
        } while (findEquipment(codigo) != null);
        return codigo;
    }

    public Utilizador addUser(String nome, String email, String departamento, String palavraPasse) {
        Utilizador u = new Utilizador("u" + (++userSeq), nome, email, departamento, Utilizador.Papel.SOLICITANTE, palavraPasse);
        utilizadores.add(u);
        return u;
    }

    public String nextRequestCode() {
        int n = pedidos.size() + 1;
        String codigo;
        do {
            codigo = String.format("PED-2026-%03d", n++);
        } while (findRequest(codigo) != null);
        return codigo;
    }

    public String nextForwardingCode() {
        int n = pedidos.size() + 1;
        String codigo;
        do {
            codigo = String.format("REP-2026-%03d", n++);
        } while (findRequestByForwardingCode(codigo) != null);
        return codigo;
    }

    /** Pedidos em que o utilizador é responsável actual (dono ou destinatário de repasse). */
    public List<PedidoEmprestimo> requestsFor(Utilizador u) {
        List<PedidoEmprestimo> out = new ArrayList<>();
        if (u == null) return out;
        for (PedidoEmprestimo r : pedidos) {
            boolean owner = r.emailRequerente.equalsIgnoreCase(u.email);
            boolean forwardedTo = r.emailDestinoRepasse != null && r.emailDestinoRepasse.equalsIgnoreCase(u.email);
            if (owner || forwardedTo) out.add(r);
        }
        return out;
    }

    public void addNotification(String msg) {
        notificacoes.add(0, msg);
    }
}
