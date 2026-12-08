package br.edu.ifsp.locacaolivros.BLL;

import br.edu.ifsp.locacaolivros.Model.Notificacao;
import br.edu.ifsp.locacaolivros.Model.Usuario;
import br.edu.ifsp.locacaolivros.Dal.DaoNotificacao;
import org.springframework.stereotype.Component;

@Component
public class NotificadorPainel implements Notificador {

    private final DaoNotificacao daoNotificacao;

    public NotificadorPainel(DaoNotificacao daoNotificacao) {
        this.daoNotificacao = daoNotificacao;
    }

    @Override
    public void enviar(Usuario usuario, Notificacao.Tipo tipo, String mensagem) {
        daoNotificacao.save(new Notificacao(usuario, tipo, mensagem));
    }
}
