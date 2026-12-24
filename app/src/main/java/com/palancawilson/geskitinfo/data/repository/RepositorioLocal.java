package com.palancawilson.geskitinfo.data.repository;

import com.palancawilson.geskitinfo.data.model.Local;
import com.palancawilson.geskitinfo.data.model.Equipamento;
import com.palancawilson.geskitinfo.data.model.PedidoEmprestimo;
import com.palancawilson.geskitinfo.data.model.Utilizador;
import com.palancawilson.geskitinfo.data.local.EstadoAplicacao;

import java.util.List;

/**
 * Implementação local (em memória) usada no protótipo.
 *
 * <p>Serve de cache offline: a UI lê sempre daqui. Quando existir backend, uma
 * {@code RemoteRepository} pode reutilizar esta cache, preencher os mesmos objectos e chamar a API
 * nas operações de escrita.</p>
 */
public class RepositorioLocal implements RepositorioGesKit {

    private EstadoAplicacao state() {
        return EstadoAplicacao.get();
    }

    @Override
    public Utilizador getCurrentUser() {
        return state().utilizadorAtual;
    }

    @Override
    public void setCurrentUser(Utilizador utilizador) {
        state().utilizadorAtual = utilizador;
    }

    @Override
    public Utilizador login(String email, String palavraPasse) {
        Utilizador u = state().findUserByEmail(email);
        if (u != null && palavraPasse != null && palavraPasse.equals(u.palavraPasse)) {
            state().utilizadorAtual = u;
            return u;
        }
        return null;
    }

    @Override
    public void logout() {
        state().utilizadorAtual = null;
    }

    @Override
    public boolean emailExists(String email) {
        return state().emailExists(email);
    }

    @Override
    public Utilizador findUserByEmail(String email) {
        return state().findUserByEmail(email);
    }

    @Override
    public List<Utilizador> getUsers() {
        return state().utilizadores;
    }

    @Override
    public Utilizador addUser(String nome, String email, String departamento, String palavraPasse) {
        return state().addUser(nome, email, departamento, palavraPasse);
    }

    @Override
    public boolean atualizarPerfil(String nome, String departamento) {
        Utilizador u = state().utilizadorAtual;
        if (u == null) return false;
        state().utilizadorAtual = new Utilizador(u.id, nome, u.email, departamento, u.papel, u.palavraPasse);
        return true;
    }

    @Override
    public boolean alterarPalavraPasse(String palavraPasseAtual, String novaPalavraPasse) {
        return false;
    }

    @Override
    public Utilizador loginGoogle(String idToken) {
        return null;
    }

    @Override
    public boolean recuperarPalavraPasse(String email) {
        return false;
    }

    @Override
    public List<String> getDepartments() {
        return EstadoAplicacao.DEPARTMENTS;
    }

    @Override
    public List<Equipamento> getEquipment() {
        return state().listaEquipamentos;
    }

    @Override
    public Equipamento findEquipment(String codigo) {
        return state().findEquipment(codigo);
    }

    @Override
    public void addEquipment(Equipamento equipamento) {
        state().addEquipment(equipamento);
    }

    @Override
    public String nextEquipmentCode() {
        return state().nextEquipmentCode();
    }

    @Override
    public List<PedidoEmprestimo> getRequests() {
        return state().pedidos;
    }

    @Override
    public List<PedidoEmprestimo> requestsFor(Utilizador utilizador) {
        return state().requestsFor(utilizador);
    }

    @Override
    public PedidoEmprestimo findRequest(String codigo) {
        return state().findRequest(codigo);
    }

    @Override
    public PedidoEmprestimo findRequestByForwardingCode(String codigo) {
        return state().findRequestByForwardingCode(codigo);
    }

    @Override
    public String addRequest(PedidoEmprestimo pedido) {
        state().pedidos.add(pedido);
        return pedido.codigo;
    }

    @Override
    public void updateRequest(PedidoEmprestimo pedido) {
        // Local: os pedidos são objectos partilhados; a alteração já está persistida em memória.
    }

    @Override
    public String nextRequestCode() {
        return state().nextRequestCode();
    }

    @Override
    public String nextForwardingCode() {
        return state().nextForwardingCode();
    }

    @Override
    public List<Local> getLocations() {
        return state().locais;
    }

    @Override
    public void saveLocation(int index, Local local) {
        if (index < 0) {
            state().locais.add(local);
        } else if (index < state().locais.size()) {
            state().locais.set(index, local);
        }
    }

    @Override
    public void deleteLocation(int index) {
        if (index >= 0 && index < state().locais.size()) {
            state().locais.remove(index);
        }
    }

    @Override
    public List<String> getNotifications() {
        return state().notificacoes;
    }

    @Override
    public void addNotification(String message) {
        state().addNotification(message);
    }

    @Override
    public String verificarChegada(String local, String latitude, String longitude) {
        return "Chegada confirmada.";
    }

    @Override
    public void clearNotifications() {
        state().notificacoes.clear();
    }
}
