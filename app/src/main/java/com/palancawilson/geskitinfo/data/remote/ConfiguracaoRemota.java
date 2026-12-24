package com.palancawilson.geskitinfo.data.remote;

/** Configuração do backend e da verificação de localização. */
public final class ConfiguracaoRemota {

    /** URL base da API (dispositivo físico na mesma rede Wi-Fi). */
    public static final String BASE_URL = "http://192.168.1.46:8080/";

    /** Activar a implementação remota ligada em {@code Repositorios}. */
    public static final boolean USE_REMOTE = true;

    /** Coordenadas do ISPTEC e raio (metros) para verificação de chegada. */
    public static final double ISPTEC_LATITUDE = -8.923834;
    public static final double ISPTEC_LONGITUDE = 13.182954;
    public static final int ISPTEC_RAIO_METROS = 300;

    private ConfiguracaoRemota() {
    }
}
