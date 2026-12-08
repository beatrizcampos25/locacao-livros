package br.edu.ifsp.locacaolivros.BLL;

import br.edu.ifsp.locacaolivros.dto.ItemRelatorio;
import br.edu.ifsp.locacaolivros.Model.Exemplar;
import br.edu.ifsp.locacaolivros.Model.Locacao;
import br.edu.ifsp.locacaolivros.Dal.DaoExemplar;
import br.edu.ifsp.locacaolivros.Dal.DaoLocacao;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** RF13 - relatorios gerenciais. */
@Service
public class GerarRelatorio {

    private final DaoLocacao daoLocacao;
    private final DaoExemplar daoExemplar;

    public GerarRelatorio(DaoLocacao daoLocacao, DaoExemplar daoExemplar) {
        this.daoLocacao = daoLocacao;
        this.daoExemplar = daoExemplar;
    }

    public List<ItemRelatorio> livrosMaisAlugados() {
        return daoLocacao.livrosMaisAlugados();
    }

    /** Usuarios que alugaram nos ultimos X dias, com a quantidade de locacoes. */
    public List<ItemRelatorio> usuariosAtivos(int ultimosDias) {
        return daoLocacao.usuariosAtivosDesde(LocalDate.now().minusDays(ultimosDias));
    }

    public List<Locacao> inadimplencia() {
        return daoLocacao.inadimplentes(LocalDate.now());
    }

    /** Movimentacao do acervo num periodo + situacao atual dos exemplares. */
    public Map<String, Object> movimentacao(LocalDate inicio, LocalDate fim) {
        Map<String, Object> resultado = new LinkedHashMap<>();
        resultado.put("periodo", inicio + " a " + fim);
        resultado.put("locacoes", daoLocacao.countByDataRetiradaBetween(inicio, fim));
        resultado.put("devolucoes", daoLocacao.countByDataDevolucaoBetween(inicio, fim));
        resultado.put("exemplaresDisponiveisAgora", daoExemplar.countByStatus(Exemplar.Status.DISPONIVEL));
        resultado.put("exemplaresAlugadosAgora", daoExemplar.countByStatus(Exemplar.Status.ALUGADO));
        resultado.put("exemplaresReservadosAgora", daoExemplar.countByStatus(Exemplar.Status.RESERVADO));
        return resultado;
    }
}
