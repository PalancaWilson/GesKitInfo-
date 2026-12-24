package com.palancawilson.geskitinfo.data.remote;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/** Cliente HTTP síncrono (executado sempre fora da main thread). */
final class ClienteHttp {

    static class ErroApi extends RuntimeException {
        final String codigo;
        final int status;

        ErroApi(int status, String codigo, String mensagem) {
            super(mensagem);
            this.codigo = codigo;
            this.status = status;
        }
    }

    private static final int TIMEOUT_MS = 25000;

    private static HttpURLConnection abrir(String metodo, String caminho, String json) throws IOException {
        URL url = new URL(ConfiguracaoRemota.BASE_URL + caminho);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod(metodo);
        conn.setConnectTimeout(TIMEOUT_MS);
        conn.setReadTimeout(TIMEOUT_MS);
        conn.setRequestProperty("Accept", "application/json");
        conn.setRequestProperty("Content-Type", "application/json; charset=utf-8");
        String token = SessaoRemota.obterToken();
        if (token != null && !token.isEmpty()) conn.setRequestProperty("Authorization", "Bearer " + token);
        if (json != null) {
            conn.setDoOutput(true);
            try (OutputStream out = conn.getOutputStream()) {
                out.write(json.getBytes(StandardCharsets.UTF_8));
            }
        }
        return conn;
    }

    private static String ler(InputStream stream) throws IOException {
        if (stream == null) return "";
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[4096];
        int n;
        while ((n = stream.read(buffer)) != -1) out.write(buffer, 0, n);
        return out.toString(StandardCharsets.UTF_8.name());
    }

    private static void verificar(HttpURLConnection conn) throws IOException {
        int status = conn.getResponseCode();
        if (status >= 200 && status < 300) return;
        String corpo = ler(conn.getErrorStream());
        String codigo = "E_SERVIDOR";
        String motivo = "Erro " + status;
        try {
            JSONObject erro = new JSONObject(corpo);
            codigo = erro.optString("codigo", codigo);
            motivo = erro.optString("motivo", motivo);
            if (erro.has("message")) motivo = erro.optString("message", motivo);
        } catch (JSONException ignorado) {
            if (!corpo.isEmpty()) motivo = corpo;
        }
        throw new ErroApi(status, codigo, motivo);
    }

    static JSONObject objeto(String metodo, String caminho, String json) {
        HttpURLConnection conn = null;
        try {
            conn = abrir(metodo, caminho, json);
            verificar(conn);
            String corpo = ler(conn.getInputStream());
            return corpo.isEmpty() ? new JSONObject() : new JSONObject(corpo);
        } catch (IOException | JSONException e) {
            if (e instanceof ErroApi) throw (ErroApi) e;
            throw new ErroApi(0, "E_REDE", "Sem ligação ao servidor: " + e.getMessage());
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    static JSONArray lista(String caminho) {
        HttpURLConnection conn = null;
        try {
            conn = abrir("GET", caminho, null);
            verificar(conn);
            return new JSONArray(ler(conn.getInputStream()));
        } catch (IOException | JSONException e) {
            if (e instanceof ErroApi) throw (ErroApi) e;
            throw new ErroApi(0, "E_REDE", "Sem ligação ao servidor: " + e.getMessage());
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    static void vazio(String metodo, String caminho, String json) {
        objeto(metodo, caminho, json);
    }

    static String escape(String valor) {
        return JSONObject.quote(valor == null ? "" : valor);
    }
}
