package com.palancawilson.geskitinfo.ui.notificacoes;

import android.os.Bundle;

import androidx.annotation.NonNull;
import android.widget.LinearLayout;

import androidx.lifecycle.ViewModelProvider;

import com.palancawilson.geskitinfo.R;
import com.palancawilson.geskitinfo.ui.base.AtividadeBase;
import com.palancawilson.geskitinfo.viewmodel.notificacoes.EstadoNotificacoes;
import com.palancawilson.geskitinfo.viewmodel.notificacoes.ModeloVisaoNotificacoes;

/**
 * Lista de notificações e lembretes do sistema.
 */
public class AtividadeNotificacoes extends AtividadeBase {

    private ModeloVisaoNotificacoes modeloVisao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notificacoes);
        vincularCabecalho("Notificações");

        modeloVisao = new ViewModelProvider(this).get(ModeloVisaoNotificacoes.class);
        modeloVisao.obterEstado().observe(this, this::apresentar);

        findViewById(R.id.btnClearNotificacoes).setOnClickListener(v -> {
            modeloVisao.marcarTodasComoLidas();
            mostrarMensagem("Notificações limpas.");
        });

        findViewById(R.id.btnSimularLocalizacao).setOnClickListener(v -> verificarChegada());
    }

    private void verificarChegada() {
        if (!LocalizacaoChegada.temPermissao(this)) {
            androidx.core.app.ActivityCompat.requestPermissions(this,
                    new String[]{android.Manifest.permission.ACCESS_COARSE_LOCATION},
                    LocalizacaoChegada.CODIGO_PERMISSAO);
            return;
        }
        mostrarMensagem(LocalizacaoChegada.verificar(this, modeloVisao));
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LocalizacaoChegada.CODIGO_PERMISSAO) verificarChegada();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (modeloVisao != null) modeloVisao.atualizar();
    }

    /** Desenha a lista de notificações a partir do estado fornecido pelo ViewModel. */
    private void apresentar(EstadoNotificacoes estado) {
        LinearLayout lista = findViewById(R.id.listNotificacoes);
        lista.removeAllViews();
        if (estado.estaVazio()) {
            lista.addView(criarCartao(this, "Sem notificações.",
                    "Os lembretes de devolução aparecerão aqui."));
            return;
        }
        for (String mensagem : estado.mensagens) {
            lista.addView(criarCartao(this, mensagem, ""));
        }
    }
}
