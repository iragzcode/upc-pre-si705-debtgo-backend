package com.empresa.application.services.impl;

import com.empresa.application.services.AuthService;
import com.empresa.domain.exception.BusinessRuleException;
import com.empresa.domain.exception.ResourceNotFoundException;
import com.empresa.domain.model.Opcion;
import com.empresa.domain.model.Rol;
import com.empresa.domain.model.Ubigeo;
import com.empresa.domain.model.Usuario;
import com.empresa.infrastructure.repositories.RolRepository;
import com.empresa.infrastructure.repositories.UbigeoRepository;
import com.empresa.infrastructure.repositories.UsuarioRepository;
import com.empresa.infrastructure.security.JwtProvider;
import com.empresa.infrastructure.security.UsuarioPrincipal;
import com.empresa.interfaces.dto.auth.AuthResponseDTO;
import com.empresa.interfaces.dto.auth.OpcionMenuDTO;
import com.empresa.interfaces.dto.auth.SignInRequestDTO;
import com.empresa.interfaces.dto.auth.SignUpRequestDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private static final String DEFAULT_ROLE_NAME = "Cliente Estándar";

    private final AuthenticationManager authenticationManager;
    private final JwtProvider jwtProvider;
    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final UbigeoRepository ubigeoRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional(readOnly = true)
    public AuthResponseDTO signIn(SignInRequestDTO request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getLogin().trim(), request.getPassword())
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);

        String jwt = jwtProvider.generateToken(authentication);
        UsuarioPrincipal principal = (UsuarioPrincipal) authentication.getPrincipal();

        Usuario usuario = usuarioRepository.findByLogin(principal.getLogin())
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));

        return buildAuthResponse(jwt, usuario);
    }

    @Override
    @Transactional
    public AuthResponseDTO signUp(SignUpRequestDTO request) {
        String login = request.getLogin().trim();
        String correo = request.getCorreo().trim();
        String dni = request.getDni().trim();

        if (usuarioRepository.existsByLoginIgnoreCase(login)) {
            throw new BusinessRuleException("El login '" + login + "' ya se encuentra registrado");
        }
        if (usuarioRepository.existsByDni(dni)) {
            throw new BusinessRuleException("El DNI '" + dni + "' ya se encuentra registrado");
        }
        if (usuarioRepository.existsByCorreoIgnoreCase(correo)) {
            throw new BusinessRuleException("El correo '" + correo + "' ya se encuentra registrado");
        }

        Ubigeo ubigeo = ubigeoRepository.findById(request.getIdUbigeo().trim())
                .orElseThrow(() -> new ResourceNotFoundException("Ubigeo no encontrado con código: " + request.getIdUbigeo()));

        Rol rolInicial = rolRepository.findByNombreIgnoreCase(DEFAULT_ROLE_NAME)
                .or(() -> rolRepository.findById(3))
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró el rol inicial en base de datos"));

        Usuario usuario = new Usuario();
        usuario.setNombres(request.getNombres().trim());
        usuario.setApellidos(request.getApellidos().trim());
        usuario.setDni(dni);
        usuario.setLogin(login);
        usuario.setPassword(passwordEncoder.encode(request.getPassword()));
        usuario.setCorreo(correo);
        usuario.setFechaRegistro(LocalDate.now());
        usuario.setFechaNacimiento(request.getFechaNacimiento());
        usuario.setDireccion(request.getDireccion().trim());
        usuario.setUbigeo(ubigeo);
        usuario.setEstado("Activo");
        usuario.setRoles(new HashSet<>(Set.of(rolInicial)));

        Usuario guardado = usuarioRepository.save(usuario);

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(login, request.getPassword())
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtProvider.generateToken(authentication);

        return buildAuthResponse(jwt, guardado);
    }

    private AuthResponseDTO buildAuthResponse(String jwt, Usuario usuario) {
        List<String> roles = new ArrayList<>();
        Map<Integer, OpcionMenuDTO> opcionesMap = new TreeMap<>();

        if (usuario.getRoles() != null) {
            for (Rol rol : usuario.getRoles()) {
                if ("Activo".equalsIgnoreCase(rol.getEstado())) {
                    roles.add(rol.getNombre());
                    if (rol.getOpciones() != null) {
                        for (Opcion opcion : rol.getOpciones()) {
                            if ("Activo".equalsIgnoreCase(opcion.getEstado())) {
                                opcionesMap.putIfAbsent(opcion.getIdOpcion(), OpcionMenuDTO.builder()
                                        .idOpcion(opcion.getIdOpcion())
                                        .nombre(opcion.getNombre())
                                        .ruta(opcion.getRuta())
                                        .tipo(opcion.getTipo())
                                        .build());
                            }
                        }
                    }
                }
            }
        }

        return AuthResponseDTO.builder()
                .token(jwt)
                .type("Bearer")
                .idUsuario(usuario.getIdUsuario())
                .login(usuario.getLogin())
                .nombreCompleto(usuario.getNombreCompleto())
                .correo(usuario.getCorreo())
                .roles(roles)
                .opciones(new ArrayList<>(opcionesMap.values()))
                .build();
    }
}
