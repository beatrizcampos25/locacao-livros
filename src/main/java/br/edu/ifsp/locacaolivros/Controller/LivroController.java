package br.edu.ifsp.locacaolivros.Controller;

import br.edu.ifsp.locacaolivros.BLL.CadLivro;
import br.edu.ifsp.locacaolivros.BLL.CadUsuario;
import br.edu.ifsp.locacaolivros.Model.Exemplar;
import br.edu.ifsp.locacaolivros.Model.Perfil;
import br.edu.ifsp.locacaolivros.Model.Usuario;
import br.edu.ifsp.locacaolivros.dto.LivroRequest;
import br.edu.ifsp.locacaolivros.dto.LivroResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** RF04, RF05, RF06 - catalogo e exemplares. Consultar e livre; cadastrar/editar so ADMIN. */
@RestController
@RequestMapping("/livros")
public class LivroController {

    private final CadLivro cadLivro;
    private final CadUsuario cadUsuario;

    public LivroController(CadLivro cadLivro, CadUsuario cadUsuario) {
        this.cadLivro = cadLivro;
        this.cadUsuario = cadUsuario;
    }

    /** RF06 - GET /livros?titulo=hobbit  ou  GET /livros?categoria=Romance  ou  GET /livros */
    @GetMapping
    public List<LivroResponse> buscar(@RequestParam(required = false) String titulo,
                                      @RequestParam(required = false) String categoria) {
        return cadLivro.buscar(titulo, categoria);
    }

    @GetMapping("/{id}")
    public LivroResponse buscarPorId(@PathVariable Long id) {
        return cadLivro.buscarPorId(id);
    }

    @GetMapping("/{id}/exemplares")
    public List<Exemplar> listarExemplares(@PathVariable Long id) {
        return cadLivro.listarExemplares(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LivroResponse cadastrar(@RequestParam(required = false) Long usuarioId, @RequestBody @Valid LivroRequest dados) {
        Usuario logado = cadUsuario.autenticar(usuarioId);
        cadUsuario.exigirPerfil(logado, Perfil.ADMIN);
        return cadLivro.cadastrar(dados);
    }

    @PutMapping("/{id}")
    public LivroResponse atualizar(@RequestParam(required = false) Long usuarioId, @PathVariable Long id,
                                   @RequestBody @Valid LivroRequest dados) {
        Usuario logado = cadUsuario.autenticar(usuarioId);
        cadUsuario.exigirPerfil(logado, Perfil.ADMIN);
        return cadLivro.atualizar(id, dados);
    }

    /** POST /livros/1/exemplares?quantidade=2 */
    @PostMapping("/{id}/exemplares")
    @ResponseStatus(HttpStatus.CREATED)
    public List<Exemplar> adicionarExemplares(@RequestParam(required = false) Long usuarioId, @PathVariable Long id,
                                              @RequestParam int quantidade) {
        Usuario logado = cadUsuario.autenticar(usuarioId);
        cadUsuario.exigirPerfil(logado, Perfil.ADMIN);
        return cadLivro.adicionarExemplares(id, quantidade);
    }
}
