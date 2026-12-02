package br.com.brasiltravel.brasiltravel.repository;

import br.com.brasiltravel.brasiltravel.model.Voo;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;

public class VooRepositoryCustomImpl implements VooRepositoryCustom {

    private final MongoTemplate mongoTemplate;

    public VooRepositoryCustomImpl(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public Page<Voo> buscarVoosFuturosFiltrados(LocalDateTime inicio, Long idOrigem, Long idDestino, Pageable pageable) {
        List<Criteria> filtros = new ArrayList<>();
        filtros.add(Criteria.where("dataHoraPartida").gte(inicio));
        if (idOrigem != null) {
            filtros.add(Criteria.where("aeroportoOrigem.idAeroporto").is(idOrigem));
        }
        if (idDestino != null) {
            filtros.add(Criteria.where("aeroportoDestino.idAeroporto").is(idDestino));
        }
        Criteria criterio = new Criteria().andOperator(filtros.toArray(new Criteria[0]));

        long total = mongoTemplate.count(new Query(criterio), Voo.class);

        Query consulta = new Query(criterio)
                .with(Sort.by(Sort.Direction.ASC, "dataHoraPartida"))
                .skip(pageable.getOffset())
                .limit(pageable.getPageSize());
        List<Voo> conteudo = mongoTemplate.find(consulta, Voo.class);

        return new PageImpl<>(conteudo, pageable, total);
    }
}
