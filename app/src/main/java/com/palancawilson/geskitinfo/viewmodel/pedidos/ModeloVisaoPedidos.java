package com.palancawilson.geskitinfo.viewmodel.pedidos;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.palancawilson.geskitinfo.data.model.PedidoEmprestimo;
import com.palancawilson.geskitinfo.data.model.Utilizador;
import com.palancawilson.geskitinfo.data.repository.Repositorios;

import java.util.ArrayList;
import java.util.List;

/**
 * ViewModel do ecrã de pedidos (padrão MVVM).
 *
 * <p>Concentra a lógica de filtragem e contagem e expõe o resultado como {@link LiveData}.
 * A View observa esse estado e apenas desenha. Sobrevive a rotações do ecrã.</p>
 */
public class ModeloVisaoPedidos extends ViewModel {

    public static final int FILTRO_TODOS = 0;
    public static final int FILTRO_PENDENTES = 1;
    public static final int FILTRO_DEVOLVIDOS = 2;
    public static final int FILTRO_REPASSADOS = 3;

    private final MutableLiveData<EstadoInterfacePedidos> estadoUi = new MutableLiveData<>();
    private int filtro = FILTRO_TODOS;

    public LiveData<EstadoInterfacePedidos> obterEstado() {
        return estadoUi;
    }

    public int obterFiltro() {
        return filtro;
    }

    public void definirFiltro(int filtro) {
        this.filtro = filtro;
        atualizar();
    }

    /** Recalcula o estado a partir do repositório (chamar em onResume para refletir alterações). */
    public void atualizar() {
        estadoUi.setValue(construirEstado());
    }

    private EstadoInterfacePedidos construirEstado() {
        Utilizador utilizador = Repositorios.get().getCurrentUser();
        boolean tecnico = utilizador != null && utilizador.papel == Utilizador.Papel.TECNICO;

        List<PedidoEmprestimo> todos = tecnico
                ? new ArrayList<>(Repositorios.get().getRequests())
                : Repositorios.get().requestsFor(utilizador);

        int pendentes = 0, devolvidos = 0, repassados = 0;
        for (PedidoEmprestimo pedido : todos) {
            if (pedido.estaPendente()) pendentes++;
            if (pedido.estado == PedidoEmprestimo.Estado.DEVOLVIDO
                    || pedido.estado == PedidoEmprestimo.Estado.ARQUIVADO) devolvidos++;
            if (pedido.estado == PedidoEmprestimo.Estado.REPASSADO
                    || pedido.nomeDestinoRepasse != null) repassados++;
        }

        List<PedidoEmprestimo> visiveis = new ArrayList<>();
        for (PedidoEmprestimo pedido : todos) {
            if (correspondeAoFiltro(pedido)) visiveis.add(pedido);
        }

        return new EstadoInterfacePedidos(
                tecnico,
                filtro,
                tecnico ? "Histórico" : "Pedidos",
                tecnico ? "Todos os pedidos do sistema" : "Pedidos sob a sua responsabilidade",
                todos.size(),
                pendentes,
                devolvidos,
                repassados,
                visiveis);
    }

    private boolean correspondeAoFiltro(PedidoEmprestimo pedido) {
        switch (filtro) {
            case FILTRO_PENDENTES:
                return pedido.estaPendente();
            case FILTRO_DEVOLVIDOS:
                return pedido.estado == PedidoEmprestimo.Estado.DEVOLVIDO
                        || pedido.estado == PedidoEmprestimo.Estado.ARQUIVADO;
            case FILTRO_REPASSADOS:
                return pedido.estado == PedidoEmprestimo.Estado.REPASSADO
                        || pedido.nomeDestinoRepasse != null;
            default:
                return true;
        }
    }
}
