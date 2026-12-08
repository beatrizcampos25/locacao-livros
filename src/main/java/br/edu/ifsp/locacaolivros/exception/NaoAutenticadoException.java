package br.edu.ifsp.locacaolivros.exception;

/** Login errado ou requisicao sem usuarioId valido. Vira resposta 401. */
public class NaoAutenticadoException extends RuntimeException {

    public NaoAutenticadoException(String mensagem) {
        super(mensagem);
    }
}
