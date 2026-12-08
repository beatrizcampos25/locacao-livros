package br.edu.ifsp.locacaolivros.exception;

/** HERANCA: tambem e um RuntimeException, mas vira resposta 404. */
public class NaoEncontradoException extends RuntimeException {

    public NaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
