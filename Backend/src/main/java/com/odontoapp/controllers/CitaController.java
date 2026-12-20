
package com.odontoapp.controllers;

import com.odontoapp.dto.data.CitaDTO;
import com.odontoapp.dto.data.CreateCitaRequest;
import com.odontoapp.dto.user.OdontologoDTO;
import com.odontoapp.services.CitaService;

import lombok.RequiredArgsConstructor;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/citas")
@RequiredArgsConstructor
public class CitaController {

    private final CitaService citaService;

    // Crear citas: paciente, recepcionista o administrador.
    @PostMapping
    @PreAuthorize("hasAnyAuthority('ROLE_paciente', 'ROLE_recepcionista', 'ROLE_administrador')")
    public ResponseEntity<CitaDTO> crear(
            @RequestBody CreateCitaRequest req) {

        CitaDTO created = citaService.crearCita(req);

        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // Consultar una cita: el servicio verifica la titularidad o asignación.
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_paciente', 'ROLE_recepcionista', 'ROLE_odontologo', 'ROLE_administrador')")
    public ResponseEntity<CitaDTO> obtener(
            @PathVariable Integer id) {

        return ResponseEntity.ok(citaService.obtenerPorId(id));
    }

    // Listar todas las citas: únicamente administrador.
    @GetMapping
    @PreAuthorize("hasAuthority('ROLE_administrador')")
    public ResponseEntity<List<CitaDTO>> listarTodas() {

        return ResponseEntity.ok(citaService.listarTodas());
    }

    // Consultar citas de un paciente.
    @GetMapping("/paciente/{pacienteId}")
    @PreAuthorize("hasAnyAuthority('ROLE_paciente', 'ROLE_recepcionista', 'ROLE_administrador')")
    public ResponseEntity<List<CitaDTO>> listarPorPaciente(
            @PathVariable Integer pacienteId) {

        return ResponseEntity.ok(
                citaService.listarPorPaciente(pacienteId)
        );
    }

    // Consultar citas de un odontólogo.
    @GetMapping("/odontologo/{odontologoId}")
    @PreAuthorize("hasAnyAuthority('ROLE_recepcionista', 'ROLE_odontologo', 'ROLE_administrador')")
    public ResponseEntity<List<CitaDTO>> listarPorOdontologo(
            @PathVariable("odontologoId") Integer odontologoId) {

        return ResponseEntity.ok(
                citaService.listarPorOdontologo(odontologoId)
        );
    }

    // Consultar odontólogos disponibles para un tratamiento.
    // Acceso provisional: recepción y administración.
    @GetMapping("/odontologos/disponibles/{tratamientoId}")
    @PreAuthorize("hasAnyAuthority('ROLE_recepcionista', 'ROLE_administrador')")
    public ResponseEntity<List<OdontologoDTO>> obtenerOdontologosDisponibles(
            @PathVariable Integer tratamientoId) {

        return ResponseEntity.ok(
                citaService.obtenerOdontologosDisponibles(tratamientoId)
        );
    }

    // Consultar horarios disponibles.
    @GetMapping("/disponibles")
    @PreAuthorize("hasAnyAuthority('ROLE_paciente', 'ROLE_recepcionista', 'ROLE_administrador')")
    public ResponseEntity<List<String>> obtenerHorariosDisponibles(
            @RequestParam Integer odontologoId,
            @RequestParam Integer pacienteId,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fecha,
            @RequestParam List<Integer> tratamientosIds) {

        List<LocalTime> horarios = citaService.obtenerHorariosDisponibles(
                odontologoId,
                pacienteId,
                fecha,
                tratamientosIds
        );

        List<String> response = horarios.stream()
                .map(h -> h.toString().substring(0, 5))
                .toList();

        return ResponseEntity.ok(response);
    }

    // Consultar agenda de un día.
    @GetMapping("/agenda-dia")
    @PreAuthorize("hasAnyAuthority('ROLE_recepcionista', 'ROLE_odontologo', 'ROLE_administrador')")
    public List<CitaDTO> agendaDia(
            @RequestParam Integer odontologoId,
            @RequestParam Integer pacienteId,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fecha) {

        return citaService.obtenerAgendaDia(
                odontologoId,
                pacienteId,
                fecha
        );
    }

    // Consultar agenda de hoy.
    @GetMapping("/agenda/hoy")
    @PreAuthorize("hasAnyAuthority('ROLE_recepcionista', 'ROLE_odontologo', 'ROLE_administrador')")
    public ResponseEntity<List<CitaDTO>> obtenerAgendaHoy() {

        return ResponseEntity.ok(citaService.obtenerAgendaHoy());
    }

    // Consultar métricas generales del consultorio.
    @GetMapping("/dashboard/metrics")
    @PreAuthorize("hasAnyAuthority('ROLE_recepcionista', 'ROLE_odontologo', 'ROLE_administrador')")
    public ResponseEntity<Map<String, Long>> obtenerMetricasHoy() {

        return ResponseEntity.ok(citaService.obtenerMetricasHoy());
    }

    // Reprogramar citas.
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_paciente', 'ROLE_recepcionista', 'ROLE_administrador')")
    public ResponseEntity<CitaDTO> reprogramar(
            @PathVariable Integer id,
            @RequestBody CreateCitaRequest req) {

        return ResponseEntity.ok(
                citaService.reprogramarCita(id, req)
        );
    }

    // Cancelar citas.
    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasAnyAuthority('ROLE_paciente', 'ROLE_recepcionista', 'ROLE_administrador')")
    public ResponseEntity<CitaDTO> cancelar(
            @PathVariable Integer id) {

        return ResponseEntity.ok(citaService.cancelarCita(id));
    }
}
