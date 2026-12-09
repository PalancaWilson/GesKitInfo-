package com.palancawilson.geskitinfo.viewmodel.repasse;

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
 * ViewModel do ecrã de receção de repasse (MVVM).
 */
public class ModeloVisaoReceberRepasse extends ViewModel {

    private final MutableLiveData<EstadoReceberRepasse> estadoUi = new MutableLiveData<>();

    private PedidoEmprestimo pedido;

    public LiveData<EstadoReceberRepasse> obterEstado() {
        return estadoUi;
    }

    /** Carrega e valida o repasse a partir do código de repasse. */
    public void carregar(String codigo) {
        pedido = Repositorios.get().findRequestByForwardingCode(codigo);
        if (pedido == null) {
            estadoUi.setValue(new EstadoReceberRepasse(false, "Código de repasse inválido.", null));
            return;
        }
        if (pedido.estado != PedidoEmprestimo.Estado.REPASSADO) {
            estadoUi.setValue(new EstadoReceberRepasse(false,
                    "Este repasse já não está disponível.", null));
            return;
        }
        estadoUi.setValue(new EstadoReceberRepasse(true, null, pedido));
    }

    /** Nome do utilizador atual (ou "destinatário" se não houver sessão). */
    public String obterNomeResponsavelAtual() {
        Utilizador utilizador = Repositorios.get().getCurrentUser();
        return utilizador != null ? utilizador.nome : "destinatário";
    }

    /**
     * Confirma a receção do repasse.
     *
     * @return o pedido atualizado, ou {@code null} se não houver pedido carregado.
     */
    public PedidoEmprestimo confirmarRececao() {
        if (pedido == null) return null;
        String nome = obterNomeResponsavelAtual();
        pedido.levantadoEm = agora();
        pedido.adicionarEvento("Repasse recebido por " + nome);
        Repositorios.get().updateRequest(pedido);
        Repositorios.get().addNotification(
                "Recebeu o pedido " + pedido.codigo + " por repasse. Responsável pela devolução.");
        return pedido;
    }

    private String agora() {
        return new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date());
    }
}
