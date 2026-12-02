package br.com.brasiltravel.brasiltravel.repository;

import br.com.brasiltravel.brasiltravel.model.Voo;
import java.time.LocalDateTime;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/** Consultas de voos que dependem de filtros opcionais (montadas com MongoTemplate/Criteria). */
public interface VooRepositoryCustom {
    Page<Voo> buscarVoosFuturosFiltrados(LocalDateTime inicio, Long idOrigem, Long idDestino, Pageable pageable);
}
