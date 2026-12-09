package com.palancawilson.geskitinfo.viewmodel.perfil;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.palancawilson.geskitinfo.data.model.PedidoEmprestimo;
import com.palancawilson.geskitinfo.data.model.Utilizador;
import com.palancawilson.geskitinfo.data.repository.Repositorios;

import java.util.List;

/**
 * ViewModel do ecrã de Perfil (padrão MVVM).
 *
 * <p>Calcula os dados apresentados e concentra as ações de sessão e de alteração de palavra-passe.</p>
 */
public class ModeloVisaoPerfil extends ViewModel {

    private static final int TAMANHO_MINIMO_PALAVRA_PASSE = 4;

    private final MutableLiveData<EstadoPerfil> estadoUi = new MutableLiveData<>();

    public LiveData<EstadoPerfil> obterEstado() {
        return estadoUi;
    }

    /** Recalcula o estado a partir do repositório (chamar em onResume para refletir alterações). */
    public void atualizar() {
        estadoUi.setValue(construirEstado());
    }

    /** Termina a sessão do utilizador atual. */
    public void terminarSessao() {
        Repositorios.get().setCurrentUser(null);
    }

    /**
     * Altera a palavra-passe do utilizador atual, se tiver o tamanho mínimo.
     *
     * @return {@code true} se a alteração foi aceite, {@code false} caso a palavra-passe seja curta.
     */
    public boolean alterarPalavraPasse(String novaPalavraPasse) {
        Utilizador utilizador = Repositorios.get().getCurrentUser();
        if (utilizador == null) return false;
        String valor = novaPalavraPasse == null ? "" : novaPalavraPasse.trim();
        if (valor.length() < TAMANHO_MINIMO_PALAVRA_PASSE) return false;
        utilizador.palavraPasse = valor;
        return true;
    }

    private EstadoPerfil construirEstado() {
        Utilizador utilizador = Repositorios.get().getCurrentUser();
        if (utilizador == null) {
            return new EstadoPerfil(false, "", "", "", "", 0, 0, 0);
        }

        String textoPapel = utilizador.papel == Utilizador.Papel.TECNICO
                ? "Técnico " + utilizador.departamento + " · ISPTEC"
                : "Solicitante · " + utilizador.departamento;

        List<PedidoEmprestimo> pedidos = utilizador.papel == Utilizador.Papel.TECNICO
                ? Repositorios.get().getRequests()
                : Repositorios.get().requestsFor(utilizador);

        int pendentes = 0, devolvidos = 0;
        for (PedidoEmprestimo pedido : pedidos) {
            if (pedido.estaPendente()) pendentes++;
            if (pedido.estado == PedidoEmprestimo.Estado.DEVOLVIDO
                    || pedido.estado == PedidoEmprestimo.Estado.ARQUIVADO) devolvidos++;
        }

        return new EstadoPerfil(true, iniciais(utilizador.nome), utilizador.nome, utilizador.email,
                textoPapel, pedidos.size(), pendentes, devolvidos);
    }

    private String iniciais(String nome) {
        if (nome == null || nome.trim().isEmpty()) return "?";
        String[] partes = nome.trim().split("\\s+");
        StringBuilder texto = new StringBuilder();
        texto.append(Character.toUpperCase(partes[0].charAt(0)));
        if (partes.length > 1) {
            texto.append(Character.toUpperCase(partes[partes.length - 1].charAt(0)));
        }
        return texto.toString();
    }
}
