package com.palancawilson.geskitinfo.viewmodel.equipamentos;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.palancawilson.geskitinfo.data.model.Equipamento;
import com.palancawilson.geskitinfo.data.model.Utilizador;
import com.palancawilson.geskitinfo.data.repository.Repositorios;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * ViewModel do ecrã de adição de equipamento (MVVM).
 */
public class ModeloVisaoAdicionarEquipamento extends ViewModel {

    private final MutableLiveData<EstadoAdicionarEquipamento> estadoUi = new MutableLiveData<>();
    private String codigoSugerido;

    public LiveData<EstadoAdicionarEquipamento> obterEstado() {
        return estadoUi;
    }

    public void carregar() {
        codigoSugerido = Repositorios.get().nextEquipmentCode();
        estadoUi.setValue(new EstadoAdicionarEquipamento(codigoSugerido, false, null, null));
    }

    public boolean guardar(String nome, String tipo, String categoria, String marca,
                           String numeroSerie, String estadoConservacao, String observacoes,
                           String localizacao, String dataAquisicao, String fornecedor,
                           String imagemUri, int quantidade) {
        String nomeLimpo = texto(nome);
        if (nomeLimpo.length() < 2 || nomeLimpo.length() > 120) {
            estadoUi.setValue(new EstadoAdicionarEquipamento(codigoSugerido, false,
                    "Nome do equipamento deve ter entre 2 e 120 caracteres.", null));
            return false;
        }
        if (quantidade < 1 || quantidade > 9999) {
            estadoUi.setValue(new EstadoAdicionarEquipamento(codigoSugerido, false,
                    "Quantidade deve ser entre 1 e 9999.", null));
            return false;
        }
        String data = texto(dataAquisicao);
        if (!data.isEmpty()) {
            try { LocalDate.parse(data); }
            catch (DateTimeParseException e) {
                estadoUi.setValue(new EstadoAdicionarEquipamento(codigoSugerido, false,
                        "Data de aquisição deve estar no formato AAAA-MM-DD.", null));
                return false;
            }
        }
        String codigo = codigoSugerido != null ? codigoSugerido : Repositorios.get().nextEquipmentCode();
        Equipamento equipamento = new Equipamento(
                codigo,
                nomeLimpo,
                valorOuPadrao(tipo, "Equipamento", 60),
                valorOuPadrao(categoria, "-", 60),
                valorOuPadrao(marca, "-", 80),
                valorOuPadrao(numeroSerie, "-", 80),
                valorOuPadrao(estadoConservacao, "Bom", 40),
                valorOuPadrao(observacoes, "Sem observações", 500),
                valorOuPadrao(localizacao, "-", 120),
                data.isEmpty() ? "-" : data,
                valorOuPadrao(fornecedor, "-", 120),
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

    private String valorOuPadrao(String valor, String padrao, int max) {
        String v = texto(valor);
        if (v.isEmpty()) return padrao;
        return v.length() > max ? v.substring(0, max) : v;
    }

    private String texto(String valor) { return valor == null ? "" : valor.trim(); }
}