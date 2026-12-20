package com.odontoapp.repositories;

import com.odontoapp.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {
    Optional<Usuario> findByNombreUsuario(String nombreUsuario);
    Optional<Usuario> findByDocumento(String documento);
    boolean existsByDocumento(String documento);
    // Un correo puede estar asociado a varios usuarios.
    List<Usuario> findByCorreo(String correo);
}