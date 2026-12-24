package com.palancawilson.geskitinfo.ui.notificacoes;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationManager;

import androidx.core.content.ContextCompat;

import com.palancawilson.geskitinfo.data.remote.ConfiguracaoRemota;
import com.palancawilson.geskitinfo.viewmodel.notificacoes.ModeloVisaoNotificacoes;

/** Verificação de chegada ao campus por coordenadas GPS/rede. */
public final class LocalizacaoChegada {

    public static final int CODIGO_PERMISSAO = 4101;

    private LocalizacaoChegada() {}

    public static boolean temPermissao(Context context) {
        return ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION)
                == PackageManager.PERMISSION_GRANTED
                || ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
    }

    public static String verificar(Context context, ModeloVisaoNotificacoes modeloVisao) {
        if (!temPermissao(context)) {
            return "Permissão de localização necessária para verificar a chegada.";
        }
        LocationManager manager = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
        if (manager == null) return "Serviço de localização indisponível.";
        Location melhor = null;
        for (String provedor : new String[]{LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER}) {
            try {
                Location candidato = manager.getLastKnownLocation(provedor);
                if (candidato != null && (melhor == null || candidato.getTime() > melhor.getTime())) {
                    melhor = candidato;
                }
            } catch (SecurityException ignorado) {
            }
        }
        if (melhor == null) return "Localização indisponível. Active o GPS e tente novamente.";
        double distancia = distanciaMetros(melhor.getLatitude(), melhor.getLongitude(),
                ConfiguracaoRemota.ISPTEC_LATITUDE, ConfiguracaoRemota.ISPTEC_LONGITUDE);
        if (distancia > ConfiguracaoRemota.ISPTEC_RAIO_METROS) {
            return "Ainda não se encontra no ISPTEC.";
        }
        return modeloVisao.verificarChegada("ISPTEC",
                String.valueOf(melhor.getLatitude()), String.valueOf(melhor.getLongitude()));
    }

    private static double distanciaMetros(double lat1, double lon1, double lat2, double lon2) {
        double raioTerra = 6371000.0;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return raioTerra * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }
}
