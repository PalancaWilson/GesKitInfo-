package com.palancawilson.geskitinfo.viewmodel.pedidos;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.palancawilson.geskitinfo.data.model.Equipamento;
import com.palancawilson.geskitinfo.data.model.ItemPedido;
import com.palancawilson.geskitinfo.data.model.PedidoEmprestimo;
import com.palancawilson.geskitinfo.data.model.Utilizador;
import com.palancawilson.geskitinfo.data.repository.Repositorios;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * ViewModel do ecrã de revisão de pedido (MVVM).
 *
 * <p>Prepara a pré-visualização e cria o pedido definitivo ao confirmar.</p>
 */
public class ModeloVisaoReverPedido extends ViewModel {

    private final MutableLiveData<EstadoReverPedido> estadoUi = new MutableLiveData<>();

    private Utilizador requerente;
    private final List<Equipamento> equipamentos = new ArrayList<>();
    private String tecnico;
    private String local;
    private String prazo;

    public LiveData<EstadoReverPedido> obterEstado() {
        return estadoUi;
    }

    /** Carrega os dados recebidos para revisão. */
    public void carregar(String emailRequerente, String tecnico, String local, String prazo,
                         String[] codigosEquipamento) {
        this.requerente = Repositorios.get().findUserByEmail(emailRequerente);
        this.tecnico = tecnico;
        this.local = local;
        this.prazo = prazo;

        equipamentos.clear();
        if (codigosEquipamento != null) {
            for (String codigo : codigosEquipamento) {
                Equipamento equipamento = Repositorios.get().findEquipment(codigo);
                if (equipamento != null) equipamentos.add(equipamento);
            }
        }

        boolean valido = requerente != null && !equipamentos.isEmpty();
        estadoUi.setValue(new EstadoReverPedido(valido, requerente, tecnico, local, prazo,
                new ArrayList<>(equipamentos)));
    }

    /**
     * Cria e persiste o pedido.
     *
     * @return o código do novo pedido, ou {@code null} se os dados não estiverem carregados.
     */
    public String confirmar() {
        if (requerente == null || equipamentos.isEmpty()) return null;

        Utilizador tecnicoAtual = Repositorios.get().getCurrentUser();
        String codigo = Repositorios.get().nextRequestCode();

        PedidoEmprestimo pedido = new PedidoEmprestimo(codigo, requerente.nome, requerente.email,
                requerente.departamento,
                tecnico != null ? tecnico : (tecnicoAtual != null ? tecnicoAtual.nome : "DTI"),
                agora(), prazo, PedidoEmprestimo.Estado.PENDENTE, false);
        pedido.notaLocal = local != null ? local : "DTI/ISPTEC";
        for (Equipamento equipamento : equipamentos) {
            pedido.itens.add(new ItemPedido(equipamento));
        }
        pedido.adicionarEvento("Pedido registado por "
                + (tecnicoAtual != null ? tecnicoAtual.nome : "DTI"));
        String codigoServidor = Repositorios.get().addRequest(pedido);
        if (codigoServidor != null && !codigoServidor.isEmpty()) codigo = codigoServidor;
        Repositorios.get().addNotification(
                "Novo pedido " + codigo + " registado para " + requerente.nome + ".");
        return codigo;
    }

    private String agora() {
        return new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date());
    }
}
