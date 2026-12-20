package com.odontoapp.security;

import com.odontoapp.entity.Usuario;
import com.odontoapp.repositories.UsuarioRepository;
import com.odontoapp.repositories.RolPermisoRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepo;
    private final RolPermisoRepository rolPermisoRepo;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String documento)
            throws UsernameNotFoundException {

        Usuario usuario = usuarioRepo.findByDocumento(documento)
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "Usuario no encontrado"));

        // Obtener el rol del usuario.
        String nombreRol = usuario.getUsuarioRol() != null
                && usuario.getUsuarioRol().getRol() != null
                ? usuario.getUsuarioRol().getRol().getNombre()
                : null;

        if (nombreRol == null || nombreRol.isBlank()) {
            throw new UsernameNotFoundException(
                    "El usuario no tiene un rol asignado");
        }

        // Crear la lista de autoridades.
        List<SimpleGrantedAuthority> authorities = new ArrayList<>();

        // Agregar la autoridad correspondiente al rol.
        authorities.add(
                new SimpleGrantedAuthority("ROLE_" + nombreRol)
        );

        // Obtener el identificador del rol.
        Integer idRol = usuario.getUsuarioRol()
                .getRol()
                .getIdRol();

        // Consultar únicamente las asociaciones y permisos activos.
        rolPermisoRepo
                .findByRol_IdRolAndActivoTrueAndPermiso_EstadoTrue(idRol)
                .forEach(rolPermiso -> {

                    String codigoPermiso = rolPermiso
                            .getPermiso()
                            .getCodigo();

                    authorities.add(
                            new SimpleGrantedAuthority(codigoPermiso)
                    );
                });

        // Construir el usuario para Spring Security.
        return User.builder()
                .username(usuario.getDocumento())
                .password(usuario.getClave())
                .authorities(authorities)
                .disabled(!Boolean.TRUE.equals(usuario.getEstado()))
                .build();
    }
}
