package br.com.brasiltravel.brasiltravel.model;

import jakarta.validation.constraints.NotBlank;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Colecao "companhias_aereas". O indice unico de codigoIata e criado em config/IndiceConfig
 * e no script scripts/mongodb/criar-banco.js (nao por anotacao, pois o documento e embutido em voos).
 */
@Document(collection = "companhias_aereas")
public class CompanhiaAerea {

    @Id
    private Long idCompanhia;

    @NotBlank
    private String nome;

    @NotBlank
    private String codigoIata;

    private String site;

    private String telefone;

    private Boolean ativo = true;

    public CompanhiaAerea() {
    }

    public CompanhiaAerea(String nome, String codigoIata, String site, String telefone, Boolean ativo) {
        this.nome = nome;
        this.codigoIata = codigoIata;
        this.site = site;
        this.telefone = telefone;
        this.ativo = ativo;
    }

    public Long getIdCompanhia() {
        return idCompanhia;
    }

    public void setIdCompanhia(Long idCompanhia) {
        this.idCompanhia = idCompanhia;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCodigoIata() {
        return codigoIata;
    }

    public void setCodigoIata(String codigoIata) {
        this.codigoIata = codigoIata;
    }

    public String getSite() {
        return site;
    }

    public void setSite(String site) {
        this.site = site;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public Boolean getAtivo() {
        return ativo;
    }

    public void setAtivo(Boolean ativo) {
        this.ativo = ativo;
    }
}
