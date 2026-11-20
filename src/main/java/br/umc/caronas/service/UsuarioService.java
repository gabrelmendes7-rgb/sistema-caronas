package br.umc.caronas.service;

import br.umc.caronas.dto.CadastroUsuarioForm;
import br.umc.caronas.dto.PerfilForm;
import br.umc.caronas.exception.RegraNegocioException;
import br.umc.caronas.model.Perfil;
import br.umc.caronas.model.Usuario;
import br.umc.caronas.repository.UsuarioRepository;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.springframework.http.HttpStatus.UNAUTHORIZED;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarios;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarios, PasswordEncoder passwordEncoder) {
        this.usuarios = usuarios;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public Usuario cadastrar(CadastroUsuarioForm form) {
        String email = form.getEmail().trim().toLowerCase();
        String cpf = apenasDigitos(form.getCpf());
        String ra = form.getRa().trim();

        if (usuarios.existsByEmail(email)) {
            throw new RegraNegocioException("E-mail já cadastrado");
        }
        if (usuarios.existsByCpf(cpf)) {
            throw new RegraNegocioException("CPF já cadastrado");
        }
        if (usuarios.existsByRa(ra)) {
            throw new RegraNegocioException("RA já cadastrado");
        }

        Usuario usuario = new Usuario();
        usuario.setNome(form.getNome().trim());
        usuario.setEmail(email);
        usuario.setSenha(passwordEncoder.encode(form.getSenha()));
        usuario.setCpf(cpf);
        usuario.setRa(ra);
        usuario.setCurso(form.getCurso().trim());
        usuario.setAvaliacao(5.0);
        usuario.setPerfil(Perfil.USUARIO);
        return usuarios.save(usuario);
    }

    @Transactional
    public void atualizarPerfil(Usuario usuario, PerfilForm form, String novaSenha) {
        usuario.setNome(form.getNome().trim());
        usuario.setCurso(form.getCurso().trim());
        if (novaSenha != null) {
            usuario.setSenha(passwordEncoder.encode(novaSenha));
        }
        usuarios.save(usuario);
    }

    public boolean senhaConfere(Usuario usuario, String senhaInformada) {
        return senhaInformada != null
                && !senhaInformada.isBlank()
                && passwordEncoder.matches(senhaInformada, usuario.getSenha());
    }

    @Transactional(readOnly = true)
    public List<Usuario> listarTodos() {
        return usuarios.findAll();
    }

    @Transactional(readOnly = true)
    public Usuario usuarioLogado() {
        Authentication autenticacao = SecurityContextHolder.getContext().getAuthentication();
        if (autenticacao == null
                || !autenticacao.isAuthenticated()
                || autenticacao instanceof AnonymousAuthenticationToken) {
            throw new ResponseStatusException(UNAUTHORIZED, "Faça login para continuar");
        }
        return usuarios.findByEmail(autenticacao.getName())
                .orElseThrow(() -> new ResponseStatusException(UNAUTHORIZED, "Usuário não encontrado"));
    }

    public boolean emailEmUso(String email) {
        return usuarios.existsByEmail(email.trim().toLowerCase());
    }

    public boolean cpfEmUso(String cpf) {
        return usuarios.existsByCpf(apenasDigitos(cpf));
    }

    public boolean raEmUso(String ra) {
        return usuarios.existsByRa(ra.trim());
    }

    private String apenasDigitos(String valor) {
        return valor == null ? "" : valor.replaceAll("\\D", "");
    }
}
