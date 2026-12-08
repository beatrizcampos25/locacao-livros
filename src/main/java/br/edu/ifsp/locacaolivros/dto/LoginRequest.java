package br.edu.ifsp.locacaolivros.dto;

import jakarta.validation.constraints.NotBlank;

/** RF01 - dados enviados no Body do login. */
public record LoginRequest(@NotBlank String email, @NotBlank String senha) {
}
