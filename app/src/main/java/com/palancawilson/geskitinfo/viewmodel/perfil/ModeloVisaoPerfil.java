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

    public List<String> obterDepartamentos() {
        return Repositorios.get().getDepartments();
    }

    /** Recalcula o estado a partir do repositório (chamar em onResume para refletir alterações). */
    public void atualizar() {
        estadoUi.setValue(construirEstado());
    }

    /** Termina a sessão do utilizador atual. */
    public void terminarSessao() {
        Repositorios.get().logout();
    }

    /** Actualiza nome e departamento do utilizador autenticado no servidor. */
    public boolean atualizarPerfil(String nome, String departamento) {
        if (Repositorios.get().getCurrentUser() == null) return false;
        if (nome == null || nome.trim().isEmpty() || departamento == null || departamento.trim().isEmpty()) return false;
        return Repositorios.get().atualizarPerfil(nome.trim(), departamento.trim());
    }

    /** Altera a palavra-passe no servidor após validar a atual e o tamanho mínimo. */
    public boolean alterarPalavraPasse(String palavraPasseAtual, String novaPalavraPasse) {
        if (Repositorios.get().getCurrentUser() == null) return false;
        String valor = novaPalavraPasse == null ? "" : novaPalavraPasse.trim();
        if (valor.length() < TAMANHO_MINIMO_PALAVRA_PASSE) return false;
        return Repositorios.get().alterarPalavraPasse(
                palavraPasseAtual == null ? "" : palavraPasseAtual, valor);
    }

    private EstadoPerfil construirEstado() {
        Utilizador utilizador = Repositorios.get().getCurrentUser();
        if (utilizador == null) {
            return new EstadoPerfil(false, "", "", "", "", "", 0, 0, 0);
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
                utilizador.departamento, textoPapel, pedidos.size(), pendentes, devolvidos);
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
