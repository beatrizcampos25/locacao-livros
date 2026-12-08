package br.edu.ifsp.locacaolivros.Controller;

import br.edu.ifsp.locacaolivros.BLL.CadLocacao;
import br.edu.ifsp.locacaolivros.BLL.CadNotificacao;
import br.edu.ifsp.locacaolivros.BLL.CadUsuario;
import br.edu.ifsp.locacaolivros.Model.Notificacao;
import br.edu.ifsp.locacaolivros.Model.Perfil;
import br.edu.ifsp.locacaolivros.Model.Usuario;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/** RF12 - painel de notificacoes. */
@RestController
@RequestMapping("/notificacoes")
public class NotificacaoController {

    private final CadNotificacao cadNotificacao;
    private final CadUsuario cadUsuario;
    private final CadLocacao cadLocacao;

    public NotificacaoController(CadNotificacao cadNotificacao, CadUsuario cadUsuario, CadLocacao cadLocacao) {
        this.cadNotificacao = cadNotificacao;
        this.cadUsuario = cadUsuario;
        this.cadLocacao = cadLocacao;
    }

    @GetMapping
    public List<Notificacao> minhasNotificacoes(@RequestParam(required = false) Long usuarioId) {
        Usuario logado = cadUsuario.autenticar(usuarioId);
        return cadNotificacao.listarDoUsuario(logado);
    }

    @PutMapping("/{id}/lida")
    public Notificacao marcarComoLida(@RequestParam(required = false) Long usuarioId, @PathVariable Long id) {
        Usuario logado = cadUsuario.autenticar(usuarioId);
        return cadNotificacao.marcarComoLida(id, logado);
    }

    /** Roda na hora a verificacao que normalmente roda todo dia as 8h (bom para demonstrar). So ADMIN. */
    @PostMapping("/verificar-prazos")
    public Map<String, Integer> verificarPrazos(@RequestParam(required = false) Long usuarioId) {
        Usuario logado = cadUsuario.autenticar(usuarioId);
        cadUsuario.exigirPerfil(logado, Perfil.ADMIN);
        return Map.of("avisosEnviados", cadLocacao.verificarPrazos());
    }
}
