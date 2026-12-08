package br.edu.ifsp.locacaolivros.Model;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.ManyToOne;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * RF07, RF09, RF10, RF11 - Uma locacao (emprestimo) de um exemplar para um usuario.
 * As regras que dependem SO dos dados da locacao ficam aqui dentro (encapsulamento):
 * calcular multa, saber se esta atrasada, renovar e devolver.
 */
@Entity
public class Locacao extends EntidadeBase {

    // Regras do negocio (RF11). Mude aqui se quiser outros valores.
    public static final int PRAZO_DIAS = 14;
    public static final int MAX_RENOVACOES = 2;
    public static final BigDecimal VALOR_LOCACAO = new BigDecimal("5.00");
    public static final BigDecimal MULTA_POR_DIA = new BigDecimal("1.00");

    @ManyToOne(optional = false)
    private Usuario usuario;

    @ManyToOne(optional = false)
    private Exemplar exemplar;

    @Enumerated(EnumType.STRING)
    private Tipo tipo;

    @Enumerated(EnumType.STRING)
    private Status status;

    private LocalDate dataRetirada;
    private LocalDate dataPrevistaDevolucao;
    private LocalDate dataDevolucao;
    private int renovacoes;
    private BigDecimal valor;
    private BigDecimal multa;
    private boolean pago;

    /** RETIRADA = pediu online e busca no balcao; ENVIO = entrega no endereco; PRESENCIAL = operador registrou. */
    public enum Tipo { RETIRADA, ENVIO, PRESENCIAL }

    public enum Status { ATIVA, DEVOLVIDA }

    protected Locacao() {
    }

    public Locacao(Usuario usuario, Exemplar exemplar, Tipo tipo) {
        this.usuario = usuario;
        this.exemplar = exemplar;
        this.tipo = tipo;
        this.status = Status.ATIVA;
        this.dataRetirada = LocalDate.now();
        this.dataPrevistaDevolucao = dataRetirada.plusDays(PRAZO_DIAS);
        this.valor = VALOR_LOCACAO;
        this.multa = BigDecimal.ZERO;
        this.renovacoes = 0;
        this.pago = false;
        exemplar.alugar();
    }

    public boolean estaAtrasada() {
        LocalDate referencia = (dataDevolucao != null) ? dataDevolucao : LocalDate.now();
        return referencia.isAfter(dataPrevistaDevolucao);
    }

    public long diasDeAtraso() {
        if (!estaAtrasada()) {
            return 0;
        }
        LocalDate referencia = (dataDevolucao != null) ? dataDevolucao : LocalDate.now();
        return ChronoUnit.DAYS.between(dataPrevistaDevolucao, referencia);
    }

    /** RF11 - multa = dias de atraso x valor por dia. */
    public BigDecimal calcularMulta() {
        return MULTA_POR_DIA.multiply(BigDecimal.valueOf(diasDeAtraso()));
    }

    public boolean podeRenovar() {
        return status == Status.ATIVA && !estaAtrasada() && renovacoes < MAX_RENOVACOES;
    }

    /** RF09 - estende o prazo. A checagem de reservas fica no service (precisa do banco). */
    public void renovar() {
        this.dataPrevistaDevolucao = dataPrevistaDevolucao.plusDays(PRAZO_DIAS);
        this.renovacoes++;
    }

    /** RF10 - registra a devolucao e calcula a multa. */
    public void devolver() {
        this.dataDevolucao = LocalDate.now();
        this.status = Status.DEVOLVIDA;
        this.multa = calcularMulta();
    }

    public void registrarPagamento() {
        this.pago = true;
    }

    public BigDecimal getValorTotal() {
        BigDecimal multaAtual = (status == Status.ATIVA) ? calcularMulta() : multa;
        return valor.add(multaAtual);
    }

    public Usuario getUsuario() { return usuario; }
    public Exemplar getExemplar() { return exemplar; }
    public Tipo getTipo() { return tipo; }
    public Status getStatus() { return status; }
    public LocalDate getDataRetirada() { return dataRetirada; }
    public LocalDate getDataPrevistaDevolucao() { return dataPrevistaDevolucao; }
    public LocalDate getDataDevolucao() { return dataDevolucao; }
    public int getRenovacoes() { return renovacoes; }
    public BigDecimal getValor() { return valor; }
    public BigDecimal getMulta() { return (status == Status.ATIVA) ? calcularMulta() : multa; }
    public boolean isPago() { return pago; }
}
