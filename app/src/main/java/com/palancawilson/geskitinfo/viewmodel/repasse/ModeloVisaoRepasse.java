package com.palancawilson.geskitinfo.viewmodel.repasse;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.palancawilson.geskitinfo.data.model.PedidoEmprestimo;
import com.palancawilson.geskitinfo.data.model.Utilizador;
import com.palancawilson.geskitinfo.data.repository.Repositorios;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * ViewModel do ecrã de repasse (MVVM): seleção, geração de código e confirmação.
 */
public class ModeloVisaoRepasse extends ViewModel {

    private final MutableLiveData<EstadoRepasse> estadoUi = new MutableLiveData<>();

    private PedidoEmprestimo selecionado;
    private final List<Utilizador> destinatarios = new ArrayList<>();

    private String codigoGerado;
    private String modoGerado;
    private String quandoGerado;
    private Utilizador destino;

    public LiveData<EstadoRepasse> obterEstado() {
        return estadoUi;
    }

    /** Se houver código direto válido seleciona-o; caso contrário lista os pedidos repassáveis. */
    public void carregar(String codigoDireto) {
        if (codigoDireto != null) {
            PedidoEmprestimo pedido = Repositorios.get().findRequest(codigoDireto);
            if (pedido != null) {
                selecionar(pedido);
                return;
            }
        }
        listarDisponiveis();
    }

    /** Seleciona um pedido e calcula os destinatários possíveis. */
    public void selecionar(PedidoEmprestimo pedido) {
        selecionado = pedido;
        codigoGerado = null;
        destino = null;

        destinatarios.clear();
        Utilizador atual = Repositorios.get().getCurrentUser();
        for (Utilizador utilizador : Repositorios.get().getUsers()) {
            if (atual != null && utilizador.email.equalsIgnoreCase(atual.email)) continue;
            if (utilizador.papel != Utilizador.Papel.SOLICITANTE
                    && utilizador.papel != Utilizador.Papel.TECNICO) continue;
            destinatarios.add(utilizador);
        }

        estadoUi.setValue(new EstadoRepasse(Collections.emptyList(), selecionado,
                new ArrayList<>(destinatarios), null, null, null, null, null));
    }

    /**
     * Gera o código de repasse para o destinatário escolhido.
     *
     * @return {@code false} se não houver destinatários ou o índice for inválido.
     */
    public boolean gerarCodigo(String modo, int indiceDestinatario) {
        if (selecionado == null || destinatarios.isEmpty()) return false;
        if (indiceDestinatario < 0 || indiceDestinatario >= destinatarios.size()) return false;
        String modoNormalizado = modo == null ? "" : modo.trim().toUpperCase(Locale.ROOT);
        if (!"ONLINE".equals(modoNormalizado) && !"OFFLINE".equals(modoNormalizado)) return false;

        destino = destinatarios.get(indiceDestinatario);
        codigoGerado = Repositorios.get().nextForwardingCode();
        modoGerado = modoNormalizado;
        quandoGerado = agora();

        estadoUi.setValue(new EstadoRepasse(Collections.emptyList(), selecionado,
                new ArrayList<>(destinatarios), codigoGerado, modoGerado,
                destino.nome, destino.departamento, quandoGerado));
        return true;
    }

    /**
     * Aplica o repasse gerado ao pedido e notifica.
     *
     * @return o pedido atualizado, ou {@code null} se ainda não tiver sido gerado um código.
     */
    public PedidoEmprestimo confirmarRepasse() {
        if (selecionado == null || destino == null || codigoGerado == null) return null;

        selecionado.codigoRepasse = codigoGerado;
        selecionado.nomeDestinoRepasse = destino.nome;
        selecionado.emailDestinoRepasse = destino.email;
        selecionado.repassadoEm = quandoGerado;
        selecionado.modoRepasse = modoGerado;
        selecionado.estado = PedidoEmprestimo.Estado.REPASSADO;
        selecionado.adicionarEvento("Repasse (" + modoGerado.toLowerCase() + ") para " + destino.nome);
        Repositorios.get().updateRequest(selecionado);
        Repositorios.get().addNotification(
                "Pedido " + selecionado.codigo + " repassado para " + destino.nome + ".");
        return selecionado;
    }

    private void listarDisponiveis() {
        Utilizador atual = Repositorios.get().getCurrentUser();
        List<PedidoEmprestimo> disponiveis = new ArrayList<>();
        if (atual != null) {
            for (PedidoEmprestimo pedido : Repositorios.get().requestsFor(atual)) {
                if (pedido.estado == PedidoEmprestimo.Estado.PENDENTE
                        && pedido.emailRequerente.equalsIgnoreCase(atual.email)) {
                    disponiveis.add(pedido);
                }
            }
        }
        estadoUi.setValue(new EstadoRepasse(disponiveis, null,
                Collections.emptyList(), null, null, null, null, null));
    }

    private String agora() {
        return new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date());
    }
}
