package br.edu.ifsp.locacaolivros.dto;

import br.edu.ifsp.locacaolivros.Model.Perfil;
import jakarta.validation.constraints.NotNull;

/** RF03 - o ADMIN muda o perfil de um usuario. */
public record AlterarPermissaoRequest(@NotNull Perfil perfil) {
}
