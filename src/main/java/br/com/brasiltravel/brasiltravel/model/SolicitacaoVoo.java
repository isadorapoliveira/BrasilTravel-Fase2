package br.com.brasiltravel.brasiltravel.model;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * Subdocumento EMBUTIDO em SolicitacaoViagem.voosSolicitados (a antiga tabela associativa
 * "solicitacao_voo" deixou de existir como colecao). Guarda um retrato do voo no momento da
 * reserva e os precos contratados, preservando o historico mesmo que o voo seja alterado depois.
 */
public class SolicitacaoVoo {

    @NotNull
    private Voo voo;

    @NotNull
    @Min(1)
    private Integer qtdPassageiros;

    @NotNull
    private Integer ordemVoo;

    @NotNull
    @DecimalMin("0.00")
    private BigDecimal precoUnitario;

    @NotNull
    @DecimalMin("0.00")
    private BigDecimal precoTotal;

    public SolicitacaoVoo() {
    }

    public SolicitacaoVoo(Voo voo, Integer qtdPassageiros, Integer ordemVoo,
                          BigDecimal precoUnitario, BigDecimal precoTotal) {
        this.voo = voo;
        this.qtdPassageiros = qtdPassageiros;
        this.ordemVoo = ordemVoo;
        this.precoUnitario = precoUnitario;
        this.precoTotal = precoTotal;
    }

    public Voo getVoo() {
        return voo;
    }

    public void setVoo(Voo voo) {
        this.voo = voo;
    }

    public Integer getQtdPassageiros() {
        return qtdPassageiros;
    }

    public void setQtdPassageiros(Integer qtdPassageiros) {
        this.qtdPassageiros = qtdPassageiros;
    }

    public Integer getOrdemVoo() {
        return ordemVoo;
    }

    public void setOrdemVoo(Integer ordemVoo) {
        this.ordemVoo = ordemVoo;
    }

    public BigDecimal getPrecoUnitario() {
        return precoUnitario;
    }

    public void setPrecoUnitario(BigDecimal precoUnitario) {
        this.precoUnitario = precoUnitario;
    }

    public BigDecimal getPrecoTotal() {
        return precoTotal;
    }

    public void setPrecoTotal(BigDecimal precoTotal) {
        this.precoTotal = precoTotal;
    }
}
