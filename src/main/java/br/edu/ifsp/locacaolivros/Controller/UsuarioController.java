package br.edu.ifsp.locacaolivros.Controller;

import br.edu.ifsp.locacaolivros.BLL.CadLocacao;
import br.edu.ifsp.locacaolivros.BLL.CadUsuario;
import br.edu.ifsp.locacaolivros.Model.Locacao;
import br.edu.ifsp.locacaolivros.Model.Perfil;
import br.edu.ifsp.locacaolivros.Model.Usuario;
import br.edu.ifsp.locacaolivros.dto.AlterarPermissaoRequest;
import br.edu.ifsp.locacaolivros.dto.AtualizarPerfilRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * RF02 - perfil e historico. RF03 - ADMIN lista usuarios e muda permissoes.
 * O id do usuario vai na URL.
 */
@RestController
@RequestMapping("/usuarios")
public class UsuarioController {

    private final CadUsuario cadUsuario;
    private final CadLocacao cadLocacao;

    public UsuarioController(CadUsuario cadUsuario, CadLocacao cadLocacao) {
        this.cadUsuario = cadUsuario;
        this.cadLocacao = cadLocacao;
    }

    /** RF02 - GET /usuarios/4 -> perfil do usuario 4 */
    @GetMapping("/{id}")
    public Usuario verPerfil(@PathVariable Long id) {
        return cadUsuario.autenticar(id);
    }

    /** RF02 - PUT /usuarios/4 -> o usuario 4 atualiza os proprios dados e endereco */
    @PutMapping("/{id}")
    public Usuario atualizarPerfil(@PathVariable Long id, @RequestBody @Valid AtualizarPerfilRequest dados) {
        Usuario logado = cadUsuario.autenticar(id);
        return cadUsuario.atualizarPerfil(logado, dados);
    }

    /** RF02 - GET /usuarios/4/historico -> locacoes do usuario 4 */
    @GetMapping("/{id}/historico")
    public List<Locacao> historico(@PathVariable Long id) {
        Usuario logado = cadUsuario.autenticar(id);
        return cadLocacao.historico(logado);
    }

    /** GET /usuarios?usuarioId=1 (so ADMIN) */
    @GetMapping
    public List<Usuario> listarTodos(@RequestParam(required = false) Long usuarioId) {
        Usuario logado = cadUsuario.autenticar(usuarioId);
        cadUsuario.exigirPerfil(logado, Perfil.ADMIN);
        return cadUsuario.listarTodos();
    }

    /** PUT /usuarios/2/permissao?usuarioId=1 -> o ADMIN (1) muda o perfil do usuario 2 */
    @PutMapping("/{id}/permissao")
    public Usuario alterarPermissao(@RequestParam(required = false) Long usuarioId, @PathVariable Long id,
                                    @RequestBody @Valid AlterarPermissaoRequest dados) {
        Usuario logado = cadUsuario.autenticar(usuarioId);
        cadUsuario.exigirPerfil(logado, Perfil.ADMIN);
        return cadUsuario.alterarPermissao(id, dados.perfil());
    }
}
