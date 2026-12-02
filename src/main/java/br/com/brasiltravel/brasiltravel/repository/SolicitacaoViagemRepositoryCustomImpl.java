package br.com.brasiltravel.brasiltravel.repository;

import br.com.brasiltravel.brasiltravel.model.SolicitacaoViagem;
import br.com.brasiltravel.brasiltravel.model.enums.StatusSolicitacao;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;

public class SolicitacaoViagemRepositoryCustomImpl implements SolicitacaoViagemRepositoryCustom {

    private final MongoTemplate mongoTemplate;

    public SolicitacaoViagemRepositoryCustomImpl(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public List<SolicitacaoViagem> filtrarAdmin(StatusSolicitacao status, Long idCliente) {
        Query consulta = new Query();
        List<Criteria> filtros = new ArrayList<>();
        if (status != null) {
            filtros.add(Criteria.where("statusSolicitacao").is(status));
        }
        if (idCliente != null) {
            filtros.add(Criteria.where("usuario.idUsuario").is(idCliente));
        }
        if (!filtros.isEmpty()) {
            consulta.addCriteria(new Criteria().andOperator(filtros.toArray(new Criteria[0])));
        }
        consulta.with(Sort.by(Sort.Direction.DESC, "dataCriacao"));
        return mongoTemplate.find(consulta, SolicitacaoViagem.class);
    }

    @Override
    public List<SolicitacaoViagem> buscarParaRelatorioPeriodoStatus(LocalDateTime inicio, LocalDateTime fim, StatusSolicitacao status) {
        Query consulta = new Query(new Criteria().andOperator(
                Criteria.where("dataCriacao").gte(inicio),
                Criteria.where("dataCriacao").lte(fim),
                Criteria.where("statusSolicitacao").is(status)
        )).with(Sort.by(Sort.Direction.ASC, "dataCriacao"));
        return mongoTemplate.find(consulta, SolicitacaoViagem.class);
    }

    @Override
    public long contarPorVoo(Long idVoo) {
        return mongoTemplate.count(
                new Query(Criteria.where("voosSolicitados.voo.idVoo").is(idVoo)),
                SolicitacaoViagem.class);
    }
}
