package br.com.brasiltravel.brasiltravel.model;

import br.com.brasiltravel.brasiltravel.model.enums.ClasseVoo;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * Colecao "voos". Companhia e aeroportos (com sua cidade) sao EMBUTIDOS: uma unica leitura traz tudo
 * que as telas e relatorios precisam. As copias sao mantidas por SincronizacaoService.
 * "vagasDisponiveis" e decrementado de forma atomica ($inc) em SolicitacaoViagemService.
 * Tambem e embutido (como retrato historico) em solicitacoes_viagem.voosSolicitados.voo.
 */
@Document(collection = "voos")
public class Voo {

    @Id
    private Long idVoo;

    @NotNull
    private CompanhiaAerea companhia;

    @NotNull
    private Aeroporto aeroportoOrigem;

    @NotNull
    private Aeroporto aeroportoDestino;

    @NotBlank
    private String numeroVoo;

    @NotNull
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime dataHoraPartida;

    @NotNull
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime dataHoraChegada;

    @NotNull
    @DecimalMin("0.00")
    private BigDecimal precoBase;

    @NotNull
    @Min(1)
    private Integer capacidadeTotal;

    @NotNull
    @Min(0)
    private Integer vagasDisponiveis;

    private ClasseVoo classe = ClasseVoo.ECONOMICA;

    private Boolean ativo = true;

    public Voo() {
    }

    public Voo(CompanhiaAerea companhia, Aeroporto aeroportoOrigem, Aeroporto aeroportoDestino, String numeroVoo,
               LocalDateTime dataHoraPartida, LocalDateTime dataHoraChegada, BigDecimal precoBase,
               Integer capacidadeTotal, Integer vagasDisponiveis, ClasseVoo classe, Boolean ativo) {
        this.companhia = companhia;
        this.aeroportoOrigem = aeroportoOrigem;
        this.aeroportoDestino = aeroportoDestino;
        this.numeroVoo = numeroVoo;
        this.dataHoraPartida = dataHoraPartida;
        this.dataHoraChegada = dataHoraChegada;
        this.precoBase = precoBase;
        this.capacidadeTotal = capacidadeTotal;
        this.vagasDisponiveis = vagasDisponiveis;
        this.classe = classe;
        this.ativo = ativo;
    }

    public Long getIdVoo() {
        return idVoo;
    }

    public void setIdVoo(Long idVoo) {
        this.idVoo = idVoo;
    }

    public CompanhiaAerea getCompanhia() {
        return companhia;
    }

    public void setCompanhia(CompanhiaAerea companhia) {
        this.companhia = companhia;
    }

    public Aeroporto getAeroportoOrigem() {
        return aeroportoOrigem;
    }

    public void setAeroportoOrigem(Aeroporto aeroportoOrigem) {
        this.aeroportoOrigem = aeroportoOrigem;
    }

    public Aeroporto getAeroportoDestino() {
        return aeroportoDestino;
    }

    public void setAeroportoDestino(Aeroporto aeroportoDestino) {
        this.aeroportoDestino = aeroportoDestino;
    }

    public String getNumeroVoo() {
        return numeroVoo;
    }

    public void setNumeroVoo(String numeroVoo) {
        this.numeroVoo = numeroVoo;
    }

    public LocalDateTime getDataHoraPartida() {
        return dataHoraPartida;
    }

    public void setDataHoraPartida(LocalDateTime dataHoraPartida) {
        this.dataHoraPartida = dataHoraPartida;
    }

    public LocalDateTime getDataHoraChegada() {
        return dataHoraChegada;
    }

    public void setDataHoraChegada(LocalDateTime dataHoraChegada) {
        this.dataHoraChegada = dataHoraChegada;
    }

    public BigDecimal getPrecoBase() {
        return precoBase;
    }

    public void setPrecoBase(BigDecimal precoBase) {
        this.precoBase = precoBase;
    }

    public Integer getCapacidadeTotal() {
        return capacidadeTotal;
    }

    public void setCapacidadeTotal(Integer capacidadeTotal) {
        this.capacidadeTotal = capacidadeTotal;
    }

    public Integer getVagasDisponiveis() {
        return vagasDisponiveis;
    }

    public void setVagasDisponiveis(Integer vagasDisponiveis) {
        this.vagasDisponiveis = vagasDisponiveis;
    }

    public ClasseVoo getClasse() {
        return classe;
    }

    public void setClasse(ClasseVoo classe) {
        this.classe = classe;
    }

    public Boolean getAtivo() {
        return ativo;
    }

    public void setAtivo(Boolean ativo) {
        this.ativo = ativo;
    }
}
