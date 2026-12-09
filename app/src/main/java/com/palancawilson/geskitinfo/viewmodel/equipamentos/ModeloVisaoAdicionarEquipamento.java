package com.palancawilson.geskitinfo.viewmodel.equipamentos;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.palancawilson.geskitinfo.data.model.Equipamento;
import com.palancawilson.geskitinfo.data.model.Utilizador;
import com.palancawilson.geskitinfo.data.repository.Repositorios;

/**
 * ViewModel do ecrã de adição de equipamento (MVVM).
 */
public class ModeloVisaoAdicionarEquipamento extends ViewModel {

    private final MutableLiveData<EstadoAdicionarEquipamento> estadoUi = new MutableLiveData<>();

    private String codigoSugerido;

    public LiveData<EstadoAdicionarEquipamento> obterEstado() {
        return estadoUi;
    }

    /** Gera o próximo código e publica o estado inicial do formulário. */
    public void carregar() {
        codigoSugerido = Repositorios.get().nextEquipmentCode();
        estadoUi.setValue(new EstadoAdicionarEquipamento(codigoSugerido, false, null, null));
    }

    /**
     * Valida e regista um novo equipamento.
     *
     * @return {@code true} se o equipamento foi criado com sucesso.
     */
    public boolean guardar(String nome, String tipo, String categoria, String marca,
                           String numeroSerie, String estadoConservacao, String observacoes,
                           String localizacao, String dataAquisicao, String fornecedor,
                           String imagemUri, int quantidade) {
        if (nome == null || nome.trim().isEmpty()) {
            estadoUi.setValue(new EstadoAdicionarEquipamento(codigoSugerido, false,
                    "O nome do equipamento é obrigatório.", null));
            return false;
        }
        if (quantidade < 1) {
            estadoUi.setValue(new EstadoAdicionarEquipamento(codigoSugerido, false,
                    "A quantidade deve ser pelo menos 1.", null));
            return false;
        }

        String codigo = codigoSugerido != null
                ? codigoSugerido : Repositorios.get().nextEquipmentCode();
        Equipamento equipamento = new Equipamento(
                codigo,
                nome.trim(),
                valorOuPadrao(tipo, "Equipamento"),
                valorOuPadrao(categoria, "—"),
                valorOuPadrao(marca, "—"),
                valorOuPadrao(numeroSerie, "—"),
                valorOuPadrao(estadoConservacao, "Bom"),
                valorOuPadrao(observacoes, "Sem observações"),
                valorOuPadrao(localizacao, "—"),
                valorOuPadrao(dataAquisicao, "—"),
                valorOuPadrao(fornecedor, "—"),
                imagemUri,
                quantidade);

        Repositorios.get().addEquipment(equipamento);
        Repositorios.get().addNotification("Equipamento '" + equipamento.nome
                + "' adicionado por " + obterNomeUtilizadorAtual() + ".");
        estadoUi.setValue(new EstadoAdicionarEquipamento(codigo, true, null, codigo));
        return true;
    }

    private String obterNomeUtilizadorAtual() {
        Utilizador utilizador = Repositorios.get().getCurrentUser();
        return utilizador != null ? utilizador.nome : "DTI";
    }

    private String valorOuPadrao(String valor, String padrao) {
        return valor == null || valor.trim().isEmpty() ? padrao : valor.trim();
    }
}
