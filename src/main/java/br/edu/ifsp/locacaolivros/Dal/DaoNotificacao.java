package br.edu.ifsp.locacaolivros.Dal;

import br.edu.ifsp.locacaolivros.Model.Notificacao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DaoNotificacao extends JpaRepository<Notificacao, Long> {

    List<Notificacao> findByUsuarioIdOrderByDataHoraDesc(Long usuarioId);
}
