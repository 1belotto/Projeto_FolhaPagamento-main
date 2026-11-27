package com.fapa.folha.config;

import com.fapa.folha.model.Usuario;
import com.fapa.folha.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UsuarioDetailsService implements UserDetailsService {
    private final UsuarioRepository repo;

    @Override
    public UserDetails loadUserByUsername(String username) {
        Usuario u = repo.findByNomeUsuario(username).orElseThrow(() -> new UsernameNotFoundException(username));
        return User.withUsername(u.getNomeUsuario()).password(u.getSenhaHash())
                .roles(u.getPerfil().name()).disabled(!u.isAtivo()).build();
    }
}
