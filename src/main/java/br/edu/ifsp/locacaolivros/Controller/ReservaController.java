package br.edu.ifsp.locacaolivros.Controller;

import br.edu.ifsp.locacaolivros.BLL.CadReserva;
import br.edu.ifsp.locacaolivros.BLL.CadUsuario;
import br.edu.ifsp.locacaolivros.Model.Usuario;
import br.edu.ifsp.locacaolivros.dto.ReservaRequest;
import br.edu.ifsp.locacaolivros.dto.ReservaResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** RF08 - fila de espera. */
@RestController
@RequestMapping("/reservas")
public class ReservaController {

    private final CadReserva cadReserva;
    private final CadUsuario cadUsuario;

    public ReservaController(CadReserva cadReserva, CadUsuario cadUsuario) {
        this.cadReserva = cadReserva;
        this.cadUsuario = cadUsuario;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReservaResponse reservar(@RequestParam(required = false) Long usuarioId, @RequestBody @Valid ReservaRequest dados) {
        Usuario logado = cadUsuario.autenticar(usuarioId);
        return cadReserva.reservar(logado, dados.livroId());
    }

    @GetMapping
    public List<ReservaResponse> minhasReservas(@RequestParam(required = false) Long usuarioId) {
        Usuario logado = cadUsuario.autenticar(usuarioId);
        return cadReserva.listarDoUsuario(logado);
    }

    @DeleteMapping("/{id}")
    public ReservaResponse cancelar(@RequestParam(required = false) Long usuarioId, @PathVariable Long id) {
        Usuario logado = cadUsuario.autenticar(usuarioId);
        return cadReserva.cancelar(id, logado);
    }
}
