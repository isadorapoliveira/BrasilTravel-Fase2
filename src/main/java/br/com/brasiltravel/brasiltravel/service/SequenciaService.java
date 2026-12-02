package br.com.brasiltravel.brasiltravel.service;

import br.com.brasiltravel.brasiltravel.model.Contador;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

/**
 * Gera identificadores numericos sequenciais por colecao. O incremento usa findAndModify com $inc
 * (operacao atomica no servidor), entao e seguro mesmo com varias requisicoes simultaneas.
 */
@Service
public class SequenciaService {

    private final MongoOperations mongo;

    public SequenciaService(MongoOperations mongo) {
        this.mongo = mongo;
    }

    public long proximo(String nomeColecao) {
        Contador contador = mongo.findAndModify(
                new Query(Criteria.where("_id").is(nomeColecao)),
                new Update().inc("seq", 1),
                FindAndModifyOptions.options().returnNew(true).upsert(true),
                Contador.class);
        if (contador == null) {
            throw new IllegalStateException("Nao foi possivel gerar o proximo identificador de " + nomeColecao + ".");
        }
        return contador.getSeq();
    }

    /** Zera os contadores informados (usado ao recriar os dados de demonstracao). */
    public void reiniciar(String... nomesColecoes) {
        for (String nome : nomesColecoes) {
            mongo.remove(new Query(Criteria.where("_id").is(nome)), Contador.class);
        }
    }
}
