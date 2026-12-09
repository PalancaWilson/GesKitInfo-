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
 * ViewModel do ecrã Início do técnico (padrão MVVM).
 *
 * <p>Calcula indicadores globais e os pedidos mais recentes; a View apenas observa e desenha.</p>
 */
public class ModeloVisaoInicioTecnico extends ViewModel {

    private static final int MAX_RECENTES = 3;

    private final MutableLiveData<EstadoInicioTecnico> estadoUi = new MutableLiveData<>();

    public LiveData<EstadoInicioTecnico> obterEstado() {
        return estadoUi;
    }

    /** Recalcula o estado a partir do repositório (chamar em onResume para refletir alterações). */
    public void atualizar() {
        estadoUi.setValue(construirEstado());
    }

    private EstadoInicioTecnico construirEstado() {
        Utilizador utilizador = Repositorios.get().getCurrentUser();
        String saudacao = utilizador != null ? "Olá, " + utilizador.nome + "!" : "Olá!";
        String subtitulo = utilizador != null
                ? "Técnico " + utilizador.departamento + " · ISPTEC" : "Técnico · ISPTEC";

        List<PedidoEmprestimo> todos = Repositorios.get().getRequests();

        int pendentes = 0, atrasados = 0, devolvidos = 0;
        for (PedidoEmprestimo pedido : todos) {
            if (pedido.estaPendente()) pendentes++;
            if (pedido.atrasada && pedido.estaPendente()) atrasados++;
            if (pedido.estado == PedidoEmprestimo.Estado.DEVOLVIDO
                    || pedido.estado == PedidoEmprestimo.Estado.ARQUIVADO) devolvidos++;
        }

        List<PedidoEmprestimo> recentes = new ArrayList<>();
        for (int i = todos.size() - 1; i >= 0 && recentes.size() < MAX_RECENTES; i--) {
            recentes.add(todos.get(i));
        }

        return new EstadoInicioTecnico(saudacao, subtitulo, pendentes, atrasados, devolvidos, recentes);
    }
}
