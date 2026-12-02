package br.com.brasiltravel.brasiltravel.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.Index;
import org.springframework.stereotype.Component;

/**
 * Garante, de forma idempotente, os mesmos indices criados por scripts/mongodb/criar-banco.js
 * (mesmos nomes e opcoes). Os indices unicos substituem as constraints UNIQUE do PostgreSQL.
 * Os campos "x._id" sao os identificadores dos documentos embutidos.
 */
@Component
@Order(1)
public class IndiceConfig implements CommandLineRunner {

    private final MongoTemplate mongo;

    public IndiceConfig(MongoTemplate mongo) {
        this.mongo = mongo;
    }

    @Override
    public void run(String... args) {
        unico("usuarios", "uk_usuarios_email", "email");
        unico("usuarios", "uk_usuarios_cpf", "cpf");
        unico("companhias_aereas", "uk_companhias_codigo_iata", "codigoIata");
        unico("aeroportos", "uk_aeroportos_codigo_iata", "codigoIata");

        indice("aeroportos", "ix_aeroportos_destino", "destino._id");
        indice("destinos", "ix_destinos_cidade_estado", "cidade", "estado");
        indice("voos", "ix_voos_numero", "numeroVoo");
        indice("voos", "ix_voos_partida", "dataHoraPartida");
        indice("voos", "ix_voos_origem_partida", "aeroportoOrigem._id", "dataHoraPartida");
        indice("voos", "ix_voos_destino_partida", "aeroportoDestino._id", "dataHoraPartida");
        indice("voos", "ix_voos_companhia", "companhia._id");
        indice("solicitacoes_viagem", "ix_sol_usuario_data", "usuario.idUsuario", "dataCriacao");
        indice("solicitacoes_viagem", "ix_sol_status_data", "statusSolicitacao", "dataCriacao");
        indice("solicitacoes_viagem", "ix_sol_voo", "voosSolicitados.voo._id");
        indice("solicitacoes_viagem", "ix_sol_destino", "destinoPrincipal._id");
    }

    private void unico(String colecao, String nome, String campo) {
        criar(colecao, new Index().named(nome).on(campo, Direction.ASC).unique());
    }

    private void indice(String colecao, String nome, String... campos) {
        Index index = new Index().named(nome);
        for (String campo : campos) {
            index = index.on(campo, Direction.ASC);
        }
        criar(colecao, index);
    }

    private void criar(String colecao, Index index) {
        mongo.indexOps(colecao).ensureIndex(index);
    }
}
