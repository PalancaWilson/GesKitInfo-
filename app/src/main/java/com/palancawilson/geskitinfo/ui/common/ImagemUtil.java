package com.palancawilson.geskitinfo.ui.common;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.widget.ImageView;

import com.palancawilson.geskitinfo.R;

import java.io.InputStream;

/**
 * Utilitário para apresentar a imagem de um equipamento a partir do seu URI.
 */
public final class ImagemUtil {

    private ImagemUtil() {
    }

    /** Carrega a imagem para o {@link ImageView}; usa um ícone por omissão se não existir. */
    public static void mostrar(ImageView destino, String uriString) {
        if (destino == null) return;
        if (uriString == null || uriString.isEmpty()) {
            destino.setImageResource(R.drawable.ic_equipamento);
            return;
        }
        Context contexto = destino.getContext();
        try (InputStream entrada = contexto.getContentResolver().openInputStream(Uri.parse(uriString))) {
            Bitmap imagem = entrada != null ? BitmapFactory.decodeStream(entrada) : null;
            if (imagem != null) {
                destino.setImageBitmap(imagem);
            } else {
                destino.setImageResource(R.drawable.ic_equipamento);
            }
        } catch (Exception e) {
            destino.setImageResource(R.drawable.ic_equipamento);
        }
    }
}
