package br.edu.ifsp.locacaolivros.Dal;

import br.edu.ifsp.locacaolivros.dto.ItemRelatorio;
import br.edu.ifsp.locacaolivros.Model.Locacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface DaoLocacao extends JpaRepository<Locacao, Long> {

    /** RF02 - historico do usuario. */
    List<Locacao> findByUsuarioIdOrderByDataRetiradaDesc(Long usuarioId);

    List<Locacao> findByStatus(Locacao.Status status);

    long countByDataRetiradaBetween(LocalDate inicio, LocalDate fim);

    long countByDataDevolucaoBetween(LocalDate inicio, LocalDate fim);

    // ---------- RF13 - Relatorios (JPQL: consulta escrita com os nomes das CLASSES, nao das tabelas) ----------

    @Query("""
           SELECT new br.edu.ifsp.locacaolivros.dto.ItemRelatorio(l.exemplar.livro.titulo, COUNT(l))
           FROM Locacao l
           GROUP BY l.exemplar.livro.titulo
           ORDER BY COUNT(l) DESC
           """)
    List<ItemRelatorio> livrosMaisAlugados();

    @Query("""
           SELECT new br.edu.ifsp.locacaolivros.dto.ItemRelatorio(l.usuario.nome, COUNT(l))
           FROM Locacao l
           WHERE l.dataRetirada >= :desde
           GROUP BY l.usuario.nome
           ORDER BY COUNT(l) DESC
           """)
    List<ItemRelatorio> usuariosAtivosDesde(LocalDate desde);

    /** Inadimplencia: atrasadas ainda nao devolvidas OU devolvidas com multa nao paga. */
    @Query("""
           SELECT l FROM Locacao l
           WHERE (l.status = br.edu.ifsp.locacaolivros.Model.Locacao.Status.ATIVA AND l.dataPrevistaDevolucao < :hoje)
              OR (l.status = br.edu.ifsp.locacaolivros.Model.Locacao.Status.DEVOLVIDA AND l.multa > 0 AND l.pago = false)
           """)
    List<Locacao> inadimplentes(LocalDate hoje);
}
