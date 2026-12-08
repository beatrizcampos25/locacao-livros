package br.edu.ifsp.locacaolivros.BLL;

import br.edu.ifsp.locacaolivros.dto.ReservaResponse;
import br.edu.ifsp.locacaolivros.Model.Exemplar;
import br.edu.ifsp.locacaolivros.Model.Livro;
import br.edu.ifsp.locacaolivros.Model.Notificacao;
import br.edu.ifsp.locacaolivros.Model.Reserva;
import br.edu.ifsp.locacaolivros.Model.Usuario;
import br.edu.ifsp.locacaolivros.exception.NaoEncontradoException;
import br.edu.ifsp.locacaolivros.exception.RegraNegocioException;
import br.edu.ifsp.locacaolivros.Dal.DaoExemplar;
import br.edu.ifsp.locacaolivros.Dal.DaoReserva;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** RF08 - fila de espera para livros com todos os exemplares emprestados. */
@Service
public class CadReserva {

    private final DaoReserva daoReserva;
    private final DaoExemplar daoExemplar;
    private final CadLivro cadLivro;
    private final CadNotificacao cadNotificacao;

    public CadReserva(DaoReserva daoReserva, DaoExemplar daoExemplar,
                          CadLivro cadLivro, CadNotificacao cadNotificacao) {
        this.daoReserva = daoReserva;
        this.daoExemplar = daoExemplar;
        this.cadLivro = cadLivro;
        this.cadNotificacao = cadNotificacao;
    }

    @Transactional
    public ReservaResponse reservar(Usuario usuario, Long livroId) {
        Livro livro = cadLivro.buscarEntidade(livroId);

        if (daoExemplar.countByLivroIdAndStatus(livroId, Exemplar.Status.DISPONIVEL) > 0) {
            throw new RegraNegocioException("Ha exemplar disponivel: faca a locacao direto em POST /locacoes");
        }
        boolean jaTemReserva = daoReserva.existsByUsuarioIdAndLivroIdAndStatusIn(usuario.getId(), livroId,
                List.of(Reserva.Status.NA_FILA, Reserva.Status.DISPONIVEL_RETIRADA));
        if (jaTemReserva) {
            throw new RegraNegocioException("Voce ja esta na fila deste livro");
        }

        Reserva reserva = daoReserva.save(new Reserva(usuario, livro));
        return new ReservaResponse(reserva, posicaoNaFila(reserva));
    }

    public List<ReservaResponse> listarDoUsuario(Usuario usuario) {
        return daoReserva.findByUsuarioIdOrderByDataSolicitacaoDesc(usuario.getId()).stream()
                .map(r -> new ReservaResponse(r, posicaoNaFila(r)))
                .toList();
    }

    @Transactional
    public ReservaResponse cancelar(Long reservaId, Usuario usuario) {
        Reserva reserva = daoReserva.findById(reservaId)
                .filter(r -> r.getUsuario().getId().equals(usuario.getId()))
                .orElseThrow(() -> new NaoEncontradoException("Reserva nao encontrada"));
        if (!reserva.estaAtiva()) {
            throw new RegraNegocioException("Esta reserva nao esta mais ativa");
        }
        Exemplar exemplarSeparado = reserva.getExemplarSeparado();
        reserva.cancelar();
        // Se o exemplar ja estava separado para esta pessoa, ele passa para o proximo da fila
        if (exemplarSeparado != null) {
            liberarExemplar(exemplarSeparado);
        }
        return new ReservaResponse(reserva, null);
    }

    /**
     * RF10 - chamado quando um exemplar volta (devolucao ou reserva cancelada):
     * se tem alguem na fila, separa o exemplar para o primeiro e avisa; senao, fica DISPONIVEL.
     */
    @Transactional
    public void liberarExemplar(Exemplar exemplar) {
        Long livroId = exemplar.getLivro().getId();
        daoReserva.findFirstByLivroIdAndStatusOrderByDataSolicitacaoAsc(livroId, Reserva.Status.NA_FILA)
                .ifPresentOrElse(proximo -> {
                    proximo.separarExemplar(exemplar);
                    cadNotificacao.notificar(proximo.getUsuario(), Notificacao.Tipo.RESERVA_DISPONIVEL,
                            "O livro '" + exemplar.getLivro().getTitulo() + "' que voce reservou esta disponivel. "
                                    + "Faca a locacao em POST /locacoes.");
                }, exemplar::liberar);
    }

    /** Usado na locacao: se o usuario tem um exemplar separado deste livro, devolve a reserva. */
    public Reserva buscarReservaProntaParaRetirada(Usuario usuario, Long livroId) {
        return daoReserva.findFirstByUsuarioIdAndLivroIdAndStatus(
                usuario.getId(), livroId, Reserva.Status.DISPONIVEL_RETIRADA).orElse(null);
    }

    public boolean existeFilaDeEspera(Long livroId) {
        return daoReserva.existsByLivroIdAndStatus(livroId, Reserva.Status.NA_FILA);
    }

    private Integer posicaoNaFila(Reserva reserva) {
        if (reserva.getStatus() != Reserva.Status.NA_FILA) {
            return null;
        }
        List<Reserva> fila = daoReserva.findByLivroIdAndStatusOrderByDataSolicitacaoAsc(
                reserva.getLivro().getId(), Reserva.Status.NA_FILA);
        return fila.indexOf(reserva) + 1;
    }
}
