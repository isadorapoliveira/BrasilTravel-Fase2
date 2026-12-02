package br.com.brasiltravel.brasiltravel.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Colecao "aeroportos". O destino (cidade) e EMBUTIDO no documento, evitando um segundo acesso
 * ao banco para exibir "GRU - Sao Paulo - SP". A copia e atualizada por SincronizacaoService.
 */
@Document(collection = "aeroportos")
public class Aeroporto {

    @Id
    private Long idAeroporto;

    @NotNull
    private Destino destino;

    @NotBlank
    private String codigoIata;

    @NotBlank
    private String nome;

    private String endereco;

    private Boolean ativo = true;

    public Aeroporto() {
    }

    public Aeroporto(Destino destino, String codigoIata, String nome, String endereco, Boolean ativo) {
        this.destino = destino;
        this.codigoIata = codigoIata;
        this.nome = nome;
        this.endereco = endereco;
        this.ativo = ativo;
    }

    public Long getIdAeroporto() {
        return idAeroporto;
    }

    public void setIdAeroporto(Long idAeroporto) {
        this.idAeroporto = idAeroporto;
    }

    public Destino getDestino() {
        return destino;
    }

    public void setDestino(Destino destino) {
        this.destino = destino;
    }

    public String getCodigoIata() {
        return codigoIata;
    }

    public void setCodigoIata(String codigoIata) {
        this.codigoIata = codigoIata;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getEndereco() {
        return endereco;
    }

    public void setEndereco(String endereco) {
        this.endereco = endereco;
    }

    public Boolean getAtivo() {
        return ativo;
    }

    public void setAtivo(Boolean ativo) {
        this.ativo = ativo;
    }

    public String getDescricaoCompleta() {
        return codigoIata + " - " + nome;
    }
}
