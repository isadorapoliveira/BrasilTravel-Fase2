package br.com.brasiltravel.brasiltravel.repository;

import br.com.brasiltravel.brasiltravel.model.Usuario;
import br.com.brasiltravel.brasiltravel.model.enums.TipoUsuario;
import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface UsuarioRepository extends MongoRepository<Usuario, Long> {
    Optional<Usuario> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByCpf(String cpf);
    boolean existsByEmailIgnoreCaseAndIdUsuarioNot(String email, Long idUsuario);
    boolean existsByCpfAndIdUsuarioNot(String cpf, Long idUsuario);
    List<Usuario> findByTipoUsuarioOrderByNomeAsc(TipoUsuario tipoUsuario);
}
