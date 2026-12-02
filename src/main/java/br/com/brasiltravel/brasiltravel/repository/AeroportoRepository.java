package br.com.brasiltravel.brasiltravel.repository;

import br.com.brasiltravel.brasiltravel.model.Aeroporto;
import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface AeroportoRepository extends MongoRepository<Aeroporto, Long> {
    List<Aeroporto> findAllByOrderByCodigoIataAsc();
    List<Aeroporto> findByAtivoTrueOrderByCodigoIataAsc();
    Optional<Aeroporto> findByIdAeroporto(Long idAeroporto);
    boolean existsByCodigoIataIgnoreCase(String codigoIata);
    long countByDestino_IdDestino(Long idDestino);
}
