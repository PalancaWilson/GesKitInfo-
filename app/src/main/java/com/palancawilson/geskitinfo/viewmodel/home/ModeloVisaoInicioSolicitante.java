package com.palancawilson.geskitinfo.viewmodel.home;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.palancawilson.geskitinfo.data.model.PedidoEmprestimo;
import com.palancawilson.geskitinfo.data.model.Utilizador;
import com.palancawilson.geskitinfo.data.repository.Repositorios;

import java.util.ArrayList;
import java.util.List;

/**
 * ViewModel do ecrã Início do solicitante (padrão MVVM).
 *
 * <p>Calcula saudação, contagens e pedidos recentes; a View apenas observa e desenha.</p>
 */
public class ModeloVisaoInicioSolicitante extends ViewModel {

    private static final int MAX_RECENTES = 3;

    private final MutableLiveData<EstadoInicioSolicitante> estadoUi = new MutableLiveData<>();

    public LiveData<EstadoInicioSolicitante> obterEstado() {
        return estadoUi;
    }

    /** Recalcula o estado a partir do repositório (chamar em onResume para refletir alterações). */
    public void atualizar() {
        estadoUi.setValue(construirEstado());
    }

    private EstadoInicioSolicitante construirEstado() {
        Utilizador utilizador = Repositorios.get().getCurrentUser();
        String saudacao = utilizador != null ? "Olá, " + utilizador.nome + "!" : "Olá!";
        String departamento = utilizador != null ? utilizador.departamento : "";

        List<PedidoEmprestimo> meus = Repositorios.get().requestsFor(utilizador);

        int pendentes = 0;
        int atrasados = 0;
        String proximaDevolucao = null;
        for (PedidoEmprestimo pedido : meus) {
            if (pedido.estaPendente()) {
                pendentes++;
                if (pedido.atrasada) atrasados++;
                if (proximaDevolucao == null) proximaDevolucao = pedido.prazoDevolucao;
            }
        }

        EstadoInicioSolicitante.TipoAviso aviso;
        String textoAviso;
        if (atrasados > 0) {
            aviso = EstadoInicioSolicitante.TipoAviso.ATRASADO;
            textoAviso = "Tem " + atrasados + " pedido(s) atrasado(s). Devolva com urgência no DTI.";
        } else if (pendentes > 0) {
            aviso = EstadoInicioSolicitante.TipoAviso.PENDENTE;
            textoAviso = "Tem " + pendentes + " pedido(s) pendente(s) de devolução.";
        } else {
            aviso = EstadoInicioSolicitante.TipoAviso.NENHUM;
            textoAviso = "";
        }

        List<PedidoEmprestimo> recentes = new ArrayList<>();
        for (PedidoEmprestimo pedido : meus) {
            recentes.add(pedido);
            if (recentes.size() >= MAX_RECENTES) break;
        }

        return new EstadoInicioSolicitante(
                saudacao,
                departamento,
                pendentes,
                atrasados,
                proximaDevolucao != null ? "Próxima devolução: " + proximaDevolucao
                        : "Sem devoluções pendentes",
                aviso,
                textoAviso,
                recentes);
    }
}
