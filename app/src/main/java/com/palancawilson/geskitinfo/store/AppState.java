package com.palancawilson.geskitinfo.store;

import com.palancawilson.geskitinfo.data.AppLocation;
import com.palancawilson.geskitinfo.data.Equipment;
import com.palancawilson.geskitinfo.data.LoanRequest;
import com.palancawilson.geskitinfo.data.RequestItem;
import com.palancawilson.geskitinfo.data.User;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class AppState {
    private static AppState instance;

    public static final List<String> DEPARTMENTS = Arrays.asList(
            "Direcção Académica", "Biblioteca", "DTI", "Secretaria", "Recursos Humanos",
            "Departamento de Engenharias e Tecnologias", "Departamento de Gestão",
            "Departamento de Ciências Sociais");

    public User currentUser;
    public final List<User> users = new ArrayList<>();
    public final List<Equipment> equipmentList = new ArrayList<>();
    public final List<LoanRequest> requests = new ArrayList<>();
    public final List<AppLocation> locations = new ArrayList<>();
    public final List<String> notifications = new ArrayList<>();

    private int userSeq = 10;

    private AppState() {
        seed();
    }

    public static AppState get() {
        if (instance == null) instance = new AppState();
        return instance;
    }

    private void seed() {
        // Users
        users.add(new User("u1", "Maria Santos", "maria.santos@isptec.co.ao", "Direcção Académica", User.Role.SOLICITANTE, "123456"));
        users.add(new User("u2", "Carlos Neto", "carlos.neto@isptec.co.ao", "Biblioteca", User.Role.SOLICITANTE, "123456"));
        users.add(new User("u3", "Ana Paulo", "ana.paulo@isptec.co.ao", "Secretaria", User.Role.SOLICITANTE, "123456"));
        users.add(new User("t1", "João Pedro (DTI)", "joao.pedro@isptec.co.ao", "DTI", User.Role.TECNICO, "123456"));

        // Equipment
        equipmentList.add(new Equipment("EQ-001", "Portátil Dell Latitude", "Portátil", "Dell", "Bom", "Sem observações"));
        equipmentList.add(new Equipment("EQ-002", "Projector Epson", "Projector", "Epson", "Bom", "Cabos incluídos"));
        equipmentList.add(new Equipment("EQ-003", "Rato Logitech", "Periférico", "Logitech", "Bom", ""));
        equipmentList.add(new Equipment("EQ-004", "Extensão eléctrica", "Acessório", "Generic", "Bom", "3 tomadas"));
        equipmentList.add(new Equipment("EQ-005", "Cabo HDMI", "Acessório", "Generic", "Bom", "2m"));
        equipmentList.add(new Equipment("EQ-006", "Tablet Samsung", "Tablet", "Samsung", "Regular", "Bateria fraca"));
        equipmentList.add(new Equipment("EQ-007", "Câmara web", "Periférico", "Logitech", "Bom", "1080p"));
        equipmentList.add(new Equipment("EQ-008", "Monitor LG 24\"", "Monitor", "LG", "Bom", ""));
        equipmentList.add(new Equipment("EQ-009", "Teclado mecânico", "Periférico", "Logitech", "Bom", ""));

        // Locations
        locations.add(new AppLocation("DTI/ISPTEC", "GPS", "[-8.9287, 13.1896, 30 m]", "Sistema"));
        locations.add(new AppLocation("Sala dos Professores", "GPS", "[-8.9290, 13.1901, 20 m]", "João Pedro (DTI)"));
        locations.add(new AppLocation("Biblioteca", "Wi-Fi", "SSIDs: ISPTEC-BIB, BIB-STAFF", "João Pedro (DTI)"));
        locations.add(new AppLocation("Secretaria", "Wi-Fi", "SSIDs: ISPTEC-SEC", "João Pedro (DTI)"));

        // Requests
        LoanRequest r1 = new LoanRequest("PED-2026-001", "Maria Santos", "maria.santos@isptec.co.ao", "Direcção Académica", "João Pedro (DTI)", "02/12/2026 09:00", "04/12/2026 17:00", LoanRequest.Status.PENDENTE, false);
        r1.pickupAt = "02/12/2026 09:20";
        r1.items.add(new RequestItem(eq("EQ-001")));
        r1.items.add(new RequestItem(eq("EQ-003")));
        r1.addEvent("Pedido registado por João Pedro (DTI)");
        r1.addEvent("Levantamento confirmado por Maria Santos");
        requests.add(r1);

        LoanRequest r2 = new LoanRequest("PED-2026-002", "Carlos Neto", "carlos.neto@isptec.co.ao", "Biblioteca", "João Pedro (DTI)", "01/12/2026 10:30", "02/12/2026 16:00", LoanRequest.Status.PENDENTE, true);
        r2.pickupAt = "01/12/2026 10:45";
        r2.items.add(new RequestItem(eq("EQ-002")));
        r2.addEvent("Pedido registado por João Pedro (DTI)");
        r2.addEvent("Levantamento confirmado por Carlos Neto");
        requests.add(r2);

        LoanRequest r3 = new LoanRequest("PED-2026-003", "Maria Santos", "maria.santos@isptec.co.ao", "Direcção Académica", "João Pedro (DTI)", "28/11/2026 14:00", "30/11/2026 12:00", LoanRequest.Status.DEVOLVIDO, false);
        r3.pickupAt = "28/11/2026 14:15";
        r3.items.add(new RequestItem(eq("EQ-005")));
        r3.returnAt = "30/11/2026 11:10";
        r3.receivedBy = "João Pedro (DTI)";
        r3.addEvent("Pedido registado por João Pedro (DTI)");
        r3.addEvent("Levantamento confirmado por Maria Santos");
        r3.addEvent("Devolução recebida por João Pedro (DTI)");
        requests.add(r3);

        LoanRequest r4 = new LoanRequest("PED-2026-004", "Carlos Neto", "carlos.neto@isptec.co.ao", "Biblioteca", "João Pedro (DTI)", "27/11/2026 08:00", "29/11/2026 17:00", LoanRequest.Status.REPASSADO, false);
        r4.pickupAt = "27/11/2026 08:20";
        r4.forwardedToName = "Ana Paulo";
        r4.forwardedToEmail = "ana.paulo@isptec.co.ao";
        r4.forwardedAt = "28/11/2026 15:00";
        r4.forwardMode = "ONLINE";
        r4.forwardingCode = "REP-2026-004";
        r4.items.add(new RequestItem(eq("EQ-006")));
        r4.addEvent("Pedido registado por João Pedro (DTI)");
        r4.addEvent("Levantamento confirmado por Carlos Neto");
        r4.addEvent("Repasse (online) para Ana Paulo");
        requests.add(r4);

        LoanRequest r5 = new LoanRequest("PED-2026-005", "Maria Santos", "maria.santos@isptec.co.ao", "Direcção Académica", "João Pedro (DTI)", "20/11/2026 09:00", "22/11/2026 17:00", LoanRequest.Status.ARQUIVADO, false);
        r5.pickupAt = "20/11/2026 09:15";
        r5.forwardedToName = "Carlos Neto";
        r5.forwardedToEmail = "carlos.neto@isptec.co.ao";
        r5.forwardedAt = "21/11/2026 10:00";
        r5.forwardMode = "OFFLINE";
        r5.forwardingCode = "REP-2026-005";
        r5.items.add(new RequestItem(eq("EQ-004")));
        r5.returnAt = "22/11/2026 15:30";
        r5.receivedBy = "João Pedro (DTI)";
        r5.addEvent("Pedido registado por João Pedro (DTI)");
        r5.addEvent("Repasse (offline) para Carlos Neto");
        r5.addEvent("Devolução recebida por João Pedro (DTI)");
        requests.add(r5);

        LoanRequest r6 = new LoanRequest("PED-2026-006", "Carlos Neto", "carlos.neto@isptec.co.ao", "Biblioteca", "João Pedro (DTI)", "02/12/2026 11:00", "03/12/2026 18:00", LoanRequest.Status.PENDENTE, false);
        r6.pickupAt = "02/12/2026 11:30";
        r6.items.add(new RequestItem(eq("EQ-007")));
        r6.addEvent("Pedido registado por João Pedro (DTI)");
        r6.addEvent("Levantamento confirmado por Carlos Neto");
        requests.add(r6);

        notifications.add("Prazo ultrapassado: PED-2026-002. Foi enviado um email ao DTI.");
        notifications.add("Encontra-se no ISPTEC: devolva PED-2026-001 até 04/12/2026 17:00 (DTI/ISPTEC).");
    }

    public Equipment eq(String code) {
        for (Equipment e : equipmentList) if (e.code.equals(code)) return e;
        return equipmentList.get(0);
    }

    public User findUserByEmail(String email) {
        if (email == null) return null;
        for (User u : users) if (u.email.equalsIgnoreCase(email.trim())) return u;
        return null;
    }

    public Equipment findEquipment(String code) {
        if (code == null) return null;
        for (Equipment e : equipmentList) if (e.code.equalsIgnoreCase(code.trim())) return e;
        return null;
    }

    public LoanRequest findRequest(String code) {
        if (code == null) return null;
        for (LoanRequest r : requests) if (r.code.equalsIgnoreCase(code.trim())) return r;
        return null;
    }

    public LoanRequest findRequestByForwardingCode(String code) {
        if (code == null) return null;
        for (LoanRequest r : requests) if (r.forwardingCode != null && r.forwardingCode.equalsIgnoreCase(code.trim())) return r;
        return null;
    }

    public boolean emailExists(String email) {
        return findUserByEmail(email) != null;
    }

    public User addUser(String name, String email, String department, String password) {
        User u = new User("u" + (++userSeq), name, email, department, User.Role.SOLICITANTE, password);
        users.add(u);
        return u;
    }

    public String nextRequestCode() {
        int n = requests.size() + 1;
        String code;
        do {
            code = String.format("PED-2026-%03d", n++);
        } while (findRequest(code) != null);
        return code;
    }

    public String nextForwardingCode() {
        int n = requests.size() + 1;
        String code;
        do {
            code = String.format("REP-2026-%03d", n++);
        } while (findRequestByForwardingCode(code) != null);
        return code;
    }

    /** Pedidos em que o utilizador é responsável actual (dono ou destinatário de repasse). */
    public List<LoanRequest> requestsFor(User u) {
        List<LoanRequest> out = new ArrayList<>();
        if (u == null) return out;
        for (LoanRequest r : requests) {
            boolean owner = r.requesterEmail.equalsIgnoreCase(u.email);
            boolean forwardedTo = r.forwardedToEmail != null && r.forwardedToEmail.equalsIgnoreCase(u.email);
            if (owner || forwardedTo) out.add(r);
        }
        return out;
    }

    public void addNotification(String msg) {
        notifications.add(0, msg);
    }
}
