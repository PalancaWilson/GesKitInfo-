package com.palancawilson.geskitinfo.ui.base;

import android.content.Context;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.StyleSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.palancawilson.geskitinfo.R;
import com.palancawilson.geskitinfo.data.model.PedidoEmprestimo;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public abstract class FragmentoBase extends Fragment {

    protected void vincularCabecalho(View raiz, String titulo) {
        View voltar = raiz.findViewById(R.id.btnBack);
        if (voltar != null) voltar.setOnClickListener(v -> NavHostFragment.findNavController(this).popBackStack());
        TextView tv = raiz.findViewById(R.id.tvToolbarTitle);
        if (tv != null) tv.setText(titulo);
    }

    protected void mostrarMensagem(String mensagem) {
        if (getContext() != null) Toast.makeText(getContext(), mensagem, Toast.LENGTH_SHORT).show();
    }

    protected String agora() {
        return new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date());
    }

    protected int dp(int valor) {
        return Math.round(valor * getResources().getDisplayMetrics().density);
    }

    protected TextView criarCartao(Context contexto, String titulo, String corpo) {
        TextView tv = new TextView(contexto);
        SpannableStringBuilder sb = new SpannableStringBuilder();
        int inicio = sb.length();
        sb.append(titulo);
        sb.setSpan(new StyleSpan(Typeface.BOLD), inicio, sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        if (corpo != null && !corpo.isEmpty()) sb.append("\n").append(corpo);
        tv.setText(sb);
        tv.setPadding(dp(16), dp(14), dp(16), dp(14));
        tv.setTextSize(14f);
        tv.setTextColor(ContextCompat.getColor(contexto, R.color.gk_text));
        tv.setBackgroundResource(R.drawable.bg_card);
        tv.setLineSpacing(dp(3), 1f);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(10);
        tv.setLayoutParams(lp);
        return tv;
    }

    protected TextView criarTituloSeccao(Context contexto, String texto) {
        TextView tv = new TextView(contexto);
        tv.setText(texto);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setTextSize(13f);
        tv.setTextColor(ContextCompat.getColor(contexto, R.color.gk_muted));
        tv.setPadding(dp(4), dp(8), dp(4), dp(8));
        return tv;
    }

    protected void aplicarEstado(TextView etiqueta, PedidoEmprestimo pedido) {
        int bg;
        int fg;
        if (pedido.atrasada && pedido.estaPendente()) {
            bg = R.color.gk_atrasada_bg;
            fg = R.color.gk_atrasada;
        } else {
            switch (pedido.estado) {
                case DEVOLVIDO:
                    bg = R.color.gk_devolvido_bg;
                    fg = R.color.gk_devolvido;
                    break;
                case REPASSADO:
                    bg = R.color.gk_repassado_bg;
                    fg = R.color.gk_repassado;
                    break;
                case ARQUIVADO:
                    bg = R.color.gk_arquivado_bg;
                    fg = R.color.gk_arquivado;
                    break;
                default:
                    bg = R.color.gk_pendente_bg;
                    fg = R.color.gk_pendente;
            }
        }
        etiqueta.setBackgroundResource(R.drawable.bg_chip);
        etiqueta.setBackgroundTintList(android.content.res.ColorStateList.valueOf(ContextCompat.getColor(requireContext(), bg)));
        etiqueta.setTextColor(ContextCompat.getColor(requireContext(), fg));
        etiqueta.setText(pedido.atrasada && pedido.estaPendente() ? "ATRASADO" : String.valueOf(pedido.estado));
    }
}
