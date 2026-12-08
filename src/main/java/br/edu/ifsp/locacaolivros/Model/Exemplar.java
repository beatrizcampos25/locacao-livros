package br.edu.ifsp.locacaolivros.Model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.ManyToOne;

/**
 * RF05 - Cada copia do livro, identificada por um codigo unico (ex.: LIV1-002).
 * ASSOCIACAO: muitos exemplares pertencem a um livro (@ManyToOne).
 * O status so muda pelos metodos abaixo (encapsulamento), nunca por setStatus solto.
 */
@Entity
public class Exemplar extends EntidadeBase {

    @Column(unique = true)
    private String codigo;

    @Enumerated(EnumType.STRING)
    private Status status;

    @ManyToOne(optional = false)
    private Livro livro;

    public enum Status { DISPONIVEL, ALUGADO, RESERVADO }

    protected Exemplar() {
    }

    public Exemplar(String codigo, Livro livro) {
        this.codigo = codigo;
        this.livro = livro;
        this.status = Status.DISPONIVEL;
    }

    public void alugar() {
        this.status = Status.ALUGADO;
    }

    /** Separa o exemplar para o primeiro da fila de reservas. */
    public void separarParaReserva() {
        this.status = Status.RESERVADO;
    }

    public void liberar() {
        this.status = Status.DISPONIVEL;
    }

    public String getCodigo() { return codigo; }
    public Status getStatus() { return status; }
    public Livro getLivro() { return livro; }
}
