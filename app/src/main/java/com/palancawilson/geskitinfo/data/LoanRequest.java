package com.palancawilson.geskitinfo.data;

import java.util.ArrayList;
import java.util.List;

public class LoanRequest {
    public enum Status { PENDENTE, DEVOLVIDO, REPASSADO, ARQUIVADO }

    public final String code;
    public final String requesterName;
    public final String requesterEmail;
    public final String department;
    public final String technicianName;
    public final String createdAt; // dd/MM/yyyy HH:mm
    public final String returnDeadline; // dd/MM/yyyy HH:mm
    public Status status;
    public boolean atrasada;
    public final List<RequestItem> items = new ArrayList<>();
    public final List<String> events = new ArrayList<>();
    public String returnAt;
    public String receivedBy;
    public String locationNote;

    // Levantamento
    public String pickupAt;

    // Repasse
    public String forwardingCode;
    public String forwardedToName;
    public String forwardedToEmail;
    public String forwardedAt;
    public String forwardMode; // ONLINE / OFFLINE

    public LoanRequest(String code, String requesterName, String requesterEmail, String department,
                       String technicianName, String createdAt, String returnDeadline, Status status, boolean atrasada) {
        this.code = code;
        this.requesterName = requesterName;
        this.requesterEmail = requesterEmail;
        this.department = department;
        this.technicianName = technicianName;
        this.createdAt = createdAt;
        this.returnDeadline = returnDeadline;
        this.status = status;
        this.atrasada = atrasada;
        this.locationNote = "DTI/ISPTEC";
    }

    public void addEvent(String description) {
        events.add(description);
    }

    public boolean isPending() {
        return status == Status.PENDENTE || status == Status.REPASSADO;
    }
}
