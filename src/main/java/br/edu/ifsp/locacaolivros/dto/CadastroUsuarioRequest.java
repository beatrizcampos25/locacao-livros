package br.edu.ifsp.locacaolivros.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** RF01 - dados para criar conta. "record" = classe imutavel so com dados. */
public record CadastroUsuarioRequest(
        @NotBlank String nome,
        @NotBlank @Email String email,
        @NotBlank @Size(min = 6, message = "deve ter pelo menos 6 caracteres") String senha,
        String telefone) {
}
