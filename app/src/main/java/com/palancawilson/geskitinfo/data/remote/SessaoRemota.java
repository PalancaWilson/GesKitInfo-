package com.palancawilson.geskitinfo.data.remote;

import android.content.Context;
import android.content.SharedPreferences;

/** Guarda o token JWT e o id do utilizador autenticado entre arranques da app. */
public final class SessaoRemota {
    private static final String PREFS = "geskitinfo_sessao";
    private static final String CHAVE_TOKEN = "token";
    private static final String CHAVE_USER_ID = "user_id";
    private static SharedPreferences prefs;

    private SessaoRemota() {}

    public static void inicializar(Context context) {
        if (prefs == null) prefs = context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static boolean temSessao() { return obterToken() != null; }

    public static String obterToken() {
        return prefs != null ? prefs.getString(CHAVE_TOKEN, null) : null;
    }

    public static Long obterUserId() {
        if (prefs == null) return null;
        long id = prefs.getLong(CHAVE_USER_ID, -1);
        return id > 0 ? id : null;
    }

    public static void guardar(String token, Long userId) {
        if (prefs == null) return;
        prefs.edit().putString(CHAVE_TOKEN, token).putLong(CHAVE_USER_ID, userId != null ? userId : -1).apply();
    }

    public static void limpar() {
        if (prefs == null) return;
        prefs.edit().remove(CHAVE_TOKEN).remove(CHAVE_USER_ID).apply();
    }
}
