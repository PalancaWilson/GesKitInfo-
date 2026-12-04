package com.palancawilson.geskitinfo.store;

import com.palancawilson.geskitinfo.data.AppLocation;
import com.palancawilson.geskitinfo.data.Equipment;
import com.palancawilson.geskitinfo.data.LoanRequest;
import com.palancawilson.geskitinfo.data.RequestItem;
import com.palancawilson.geskitinfo.data.User;

import java.util.ArrayList;
import java.util.List;

public class AppState {
    private static AppState instance;

    public User currentUser;
    public final List<User> users = new ArrayList<>();
    public final List<Equipment> equipmentList = new ArrayList<>();
    public final List<LoanRequest> requests = new ArrayList<>();
    public final List<AppLocation> locations = new ArrayList<>();
    public final List<String> notifications = new ArrayList<>();

    private AppState() {
        seed();
    }

    public static AppState get() {
        if (instance == null) instance = new AppState();
        return instance;
    }

    private void seed() {
        // Users
        users.add(new User("u1", "Maria Santos", "maria.santos@isptec.co.ao", "Direcção Académica", User.Role.SOLICITANTE));
        users.add(new User("u2", "Carlos Neto", "carlos.neto@isptec.co.ao", "Biblioteca", User.Role.SOLICITANTE));
        users.add(new User("t1", "João Pedro (DTI)", "joao.pedro@isptec.co.ao", "DTI", User.Role.TECNICO));

        // Equipment
        equipmentList.add(new Equipment("EQ-001", "Portátil Dell Latitude", "Portátil", "Dell", "Bom", "Sem observações"));
        equipmentList.add(new Equipment("EQ-002", "Projector Epson", "Projector", "Epson", "Bom", "Cabos incluídos"));
        equipmentList.add(new Equipment("EQ-003", "Rato Logitech", "Periférico", "Logitech", "Bom", ""));
        equipmentList.add(new Equipment("EQ-004", "Extensão eléctrica", "Acessório", "Generic", "Bom", "3 tomadas"));
        equipmentList.add(new Equipment("EQ-005", "Cabo HDMI", "Acessório", "Generic", "Bom", "2m"));
        equipmentList.add(new Equipment("EQ-006", "Tablet Samsung", "Tablet", "Samsung", "Regular", "Bateria fraca"));
        equipmentList.add(new Equipment("EQ-007", "Câmara web", "Periférico", "Logitech", "Bom", "1080p"));

        // Locations
        locations.add(new AppLocation("DTI/ISPTEC", "Servidor", "Local de levantamento/devolução definido pelo servidor", "Sistema"));
        locations.add(new AppLocation("Sala dos Professores", "GPS", "[-8.9, 13.2, 20 m]", "João Pedro (DTI)"));
        locations.add(new AppLocation("Biblioteca", "Wi-Fi", "SSIDs: ISPTEC-BIB, BIB-STAFF", "João Pedro (DTI)"));
        locations.add(new AppLocation("Secretaria", "Wi-Fi", "SSIDs: ISPTEC-SEC", "João Pedro (DTI)"));

        // Requests
        LoanRequest r1 = new LoanRequest("PED-2026-001", "Maria Santos", "maria.santos@isptec.co.ao", "Direcção Académica", "João Pedro (DTI)", "02/12/2026 09:00", "04/12/2026 17:00", LoanRequest.Status.PENDENTE, false);
        r1.items.add(new RequestItem(eq("EQ-001")));
        r1.items.add(new RequestItem(eq("EQ-003")));
        requests.add(r1);

        LoanRequest r2 = new LoanRequest("PED-2026-002", "Carlos Neto", "carlos.neto@isptec.co.ao", "Biblioteca", "João Pedro (DTI)", "01/12/2026 10:30", "02/12/2026 16:00", LoanRequest.Status.PENDENTE, true);
        r2.items.add(new RequestItem(eq("EQ-002")));
        requests.add(r2);

        LoanRequest r3 = new LoanRequest("PED-2026-003", "Maria Santos", "maria.santos@isptec.co.ao", "Direcção Académica", "João Pedro (DTI)", "28/11/2026 14:00", "30/11/2026 12:00", LoanRequest.Status.DEVOLVIDO, false);
        r3.items.add(new RequestItem(eq("EQ-005")));
        r3.returnAt = "30/11/2026 11:10";
        r3.receivedBy = "João Pedro (DTI)";
        requests.add(r3);

        LoanRequest r4 = new LoanRequest("PED-2026-004", "Carlos Neto", "carlos.neto@isptec.co.ao", "Biblioteca", "João Pedro (DTI)", "27/11/2026 08:00", "29/11/2026 17:00", LoanRequest.Status.REPASSADO, false);
        r4.items.add(new RequestItem(eq("EQ-006")));
        requests.add(r4);

        LoanRequest r5 = new LoanRequest("PED-2026-005", "Maria Santos", "maria.santos@isptec.co.ao", "Direcção Académica", "João Pedro (DTI)", "20/11/2026 09:00", "22/11/2026 17:00", LoanRequest.Status.ARQUIVADO, false);
        r5.items.add(new RequestItem(eq("EQ-004")));
        requests.add(r5);

        LoanRequest r6 = new LoanRequest("PED-2026-006", "Carlos Neto", "carlos.neto@isptec.co.ao", "Biblioteca", "João Pedro (DTI)", "02/12/2026 11:00", "03/12/2026 18:00", LoanRequest.Status.PENDENTE, false);
        r6.items.add(new RequestItem(eq("EQ-007")));
        requests.add(r6);

        notifications.add("Lembrete: devolva PED-2026-001 até 04/12/2026 17:00 (DTI/ISPTEC).");
        notifications.add("Prazo ultrapassado: PED-2026-002. Foi enviado um email ao DTI.");
    }

    private Equipment eq(String code) {
        for (Equipment e : equipmentList) if (e.code.equals(code)) return e;
        return equipmentList.get(0);
    }

    public void addNotification(String msg) {
        notifications.add(0, msg);
    }
}
