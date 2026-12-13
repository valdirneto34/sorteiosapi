package io.github.valdirneto34.sorteiosapi.infra.security;

import io.github.valdirneto34.sorteiosapi.domain.entity.Usuario;
import io.github.valdirneto34.sorteiosapi.infra.repository.UsuarioRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
@RequiredArgsConstructor
public class SecurityFilter extends OncePerRequestFilter {

    private final TokenService tokenService;
    private final UsuarioRepository usuarioRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String token = recuperarToken(request);

        if (token != null) {
            tokenService.validarToken(token)
                    .flatMap(usuarioRepository::findByEmail)
                    .filter(Usuario::isAtivo)
                    .ifPresent(usuario -> {
                        var autoridades = List.of(new SimpleGrantedAuthority("ROLE_" + usuario.getPapel().name()));
                        var autenticacao = new UsernamePasswordAuthenticationToken(usuario, null, autoridades);
                        SecurityContextHolder.getContext().setAuthentication(autenticacao);
                    });
        }

        filterChain.doFilter(request, response);
    }

    private String recuperarToken(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            return null;
        }
        return header.substring(7);
    }
}