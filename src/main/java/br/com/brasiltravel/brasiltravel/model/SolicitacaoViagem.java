package br.com.brasiltravel.brasiltravel.model;

import br.com.brasiltravel.brasiltravel.model.enums.StatusSolicitacao;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Colecao "solicitacoes_viagem". E o agregado principal do dominio: os voos solicitados ficam
 * EMBUTIDOS no proprio documento (relacao 1:N forte, sempre lida em conjunto), assim como um
 * resumo do cliente e o destino principal. Uma solicitacao e lida/gravada com uma unica operacao.
 */
@Document(collection = "solicitacoes_viagem")
public class SolicitacaoViagem {

    @Id
    private Long idSolicitacao;

    @NotNull
    private UsuarioResumo usuario;

    @NotNull
    private Destino destinoPrincipal;

    private LocalDateTime dataCriacao;

    @NotNull
    private LocalDate dataIda;

    private LocalDate dataVolta;

    private StatusSolicitacao statusSolicitacao = StatusSolicitacao.AGUARDANDO_ATENDIMENTO;

    private BigDecimal valorTotal = BigDecimal.ZERO;

    private String observacoes;

    private List<SolicitacaoVoo> voosSolicitados = new ArrayList<>();

    public SolicitacaoViagem() {
    }

    public SolicitacaoViagem(UsuarioResumo usuario, Destino destinoPrincipal, LocalDate dataIda, LocalDate dataVolta,
                             StatusSolicitacao statusSolicitacao, BigDecimal valorTotal, String observacoes) {
        this.usuario = usuario;
        this.destinoPrincipal = destinoPrincipal;
        this.dataIda = dataIda;
        this.dataVolta = dataVolta;
        this.statusSolicitacao = statusSolicitacao;
        this.valorTotal = valorTotal;
        this.observacoes = observacoes;
    }

    /** Valores padrao aplicados antes de gravar (chamado por config/EntidadeCallback). */
    public void prePersist() {
        if (dataCriacao == null) {
            dataCriacao = LocalDateTime.now();
        }
        if (statusSolicitacao == null) {
            statusSolicitacao = StatusSolicitacao.AGUARDANDO_ATENDIMENTO;
        }
        if (valorTotal == null) {
            valorTotal = BigDecimal.ZERO;
        }
    }

    public void adicionarVoo(SolicitacaoVoo solicitacaoVoo) {
        voosSolicitados.add(solicitacaoVoo);
    }

    public Long getIdSolicitacao() {
        return idSolicitacao;
    }

    public void setIdSolicitacao(Long idSolicitacao) {
        this.idSolicitacao = idSolicitacao;
    }

    public UsuarioResumo getUsuario() {
        return usuario;
    }

    public void setUsuario(UsuarioResumo usuario) {
        this.usuario = usuario;
    }

    public Destino getDestinoPrincipal() {
        return destinoPrincipal;
    }

    public void setDestinoPrincipal(Destino destinoPrincipal) {
        this.destinoPrincipal = destinoPrincipal;
    }

    public LocalDateTime getDataCriacao() {
        return dataCriacao;
    }

    public void setDataCriacao(LocalDateTime dataCriacao) {
        this.dataCriacao = dataCriacao;
    }

    public LocalDate getDataIda() {
        return dataIda;
    }

    public void setDataIda(LocalDate dataIda) {
        this.dataIda = dataIda;
    }

    public LocalDate getDataVolta() {
        return dataVolta;
    }

    public void setDataVolta(LocalDate dataVolta) {
        this.dataVolta = dataVolta;
    }

    public StatusSolicitacao getStatusSolicitacao() {
        return statusSolicitacao;
    }

    public void setStatusSolicitacao(StatusSolicitacao statusSolicitacao) {
        this.statusSolicitacao = statusSolicitacao;
    }

    public BigDecimal getValorTotal() {
        return valorTotal;
    }

    public void setValorTotal(BigDecimal valorTotal) {
        this.valorTotal = valorTotal;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
    }

    public List<SolicitacaoVoo> getVoosSolicitados() {
        return voosSolicitados;
    }

    public void setVoosSolicitados(List<SolicitacaoVoo> voosSolicitados) {
        this.voosSolicitados = voosSolicitados;
    }
}
