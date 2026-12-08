package br.edu.ifsp.locacaolivros.BLL;

import br.edu.ifsp.locacaolivros.Model.Notificacao;
import br.edu.ifsp.locacaolivros.Model.Usuario;
import br.edu.ifsp.locacaolivros.exception.NaoEncontradoException;
import br.edu.ifsp.locacaolivros.Dal.DaoNotificacao;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CadNotificacao {

    // O Spring injeta TODAS as classes que implementam Notificador
    private final List<Notificador> notificadores;
    private final DaoNotificacao daoNotificacao;

    public CadNotificacao(List<Notificador> notificadores, DaoNotificacao daoNotificacao) {
        this.notificadores = notificadores;
        this.daoNotificacao = daoNotificacao;
    }

    /** POLIMORFISMO: a mesma chamada enviar() executa um comportamento diferente em cada notificador. */
    public void notificar(Usuario usuario, Notificacao.Tipo tipo, String mensagem) {
        for (Notificador notificador : notificadores) {
            notificador.enviar(usuario, tipo, mensagem);
        }
    }

    public List<Notificacao> listarDoUsuario(Usuario usuario) {
        return daoNotificacao.findByUsuarioIdOrderByDataHoraDesc(usuario.getId());
    }

    @Transactional
    public Notificacao marcarComoLida(Long id, Usuario usuario) {
        Notificacao notificacao = daoNotificacao.findById(id)
                .filter(n -> n.getUsuario().getId().equals(usuario.getId()))
                .orElseThrow(() -> new NaoEncontradoException("Notificacao nao encontrada"));
        notificacao.marcarComoLida();
        return notificacao;
    }
}
