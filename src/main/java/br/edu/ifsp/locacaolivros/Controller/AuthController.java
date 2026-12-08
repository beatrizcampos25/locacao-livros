package br.edu.ifsp.locacaolivros.Controller;

import br.edu.ifsp.locacaolivros.BLL.CadUsuario;
import br.edu.ifsp.locacaolivros.Model.Usuario;
import br.edu.ifsp.locacaolivros.dto.CadastroUsuarioRequest;
import br.edu.ifsp.locacaolivros.dto.LoginRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/** RF01 - cadastro e login. */
@RestController
@RequestMapping("/auth")
public class AuthController {

    private final CadUsuario cadUsuario;

    public AuthController(CadUsuario cadUsuario) {
        this.cadUsuario = cadUsuario;
    }

    @PostMapping("/cadastro")
    @ResponseStatus(HttpStatus.CREATED)
    public Usuario cadastrar(@RequestBody @Valid CadastroUsuarioRequest dados) {
        return cadUsuario.cadastrar(dados);
    }

    /**
     * Login: e-mail e senha no Body.
     * Certo = 200 com os dados do usuario (guarde o "id": ele vai na URL das outras requisicoes, ex.: ?usuarioId=3).
     * Errado = 401.
     */
    @PostMapping("/login")
    public Usuario login(@RequestBody @Valid LoginRequest dados) {
        return cadUsuario.login(dados);
    }
}
