package br.com.brasiltravel.brasiltravel.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Colecao "destinos". Documento independente; e copiado (embutido) em aeroportos, voos e solicitacoes.
 */
@Document(collection = "destinos")
public class Destino {

    @Id
    private Long idDestino;

    @NotBlank
    private String cidade;

    @NotBlank
    @Size(min = 2, max = 2, message = "Informe a sigla do estado com 2 letras.")
    private String estado;

    private String descricao;

    private Boolean ativo = true;

    public Destino() {
    }

    public Destino(String cidade, String estado, String descricao, Boolean ativo) {
        this.cidade = cidade;
        this.estado = estado;
        this.descricao = descricao;
        this.ativo = ativo;
    }

    public Long getIdDestino() {
        return idDestino;
    }

    public void setIdDestino(Long idDestino) {
        this.idDestino = idDestino;
    }

    public String getCidade() {
        return cidade;
    }

    public void setCidade(String cidade) {
        this.cidade = cidade;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public Boolean getAtivo() {
        return ativo;
    }

    public void setAtivo(Boolean ativo) {
        this.ativo = ativo;
    }

    public String getNomeCompleto() {
        return cidade + " - " + estado;
    }
}
