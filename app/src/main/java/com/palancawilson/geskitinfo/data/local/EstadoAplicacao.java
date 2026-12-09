package com.palancawilson.geskitinfo.data.local;

import com.palancawilson.geskitinfo.data.model.Local;
import com.palancawilson.geskitinfo.data.model.Equipamento;
import com.palancawilson.geskitinfo.data.model.PedidoEmprestimo;
import com.palancawilson.geskitinfo.data.model.ItemPedido;
import com.palancawilson.geskitinfo.data.model.Utilizador;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Estado global em memória com os dados simulados do protótipo.
 */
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

    private int userSeq = 10;

    private EstadoAplicacao() {
        seed();
    }

    public static EstadoAplicacao get() {
        if (instance == null) instance = new EstadoAplicacao();
        return instance;
    }

    private void seed() {
        // Utilizadores
        utilizadores.add(new Utilizador("u1", "Maria Santos", "maria.santos@isptec.co.ao", "Direcção Académica", Utilizador.Papel.SOLICITANTE, "123456"));
        utilizadores.add(new Utilizador("u2", "Carlos Neto", "carlos.neto@isptec.co.ao", "Biblioteca", Utilizador.Papel.SOLICITANTE, "123456"));
        utilizadores.add(new Utilizador("u3", "Ana Paulo", "ana.paulo@isptec.co.ao", "Secretaria", Utilizador.Papel.SOLICITANTE, "123456"));
        utilizadores.add(new Utilizador("t1", "João Pedro (DTI)", "joao.pedro@isptec.co.ao", "DTI", Utilizador.Papel.TECNICO, "123456"));

        // Equipamento
        listaEquipamentos.add(new Equipamento("EQ-001", "Portátil Dell Latitude", "Portátil", "Dell", "Bom", "Sem observações"));
        listaEquipamentos.add(new Equipamento("EQ-002", "Projector Epson", "Projector", "Epson", "Bom", "Cabos incluídos"));
        listaEquipamentos.add(new Equipamento("EQ-003", "Rato Logitech", "Periférico", "Logitech", "Bom", ""));
        listaEquipamentos.add(new Equipamento("EQ-004", "Extensão eléctrica", "Acessório", "Generic", "Bom", "3 tomadas"));
        listaEquipamentos.add(new Equipamento("EQ-005", "Cabo HDMI", "Acessório", "Generic", "Bom", "2m"));
        listaEquipamentos.add(new Equipamento("EQ-006", "Tablet Samsung", "Tablet", "Samsung", "Regular", "Bateria fraca"));
        listaEquipamentos.add(new Equipamento("EQ-007", "Câmara web", "Periférico", "Logitech", "Bom", "1080p"));
        listaEquipamentos.add(new Equipamento("EQ-008", "Monitor LG 24\"", "Monitor", "LG", "Bom", ""));
        listaEquipamentos.add(new Equipamento("EQ-009", "Teclado mecânico", "Periférico", "Logitech", "Bom", ""));

        // Locais
        locais.add(new Local("DTI/ISPTEC", "GPS", "[-8.9287, 13.1896, 30 m]", "Sistema"));
        locais.add(new Local("Sala dos Professores", "GPS", "[-8.9290, 13.1901, 20 m]", "João Pedro (DTI)"));
        locais.add(new Local("Biblioteca", "Wi-Fi", "SSIDs: ISPTEC-BIB, BIB-STAFF", "João Pedro (DTI)"));
        locais.add(new Local("Secretaria", "Wi-Fi", "SSIDs: ISPTEC-SEC", "João Pedro (DTI)"));

        // Pedidos
        PedidoEmprestimo r1 = new PedidoEmprestimo("PED-2026-001", "Maria Santos", "maria.santos@isptec.co.ao", "Direcção Académica", "João Pedro (DTI)", "02/12/2026 09:00", "04/12/2026 17:00", PedidoEmprestimo.Estado.PENDENTE, false);
        r1.levantadoEm = "02/12/2026 09:20";
        r1.itens.add(new ItemPedido(eq("EQ-001")));
        r1.itens.add(new ItemPedido(eq("EQ-003")));
        r1.adicionarEvento("Pedido registado por João Pedro (DTI)");
        r1.adicionarEvento("Levantamento confirmado por Maria Santos");
        pedidos.add(r1);

        PedidoEmprestimo r2 = new PedidoEmprestimo("PED-2026-002", "Carlos Neto", "carlos.neto@isptec.co.ao", "Biblioteca", "João Pedro (DTI)", "01/12/2026 10:30", "02/12/2026 16:00", PedidoEmprestimo.Estado.PENDENTE, true);
        r2.levantadoEm = "01/12/2026 10:45";
        r2.itens.add(new ItemPedido(eq("EQ-002")));
        r2.adicionarEvento("Pedido registado por João Pedro (DTI)");
        r2.adicionarEvento("Levantamento confirmado por Carlos Neto");
        pedidos.add(r2);

        PedidoEmprestimo r3 = new PedidoEmprestimo("PED-2026-003", "Maria Santos", "maria.santos@isptec.co.ao", "Direcção Académica", "João Pedro (DTI)", "28/11/2026 14:00", "30/11/2026 12:00", PedidoEmprestimo.Estado.DEVOLVIDO, false);
        r3.levantadoEm = "28/11/2026 14:15";
        r3.itens.add(new ItemPedido(eq("EQ-005")));
        r3.devolvidoEm = "30/11/2026 11:10";
        r3.recebidoPor = "João Pedro (DTI)";
        r3.adicionarEvento("Pedido registado por João Pedro (DTI)");
        r3.adicionarEvento("Levantamento confirmado por Maria Santos");
        r3.adicionarEvento("Devolução recebida por João Pedro (DTI)");
        pedidos.add(r3);

        PedidoEmprestimo r4 = new PedidoEmprestimo("PED-2026-004", "Carlos Neto", "carlos.neto@isptec.co.ao", "Biblioteca", "João Pedro (DTI)", "27/11/2026 08:00", "29/11/2026 17:00", PedidoEmprestimo.Estado.REPASSADO, false);
        r4.levantadoEm = "27/11/2026 08:20";
        r4.nomeDestinoRepasse = "Ana Paulo";
        r4.emailDestinoRepasse = "ana.paulo@isptec.co.ao";
        r4.repassadoEm = "28/11/2026 15:00";
        r4.modoRepasse = "ONLINE";
        r4.codigoRepasse = "REP-2026-004";
        r4.itens.add(new ItemPedido(eq("EQ-006")));
        r4.adicionarEvento("Pedido registado por João Pedro (DTI)");
        r4.adicionarEvento("Levantamento confirmado por Carlos Neto");
        r4.adicionarEvento("Repasse (online) para Ana Paulo");
        pedidos.add(r4);

        PedidoEmprestimo r5 = new PedidoEmprestimo("PED-2026-005", "Maria Santos", "maria.santos@isptec.co.ao", "Direcção Académica", "João Pedro (DTI)", "20/11/2026 09:00", "22/11/2026 17:00", PedidoEmprestimo.Estado.ARQUIVADO, false);
        r5.levantadoEm = "20/11/2026 09:15";
        r5.nomeDestinoRepasse = "Carlos Neto";
        r5.emailDestinoRepasse = "carlos.neto@isptec.co.ao";
        r5.repassadoEm = "21/11/2026 10:00";
        r5.modoRepasse = "OFFLINE";
        r5.codigoRepasse = "REP-2026-005";
        r5.itens.add(new ItemPedido(eq("EQ-004")));
        r5.devolvidoEm = "22/11/2026 15:30";
        r5.recebidoPor = "João Pedro (DTI)";
        r5.adicionarEvento("Pedido registado por João Pedro (DTI)");
        r5.adicionarEvento("Repasse (offline) para Carlos Neto");
        r5.adicionarEvento("Devolução recebida por João Pedro (DTI)");
        pedidos.add(r5);

        PedidoEmprestimo r6 = new PedidoEmprestimo("PED-2026-006", "Carlos Neto", "carlos.neto@isptec.co.ao", "Biblioteca", "João Pedro (DTI)", "02/12/2026 11:00", "03/12/2026 18:00", PedidoEmprestimo.Estado.PENDENTE, false);
        r6.levantadoEm = "02/12/2026 11:30";
        r6.itens.add(new ItemPedido(eq("EQ-007")));
        r6.adicionarEvento("Pedido registado por João Pedro (DTI)");
        r6.adicionarEvento("Levantamento confirmado por Carlos Neto");
        pedidos.add(r6);

        notificacoes.add("Prazo ultrapassado: PED-2026-002. Foi enviado um email ao DTI.");
        notificacoes.add("Encontra-se no ISPTEC: devolva PED-2026-001 até 04/12/2026 17:00 (DTI/ISPTEC).");
    }

    public Equipamento eq(String codigo) {
        for (Equipamento e : listaEquipamentos) if (e.codigo.equals(codigo)) return e;
        return listaEquipamentos.get(0);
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
