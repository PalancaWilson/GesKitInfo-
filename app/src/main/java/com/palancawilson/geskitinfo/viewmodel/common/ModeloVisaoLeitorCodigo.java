package com.palancawilson.geskitinfo.viewmodel.common;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.palancawilson.geskitinfo.data.model.Equipamento;
import com.palancawilson.geskitinfo.data.model.PedidoEmprestimo;
import com.palancawilson.geskitinfo.data.repository.Repositorios;

import java.util.ArrayList;
import java.util.List;

/**
 * ViewModel do ecrã de leitura/inserção de códigos (MVVM).
 *
 * <p>Constrói as sugestões a apresentar consoante o tipo de código pretendido.</p>
 */
public class ModeloVisaoLeitorCodigo extends ViewModel {

    private static final String TIPO_PEDIDO = "REQUEST";
    private static final String TIPO_EQUIPAMENTO = "EQUIPMENT";
    private static final String TIPO_REPASSE = "FORWARD";
    private static final String TIPO_QUALQUER = "ANY";

    private final MutableLiveData<EstadoLeitorCodigo> estadoUi = new MutableLiveData<>();

    public LiveData<EstadoLeitorCodigo> obterEstado() {
        return estadoUi;
    }

    /** Constrói a lista de sugestões para o tipo indicado. */
    public void carregar(String tipo) {
        String tipoEfetivo = tipo != null ? tipo : TIPO_QUALQUER;
        List<SugestaoCodigo> sugestoes = new ArrayList<>();

        if (tipoEfetivo.equals(TIPO_PEDIDO) || tipoEfetivo.equals(TIPO_QUALQUER)) {
            for (PedidoEmprestimo pedido : Repositorios.get().getRequests()) {
                sugestoes.add(new SugestaoCodigo(pedido.codigo,
                        pedido.codigo + " • " + pedido.nomeRequerente + " • " + pedido.estado));
            }
        }
        if (tipoEfetivo.equals(TIPO_EQUIPAMENTO) || tipoEfetivo.equals(TIPO_QUALQUER)) {
            for (Equipamento equipamento : Repositorios.get().getEquipment()) {
                sugestoes.add(new SugestaoCodigo(equipamento.codigo,
                        equipamento.codigo + " • " + equipamento.nome));
            }
        }
        if (tipoEfetivo.equals(TIPO_REPASSE) || tipoEfetivo.equals(TIPO_QUALQUER)) {
            for (PedidoEmprestimo pedido : Repositorios.get().getRequests()) {
                if (pedido.codigoRepasse != null
                        && pedido.estado == PedidoEmprestimo.Estado.REPASSADO) {
                    sugestoes.add(new SugestaoCodigo(pedido.codigoRepasse,
                            pedido.codigoRepasse + " • repasse de " + pedido.nomeRequerente));
                }
            }
        }

        estadoUi.setValue(new EstadoLeitorCodigo(sugestoes));
    }
}
