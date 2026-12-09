package com.palancawilson.geskitinfo.viewmodel.equipamentos;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.palancawilson.geskitinfo.data.model.Equipamento;
import com.palancawilson.geskitinfo.data.model.ItemPedido;
import com.palancawilson.geskitinfo.data.model.PedidoEmprestimo;
import com.palancawilson.geskitinfo.data.repository.Repositorios;

/**
 * ViewModel do detalhe de um equipamento (MVVM).
 *
 * <p>Carrega o equipamento (e o item de pedido associado, se existir) e concentra o registo
 * de problemas.</p>
 */
public class ModeloVisaoDetalheEquipamento extends ViewModel {

    private final MutableLiveData<EstadoDetalheEquipamento> estadoUi = new MutableLiveData<>();

    private Equipamento equipamento;
    private PedidoEmprestimo pedido;
    private ItemPedido item;

    public LiveData<EstadoDetalheEquipamento> obterEstado() {
        return estadoUi;
    }

    /**
     * Carrega os dados do equipamento.
     *
     * @param codigoEquipamento código do equipamento
     * @param codigoPedido      código do pedido associado (pode ser nulo)
     * @param indiceItem        índice do item no pedido, ou negativo se não aplicável
     */
    public void carregar(String codigoEquipamento, String codigoPedido, int indiceItem) {
        equipamento = Repositorios.get().findEquipment(codigoEquipamento);
        if (equipamento == null) {
            estadoUi.setValue(new EstadoDetalheEquipamento(false, null, null, null, false, null, false));
            return;
        }

        pedido = Repositorios.get().findRequest(codigoPedido);
        item = null;
        if (pedido != null && indiceItem >= 0 && indiceItem < pedido.itens.size()) {
            item = pedido.itens.get(indiceItem);
        }

        publicar();
    }

    /**
     * Regista um problema no item de pedido associado (se existir).
     *
     * @return {@code true} se havia um item de pedido para atualizar.
     */
    public boolean registarProblema(String tipoProblema, String descricaoProblema) {
        if (item == null) return false;
        item.tipoProblema = tipoProblema;
        item.descricaoProblema = descricaoProblema;
        if (pedido != null) {
            Repositorios.get().updateRequest(pedido);
        }
        publicar();
        return true;
    }

    private void publicar() {
        String titulo = equipamento.codigo + " — " + equipamento.nome;
        String detalhes = "Designação: " + equipamento.nome
                + "\nTipo: " + equipamento.tipo
                + "\nCategoria: " + equipamento.categoria
                + "\nMarca: " + equipamento.marca
                + "\nNº de série: " + equipamento.numeroSerie
                + "\nQuantidade: " + equipamento.quantidade
                + "\nEstado: " + equipamento.estadoConservacao
                + "\nLocalização: " + equipamento.localizacao
                + "\nData de aquisição: " + equipamento.dataAquisicao
                + "\nFornecedor: " + equipamento.fornecedor
                + "\nObservações: " + (equipamento.observacoes.isEmpty() ? "—" : equipamento.observacoes);

        boolean temProblema = item != null && item.tipoProblema != null;
        String textoProblema = null;
        if (temProblema) {
            String descricao = item.descricaoProblema != null && !item.descricaoProblema.isEmpty()
                    ? " — " + item.descricaoProblema : "";
            textoProblema = "Problema relatado: " + item.tipoProblema + descricao;
        }

        estadoUi.setValue(new EstadoDetalheEquipamento(true, titulo, detalhes,
                equipamento.imagemUri, temProblema, textoProblema, item != null));
    }
}
