package com.palancawilson.geskitinfo.ui.notificacoes;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;

import androidx.lifecycle.ViewModelProvider;

import com.palancawilson.geskitinfo.R;
import com.palancawilson.geskitinfo.ui.base.FragmentoBase;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.navigation.fragment.NavHostFragment;
import com.palancawilson.geskitinfo.viewmodel.notificacoes.EstadoNotificacoes;
import com.palancawilson.geskitinfo.viewmodel.notificacoes.ModeloVisaoNotificacoes;

/**
 * Lista de notificações e lembretes do sistema.
 */
public class FragmentoNotificacoesTela extends FragmentoBase {

    private View raiz;
    private ModeloVisaoNotificacoes modeloVisao;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.activity_notificacoes, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        this.raiz = view;
        super.onViewCreated(view, savedInstanceState);
        vincularCabecalho(view, "Notificações");

        modeloVisao = new ViewModelProvider(this).get(ModeloVisaoNotificacoes.class);
        modeloVisao.obterEstado().observe(getViewLifecycleOwner(), this::apresentar);

        raiz.findViewById(R.id.btnClearNotificacoes).setOnClickListener(v -> {
            modeloVisao.marcarTodasComoLidas();
            mostrarMensagem("Notificações limpas.");
        });

        raiz.findViewById(R.id.btnSimularLocalizacao).setOnClickListener(v -> verificarChegada());
    }

    private void verificarChegada() {
        if (!LocalizacaoChegada.temPermissao(requireContext())) {
            requestPermissions(new String[]{android.Manifest.permission.ACCESS_COARSE_LOCATION},
                    LocalizacaoChegada.CODIGO_PERMISSAO);
            return;
        }
        mostrarMensagem(LocalizacaoChegada.verificar(requireContext(), modeloVisao));
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LocalizacaoChegada.CODIGO_PERMISSAO) verificarChegada();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (modeloVisao != null) modeloVisao.atualizar();
    }

    /** Desenha a lista de notificações a partir do estado fornecido pelo ViewModel. */
    private void apresentar(EstadoNotificacoes estado) {
        LinearLayout lista = raiz.findViewById(R.id.listNotificacoes);
        lista.removeAllViews();
        if (estado.estaVazio()) {
            lista.addView(criarCartao(requireContext(), "Sem notificações.",
                    "Os lembretes de devolução aparecerão aqui."));
            return;
        }
        for (String mensagem : estado.mensagens) {
            lista.addView(criarCartao(requireContext(), mensagem, ""));
        }
    }
}
