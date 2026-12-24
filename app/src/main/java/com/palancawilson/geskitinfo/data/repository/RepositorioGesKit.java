package com.palancawilson.geskitinfo.data.repository;

import com.palancawilson.geskitinfo.data.model.Local;
import com.palancawilson.geskitinfo.data.model.Equipamento;
import com.palancawilson.geskitinfo.data.model.PedidoEmprestimo;
import com.palancawilson.geskitinfo.data.model.Utilizador;

import java.util.List;

/**
 * Contrato único de acesso a dados da aplicação.
 *
 * <p>A UI só deve falar com esta interface (via {@link Repositorios}). A implementação actual
 * ({@link RepositorioLocal}) trabalha em memória com dados simulados. Para ligar a um backend,
 * basta criar outra implementação (ex.: {@code RemoteRepository}) que faça chamadas à API e
 * mantenha uma cache local, e registá-la em {@link Repositorios#setRepository(RepositorioGesKit)}.</p>
 *
 * <p>As operações de escrita são explícitas (addRequest/updateRequest/saveLocation/...) para que
 * possam ser sincronizadas com o servidor sem alterar os ecrãs.</p>
 */
public interface RepositorioGesKit {

    // ---------------------------------------------------------------- Sessão / utilizadores

    Utilizador getCurrentUser();

    void setCurrentUser(Utilizador utilizador);

    /** @return utilizador autenticado ou {@code null} se as credenciais forem inválidas. */
    Utilizador login(String email, String palavraPasse);

    void logout();

    boolean emailExists(String email);

    Utilizador findUserByEmail(String email);

    List<Utilizador> getUsers();

    Utilizador addUser(String nome, String email, String departamento, String palavraPasse);

    boolean atualizarPerfil(String nome, String departamento);

    boolean alterarPalavraPasse(String palavraPasseAtual, String novaPalavraPasse);

    Utilizador loginGoogle(String idToken);

    boolean recuperarPalavraPasse(String email);

    /** Departamentos disponíveis (podem vir do backend no futuro). */
    List<String> getDepartments();

    // ------------------------------------------------------------------------- Equipamentos

    List<Equipamento> getEquipment();

    Equipamento findEquipment(String codigo);

    /** Adiciona um novo equipamento ao inventário. */
    void addEquipment(Equipamento equipamento);

    /** Gera o próximo código de equipamento (ex.: {@code EQ-010}). */
    String nextEquipmentCode();

    // ------------------------------------------------------------------------------ Pedidos

    List<PedidoEmprestimo> getRequests();

    /** Pedidos de que o utilizador é responsável (dono ou destinatário de repasse). */
    List<PedidoEmprestimo> requestsFor(Utilizador utilizador);

    PedidoEmprestimo findRequest(String codigo);

    PedidoEmprestimo findRequestByForwardingCode(String codigo);

    String addRequest(PedidoEmprestimo pedido);

    /** Persiste alterações feitas a um pedido (levantamento, devolução, repasse, problema, ...). */
    void updateRequest(PedidoEmprestimo pedido);

    String nextRequestCode();

    String nextForwardingCode();

    // -------------------------------------------------------------------------------- Locais

    List<Local> getLocations();

    /** @param index índice a substituir, ou {@code < 0} para adicionar um novo local. */
    void saveLocation(int index, Local local);

    void deleteLocation(int index);

    // -------------------------------------------------------------------------- Notificações

    List<String> getNotifications();

    void addNotification(String message);

    String verificarChegada(String local, String latitude, String longitude);

    void clearNotifications();
}
