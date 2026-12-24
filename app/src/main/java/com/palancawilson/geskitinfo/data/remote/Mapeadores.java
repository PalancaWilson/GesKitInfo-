package com.palancawilson.geskitinfo.data.remote;

import org.json.JSONArray;
import org.json.JSONObject;

import com.palancawilson.geskitinfo.data.model.Equipamento;
import com.palancawilson.geskitinfo.data.model.ItemPedido;
import com.palancawilson.geskitinfo.data.model.Local;
import com.palancawilson.geskitinfo.data.model.PedidoEmprestimo;
import com.palancawilson.geskitinfo.data.model.Utilizador;

import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/** Conversão entre JSON da API e modelos da app. */
final class Mapeadores {
    private static final DateTimeFormatter ISO = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
    private static final SimpleDateFormat BR = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());

    private Mapeadores() {}

    static String texto(JSONObject o, String chave) {
        if (o == null || o.isNull(chave)) return null;
        String v = o.optString(chave, null);
        return (v == null || v.isEmpty()) ? null : v;
    }

    static Integer inteiro(JSONObject o, String chave) {
        if (o == null || o.isNull(chave)) return null;
        return o.optInt(chave, 0);
    }

    static String dataApp(String iso) {
        if (iso == null) return null;
        try {
            return BR.format(LocalDateTime.parse(iso, ISO));
        } catch (Exception e) {
            return iso;
        }
    }

    static String dataIso(String app) {
        if (app == null) return null;
        try {
            Date d = BR.parse(app);
            return new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault()).format(d);
        } catch (Exception e) {
            return null;
        }
    }

    static Utilizador utilizador(JSONObject o) {
        if (o == null) return null;
        String id = String.valueOf(o.optLong("id", 0));
        String nome = o.optString("nome", "");
        String email = o.optString("email", "");
        String departamento = o.optString("departamento", "");
        String papel = o.optString("papel", "SOLICITANTE");
        Utilizador.Papel p = "TECNICO".equalsIgnoreCase(papel)
                ? Utilizador.Papel.TECNICO : Utilizador.Papel.SOLICITANTE;
        return new Utilizador(id, nome, email, departamento, p);
    }

    static Equipamento equipamento(JSONObject o) {
        return new Equipamento(
                o.optString("codigo", ""),
                o.optString("nome", ""),
                o.optString("tipo", null),
                o.optString("categoria", null),
                o.optString("marca", null),
                o.optString("numeroSerie", null),
                o.optString("estadoConservacao", null),
                o.optString("observacoes", null),
                o.optString("localizacao", null),
                o.optString("dataAquisicao", null),
                o.optString("fornecedor", null),
                o.optString("imagemUri", null),
                o.optInt("quantidade", 1));
    }

    static Local local(JSONObject o) {
        return new Local(o.optString("nome", ""), o.optString("tipo", "GPS"),
                o.optString("detalhes", null), o.optString("criador", null));
    }

    static PedidoEmprestimo pedido(JSONObject o, List<Equipamento> catalogo) {
        String estado = o.optString("estado", "PENDENTE");
        PedidoEmprestimo.Estado e;
        try { e = PedidoEmprestimo.Estado.valueOf(estado); }
        catch (IllegalArgumentException ex) { e = PedidoEmprestimo.Estado.PENDENTE; }

        PedidoEmprestimo p = new PedidoEmprestimo(
                o.optString("codigo", ""),
                o.optString("nomeRequerente", ""),
                o.optString("emailRequerente", ""),
                o.optString("departamento", null),
                o.optString("nomeTecnico", null),
                dataApp(texto(o, "criadoEm")),
                dataApp(texto(o, "prazoDevolucao")),
                e, o.optBoolean("atrasada", false));
        p.levantadoEm = dataApp(texto(o, "levantadoEm"));
        p.devolvidoEm = dataApp(texto(o, "devolvidoEm"));
        p.recebidoPor = texto(o, "recebidoPor");
        p.notaLocal = texto(o, "notaLocal");
        p.codigoRepasse = texto(o, "codigoRepasse");
        p.nomeDestinoRepasse = texto(o, "nomeDestinoRepasse");
        p.emailDestinoRepasse = texto(o, "emailDestinoRepasse");
        p.repassadoEm = dataApp(texto(o, "repassadoEm"));
        p.modoRepasse = texto(o, "modoRepasse");

        JSONArray itens = o.optJSONArray("itens");
        if (itens != null) {
            for (int i = 0; i < itens.length(); i++) {
                JSONObject io = itens.optJSONObject(i);
                if (io == null) continue;
                String codigo = io.optString("codigoEquipamento", "");
                Equipamento eq = null;
                for (Equipamento cand : catalogo) if (cand.codigo.equalsIgnoreCase(codigo)) { eq = cand; break; }
                if (eq == null) eq = new Equipamento(codigo, io.optString("nomeEquipamento", codigo),
                        null, null, null, null);
                ItemPedido item = new ItemPedido(eq);
                item.tipoProblema = texto(io, "tipoProblema");
                item.descricaoProblema = texto(io, "descricaoProblema");
                p.itens.add(item);
            }
        }
        JSONArray eventos = o.optJSONArray("eventos");
        if (eventos != null) {
            for (int i = 0; i < eventos.length(); i++) p.eventos.add(eventos.optString(i, ""));
        }
        return p;
    }

    static List<Equipamento> equipamentos(JSONArray arr) {
        List<Equipamento> out = new ArrayList<>();
        for (int i = 0; i < arr.length(); i++) {
            JSONObject o = arr.optJSONObject(i);
            if (o != null) out.add(equipamento(o));
        }
        return out;
    }

    static List<Utilizador> utilizadores(JSONArray arr) {
        List<Utilizador> out = new ArrayList<>();
        for (int i = 0; i < arr.length(); i++) {
            JSONObject o = arr.optJSONObject(i);
            if (o != null) out.add(utilizador(o));
        }
        return out;
    }

    static List<Local> locais(JSONArray arr) {
        List<Local> out = new ArrayList<>();
        for (int i = 0; i < arr.length(); i++) {
            JSONObject o = arr.optJSONObject(i);
            if (o != null) out.add(local(o));
        }
        return out;
    }

    static List<String> notificacoes(JSONArray arr) {
        List<String> out = new ArrayList<>();
        for (int i = 0; i < arr.length(); i++) {
            JSONObject o = arr.optJSONObject(i);
            if (o != null) out.add(o.optString("mensagem", ""));
        }
        return out;
    }
}
