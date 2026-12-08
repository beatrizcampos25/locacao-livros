package br.edu.ifsp.locacaolivros.BLL;

import br.edu.ifsp.locacaolivros.dto.LivroRequest;
import br.edu.ifsp.locacaolivros.dto.LivroResponse;
import br.edu.ifsp.locacaolivros.Model.Exemplar;
import br.edu.ifsp.locacaolivros.Model.Livro;
import br.edu.ifsp.locacaolivros.exception.NaoEncontradoException;
import br.edu.ifsp.locacaolivros.exception.RegraNegocioException;
import br.edu.ifsp.locacaolivros.Dal.DaoExemplar;
import br.edu.ifsp.locacaolivros.Dal.DaoLivro;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CadLivro {

    private final DaoLivro daoLivro;
    private final DaoExemplar daoExemplar;

    public CadLivro(DaoLivro daoLivro, DaoExemplar daoExemplar) {
        this.daoLivro = daoLivro;
        this.daoExemplar = daoExemplar;
    }

    /** RF04 - cadastra o livro e ja cria os exemplares pedidos. */
    @Transactional
    public LivroResponse cadastrar(LivroRequest dados) {
        if (daoLivro.existsByIsbn(dados.isbn())) {
            throw new RegraNegocioException("Ja existe livro com este ISBN");
        }
        Livro livro = new Livro(dados.titulo(), dados.autor(), dados.editora(), dados.anoPublicacao(),
                dados.isbn(), dados.sinopse(), dados.capaUrl(), dados.categoria(), dados.formato());
        daoLivro.save(livro);
        adicionarExemplares(livro.getId(), dados.quantidadeExemplares());
        return montarResposta(livro);
    }

    @Transactional
    public LivroResponse atualizar(Long id, LivroRequest dados) {
        Livro livro = buscarEntidade(id);
        livro.atualizar(dados.titulo(), dados.autor(), dados.editora(), dados.anoPublicacao(),
                dados.isbn(), dados.sinopse(), dados.capaUrl(), dados.categoria(), dados.formato());
        daoLivro.save(livro);
        return montarResposta(livro);
    }

    /** RF05 - cada exemplar recebe um codigo unico: LIV{idDoLivro}-{numero}. Ex.: LIV3-002 */
    @Transactional
    public List<Exemplar> adicionarExemplares(Long livroId, int quantidade) {
        Livro livro = buscarEntidade(livroId);
        long jaExistem = daoExemplar.countByLivroId(livroId);
        for (int i = 1; i <= quantidade; i++) {
            String codigo = String.format("LIV%d-%03d", livroId, jaExistem + i);
            daoExemplar.save(new Exemplar(codigo, livro));
        }
        return daoExemplar.findByLivroId(livroId);
    }

    /** RF06 - busca por titulo (ou lista tudo se nao vier titulo). */
    public List<LivroResponse> buscar(String titulo, String categoria) {
        List<Livro> livros;
        if (titulo != null && !titulo.isBlank()) {
            livros = daoLivro.findByTituloContainingIgnoreCase(titulo);
        } else if (categoria != null && !categoria.isBlank()) {
            livros = daoLivro.findByCategoriaIgnoreCase(categoria);
        } else {
            livros = daoLivro.findAll();
        }
        return livros.stream().map(this::montarResposta).toList();
    }

    public LivroResponse buscarPorId(Long id) {
        return montarResposta(buscarEntidade(id));
    }

    public List<Exemplar> listarExemplares(Long livroId) {
        buscarEntidade(livroId);
        return daoExemplar.findByLivroId(livroId);
    }

    public Livro buscarEntidade(Long id) {
        return daoLivro.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Livro " + id + " nao encontrado"));
    }

    private LivroResponse montarResposta(Livro livro) {
        long total = daoExemplar.countByLivroId(livro.getId());
        long disponiveis = daoExemplar.countByLivroIdAndStatus(livro.getId(), Exemplar.Status.DISPONIVEL);
        return new LivroResponse(livro, total, disponiveis);
    }
}
