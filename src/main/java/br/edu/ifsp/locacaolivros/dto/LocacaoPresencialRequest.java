package br.edu.ifsp.locacaolivros.dto;

import jakarta.validation.constraints.NotNull;

/** RF07 - o operador registra a retirada no balcao: qual livro e qual cliente vai levar. */
public record LocacaoPresencialRequest(@NotNull Long livroId, @NotNull Long clienteId) {
}
