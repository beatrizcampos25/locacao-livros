package br.edu.ifsp.locacaolivros.exception;

/** O usuario esta logado, mas o perfil dele nao pode fazer essa acao. Vira resposta 403. */
public class SemPermissaoException extends RuntimeException {

    public SemPermissaoException(String mensagem) {
        super(mensagem);
    }
}
