package br.edu.ifsp.locacaolivros.Dal;

import br.edu.ifsp.locacaolivros.Model.Reserva;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DaoReserva extends JpaRepository<Reserva, Long> {

    /** A fila de um livro, do mais antigo para o mais novo. */
    List<Reserva> findByLivroIdAndStatusOrderByDataSolicitacaoAsc(Long livroId, Reserva.Status status);

    Optional<Reserva> findFirstByLivroIdAndStatusOrderByDataSolicitacaoAsc(Long livroId, Reserva.Status status);

    boolean existsByLivroIdAndStatus(Long livroId, Reserva.Status status);

    boolean existsByUsuarioIdAndLivroIdAndStatusIn(Long usuarioId, Long livroId, List<Reserva.Status> status);

    Optional<Reserva> findFirstByUsuarioIdAndLivroIdAndStatus(Long usuarioId, Long livroId, Reserva.Status status);

    List<Reserva> findByUsuarioIdOrderByDataSolicitacaoDesc(Long usuarioId);
}
