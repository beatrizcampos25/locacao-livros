package br.edu.ifsp.locacaolivros.exception;

/** Lancada quando uma regra do sistema e violada (ex.: renovar com reserva pendente). */
public class RegraNegocioException extends RuntimeException {

    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
