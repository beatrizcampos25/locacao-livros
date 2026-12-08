package br.edu.ifsp.locacaolivros.Dal;

import br.edu.ifsp.locacaolivros.Model.Livro;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DaoLivro extends JpaRepository<Livro, Long> {

    /** RF06 - busca por parte do titulo, sem diferenciar maiusculas/minusculas. */
    List<Livro> findByTituloContainingIgnoreCase(String titulo);

    List<Livro> findByCategoriaIgnoreCase(String categoria);

    boolean existsByIsbn(String isbn);
}
