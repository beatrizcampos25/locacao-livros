package br.edu.ifsp.locacaolivros.dto;

import jakarta.validation.constraints.NotBlank;

/** RF02 - dados pessoais e endereco (usado quando a locacao e por ENVIO). */
public record AtualizarPerfilRequest(
        @NotBlank String nome,
        String telefone,
        String rua,
        String numero,
        String cidade,
        String estado,
        String cep) {
}
