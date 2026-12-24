package com.palancawilson.geskitinfo.ui.notificacoes;

import android.content.Context;
import android.graphics.Typeface;
import android.os.Bundle;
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
import androidx.lifecycle.ViewModelProvider;

import com.palancawilson.geskitinfo.R;
import com.palancawilson.geskitinfo.viewmodel.notificacoes.EstadoNotificacoes;
import com.palancawilson.geskitinfo.viewmodel.notificacoes.ModeloVisaoNotificacoes;

/**
 * Notificações e verificação de chegada por localização.
 */
public class FragmentoNotificacoes extends Fragment {

    private View raiz;
    private ModeloVisaoNotificacoes modeloVisao;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_notificacoes, container, false);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (modeloVisao != null) modeloVisao.atualizar();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        this.raiz = view;
        super.onViewCreated(view, savedInstanceState);

        modeloVisao = new ViewModelProvider(this).get(ModeloVisaoNotificacoes.class);

        raiz.findViewById(R.id.tvMarcarLidas).setOnClickListener(v -> {
            modeloVisao.marcarTodasComoLidas();
            Toast.makeText(getContext(), "Notificações marcadas como lidas.", Toast.LENGTH_SHORT).show();
        });
        raiz.findViewById(R.id.btnSimularLocalizacao).setOnClickListener(v -> verificarChegada());

        modeloVisao.obterEstado().observe(getViewLifecycleOwner(), this::apresentar);
    }

    /** Desenha a lista de notificações a partir do estado fornecido pelo ViewModel. */
    private void apresentar(EstadoNotificacoes estado) {
        View view = getView();
        if (view == null) return;

        LinearLayout lista = raiz.findViewById(R.id.listNotificacoes);
        lista.removeAllViews();
        if (estado.estaVazio()) {
            TextView vazio = new TextView(requireContext());
            vazio.setText("Sem notificações. Os lembretes de devolução aparecerão aqui.");
            vazio.setTextColor(ContextCompat.getColor(requireContext(), R.color.gk_muted));
            vazio.setBackgroundResource(R.drawable.bg_card);
            vazio.setPadding(dp(16), dp(16), dp(16), dp(16));
            lista.addView(vazio);
            return;
        }
        for (String mensagem : estado.mensagens) {
            lista.addView(criarCartaoNotificacao(mensagem));
        }
    }

    private View criarCartaoNotificacao(String mensagem) {
        Context contexto = requireContext();
        LinearLayout cartao = new LinearLayout(contexto);
        cartao.setOrientation(LinearLayout.HORIZONTAL);
        cartao.setBackgroundResource(R.drawable.bg_card);
        cartao.setPadding(dp(16), dp(14), dp(16), dp(14));
        LinearLayout.LayoutParams parametros = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        parametros.bottomMargin = dp(10);
        cartao.setLayoutParams(parametros);

        TextView marcador = new TextView(contexto);
        marcador.setText("•");
        marcador.setTextColor(ContextCompat.getColor(contexto, R.color.gk_primary));
        marcador.setTextSize(22f);
        marcador.setTypeface(Typeface.DEFAULT_BOLD);
        marcador.setLayoutParams(new LinearLayout.LayoutParams(dp(24), ViewGroup.LayoutParams.WRAP_CONTENT));
        cartao.addView(marcador);

        LinearLayout coluna = new LinearLayout(contexto);
        coluna.setOrientation(LinearLayout.VERTICAL);
        coluna.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView texto = new TextView(contexto);
        texto.setText(mensagem);
        texto.setTextColor(ContextCompat.getColor(contexto, R.color.gk_text));
        texto.setTextSize(14f);
        coluna.addView(texto);

        TextView meta = new TextView(contexto);
        meta.setText("Sistema · agora");
        meta.setTextColor(ContextCompat.getColor(contexto, R.color.gk_subtle));
        meta.setTextSize(11f);
        meta.setPadding(0, dp(4), 0, 0);
        coluna.addView(meta);

        cartao.addView(coluna);
        return cartao;
    }

    private void verificarChegada() {
        if (!LocalizacaoChegada.temPermissao(requireContext())) {
            requestPermissions(new String[]{android.Manifest.permission.ACCESS_COARSE_LOCATION},
                    LocalizacaoChegada.CODIGO_PERMISSAO);
            return;
        }
        Toast.makeText(getContext(), LocalizacaoChegada.verificar(requireContext(), modeloVisao),
                Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LocalizacaoChegada.CODIGO_PERMISSAO) {
            verificarChegada();
        }
    }

    private int dp(int valor) {
        return Math.round(valor * getResources().getDisplayMetrics().density);
    }
}
