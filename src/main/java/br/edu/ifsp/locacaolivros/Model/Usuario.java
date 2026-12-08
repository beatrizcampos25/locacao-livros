package br.edu.ifsp.locacaolivros.Model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

/**
 * RF01/RF02/RF03 - Usuario do sistema.
 * ENCAPSULAMENTO: atributos privados; so da para mudar pelos metodos publicos.
 */
@Entity
public class Usuario extends EntidadeBase {

    private String nome;

    @Column(unique = true)
    private String email;

    @JsonIgnore // a senha nunca aparece nas respostas da API
    private String senha;

    private String telefone;

    @Enumerated(EnumType.STRING)
    private Perfil perfil;

    @Embedded
    private Endereco endereco;

    protected Usuario() {
        // construtor vazio exigido pelo JPA
    }

    public Usuario(String nome, String email, String senhaCriptografada, Perfil perfil) {
        this.nome = nome;
        this.email = email;
        this.senha = senhaCriptografada;
        this.perfil = perfil;
    }

    /** RF02 - atualiza os dados pessoais. */
    public void atualizarDados(String nome, String telefone, Endereco endereco) {
        this.nome = nome;
        this.telefone = telefone;
        this.endereco = endereco;
    }

    public void alterarPerfil(Perfil novoPerfil) {
        this.perfil = novoPerfil;
    }

    public String getNome() { return nome; }
    public String getEmail() { return email; }
    public String getSenha() { return senha; }
    public String getTelefone() { return telefone; }
    public Perfil getPerfil() { return perfil; }
    public Endereco getEndereco() { return endereco; }
}
