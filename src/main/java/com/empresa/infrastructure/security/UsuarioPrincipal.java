package com.empresa.infrastructure.security;

import com.empresa.domain.model.Opcion;
import com.empresa.domain.model.Rol;
import com.empresa.domain.model.Usuario;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.text.Normalizer;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Implementación de {@link UserDetails} que encapsula al usuario autenticado,
 * sus roles normalizados ({@code ROLE_*}) y opciones de menú activas.
 */
@Getter
@AllArgsConstructor
public class UsuarioPrincipal implements UserDetails {

    private final Integer idUsuario;
    private final String login;
    private final String password;
    private final String nombreCompleto;
    private final String correo;
    private final Collection<? extends GrantedAuthority> authorities;
    private final boolean enabled;

    public static UsuarioPrincipal build(Usuario usuario) {
        Set<GrantedAuthority> authorities = new LinkedHashSet<>();

        if (usuario.getRoles() != null) {
            for (Rol rol : usuario.getRoles()) {
                if ("Activo".equalsIgnoreCase(rol.getEstado())) {
                    authorities.add(new SimpleGrantedAuthority("ROLE_" + normalizeAuthority(rol.getNombre())));
                    if (rol.getOpciones() != null) {
                        for (Opcion opcion : rol.getOpciones()) {
                            if ("Activo".equalsIgnoreCase(opcion.getEstado())) {
                                authorities.add(new SimpleGrantedAuthority("PERMISO_" + normalizeAuthority(opcion.getNombre())));
                            }
                        }
                    }
                }
            }
        }

        boolean enabled = "Activo".equalsIgnoreCase(usuario.getEstado());

        return new UsuarioPrincipal(
                usuario.getIdUsuario(),
                usuario.getLogin(),
                usuario.getPassword(),
                usuario.getNombreCompleto(),
                usuario.getCorreo(),
                authorities,
                enabled
        );
    }

    public static String normalizeAuthority(String raw) {
        if (raw == null) {
            return "";
        }
        String normalized = Normalizer.normalize(raw.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return normalized.toUpperCase()
                .replaceAll("[^A-Z0-9]+", "_")
                .replaceAll("^_+|_+$", "");
    }

    @Override
    public String getUsername() {
        return login;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }
}
