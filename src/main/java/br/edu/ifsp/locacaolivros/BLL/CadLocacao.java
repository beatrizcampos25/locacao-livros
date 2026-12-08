package br.edu.ifsp.locacaolivros.BLL;

import br.edu.ifsp.locacaolivros.Model.Exemplar;
import br.edu.ifsp.locacaolivros.Model.Livro;
import br.edu.ifsp.locacaolivros.Model.Locacao;
import br.edu.ifsp.locacaolivros.Model.Notificacao;
import br.edu.ifsp.locacaolivros.Model.Reserva;
import br.edu.ifsp.locacaolivros.Model.Usuario;
import br.edu.ifsp.locacaolivros.exception.NaoEncontradoException;
import br.edu.ifsp.locacaolivros.exception.RegraNegocioException;
import br.edu.ifsp.locacaolivros.Dal.DaoExemplar;
import br.edu.ifsp.locacaolivros.Dal.DaoLocacao;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/** RF07, RF09, RF10, RF11, RF12 - locacao, renovacao, devolucao, multa e alertas de prazo. */
@Service
public class CadLocacao {

    private final DaoLocacao daoLocacao;
    private final DaoExemplar daoExemplar;
    private final CadLivro cadLivro;
    private final CadUsuario cadUsuario;
    private final CadReserva cadReserva;
    private final CadNotificacao cadNotificacao;

    public CadLocacao(DaoLocacao daoLocacao, DaoExemplar daoExemplar,
                          CadLivro cadLivro, CadUsuario cadUsuario,
                          CadReserva cadReserva, CadNotificacao cadNotificacao) {
        this.daoLocacao = daoLocacao;
        this.daoExemplar = daoExemplar;
        this.cadLivro = cadLivro;
        this.cadUsuario = cadUsuario;
        this.cadReserva = cadReserva;
        this.cadNotificacao = cadNotificacao;
    }

    /** RF07 - locacao online (RETIRADA ou ENVIO): o proprio usuario aluga para si. */
    @Transactional
    public Locacao alugar(Usuario usuario, Long livroId, Locacao.Tipo tipo) {
        if (tipo == Locacao.Tipo.ENVIO && usuario.getEndereco() == null) {
            throw new RegraNegocioException("Cadastre seu endereco em PUT /usuarios/{id} antes de pedir envio");
        }
        Livro livro = cadLivro.buscarEntidade(livroId);
        Exemplar exemplar = escolherExemplar(usuario, livro);

        Locacao locacao = daoLocacao.save(new Locacao(usuario, exemplar, tipo));
        cadNotificacao.notificar(usuario, Notificacao.Tipo.CONFIRMACAO_LOCACAO,
                "Locacao confirmada: '" + livro.getTitulo() + "' (exemplar " + exemplar.getCodigo()
                        + "). Devolver ate " + locacao.getDataPrevistaDevolucao() + ".");
        return locacao;
    }

    /** RF07 - operador registra a retirada presencial no balcao para um cliente. */
    @Transactional
    public Locacao alugarPresencial(Long clienteId, Long livroId) {
        Usuario cliente = cadUsuario.buscarPorId(clienteId);
        return alugar(cliente, livroId, Locacao.Tipo.PRESENCIAL);
    }

    /**
     * Se o usuario tem um exemplar separado por reserva, usa ele.
     * Senao, pega qualquer exemplar DISPONIVEL. Se nao houver, orienta a reservar.
     */
    private Exemplar escolherExemplar(Usuario usuario, Livro livro) {
        Reserva reservaPronta = cadReserva.buscarReservaProntaParaRetirada(usuario, livro.getId());
        if (reservaPronta != null) {
            reservaPronta.marcarComoAtendida();
            return reservaPronta.getExemplarSeparado();
        }
        return daoExemplar.findFirstByLivroIdAndStatus(livro.getId(), Exemplar.Status.DISPONIVEL)
                .orElseThrow(() -> new RegraNegocioException(
                        "Nenhum exemplar disponivel. Entre na fila de espera em POST /reservas"));
    }

    /** RF09 - renova se nao houver ninguem na fila de reserva daquele livro. */
    @Transactional
    public Locacao renovar(Long locacaoId, Usuario usuario) {
        Locacao locacao = buscarDoUsuario(locacaoId, usuario);
        if (!locacao.podeRenovar()) {
            throw new RegraNegocioException("Locacao nao pode ser renovada (devolvida, atrasada ou limite de "
                    + Locacao.MAX_RENOVACOES + " renovacoes atingido)");
        }
        Long livroId = locacao.getExemplar().getLivro().getId();
        if (cadReserva.existeFilaDeEspera(livroId)) {
            throw new RegraNegocioException("Nao e possivel renovar: ha reservas pendentes para este livro");
        }
        locacao.renovar();
        return locacao;
    }

    /** RF10 - devolucao: calcula multa, atualiza o estoque e libera para o proximo da fila. */
    @Transactional
    public Locacao devolver(Long locacaoId) {
        Locacao locacao = buscarPorId(locacaoId);
        if (locacao.getStatus() != Locacao.Status.ATIVA) {
            throw new RegraNegocioException("Esta locacao ja foi devolvida");
        }
        locacao.devolver();
        cadReserva.liberarExemplar(locacao.getExemplar());
        return locacao;
    }

    /** RF11 - registra o pagamento da locacao + multa. */
    @Transactional
    public Locacao registrarPagamento(Long locacaoId) {
        Locacao locacao = buscarPorId(locacaoId);
        locacao.registrarPagamento();
        return locacao;
    }

    /** RF02 - historico de locacoes do usuario. */
    public List<Locacao> historico(Usuario usuario) {
        return daoLocacao.findByUsuarioIdOrderByDataRetiradaDesc(usuario.getId());
    }

    public List<Locacao> listarAtivas() {
        return daoLocacao.findByStatus(Locacao.Status.ATIVA);
    }

    /**
     * RF12 - roda sozinho todo dia as 8h (e pode ser chamado manualmente pelo ADMIN para testar).
     * Avisa quem precisa devolver em ate 2 dias e quem esta atrasado.
     */
    @Scheduled(cron = "0 0 8 * * *")
    @Transactional
    public int verificarPrazos() {
        int avisos = 0;
        LocalDate hoje = LocalDate.now();
        for (Locacao locacao : listarAtivas()) {
            String titulo = locacao.getExemplar().getLivro().getTitulo();
            if (locacao.estaAtrasada()) {
                cadNotificacao.notificar(locacao.getUsuario(), Notificacao.Tipo.ATRASO,
                        "'" + titulo + "' esta atrasado " + locacao.diasDeAtraso() + " dia(s). Multa atual: R$ "
                                + locacao.calcularMulta());
                avisos++;
            } else if (!locacao.getDataPrevistaDevolucao().isAfter(hoje.plusDays(2))) {
                cadNotificacao.notificar(locacao.getUsuario(), Notificacao.Tipo.DEVOLUCAO_PROXIMA,
                        "'" + titulo + "' deve ser devolvido ate " + locacao.getDataPrevistaDevolucao() + ".");
                avisos++;
            }
        }
        return avisos;
    }

    private Locacao buscarPorId(Long id) {
        return daoLocacao.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Locacao " + id + " nao encontrada"));
    }

    private Locacao buscarDoUsuario(Long id, Usuario usuario) {
        Locacao locacao = buscarPorId(id);
        if (!locacao.getUsuario().getId().equals(usuario.getId())) {
            throw new NaoEncontradoException("Locacao " + id + " nao encontrada");
        }
        return locacao;
    }
}
