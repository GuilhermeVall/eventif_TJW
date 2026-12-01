package br.edu.ifce.eventif.service;

import br.edu.ifce.eventif.config.DataLoader;
import br.edu.ifce.eventif.dto.CadastroUsuarioDTO;
import br.edu.ifce.eventif.exception.EmailJaCadastradoException;
import br.edu.ifce.eventif.model.Perfil;
import br.edu.ifce.eventif.model.Usuario;
import br.edu.ifce.eventif.repository.PerfilRepository;
import br.edu.ifce.eventif.repository.UsuarioRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

// Regras de negócio de usuários (RT01): o controller apenas delega para esta classe
@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PerfilRepository perfilRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository,
                          PerfilRepository perfilRepository,
                          PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.perfilRepository = perfilRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // RF01: cadastro público sempre cria um PARTICIPANTE ativo, com senha em BCrypt
    @Transactional
    public Usuario cadastrarParticipante(CadastroUsuarioDTO dto) {
        String email = dto.getEmail().trim().toLowerCase(Locale.ROOT);

        // RN01: e-mail único
        if (usuarioRepository.existsByEmail(email)) {
            throw new EmailJaCadastradoException(email);
        }

        Perfil perfilParticipante = perfilRepository.findByNome(DataLoader.ROLE_PARTICIPANTE)
                .orElseThrow(() -> new IllegalStateException(
                        "Perfil " + DataLoader.ROLE_PARTICIPANTE + " não encontrado. Verifique a carga inicial (DataLoader)."));

        Usuario usuario = new Usuario(
                dto.getNome().trim(),
                email,
                passwordEncoder.encode(dto.getSenha()),
                true);
        usuario.getPerfis().add(perfilParticipante);

        try {
            // saveAndFlush força o INSERT aqui, cobrindo a condição de corrida de dois cadastros simultâneos com o mesmo e-mail
            return usuarioRepository.saveAndFlush(usuario);
        } catch (DataIntegrityViolationException e) {
            throw new EmailJaCadastradoException(email);
        }
    }
}
