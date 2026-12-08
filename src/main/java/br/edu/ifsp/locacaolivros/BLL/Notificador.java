package br.edu.ifsp.locacaolivros.BLL;

import br.edu.ifsp.locacaolivros.Model.Notificacao;
import br.edu.ifsp.locacaolivros.Model.Usuario;

/**
 * ABSTRACAO + POLIMORFISMO (RF12).
 * A interface diz O QUE fazer (enviar um alerta). Cada classe que implementa decide COMO:
 *  - NotificadorPainel       -> grava no banco para aparecer em GET /notificacoes
 *  - NotificadorEmailSimulado -> "envia" um e-mail (mostra no console)
 * O CadNotificacao chama enviar() sem saber qual classe esta por tras.
 * Para criar um envio por SMS, bastaria uma nova classe implementando esta interface.
 */
public interface Notificador {

    void enviar(Usuario usuario, Notificacao.Tipo tipo, String mensagem);
}
