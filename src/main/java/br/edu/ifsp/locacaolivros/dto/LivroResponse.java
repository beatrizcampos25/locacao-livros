package br.edu.ifsp.locacaolivros.dto;

import br.edu.ifsp.locacaolivros.Model.Livro;

/** Livro + quantos exemplares existem e quantos estao livres agora. */
public record LivroResponse(Livro livro, long totalExemplares, long exemplaresDisponiveis) {
}
