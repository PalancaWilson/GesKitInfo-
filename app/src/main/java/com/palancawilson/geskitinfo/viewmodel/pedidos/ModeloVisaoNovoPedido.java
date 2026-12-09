package com.palancawilson.geskitinfo.viewmodel.pedidos;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.palancawilson.geskitinfo.data.model.Equipamento;
import com.palancawilson.geskitinfo.data.model.Local;
import com.palancawilson.geskitinfo.data.model.Utilizador;
import com.palancawilson.geskitinfo.data.repository.Repositorios;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

/**
 * ViewModel do ecrã de novo pedido (MVVM).
 *
 * <p>Mantém a lista de equipamentos selecionados e produz os dados necessários à revisão.</p>
 */
public class ModeloVisaoNovoPedido extends ViewModel {

    private final MutableLiveData<EstadoNovoPedido> estadoUi = new MutableLiveData<>();

    private final List<Equipamento> selecionados = new ArrayList<>();
    private final List<Utilizador> solicitantes = new ArrayList<>();
    private final List<Local> locais = new ArrayList<>();

    public LiveData<EstadoNovoPedido> obterEstado() {
        return estadoUi;
    }

    /** Carrega solicitantes e locais e publica o estado inicial. */
    public void carregar() {
        solicitantes.clear();
        for (Utilizador utilizador : Repositorios.get().getUsers()) {
            if (utilizador.papel == Utilizador.Papel.SOLICITANTE) {
                solicitantes.add(utilizador);
            }
        }
        locais.clear();
        locais.addAll(Repositorios.get().getLocations());
        publicar();
    }

    public List<Utilizador> obterSolicitantes() {
        return solicitantes;
    }

    public List<Local> obterLocais() {
        return locais;
    }

    /**
     * Adiciona um equipamento à seleção.
     *
     * @return mensagem para mostrar ao utilizador, ou {@code null} se não houver nada a dizer.
     */
    public String adicionarEquipamento(String codigo) {
        Equipamento equipamento = Repositorios.get().findEquipment(codigo);
        if (equipamento == null) return "Equipamento não encontrado.";
        for (Equipamento existente : selecionados) {
            if (existente.codigo.equals(equipamento.codigo)) return "Equipamento já adicionado.";
        }
        selecionados.add(equipamento);
        publicar();
        return equipamento.nome + " adicionado.";
    }

    /** Remove um equipamento da seleção. */
    public void removerEquipamento(Equipamento equipamento) {
        selecionados.remove(equipamento);
        publicar();
    }

    /**
     * Valida a seleção e prepara os dados para a revisão do pedido.
     */
    public ResultadoRegistoNovoPedido prepararRegisto(boolean autoEmprestimo, int indiceSolicitante,
                                                      int indiceLocal) {
        if (selecionados.isEmpty()) {
            return ResultadoRegistoNovoPedido.erro("Adicione pelo menos um equipamento.");
        }

        Utilizador tecnico = Repositorios.get().getCurrentUser();
        Utilizador requerente;
        if (autoEmprestimo) {
            requerente = tecnico;
        } else {
            if (solicitantes.isEmpty() || indiceSolicitante < 0 || indiceSolicitante >= solicitantes.size()) {
                return ResultadoRegistoNovoPedido.erro("Seleccione o solicitante.");
            }
            requerente = solicitantes.get(indiceSolicitante);
        }
        if (requerente == null) {
            return ResultadoRegistoNovoPedido.erro("Seleccione o solicitante.");
        }

        Local local = (indiceLocal >= 0 && indiceLocal < locais.size()) ? locais.get(indiceLocal) : null;
        String nomeLocal = local != null ? local.nome : "DTI/ISPTEC";

        Calendar calendario = Calendar.getInstance();
        calendario.add(Calendar.DAY_OF_MONTH, 2);
        String prazo = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                .format(calendario.getTime());

        List<String> codigos = new ArrayList<>();
        for (Equipamento equipamento : selecionados) codigos.add(equipamento.codigo);

        return ResultadoRegistoNovoPedido.sucesso(requerente.email,
                tecnico != null ? tecnico.nome : "DTI", nomeLocal, prazo,
                codigos.toArray(new String[0]));
    }

    private void publicar() {
        estadoUi.setValue(new EstadoNovoPedido(new ArrayList<>(selecionados)));
    }
}
