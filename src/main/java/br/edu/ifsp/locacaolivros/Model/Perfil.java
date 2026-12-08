package br.edu.ifsp.locacaolivros.Model;

/**
 * RF03 - Controle de permissoes por perfil.
 * CLIENTE  -> aluga, reserva, renova e ve o proprio historico.
 * OPERADOR -> registra retirada presencial e devolucoes.
 * ADMIN    -> tudo do operador + cadastra livros, ve relatorios e muda perfis.
 */
public enum Perfil {
    CLIENTE,
    OPERADOR,
    ADMIN
}
