package com.odontoapp.controllers;

import com.odontoapp.dto.auth.*;
import com.odontoapp.entity.Usuario;
import com.odontoapp.repositories.UsuarioRepository;
import com.odontoapp.security.JwtService;

import lombok.RequiredArgsConstructor;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UsuarioRepository usuarioRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @PostMapping("/login")
    public LoginResponse login(@RequestBody LoginRequest request) {

        // 1. Validar que se hayan enviado las credenciales.
        if (request == null
                || request.getDocumento() == null
                || request.getDocumento().isBlank()
                || request.getPassword() == null
                || request.getPassword().isBlank()) {

            throw new BadCredentialsException(
                    "Documento o contraseña incorrectos"
            );
        }

        // 2. Buscar usuario por documento.
        Usuario user = usuarioRepo.findByDocumento(
                request.getDocumento().trim()
        ).orElseThrow(() ->
                new BadCredentialsException(
                        "Documento o contraseña incorrectos"
                )
        );

        // 3. Impedir el acceso a usuarios inactivos.
        if (!Boolean.TRUE.equals(user.getEstado())) {
            throw new DisabledException(
                    "La cuenta se encuentra inactiva"
            );
        }

        // 4. Verificar contraseña mediante BCrypt.
        if (!passwordEncoder.matches(
                request.getPassword(),
                user.getClave())) {

            throw new BadCredentialsException(
                    "Documento o contraseña incorrectos"
            );
        }

        // 5. Obtener el rol mediante UsuarioRol.
        String nombreRol = user.getUsuarioRol() != null
                && user.getUsuarioRol().getRol() != null
                ? user.getUsuarioRol().getRol().getNombre()
                : null;

        if (nombreRol == null || nombreRol.isBlank()) {
            throw new AuthenticationServiceException(
                    "El usuario no tiene un rol asignado"
            );
        }

        // 6. Generar JWT.
        String token = jwtService.generateToken(
                user.getDocumento(),
                nombreRol
        );

        // 7. Devolver respuesta al frontend.
        return new LoginResponse(
                token,
                nombreRol,
                user.getNombres(),
                user.getIdUsuario()
        );
    }
}
