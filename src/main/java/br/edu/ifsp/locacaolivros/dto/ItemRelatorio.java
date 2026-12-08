package br.edu.ifsp.locacaolivros.dto;

/** Uma linha de relatorio: descricao (ex.: titulo do livro) + quantidade. */
public record ItemRelatorio(String descricao, Long quantidade) {
}
