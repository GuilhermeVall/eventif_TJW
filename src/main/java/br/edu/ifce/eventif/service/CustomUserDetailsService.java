package br.edu.ifce.eventif.service;

import br.edu.ifce.eventif.model.Usuario;
import br.edu.ifce.eventif.repository.UsuarioRepository;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

// Carrega o usuário pelo e-mail (login) e converte os perfis em authorities do Spring Security (RS02)
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    public CustomUserDetailsService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    // readOnly + transação aberta: Usuario.perfis é LAZY e precisa ser lido dentro da sessão do Hibernate
    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        String emailNormalizado = (email != null) ? email.trim().toLowerCase(Locale.ROOT) : "";

        Usuario usuario = usuarioRepository.findByEmail(emailNormalizado)
                .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado: " + emailNormalizado));

        // O nome do Perfil já é salvo com prefixo ROLE_ (ex.: ROLE_ADMIN), então é usado exatamente como está;
        // assim hasRole("ADMIN") do SecurityConfig casa com a authority "ROLE_ADMIN"
        List<GrantedAuthority> authorities = usuario.getPerfis().stream()
                .map(perfil -> (GrantedAuthority) new SimpleGrantedAuthority(perfil.getNome()))
                .toList();

        // disabled(!ativo): usuário inativo falha na autenticação com DisabledException
        return User.withUsername(usuario.getEmail())
                .password(usuario.getSenha())
                .authorities(authorities)
                .disabled(!usuario.isAtivo())
                .build();
    }
}
