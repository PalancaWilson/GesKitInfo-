package com.palancawilson.geskitinfo.viewmodel.equipamentos;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.palancawilson.geskitinfo.data.model.PedidoEmprestimo;
import com.palancawilson.geskitinfo.data.model.Utilizador;
import com.palancawilson.geskitinfo.data.repository.Repositorios;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * ViewModel do ecrã de receção de devolução (MVVM).
 */
public class ModeloVisaoReceberDevolucao extends ViewModel {

    private final MutableLiveData<EstadoReceberDevolucao> estadoUi = new MutableLiveData<>();

    private PedidoEmprestimo pedido;

    public LiveData<EstadoReceberDevolucao> obterEstado() {
        return estadoUi;
    }

    /** Carrega e valida o pedido a receber. */
    public void carregar(String codigo) {
        pedido = Repositorios.get().findRequest(codigo);
        if (pedido == null) {
            estadoUi.setValue(new EstadoReceberDevolucao(false, "Pedido não encontrado.", null));
            return;
        }
        if (!pedido.estaPendente()) {
            estadoUi.setValue(new EstadoReceberDevolucao(false,
                    "Este pedido não está pendente de devolução.", null));
            return;
        }
        estadoUi.setValue(new EstadoReceberDevolucao(true, null, pedido));
    }

    /**
     * Confirma a receção da devolução e atualiza o pedido.
     *
     * @return o pedido atualizado, ou {@code null} se não houver pedido carregado.
     */
    public PedidoEmprestimo confirmarDevolucao() {
        if (pedido == null) return null;
        Utilizador tecnico = Repositorios.get().getCurrentUser();
        String nomeTecnico = tecnico != null ? tecnico.nome : "DTI";

        boolean estavaRepassado = pedido.estado == PedidoEmprestimo.Estado.REPASSADO;
        pedido.estado = estavaRepassado
                ? PedidoEmprestimo.Estado.ARQUIVADO : PedidoEmprestimo.Estado.DEVOLVIDO;
        pedido.devolvidoEm = agora();
        pedido.recebidoPor = nomeTecnico;
        pedido.adicionarEvento("Devolução recebida por " + nomeTecnico);
        Repositorios.get().updateRequest(pedido);
        Repositorios.get().addNotification(
                "Devolução do pedido " + pedido.codigo + " recebida por " + nomeTecnico + ".");
        return pedido;
    }

    private String agora() {
        return new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date());
    }
}
