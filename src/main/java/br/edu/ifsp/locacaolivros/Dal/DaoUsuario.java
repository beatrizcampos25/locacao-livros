package br.edu.ifsp.locacaolivros.Dal;

import br.edu.ifsp.locacaolivros.Model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/** O Spring Data cria a implementacao sozinho a partir do NOME dos metodos. */
public interface DaoUsuario extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmail(String email);

    boolean existsByEmail(String email);
}
