package com.odontoapp.controllers;

import com.odontoapp.dto.user.CreatePacienteRequest;
import com.odontoapp.dto.user.PacienteDTO;
import com.odontoapp.services.PacienteService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pacientes")
@RequiredArgsConstructor
public class PacienteController {

    private final PacienteService pacienteService;

    // Consultar todos los pacientes.
    @GetMapping
    @PreAuthorize("hasAnyAuthority('ROLE_recepcionista', 'ROLE_odontologo', 'ROLE_administrador')")
    public ResponseEntity<List<PacienteDTO>> listar() {

        return ResponseEntity.ok(
                pacienteService.listarPacientes()
        );
    }

    // Autorregistro y registro por personal autorizado.
    @PostMapping
    public ResponseEntity<PacienteDTO> crearConUsuario(
            @RequestBody CreatePacienteRequest request) {

        PacienteDTO dto = pacienteService.crearPacienteConUsuario(
                request.getUsuario(),
                request.getPaciente()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(dto);
    }

    // Actualización con autorización y validación de permisos
    // específica dentro del servicio.
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_paciente', 'ROLE_recepcionista', 'ROLE_odontologo', 'ROLE_administrador')")
    public ResponseEntity<PacienteDTO> actualizar(
            @PathVariable Integer id,
            @RequestBody PacienteDTO dto) {

        return ResponseEntity.ok(
                pacienteService.actualizarPaciente(id, dto)
        );
    }
}
