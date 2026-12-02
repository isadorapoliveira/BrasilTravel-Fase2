package br.com.brasiltravel.brasiltravel.repository;

import br.com.brasiltravel.brasiltravel.model.Voo;
import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface VooRepository extends MongoRepository<Voo, Long>, VooRepositoryCustom {
    List<Voo> findByAtivoTrueOrderByDataHoraPartidaAsc();
    Optional<Voo> findByIdVoo(Long idVoo);
    List<Voo> findByAtivoTrueAndVagasDisponiveisGreaterThanOrderByDataHoraPartidaAsc(Integer vagasDisponiveis);
    boolean existsByNumeroVooIgnoreCase(String numeroVoo);
    long countByAeroportoOrigem_IdAeroporto(Long idAeroporto);
    long countByAeroportoDestino_IdAeroporto(Long idAeroporto);
    long countByCompanhia_IdCompanhia(Long idCompanhia);
}
