package br.edu.ifsp.locacaolivros.Dal;

import br.edu.ifsp.locacaolivros.Model.Exemplar;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DaoExemplar extends JpaRepository<Exemplar, Long> {

    List<Exemplar> findByLivroId(Long livroId);

    Optional<Exemplar> findFirstByLivroIdAndStatus(Long livroId, Exemplar.Status status);

    long countByLivroId(Long livroId);

    long countByLivroIdAndStatus(Long livroId, Exemplar.Status status);

    long countByStatus(Exemplar.Status status);
}
