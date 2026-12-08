package br.edu.ifsp.locacaolivros.dto;

import jakarta.validation.constraints.NotNull;

public record ReservaRequest(@NotNull Long livroId) {
}
