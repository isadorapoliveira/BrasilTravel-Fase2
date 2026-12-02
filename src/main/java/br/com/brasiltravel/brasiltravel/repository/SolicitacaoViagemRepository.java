package br.com.brasiltravel.brasiltravel.repository;

import br.com.brasiltravel.brasiltravel.model.SolicitacaoViagem;
import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface SolicitacaoViagemRepository extends MongoRepository<SolicitacaoViagem, Long>, SolicitacaoViagemRepositoryCustom {
    List<SolicitacaoViagem> findByUsuario_IdUsuarioOrderByDataCriacaoDesc(Long idUsuario);
    Optional<SolicitacaoViagem> findByIdSolicitacao(Long idSolicitacao);
    long countByDestinoPrincipal_IdDestino(Long idDestino);
}
