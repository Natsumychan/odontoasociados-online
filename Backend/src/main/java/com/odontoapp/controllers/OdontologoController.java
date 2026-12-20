package com.odontoapp.controllers;

import com.odontoapp.dto.user.*;
import com.odontoapp.services.OdontologoService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/odontologos")
@RequiredArgsConstructor
public class OdontologoController {

    private final OdontologoService odontologoService;

    // ---------------------------------------------------------
    // CREAR ODONTÓLOGO VINCULANDO UN USUARIO EXISTENTE
    // ---------------------------------------------------------

    @PostMapping("/link")
    @PreAuthorize("hasAuthority('ROLE_administrador')")
    public ResponseEntity<OdontologoDTO> crearVinculado(
            @RequestBody CreateOdontologoLinkUserRequest request) {

        OdontologoDTO created =
                odontologoService.crearOdontologoVinculado(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(created);
    }

    // ---------------------------------------------------------
    // CREAR ODONTÓLOGO CON UNA CUENTA NUEVA
    // ---------------------------------------------------------

    @PostMapping
    @PreAuthorize("hasAuthority('ROLE_administrador')")
    public ResponseEntity<OdontologoDTO> crearConUsuario(
            @RequestBody CreateOdontologoRequest request) {

        OdontologoDTO created =
                odontologoService.crearOdontologoConUsuario(
                        request.getUsuario(),
                        request.getOdontologo()
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(created);
    }

    // ---------------------------------------------------------
    // CONSULTAR ODONTÓLOGO POR ID
    // ---------------------------------------------------------

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_administrador')")
    public ResponseEntity<OdontologoDTO> obtener(
            @PathVariable Integer id) {

        return ResponseEntity.ok(
                odontologoService.obtenerPorId(id)
        );
    }

    // ---------------------------------------------------------
    // LISTAR ODONTÓLOGOS
    // ---------------------------------------------------------

    @GetMapping
    @PreAuthorize("hasAuthority('ROLE_administrador')")
    public ResponseEntity<List<OdontologoDTO>> listar() {

        return ResponseEntity.ok(
                odontologoService.listarTodos()
        );
    }

    // ---------------------------------------------------------
    // ACTUALIZAR ODONTÓLOGO
    // ---------------------------------------------------------

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_administrador')")
    public ResponseEntity<OdontologoDTO> actualizar(
            @PathVariable Integer id,
            @RequestBody OdontologoDTO dto) {

        return ResponseEntity.ok(
                odontologoService.actualizar(id, dto)
        );
    }

    // ---------------------------------------------------------
    // DAR DE BAJA A UN ODONTÓLOGO
    // ---------------------------------------------------------

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_administrador')")
    public ResponseEntity<Void> eliminar(
            @PathVariable Integer id) {

        odontologoService.eliminar(id);

        return ResponseEntity.noContent().build();
    }
}
