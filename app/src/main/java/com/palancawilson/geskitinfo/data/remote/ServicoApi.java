package com.palancawilson.geskitinfo.data.remote;

import com.palancawilson.geskitinfo.data.model.Local;
import com.palancawilson.geskitinfo.data.model.Equipamento;
import com.palancawilson.geskitinfo.data.model.PedidoEmprestimo;
import com.palancawilson.geskitinfo.data.model.Utilizador;

import java.util.List;

/**
 * Contrato da API remota (backend).
 *
 * <p>Ainda não é usado. Quando o backend existir, implemente estes métodos com Retrofit,
 * HttpURLConnection ou outro cliente, e faça uma {@code RemoteRepository} que:</p>
 * <ol>
 *     <li>lê da cache local para a UI responder rápido;</li>
 *     <li>sincroniza com esta API em segundo plano;</li>
 *     <li>actualiza a cache e notifica os ecrãs.</li>
 * </ol>
 *
 * <p>Sugestão de endpoints REST (mapeamento directo):</p>
 * <pre>
 * POST   /auth/login
 * POST   /auth/register
 * GET    /pedidos
 * GET    /pedidos/{codigo}
 * POST   /pedidos
 * PATCH  /pedidos/{codigo}
 * GET    /equipamento
 * GET    /locais
 * PUT    /locais/{nome}
 * DELETE /locais/{nome}
 * GET    /notificacoes
 * PATCH  /notificacoes/read
 * </pre>
 */
public interface ServicoApi {

    Utilizador login(String email, String palavraPasse);

    Utilizador register(String nome, String email, String departamento, String palavraPasse);

    List<PedidoEmprestimo> getRequests();

    PedidoEmprestimo getRequest(String codigo);

    PedidoEmprestimo createRequest(PedidoEmprestimo pedido);

    PedidoEmprestimo updateRequest(PedidoEmprestimo pedido);

    List<Equipamento> getEquipment();

    List<Local> getLocations();

    Local saveLocation(Local local);

    void deleteLocation(String nome);

    List<String> getNotifications();

    void markNotificationsRead();
}
