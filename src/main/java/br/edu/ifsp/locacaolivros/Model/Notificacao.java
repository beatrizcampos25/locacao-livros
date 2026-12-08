package br.edu.ifsp.locacaolivros.Model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.ManyToOne;

import java.time.LocalDateTime;

/**
 * RF12 - Alerta que aparece no painel do usuario (GET /notificacoes).
 */
@Entity
public class Notificacao extends EntidadeBase {

    @JsonIgnore
    @ManyToOne(optional = false)
    private Usuario usuario;

    @Enumerated(EnumType.STRING)
    private Tipo tipo;

    private String mensagem;
    private LocalDateTime dataHora;
    private boolean lida;

    public enum Tipo { CONFIRMACAO_LOCACAO, DEVOLUCAO_PROXIMA, ATRASO, RESERVA_DISPONIVEL }

    protected Notificacao() {
    }

    public Notificacao(Usuario usuario, Tipo tipo, String mensagem) {
        this.usuario = usuario;
        this.tipo = tipo;
        this.mensagem = mensagem;
        this.dataHora = LocalDateTime.now();
        this.lida = false;
    }

    public void marcarComoLida() {
        this.lida = true;
    }

    public Usuario getUsuario() { return usuario; }
    public Tipo getTipo() { return tipo; }
    public String getMensagem() { return mensagem; }
    public LocalDateTime getDataHora() { return dataHora; }
    public boolean isLida() { return lida; }
}
