package br.edu.ifsp.locacaolivros.Model;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;

/**
 * HERANCA + ABSTRACAO: classe abstrata com o que TODA entidade tem em comum (o id).
 * Usuario, Livro, Exemplar, Locacao, Reserva e Notificacao herdam dela ("extends").
 * Ela nao vira tabela sozinha (@MappedSuperclass): o campo id vai para a tabela de cada filha.
 */
@MappedSuperclass
public abstract class EntidadeBase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    public Long getId() {
        return id;
    }
}
