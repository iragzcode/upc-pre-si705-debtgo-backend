package com.empresa.infrastructure.security;

import com.empresa.domain.exception.ResourceNotFoundException;
import com.empresa.domain.model.Usuario;
import com.empresa.infrastructure.repositories.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * Provee de manera segura el identificador y entidad del usuario autenticado
 * directamente desde el {@link SecurityContextHolder}.
 */
@Component
@RequiredArgsConstructor
public class AuthenticatedUserProvider {

    private final UsuarioRepository usuarioRepository;

    public Integer getCurrentUserId() {
        return getCurrentPrincipal().getIdUsuario();
    }

    public Usuario getCurrentUser() {
        Integer userId = getCurrentUserId();
        return usuarioRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario autenticado no encontrado con id: " + userId));
    }

    public boolean isAdmin() {
        return getCurrentPrincipal().getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMINISTRADOR".equals(a.getAuthority()));
    }

    private UsuarioPrincipal getCurrentPrincipal() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || !(authentication.getPrincipal() instanceof UsuarioPrincipal principal)) {
            throw new AuthenticationCredentialsNotFoundException("No existe un usuario autenticado en el contexto de seguridad");
        }
        return principal;
    }
}
