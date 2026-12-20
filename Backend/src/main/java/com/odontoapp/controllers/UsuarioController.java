package com.odontoapp.controllers;

import com.odontoapp.dto.user.UsuarioRequestDTO;
import com.odontoapp.dto.user.UsuarioResponseDTO;
import com.odontoapp.services.UsuarioService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('ROLE_administrador')")
public class UsuarioController {

    private final UsuarioService service;

    // ---------------------------------------------------------
    // CREAR USUARIO ADMINISTRADOR
    // ---------------------------------------------------------

    @PostMapping
    public ResponseEntity<UsuarioResponseDTO> crear(
            @RequestBody UsuarioRequestDTO dto) {

        return ResponseEntity.status(201)
                .body(service.crearUsuario(dto));
    }

    // ---------------------------------------------------------
    // CONSULTAR USUARIO POR ID
    // ---------------------------------------------------------

    @GetMapping("/{id}")
    public ResponseEntity<UsuarioResponseDTO> obtener(
            @PathVariable Integer id) {

        return ResponseEntity.ok(service.obtenerPorId(id));
    }

    // ---------------------------------------------------------
    // LISTAR USUARIOS
    // ---------------------------------------------------------

    @GetMapping
    public ResponseEntity<List<UsuarioResponseDTO>> listar() {

        return ResponseEntity.ok(service.listarTodos());
    }

    // ---------------------------------------------------------
    // ACTUALIZAR USUARIO
    // ---------------------------------------------------------

    @PutMapping("/{id}")
    public ResponseEntity<UsuarioResponseDTO> actualizar(
            @PathVariable Integer id,
            @RequestBody UsuarioRequestDTO dto) {

        return ResponseEntity.ok(
                service.actualizarUsuario(id, dto)
        );
    }

    // ---------------------------------------------------------
    // DAR DE BAJA A UN USUARIO
    // ---------------------------------------------------------

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
            @PathVariable Integer id) {

        service.eliminarUsuario(id);

        return ResponseEntity.noContent().build();
    }
}
