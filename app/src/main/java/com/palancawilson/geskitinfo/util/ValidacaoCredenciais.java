package com.palancawilson.geskitinfo.util;

import java.util.regex.Pattern;

/** Regras partilhadas de validação de email institucional e palavra-passe. */
public final class ValidacaoCredenciais {

    public static final String DOMINIO_EMAIL = "@isptec.co.ao";
    public static final String MENSAGEM_EMAIL = "Utilize o email institucional @isptec.co.ao.";
    public static final String MENSAGEM_PALAVRA_PASSE =
            "A palavra-passe deve ter pelo menos 8 caracteres, incluindo maiúscula, minúscula e dígito.";

    private static final Pattern EMAIL = Pattern.compile("^[^\\s@]+@isptec\\.co\\.ao$", Pattern.CASE_INSENSITIVE);

    private ValidacaoCredenciais() {}

    public static boolean emailValido(String email) {
        return email != null && EMAIL.matcher(email.trim().toLowerCase()).matches();
    }

    public static boolean palavraPasseForte(String palavraPasse) {
        if (palavraPasse == null || palavraPasse.length() < 8) return false;
        boolean maiuscula = false, minuscula = false, digito = false;
        for (char c : palavraPasse.toCharArray()) {
            if (Character.isUpperCase(c)) maiuscula = true;
            else if (Character.isLowerCase(c)) minuscula = true;
            else if (Character.isDigit(c)) digito = true;
        }
        return maiuscula && minuscula && digito;
    }
}
