package br.edu.ifsp.locacaolivros;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/** Ponto de partida: rode esta classe (Run As > Spring Boot App) e a API sobe em http://localhost:8080 */
@SpringBootApplication
@EnableScheduling // liga as tarefas automaticas (@Scheduled) das notificacoes
public class LocacaoLivrosApplication {

    public static void main(String[] args) {
        SpringApplication.run(LocacaoLivrosApplication.class, args);
    }
}
