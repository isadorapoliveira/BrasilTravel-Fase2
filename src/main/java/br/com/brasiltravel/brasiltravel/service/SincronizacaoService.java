package br.com.brasiltravel.brasiltravel.service;

import br.com.brasiltravel.brasiltravel.model.Aeroporto;
import br.com.brasiltravel.brasiltravel.model.CompanhiaAerea;
import br.com.brasiltravel.brasiltravel.model.Destino;
import br.com.brasiltravel.brasiltravel.model.SolicitacaoViagem;
import br.com.brasiltravel.brasiltravel.model.Usuario;
import br.com.brasiltravel.brasiltravel.model.Voo;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

/**
 * Mantem consistentes as copias embutidas (denormalizacao). No modelo relacional isso era feito
 * pela chave estrangeira + JOIN; aqui, quando o documento "dono" e alterado, as copias que
 * representam DADOS CORRENTES sao atualizadas com updateMulti.
 *
 * Retratos HISTORICOS nao sao atualizados de proposito: o voo e o destino dentro de uma solicitacao
 * ja criada continuam mostrando o que foi contratado (padrao "snapshot").
 */
@Service
public class SincronizacaoService {

    private final MongoTemplate mongo;

    public SincronizacaoService(MongoTemplate mongo) {
        this.mongo = mongo;
    }

    /** destino alterado -> aeroportos.destino e voos.aeroportoOrigem/aeroportoDestino.destino */
    public void propagarDestino(Destino destino) {
        Long id = destino.getIdDestino();
        mongo.updateMulti(
                new Query(Criteria.where("destino.idDestino").is(id)),
                new Update().set("destino", destino),
                Aeroporto.class);
        mongo.updateMulti(
                new Query(Criteria.where("aeroportoOrigem.destino.idDestino").is(id)),
                new Update().set("aeroportoOrigem.destino", destino),
                Voo.class);
        mongo.updateMulti(
                new Query(Criteria.where("aeroportoDestino.destino.idDestino").is(id)),
                new Update().set("aeroportoDestino.destino", destino),
                Voo.class);
    }

    /** aeroporto alterado -> voos.aeroportoOrigem e voos.aeroportoDestino */
    public void propagarAeroporto(Aeroporto aeroporto) {
        Long id = aeroporto.getIdAeroporto();
        mongo.updateMulti(
                new Query(Criteria.where("aeroportoOrigem.idAeroporto").is(id)),
                new Update().set("aeroportoOrigem", aeroporto),
                Voo.class);
        mongo.updateMulti(
                new Query(Criteria.where("aeroportoDestino.idAeroporto").is(id)),
                new Update().set("aeroportoDestino", aeroporto),
                Voo.class);
    }

    /** companhia alterada -> voos.companhia */
    public void propagarCompanhia(CompanhiaAerea companhia) {
        mongo.updateMulti(
                new Query(Criteria.where("companhia.idCompanhia").is(companhia.getIdCompanhia())),
                new Update().set("companhia", companhia),
                Voo.class);
    }

    /** cliente alterou nome/e-mail -> solicitacoes_viagem.usuario (resumo exibido nas listas) */
    public void propagarUsuario(Usuario usuario) {
        mongo.updateMulti(
                new Query(Criteria.where("usuario.idUsuario").is(usuario.getIdUsuario())),
                new Update().set("usuario.nome", usuario.getNome()).set("usuario.email", usuario.getEmail()),
                SolicitacaoViagem.class);
    }
}
