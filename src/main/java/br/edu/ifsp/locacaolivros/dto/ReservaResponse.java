package br.edu.ifsp.locacaolivros.dto;

import br.edu.ifsp.locacaolivros.Model.Reserva;

/** Reserva + posicao na fila (null quando ja saiu da fila). */
public record ReservaResponse(Reserva reserva, Integer posicaoNaFila) {
}
