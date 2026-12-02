package br.com.brasiltravel.brasiltravel.repository;

import br.com.brasiltravel.brasiltravel.model.Destino;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface DestinoRepository extends MongoRepository<Destino, Long> {
    List<Destino> findByAtivoTrueOrderByCidadeAsc();
    List<Destino> findAllByOrderByCidadeAscEstadoAsc();
}
