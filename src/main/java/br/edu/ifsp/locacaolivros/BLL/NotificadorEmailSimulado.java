package br.edu.ifsp.locacaolivros.BLL;

import br.edu.ifsp.locacaolivros.Model.Notificacao;
import br.edu.ifsp.locacaolivros.Model.Usuario;
import org.springframework.stereotype.Component;

/** Simula o envio de e-mail mostrando a mensagem no console (nao precisa configurar servidor SMTP). */
@Component
public class NotificadorEmailSimulado implements Notificador {

    @Override
    public void enviar(Usuario usuario, Notificacao.Tipo tipo, String mensagem) {
        System.out.println("[E-MAIL para " + usuario.getEmail() + "] " + tipo + ": " + mensagem);
    }
}
