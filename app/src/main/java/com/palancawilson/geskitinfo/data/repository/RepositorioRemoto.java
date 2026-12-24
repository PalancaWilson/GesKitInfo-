package com.palancawilson.geskitinfo.data.remote;

import org.json.JSONArray;
import org.json.JSONObject;

import com.palancawilson.geskitinfo.data.model.Equipamento;
import com.palancawilson.geskitinfo.data.model.ItemPedido;
import com.palancawilson.geskitinfo.data.model.Local;
import com.palancawilson.geskitinfo.data.local.EstadoAplicacao;
import com.palancawilson.geskitinfo.data.model.PedidoEmprestimo;
import com.palancawilson.geskitinfo.data.model.Utilizador;
import com.palancawilson.geskitinfo.data.repository.RepositorioGesKit;
import com.palancawilson.geskitinfo.data.repository.RepositorioLocal;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/** Implementação remota do repositório: mantém cache local e sincroniza com o backend. */
public class RepositorioRemoto implements RepositorioGesKit {

    private final RepositorioLocal cache = new RepositorioLocal();
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    /** Executa sincronização já dentro de uma tarefa do executor (sem submeter nova tarefa). */
    private void sincronizarInterno() {
        JSONArray utilizadores = ClienteHttp.lista("utilizadores");
        JSONArray equipamentos = ClienteHttp.lista("equipamentos");
        JSONArray pedidos = ClienteHttp.lista("pedidos");
        JSONArray locais = ClienteHttp.lista("locais");
        JSONArray notificacoes = ClienteHttp.lista("notificacoes");

        EstadoAplicacao estado = EstadoAplicacao.get();
        estado.utilizadores.clear();
        estado.utilizadores.addAll(Mapeadores.utilizadores(utilizadores));
        estado.listaEquipamentos.clear();
        estado.listaEquipamentos.addAll(Mapeadores.equipamentos(equipamentos));

        List<PedidoEmprestimo> novosPedidos = new ArrayList<>();
        for (int i = 0; i < pedidos.length(); i++) {
            JSONObject o = pedidos.optJSONObject(i);
            if (o != null) novosPedidos.add(Mapeadores.pedido(o, estado.listaEquipamentos));
        }
        estado.pedidos.clear();
        estado.pedidos.addAll(novosPedidos);

        estado.locais.clear();
        estado.locais.addAll(Mapeadores.locais(locais));

        estado.notificacoes.clear();
        estado.notificacoes.addAll(Mapeadores.notificacoes(notificacoes));

        if (estado.utilizadorAtual != null) {
            for (Utilizador u : estado.utilizadores) {
                if (u.email.equalsIgnoreCase(estado.utilizadorAtual.email)) {
                    estado.utilizadorAtual = u;
                    break;
                }
            }
        }
    }

    /** Carrega utilizadores, equipamentos, pedidos, locais e notificações do servidor. */
    public void sincronizar() {
        executar(() -> { sincronizarInterno(); return null; });
    }

    private <T> T executar(Callable<T> tarefa) {
        try {
            Future<T> futuro = executor.submit(tarefa);
            return futuro.get(150, TimeUnit.SECONDS);
        } catch (Exception e) {
            Throwable causa = e.getCause() != null ? e.getCause() : e;
            throw new RuntimeException(causa.getMessage() != null ? causa.getMessage() : "Erro de comunicação", causa);
        }
    }

    private static String json(String... pares) {
        try {
            JSONObject o = new JSONObject();
            for (int i = 0; i + 1 < pares.length; i += 2) {
                if (pares[i + 1] != null) o.put(pares[i], pares[i + 1]);
            }
            return o.toString();
        } catch (org.json.JSONException e) { throw new RuntimeException(e); }
    }

    private Utilizador sessaoInterno(JSONObject resp) {
        String token = resp.optString("token", null);
        if (token == null) throw new ClienteHttp.ErroApi(401, "E_AUTH", "Credenciais inválidas");
        SessaoRemota.guardar(token, resp.optLong("userId", -1));
        Utilizador u = Mapeadores.utilizador(resp);
        cache.setCurrentUser(u);
        sincronizarInterno();
        return u;
    }

    private Utilizador loginInterno(String email, String palavraPasse) {
        JSONObject resp = ClienteHttp.objeto("POST", "auth/login",
                json("email", email, "palavraPasse", palavraPasse));
        return sessaoInterno(resp);
    }

    @Override
    public Utilizador getCurrentUser() { return cache.getCurrentUser(); }

    @Override
    public void setCurrentUser(Utilizador utilizador) { cache.setCurrentUser(utilizador); }

    @Override
    public Utilizador login(String email, String palavraPasse) {
        return executar(() -> loginInterno(email, palavraPasse));
    }

    @Override
    public void logout() {
        executar(() -> {
            try { ClienteHttp.vazio("POST", "auth/logout", "{}"); }
            catch (RuntimeException ignorado) { /* logout local mesmo se o token já expirou */ }
            finally {
                SessaoRemota.limpar();
                cache.setCurrentUser(null);
            }
            return null;
        });
    }

    @Override
    public boolean emailExists(String email) {
        return executar(() -> ClienteHttp.objeto("GET", "auth/exists?email=" + java.net.URLEncoder.encode(email, "UTF-8"), null)
                .optBoolean("existe", false));
    }

    @Override
    public Utilizador findUserByEmail(String email) {
        for (Utilizador u : cache.getUsers()) if (u.email.equalsIgnoreCase(email)) return u;
        return null;
    }

    @Override
    public List<Utilizador> getUsers() { return cache.getUsers(); }

    @Override
    public Utilizador addUser(String nome, String email, String departamento, String palavraPasse) {
        return executar(() -> {
            ClienteHttp.objeto("POST", "auth/register",
                    json("nome", nome, "email", email, "departamento", departamento, "palavraPasse", palavraPasse));
            return loginInterno(email, palavraPasse);
        });
    }

    @Override
    public boolean atualizarPerfil(String nome, String departamento) {
        return executar(() -> {
            ClienteHttp.vazio("PATCH", "utilizadores/me", json("nome", nome, "departamento", departamento));
            sincronizarInterno();
            return true;
        });
    }

    @Override
    public boolean alterarPalavraPasse(String palavraPasseAtual, String novaPalavraPasse) {
        return executar(() -> {
            ClienteHttp.vazio("PATCH", "utilizadores/me/password",
                    json("palavraPasseAtual", palavraPasseAtual, "novaPalavraPasse", novaPalavraPasse));
            SessaoRemota.limpar();
            cache.setCurrentUser(null);
            return true;
        });
    }

    @Override
    public Utilizador loginGoogle(String idToken) {
        return executar(() -> sessaoInterno(ClienteHttp.objeto("POST", "auth/google", json("idToken", idToken))));
    }

    @Override
    public boolean recuperarPalavraPasse(String email) {
        return executar(() -> {
            ClienteHttp.vazio("POST", "auth/forgot-password", json("email", email));
            return true;
        });
    }

    @Override
    public List<String> getDepartments() { return cache.getDepartments(); }

    @Override
    public List<Equipamento> getEquipment() { return cache.getEquipment(); }

    @Override
    public Equipamento findEquipment(String codigo) { return cache.findEquipment(codigo); }

    @Override
    public void addEquipment(Equipamento equipamento) {
        executar(() -> {
            ClienteHttp.objeto("POST", "equipamentos", json(
                    "codigo", equipamento.codigo, "nome", equipamento.nome, "tipo", equipamento.tipo,
                    "categoria", equipamento.categoria, "marca", equipamento.marca,
                    "numeroSerie", equipamento.numeroSerie, "estadoConservacao", equipamento.estadoConservacao,
                    "observacoes", equipamento.observacoes, "localizacao", equipamento.localizacao,
                    "dataAquisicao", equipamento.dataAquisicao, "fornecedor", equipamento.fornecedor,
                    "imagemUri", equipamento.imagemUri, "quantidade", String.valueOf(equipamento.quantidade)));
            sincronizarInterno();
            return null;
        });
    }

    @Override
    public String nextEquipmentCode() {
        try { sincronizar(); } catch (RuntimeException ignorado) { /* mantém cache */ }
        return cache.nextEquipmentCode();
    }

    @Override
    public List<PedidoEmprestimo> getRequests() { return cache.getRequests(); }

    @Override
    public List<PedidoEmprestimo> requestsFor(Utilizador utilizador) { return cache.requestsFor(utilizador); }

    @Override
    public PedidoEmprestimo findRequest(String codigo) { return cache.findRequest(codigo); }

    @Override
    public PedidoEmprestimo findRequestByForwardingCode(String codigo) { return cache.findRequestByForwardingCode(codigo); }

    @Override
    public String addRequest(PedidoEmprestimo pedido) {
        return executar(() -> {
            JSONArray codigos = new JSONArray();
            for (ItemPedido item : pedido.itens) codigos.put(item.equipamento.codigo);
            JSONObject body = new JSONObject();
            body.put("listaEquipamentos", codigos);
            String iso = Mapeadores.dataIso(pedido.prazoDevolucao);
            if (iso != null) body.put("dataPrevista", iso);
            JSONObject resp = ClienteHttp.objeto("POST", "pedidos", body.toString());
            sincronizarInterno();
            return resp.optString("codigo", pedido.codigo);
        });
    }

    @Override
    public void updateRequest(PedidoEmprestimo pedido) {
        executar(() -> {
            String caminho = "pedidos/" + pedido.codigo;
            if (pedido.codigoRepasse != null) {
                ClienteHttp.objeto("POST", caminho + "/repassar", json(
                        "nomeDestino", pedido.nomeDestinoRepasse,
                        "emailDestino", pedido.emailDestinoRepasse,
                        "modo", pedido.modoRepasse));
            } else if (pedido.devolvidoEm != null) {
                ClienteHttp.objeto("POST", caminho + "/devolver", json("recebidoPor", pedido.recebidoPor));
            } else if (pedido.levantadoEm != null) {
                Long userId = null;
                for (Utilizador u : cache.getUsers()) {
                    if (u.email.equalsIgnoreCase(pedido.emailRequerente)) { userId = Long.parseLong(u.id); break; }
                }
                if (userId != null) {
                    ClienteHttp.objeto("POST", caminho + "/levantar", json("userId", String.valueOf(userId)));
                }
            } else if (pedido.estado == PedidoEmprestimo.Estado.ARQUIVADO) {
                ClienteHttp.objeto("POST", caminho + "/cancelar", "{}");
            }
            JSONArray itens = new JSONArray();
            for (ItemPedido item : pedido.itens) {
                if (item.tipoProblema != null) {
                    itens.put(json("codigoEquipamento", item.equipamento.codigo,
                            "tipoProblema", item.tipoProblema,
                            "descricaoProblema", item.descricaoProblema));
                }
            }
            if (itens.length() > 0) {
                JSONObject corpo = new JSONObject();
                corpo.put("itens", itens);
                ClienteHttp.objeto("PATCH", caminho + "/problemas", corpo.toString());
            }
            sincronizarInterno();
            return null;
        });
    }

    @Override
    public String nextRequestCode() {
        try { sincronizar(); } catch (RuntimeException ignorado) { /* mantém cache */ }
        return cache.nextRequestCode();
    }

    @Override
    public String nextForwardingCode() {
        try { sincronizar(); } catch (RuntimeException ignorado) { /* mantém cache */ }
        return cache.nextForwardingCode();
    }

    @Override
    public List<Local> getLocations() { return cache.getLocations(); }

    @Override
    public void saveLocation(int index, Local local) {
        executar(() -> {
            String corpo = json("nome", local.nome, "tipo", local.tipo, "detalhes", local.detalhes, "criador", local.criador);
            if (index >= 0) ClienteHttp.vazio("PUT", "locais/" + java.net.URLEncoder.encode(local.nome, "UTF-8"), corpo);
            else ClienteHttp.vazio("POST", "locais", corpo);
            sincronizarInterno();
            return null;
        });
    }

    @Override
    public void deleteLocation(int index) {
        List<Local> locais = cache.getLocations();
        if (index < 0 || index >= locais.size()) return;
        String nome = locais.get(index).nome;
        executar(() -> {
            ClienteHttp.vazio("DELETE", "locais/" + java.net.URLEncoder.encode(nome, "UTF-8"), null);
            sincronizarInterno();
            return null;
        });
    }

    @Override
    public List<String> getNotifications() { return cache.getNotifications(); }

    @Override
    public void addNotification(String message) {
        cache.addNotification(message);
        if (SessaoRemota.temSessao()) {
            executar(() -> {
                ClienteHttp.vazio("POST", "notificacoes", json("mensagem", message));
                return null;
            });
        }
    }

    @Override
    public String verificarChegada(String local, String latitude, String longitude) {
        return executar(() -> {
            JSONObject resp = ClienteHttp.objeto("POST", "notificacoes/chegada",
                    json("local", local, "latitude", latitude, "longitude", longitude));
            sincronizarInterno();
            return resp.optString("mensagem", "Chegada confirmada.");
        });
    }

    @Override
    public void clearNotifications() {
        cache.clearNotifications();
        executar(() -> { ClienteHttp.vazio("PATCH", "notificacoes/read", "{}"); return null; });
    }
}
