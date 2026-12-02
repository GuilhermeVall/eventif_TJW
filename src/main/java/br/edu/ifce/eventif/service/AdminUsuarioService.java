package br.edu.ifce.eventif.service;

import br.edu.ifce.eventif.config.DataLoader;
import br.edu.ifce.eventif.model.Perfil;
import br.edu.ifce.eventif.model.Usuario;
import br.edu.ifce.eventif.repository.PerfilRepository;
import br.edu.ifce.eventif.repository.UsuarioRepository;
import br.edu.ifce.eventif.service.dto.AdminUsuarioResumo;
import br.edu.ifce.eventif.service.exception.RecursoNaoEncontradoException;
import br.edu.ifce.eventif.service.exception.RegraDeNegocioException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// Camada de serviço para gestão de usuários e papel ROLE_ORGANIZADOR pelo administrador (RF04 / RT01)
@Service
public class AdminUsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PerfilRepository perfilRepository;

    public AdminUsuarioService(UsuarioRepository usuarioRepository, PerfilRepository perfilRepository) {
        this.usuarioRepository = usuarioRepository;
        this.perfilRepository = perfilRepository;
    }

    // Lista todos os usuários já com perfis carregados e flag de organizador pronta para a view
    @Transactional(readOnly = true)
    public List<AdminUsuarioResumo> listarUsuariosResumo() {
        return usuarioRepository.findAllByOrderByNomeAsc().stream()
                .map(usuario -> {
                    List<String> nomesPerfis = usuario.getPerfis().stream()
                            .map(Perfil::getNome)
                            .sorted()
                            .toList();
                    boolean organizador = nomesPerfis.contains(DataLoader.ROLE_ORGANIZADOR);
                    return new AdminUsuarioResumo(usuario, organizador, nomesPerfis);
                })
                .toList();
    }

    // RF04: concede o papel ROLE_ORGANIZADOR ao usuário selecionado
    @Transactional
    public Usuario concederOrganizador(Long usuarioId) {
        Usuario usuario = buscarPorId(usuarioId);
        Perfil perfilOrganizador = buscarPerfil(DataLoader.ROLE_ORGANIZADOR);

        boolean jaOrganizador = usuario.getPerfis().stream()
                .anyMatch(p -> DataLoader.ROLE_ORGANIZADOR.equals(p.getNome()));
        if (jaOrganizador) {
            throw new RegraDeNegocioException("O usuário " + usuario.getNome() + " já possui o perfil de organizador.");
        }

        usuario.getPerfis().add(perfilOrganizador);
        return usuarioRepository.save(usuario);
    }

    // RF04: remove o papel ROLE_ORGANIZADOR do usuário selecionado (garante que ele não fique sem nenhum perfil)
    @Transactional
    public Usuario revogarOrganizador(Long usuarioId) {
        Usuario usuario = buscarPorId(usuarioId);

        boolean removido = usuario.getPerfis().removeIf(p -> DataLoader.ROLE_ORGANIZADOR.equals(p.getNome()));
        if (!removido) {
            throw new RegraDeNegocioException("O usuário " + usuario.getNome() + " não possui o perfil de organizador.");
        }

        // Evita deixar uma conta sem nenhum perfil caso fosse exclusivamente organizador
        if (usuario.getPerfis().isEmpty()) {
            usuario.getPerfis().add(buscarPerfil(DataLoader.ROLE_PARTICIPANTE));
        }

        return usuarioRepository.save(usuario);
    }

    private Usuario buscarPorId(Long usuarioId) {
        return usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado."));
    }

    private Perfil buscarPerfil(String nomePerfil) {
        return perfilRepository.findByNome(nomePerfil)
                .orElseThrow(() -> new IllegalStateException(
                        "Perfil " + nomePerfil + " não encontrado. Verifique a carga inicial (DataLoader)."));
    }
}
