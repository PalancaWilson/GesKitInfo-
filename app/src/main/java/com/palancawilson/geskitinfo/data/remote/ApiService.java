package com.palancawilson.geskitinfo.data.remote;

import com.palancawilson.geskitinfo.data.AppLocation;
import com.palancawilson.geskitinfo.data.Equipment;
import com.palancawilson.geskitinfo.data.LoanRequest;
import com.palancawilson.geskitinfo.data.User;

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
 * GET    /requests
 * GET    /requests/{code}
 * POST   /requests
 * PATCH  /requests/{code}
 * GET    /equipment
 * GET    /locations
 * PUT    /locations/{name}
 * DELETE /locations/{name}
 * GET    /notifications
 * PATCH  /notifications/read
 * </pre>
 */
public interface ApiService {

    User login(String email, String password);

    User register(String name, String email, String department, String password);

    List<LoanRequest> getRequests();

    LoanRequest getRequest(String code);

    LoanRequest createRequest(LoanRequest request);

    LoanRequest updateRequest(LoanRequest request);

    List<Equipment> getEquipment();

    List<AppLocation> getLocations();

    AppLocation saveLocation(AppLocation location);

    void deleteLocation(String name);

    List<String> getNotifications();

    void markNotificationsRead();
}
