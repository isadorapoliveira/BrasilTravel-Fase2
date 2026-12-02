package br.com.brasiltravel.brasiltravel.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Colecao "contadores": gera os identificadores numericos sequenciais (equivalente ao
 * IDENTITY/SERIAL do PostgreSQL). Um documento por colecao: { _id: "voos", seq: 1950 }.
 * O incremento e atomico ($inc com findAndModify), ver SequenciaService.
 */
@Document(collection = "contadores")
public class Contador {

    @Id
    private String id;

    private long seq;

    public Contador() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public long getSeq() {
        return seq;
    }

    public void setSeq(long seq) {
        this.seq = seq;
    }
}
