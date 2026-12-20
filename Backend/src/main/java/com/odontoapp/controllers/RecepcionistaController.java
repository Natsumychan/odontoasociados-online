package com.odontoapp.controllers;

import com.odontoapp.dto.user.CreateRecepcionistaRequest;
import com.odontoapp.dto.user.RecepcionistaDTO;
import com.odontoapp.services.RecepcionistaService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recepcionistas")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('ROLE_administrador')")
public class RecepcionistaController {

    private final RecepcionistaService recepcionistaService;

    // Crear recepcionista.
    @PostMapping
    public ResponseEntity<RecepcionistaDTO> crear(
            @RequestBody CreateRecepcionistaRequest request) {

        RecepcionistaDTO creado =
                recepcionistaService.crear(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(creado);
    }

    // Consultar recepcionista por ID.
    @GetMapping("/{id}")
    public ResponseEntity<RecepcionistaDTO> obtener(
            @PathVariable Integer id) {

        return ResponseEntity.ok(
                recepcionistaService.obtenerPorId(id)
        );
    }

    // Listar recepcionistas.
    @GetMapping
    public ResponseEntity<List<RecepcionistaDTO>> listar() {

        return ResponseEntity.ok(
                recepcionistaService.listarTodos()
        );
    }

    // Actualizar recepcionista.
    @PutMapping("/{id}")
    public ResponseEntity<RecepcionistaDTO> actualizar(
            @PathVariable Integer id,
            @RequestBody RecepcionistaDTO dto) {

        return ResponseEntity.ok(
                recepcionistaService.actualizar(id, dto)
        );
    }
}
