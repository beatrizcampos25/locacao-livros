package br.edu.ifsp.locacaolivros.Model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

/**
 * RF04 - A OBRA (titulo, autor...). As copias fisicas/digitais sao a classe Exemplar.
 * A quantidade de exemplares e calculada contando os Exemplar de cada Livro.
 */
@Entity
public class Livro extends EntidadeBase {

    private String titulo;
    private String autor;
    private String editora;
    private Integer anoPublicacao;

    @Column(unique = true)
    private String isbn;

    @Column(length = 2000)
    private String sinopse;

    private String capaUrl;
    private String categoria;

    @Enumerated(EnumType.STRING)
    private Formato formato;

    public enum Formato { FISICO, DIGITAL }

    protected Livro() {
    }

    public Livro(String titulo, String autor, String editora, Integer anoPublicacao, String isbn,
                 String sinopse, String capaUrl, String categoria, Formato formato) {
        atualizar(titulo, autor, editora, anoPublicacao, isbn, sinopse, capaUrl, categoria, formato);
    }

    public void atualizar(String titulo, String autor, String editora, Integer anoPublicacao, String isbn,
                          String sinopse, String capaUrl, String categoria, Formato formato) {
        this.titulo = titulo;
        this.autor = autor;
        this.editora = editora;
        this.anoPublicacao = anoPublicacao;
        this.isbn = isbn;
        this.sinopse = sinopse;
        this.capaUrl = capaUrl;
        this.categoria = categoria;
        this.formato = formato;
    }

    public String getTitulo() { return titulo; }
    public String getAutor() { return autor; }
    public String getEditora() { return editora; }
    public Integer getAnoPublicacao() { return anoPublicacao; }
    public String getIsbn() { return isbn; }
    public String getSinopse() { return sinopse; }
    public String getCapaUrl() { return capaUrl; }
    public String getCategoria() { return categoria; }
    public Formato getFormato() { return formato; }
}
