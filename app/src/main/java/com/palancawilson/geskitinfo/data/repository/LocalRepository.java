package com.palancawilson.geskitinfo.data.repository;

import com.palancawilson.geskitinfo.data.AppLocation;
import com.palancawilson.geskitinfo.data.Equipment;
import com.palancawilson.geskitinfo.data.LoanRequest;
import com.palancawilson.geskitinfo.data.User;
import com.palancawilson.geskitinfo.store.AppState;

import java.util.List;

/**
 * Implementação local (em memória) usada no protótipo.
 *
 * <p>Serve de cache offline: a UI lê sempre daqui. Quando existir backend, uma
 * {@code RemoteRepository} pode reutilizar esta cache, preencher os mesmos objectos e chamar a API
 * nas operações de escrita.</p>
 */
public class LocalRepository implements GesKitRepository {

    private AppState state() {
        return AppState.get();
    }

    @Override
    public User getCurrentUser() {
        return state().currentUser;
    }

    @Override
    public void setCurrentUser(User user) {
        state().currentUser = user;
    }

    @Override
    public User login(String email, String password) {
        User u = state().findUserByEmail(email);
        if (u != null && password != null && password.equals(u.password)) {
            state().currentUser = u;
            return u;
        }
        return null;
    }

    @Override
    public void logout() {
        state().currentUser = null;
    }

    @Override
    public boolean emailExists(String email) {
        return state().emailExists(email);
    }

    @Override
    public User findUserByEmail(String email) {
        return state().findUserByEmail(email);
    }

    @Override
    public List<User> getUsers() {
        return state().users;
    }

    @Override
    public User addUser(String name, String email, String department, String password) {
        return state().addUser(name, email, department, password);
    }

    @Override
    public List<String> getDepartments() {
        return AppState.DEPARTMENTS;
    }

    @Override
    public List<Equipment> getEquipment() {
        return state().equipmentList;
    }

    @Override
    public Equipment findEquipment(String code) {
        return state().findEquipment(code);
    }

    @Override
    public List<LoanRequest> getRequests() {
        return state().requests;
    }

    @Override
    public List<LoanRequest> requestsFor(User user) {
        return state().requestsFor(user);
    }

    @Override
    public LoanRequest findRequest(String code) {
        return state().findRequest(code);
    }

    @Override
    public LoanRequest findRequestByForwardingCode(String code) {
        return state().findRequestByForwardingCode(code);
    }

    @Override
    public void addRequest(LoanRequest request) {
        state().requests.add(request);
    }

    @Override
    public void updateRequest(LoanRequest request) {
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
    public List<AppLocation> getLocations() {
        return state().locations;
    }

    @Override
    public void saveLocation(int index, AppLocation location) {
        if (index < 0) {
            state().locations.add(location);
        } else if (index < state().locations.size()) {
            state().locations.set(index, location);
        }
    }

    @Override
    public void deleteLocation(int index) {
        if (index >= 0 && index < state().locations.size()) {
            state().locations.remove(index);
        }
    }

    @Override
    public List<String> getNotifications() {
        return state().notifications;
    }

    @Override
    public void addNotification(String message) {
        state().addNotification(message);
    }

    @Override
    public void clearNotifications() {
        state().notifications.clear();
    }
}
