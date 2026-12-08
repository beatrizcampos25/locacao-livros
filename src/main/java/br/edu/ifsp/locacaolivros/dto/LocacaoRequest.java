package br.edu.ifsp.locacaolivros.dto;

import br.edu.ifsp.locacaolivros.Model.Locacao;
import jakarta.validation.constraints.NotNull;

/** RF07 - locacao online: tipo RETIRADA (busca no balcao) ou ENVIO (entrega). */
public record LocacaoRequest(@NotNull Long livroId, @NotNull Locacao.Tipo tipo) {
}
