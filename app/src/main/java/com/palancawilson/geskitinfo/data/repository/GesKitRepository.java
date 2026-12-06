package com.palancawilson.geskitinfo.data.repository;

import com.palancawilson.geskitinfo.data.AppLocation;
import com.palancawilson.geskitinfo.data.Equipment;
import com.palancawilson.geskitinfo.data.LoanRequest;
import com.palancawilson.geskitinfo.data.User;

import java.util.List;

/**
 * Contrato único de acesso a dados da aplicação.
 *
 * <p>A UI só deve falar com esta interface (via {@link Repositories}). A implementação actual
 * ({@link LocalRepository}) trabalha em memória com dados simulados. Para ligar a um backend,
 * basta criar outra implementação (ex.: {@code RemoteRepository}) que faça chamadas à API e
 * mantenha uma cache local, e registá-la em {@link Repositories#setRepository(GesKitRepository)}.</p>
 *
 * <p>As operações de escrita são explícitas (addRequest/updateRequest/saveLocation/...) para que
 * possam ser sincronizadas com o servidor sem alterar os ecrãs.</p>
 */
public interface GesKitRepository {

    // ---------------------------------------------------------------- Sessão / utilizadores

    User getCurrentUser();

    void setCurrentUser(User user);

    /** @return utilizador autenticado ou {@code null} se as credenciais forem inválidas. */
    User login(String email, String password);

    void logout();

    boolean emailExists(String email);

    User findUserByEmail(String email);

    List<User> getUsers();

    User addUser(String name, String email, String department, String password);

    /** Departamentos disponíveis (podem vir do backend no futuro). */
    List<String> getDepartments();

    // ------------------------------------------------------------------------- Equipamentos

    List<Equipment> getEquipment();

    Equipment findEquipment(String code);

    // ------------------------------------------------------------------------------ Pedidos

    List<LoanRequest> getRequests();

    /** Pedidos de que o utilizador é responsável (dono ou destinatário de repasse). */
    List<LoanRequest> requestsFor(User user);

    LoanRequest findRequest(String code);

    LoanRequest findRequestByForwardingCode(String code);

    void addRequest(LoanRequest request);

    /** Persiste alterações feitas a um pedido (levantamento, devolução, repasse, problema, ...). */
    void updateRequest(LoanRequest request);

    String nextRequestCode();

    String nextForwardingCode();

    // -------------------------------------------------------------------------------- Locais

    List<AppLocation> getLocations();

    /** @param index índice a substituir, ou {@code < 0} para adicionar um novo local. */
    void saveLocation(int index, AppLocation location);

    void deleteLocation(int index);

    // -------------------------------------------------------------------------- Notificações

    List<String> getNotifications();

    void addNotification(String message);

    void clearNotifications();
}
