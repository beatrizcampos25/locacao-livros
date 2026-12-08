package br.edu.ifsp.locacaolivros.Controller;

import br.edu.ifsp.locacaolivros.BLL.CadLocacao;
import br.edu.ifsp.locacaolivros.BLL.CadUsuario;
import br.edu.ifsp.locacaolivros.Model.Locacao;
import br.edu.ifsp.locacaolivros.Model.Perfil;
import br.edu.ifsp.locacaolivros.Model.Usuario;
import br.edu.ifsp.locacaolivros.dto.LocacaoPresencialRequest;
import br.edu.ifsp.locacaolivros.dto.LocacaoRequest;
import br.edu.ifsp.locacaolivros.exception.RegraNegocioException;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** RF07, RF09, RF10, RF11 - locacao, renovacao, devolucao e pagamento. */
@RestController
@RequestMapping("/locacoes")
public class LocacaoController {

    private final CadLocacao cadLocacao;
    private final CadUsuario cadUsuario;

    public LocacaoController(CadLocacao cadLocacao, CadUsuario cadUsuario) {
        this.cadLocacao = cadLocacao;
        this.cadUsuario = cadUsuario;
    }

    /**
     * RF07 - locacao online: POST /locacoes?usuarioId=3
     * Body: {"livroId": 2, "tipo": "RETIRADA"}  ou  "ENVIO"
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Locacao alugar(@RequestParam(required = false) Long usuarioId, @RequestBody @Valid LocacaoRequest dados) {
        Usuario logado = cadUsuario.autenticar(usuarioId);
        if (dados.tipo() == Locacao.Tipo.PRESENCIAL) {
            throw new RegraNegocioException("Locacao presencial e registrada pelo operador em POST /locacoes/presencial");
        }
        return cadLocacao.alugar(logado, dados.livroId(), dados.tipo());
    }

    /**
     * RF07 - retirada presencial no balcao: POST /locacoes/presencial?usuarioId=2 (operador)
     * Body: {"livroId": 3, "clienteId": 3}  -> clienteId = quem vai levar o livro
     */
    @PostMapping("/presencial")
    @ResponseStatus(HttpStatus.CREATED)
    public Locacao alugarPresencial(@RequestParam(required = false) Long usuarioId, @RequestBody @Valid LocacaoPresencialRequest dados) {
        Usuario logado = cadUsuario.autenticar(usuarioId);
        cadUsuario.exigirPerfil(logado, Perfil.OPERADOR, Perfil.ADMIN);
        return cadLocacao.alugarPresencial(dados.clienteId(), dados.livroId());
    }

    @GetMapping("/ativas")
    public List<Locacao> listarAtivas(@RequestParam(required = false) Long usuarioId) {
        Usuario logado = cadUsuario.autenticar(usuarioId);
        cadUsuario.exigirPerfil(logado, Perfil.OPERADOR, Perfil.ADMIN);
        return cadLocacao.listarAtivas();
    }

    /** So o dono da locacao renova (conferido na BLL). */
    @PutMapping("/{id}/renovacao")
    public Locacao renovar(@RequestParam(required = false) Long usuarioId, @PathVariable Long id) {
        Usuario logado = cadUsuario.autenticar(usuarioId);
        return cadLocacao.renovar(id, logado);
    }

    @PutMapping("/{id}/devolucao")
    public Locacao devolver(@RequestParam(required = false) Long usuarioId, @PathVariable Long id) {
        Usuario logado = cadUsuario.autenticar(usuarioId);
        cadUsuario.exigirPerfil(logado, Perfil.OPERADOR, Perfil.ADMIN);
        return cadLocacao.devolver(id);
    }

    @PutMapping("/{id}/pagamento")
    public Locacao registrarPagamento(@RequestParam(required = false) Long usuarioId, @PathVariable Long id) {
        Usuario logado = cadUsuario.autenticar(usuarioId);
        cadUsuario.exigirPerfil(logado, Perfil.OPERADOR, Perfil.ADMIN);
        return cadLocacao.registrarPagamento(id);
    }
}
