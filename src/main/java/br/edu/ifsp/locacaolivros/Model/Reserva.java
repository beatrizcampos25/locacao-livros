package br.edu.ifsp.locacaolivros.Model;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.ManyToOne;

import java.time.LocalDateTime;

/**
 * RF08 - Fila de espera. A ordem da fila e a data/hora em que a reserva foi feita.
 */
@Entity
public class Reserva extends EntidadeBase {

    @ManyToOne(optional = false)
    private Usuario usuario;

    @ManyToOne(optional = false)
    private Livro livro;

    /** Preenchido quando chega a vez do usuario: o exemplar fica separado para ele. */
    @ManyToOne
    private Exemplar exemplarSeparado;

    private LocalDateTime dataSolicitacao;

    @Enumerated(EnumType.STRING)
    private Status status;

    public enum Status { NA_FILA, DISPONIVEL_RETIRADA, ATENDIDA, CANCELADA }

    protected Reserva() {
    }

    public Reserva(Usuario usuario, Livro livro) {
        this.usuario = usuario;
        this.livro = livro;
        this.dataSolicitacao = LocalDateTime.now();
        this.status = Status.NA_FILA;
    }

    /** Chegou a vez: separa o exemplar devolvido para este usuario. */
    public void separarExemplar(Exemplar exemplar) {
        exemplar.separarParaReserva();
        this.exemplarSeparado = exemplar;
        this.status = Status.DISPONIVEL_RETIRADA;
    }

    public void marcarComoAtendida() {
        this.status = Status.ATENDIDA;
    }

    public void cancelar() {
        this.status = Status.CANCELADA;
    }

    public boolean estaAtiva() {
        return status == Status.NA_FILA || status == Status.DISPONIVEL_RETIRADA;
    }

    public Usuario getUsuario() { return usuario; }
    public Livro getLivro() { return livro; }
    public Exemplar getExemplarSeparado() { return exemplarSeparado; }
    public LocalDateTime getDataSolicitacao() { return dataSolicitacao; }
    public Status getStatus() { return status; }
}
