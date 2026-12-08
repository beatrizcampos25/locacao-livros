package br.edu.ifsp.locacaolivros.BLL;

import br.edu.ifsp.locacaolivros.Dal.DaoUsuario;
import br.edu.ifsp.locacaolivros.Model.Endereco;
import br.edu.ifsp.locacaolivros.Model.Perfil;
import br.edu.ifsp.locacaolivros.Model.Usuario;
import br.edu.ifsp.locacaolivros.dto.AtualizarPerfilRequest;
import br.edu.ifsp.locacaolivros.dto.CadastroUsuarioRequest;
import br.edu.ifsp.locacaolivros.dto.LoginRequest;
import br.edu.ifsp.locacaolivros.exception.NaoAutenticadoException;
import br.edu.ifsp.locacaolivros.exception.NaoEncontradoException;
import br.edu.ifsp.locacaolivros.exception.RegraNegocioException;
import br.edu.ifsp.locacaolivros.exception.SemPermissaoException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

@Service
public class CadUsuario {

    private final DaoUsuario daoUsuario;
    // Criptografa as senhas antes de salvar (nunca guardar senha pura no banco)
    private final BCryptPasswordEncoder criptografia = new BCryptPasswordEncoder();

    public CadUsuario(DaoUsuario daoUsuario) {
        this.daoUsuario = daoUsuario;
    }

    /**
     * RF01 - cadastro de usuario. A senha e salva criptografada (BCrypt).
     * RF03 - o PRIMEIRO usuario cadastrado no sistema vira ADMIN; os demais nascem como CLIENTE.
     * Depois o ADMIN pode promover alguem a OPERADOR em PUT /usuarios/{id}/permissao.
     */
    @Transactional
    public Usuario cadastrar(CadastroUsuarioRequest dados) {
        if (daoUsuario.existsByEmail(dados.email())) {
            throw new RegraNegocioException("Ja existe usuario com este e-mail");
        }
        Perfil perfil = (daoUsuario.count() == 0) ? Perfil.ADMIN : Perfil.CLIENTE;
        Usuario usuario = new Usuario(dados.nome(), dados.email(), criptografia.encode(dados.senha()), perfil);
        usuario.atualizarDados(dados.nome(), dados.telefone(), null);
        return daoUsuario.save(usuario);
    }

    /** RF01 - login: confere e-mail e senha e devolve o usuario (com o id que sera usado nas proximas requisicoes). */
    public Usuario login(LoginRequest dados) {
        return daoUsuario.findByEmail(dados.email())
                .filter(u -> criptografia.matches(dados.senha(), u.getSenha()))
                .orElseThrow(() -> new NaoAutenticadoException("E-mail ou senha incorretos"));
    }

    /**
     * RF01 - descobre quem esta fazendo a requisicao pelo id enviado na URL.
     * Sem usuarioId, ou com um id que nao existe = 401.
     */
    public Usuario autenticar(Long usuarioId) {
        if (usuarioId == null) {
            throw new NaoAutenticadoException("Faca login e informe seu id na URL (ex.: ?usuarioId=3)");
        }
        return daoUsuario.findById(usuarioId)
                .orElseThrow(() -> new NaoAutenticadoException("Usuario " + usuarioId + " nao existe"));
    }

    /** RF03 - controle de permissoes: se o perfil do usuario nao estiver na lista = 403. */
    public void exigirPerfil(Usuario usuario, Perfil... perfisPermitidos) {
        if (!Arrays.asList(perfisPermitidos).contains(usuario.getPerfil())) {
            throw new SemPermissaoException("Acesso permitido apenas para: " + Arrays.toString(perfisPermitidos));
        }
    }

    public Usuario buscarPorId(Long id) {
        return daoUsuario.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Usuario " + id + " nao encontrado"));
    }

    public List<Usuario> listarTodos() {
        return daoUsuario.findAll();
    }

    /** RF02 - atualiza dados pessoais e endereco. */
    @Transactional
    public Usuario atualizarPerfil(Usuario usuario, AtualizarPerfilRequest dados) {
        Endereco endereco = new Endereco(dados.rua(), dados.numero(), dados.cidade(), dados.estado(), dados.cep());
        usuario.atualizarDados(dados.nome(), dados.telefone(), endereco);
        return daoUsuario.save(usuario);
    }

    /** RF03 - o ADMIN muda o perfil de um usuario. */
    @Transactional
    public Usuario alterarPermissao(Long id, Perfil perfil) {
        Usuario usuario = buscarPorId(id);
        usuario.alterarPerfil(perfil);
        return daoUsuario.save(usuario);
    }
}
