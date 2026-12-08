package br.edu.ifsp.locacaolivros.dto;

import br.edu.ifsp.locacaolivros.Model.Livro;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** RF04 - dados para cadastrar um livro e quantos exemplares criar. */
public record LivroRequest(
        @NotBlank String titulo,
        @NotBlank String autor,
        String editora,
        Integer anoPublicacao,
        @NotBlank String isbn,
        String sinopse,
        String capaUrl,
        String categoria,
        @NotNull Livro.Formato formato,
        @Min(0) int quantidadeExemplares) {
}
