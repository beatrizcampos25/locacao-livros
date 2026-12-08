package br.edu.ifsp.locacaolivros.Controller;

import br.edu.ifsp.locacaolivros.BLL.CadUsuario;
import br.edu.ifsp.locacaolivros.BLL.GerarRelatorio;
import br.edu.ifsp.locacaolivros.Model.Locacao;
import br.edu.ifsp.locacaolivros.Model.Perfil;
import br.edu.ifsp.locacaolivros.dto.ItemRelatorio;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/** RF13 - relatorios (so ADMIN). */
@RestController
@RequestMapping("/relatorios")
public class RelatorioController {

    private final GerarRelatorio gerarRelatorio;
    private final CadUsuario cadUsuario;

    public RelatorioController(GerarRelatorio gerarRelatorio, CadUsuario cadUsuario) {
        this.gerarRelatorio = gerarRelatorio;
        this.cadUsuario = cadUsuario;
    }

    /** Confere se quem pediu e ADMIN (usado por todos os relatorios). */
    private void somenteAdmin(Long usuarioId) {
        cadUsuario.exigirPerfil(cadUsuario.autenticar(usuarioId), Perfil.ADMIN);
    }

    @GetMapping("/mais-alugados")
    public List<ItemRelatorio> maisAlugados(@RequestParam(required = false) Long usuarioId) {
        somenteAdmin(usuarioId);
        return gerarRelatorio.livrosMaisAlugados();
    }

    /** GET /relatorios/usuarios-ativos?dias=30 */
    @GetMapping("/usuarios-ativos")
    public List<ItemRelatorio> usuariosAtivos(@RequestParam(required = false) Long usuarioId,
                                              @RequestParam(defaultValue = "30") int dias) {
        somenteAdmin(usuarioId);
        return gerarRelatorio.usuariosAtivos(dias);
    }

    @GetMapping("/inadimplencia")
    public List<Locacao> inadimplencia(@RequestParam(required = false) Long usuarioId) {
        somenteAdmin(usuarioId);
        return gerarRelatorio.inadimplencia();
    }

    /** GET /relatorios/movimentacao?inicio=2026-12-01&fim=2026-12-31 */
    @GetMapping("/movimentacao")
    public Map<String, Object> movimentacao(
            @RequestParam(required = false) Long usuarioId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        somenteAdmin(usuarioId);
        return gerarRelatorio.movimentacao(inicio, fim);
    }
}
