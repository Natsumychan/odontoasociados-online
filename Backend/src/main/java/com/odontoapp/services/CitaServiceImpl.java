package com.odontoapp.services;

import com.odontoapp.dto.data.CitaDTO;
import com.odontoapp.dto.data.CreateCitaRequest;
import com.odontoapp.dto.user.OdontologoDTO;
import com.odontoapp.dto.user.UsuarioResponseDTO;
import com.odontoapp.entity.Cita;
import com.odontoapp.entity.Odontologo;
import com.odontoapp.entity.Tratamiento;
import com.odontoapp.entity.Usuario;
import com.odontoapp.exception.BadRequestException;
import com.odontoapp.exception.ResourceNotFoundException;
import com.odontoapp.mappers.CitaMapper;
import com.odontoapp.repositories.CitaRepository;
import com.odontoapp.repositories.OdontologoRepository;
import com.odontoapp.repositories.TratamientoRepository;
import com.odontoapp.repositories.UsuarioRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.*;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CitaServiceImpl implements CitaService {

    private final CitaRepository citaRepository;
    private final UsuarioRepository usuarioRepository;
    private final OdontologoRepository odontologoRepository;
    private final TratamientoRepository tratamientoRepository;
    private final CitaMapper citaMapper;

    private static final LocalTime START_WORK = LocalTime.of(8, 0);
    private static final LocalTime END_WORK = LocalTime.of(18, 0);
    List<String> estadosActivos = List.of("pendiente", "confirmada");

    @Override
    @Transactional
    public CitaDTO crearCita(CreateCitaRequest request) {

        if (request == null) {
            throw new BadRequestException("Los datos de la cita son obligatorios");
        }

        validateRequestDates(request.getFecha(), request.getHora());

        // 1. Identificar al usuario autenticado.
        Usuario registrador = obtenerUsuarioAutenticado();

        String rolRegistrador = obtenerNombreRol(registrador);

        boolean esPaciente = isPacienteRole(rolRegistrador);

        boolean esRecepcionista = rolRegistrador != null
                && rolRegistrador.equalsIgnoreCase("recepcionista");

        boolean esAdministrador = rolRegistrador != null
                && rolRegistrador.equalsIgnoreCase("administrador");

        if (!esPaciente && !esRecepcionista && !esAdministrador) {
            throw new BadRequestException(
                    "No tienes permisos para registrar citas"
            );
        }

        // 2. Validar que se haya seleccionado un paciente.
        if (request.getIdPaciente() == null) {
            throw new BadRequestException("Debe seleccionar un paciente");
        }

        Usuario paciente = usuarioRepository.findById(request.getIdPaciente())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Paciente no encontrado"));

        if (!Boolean.TRUE.equals(paciente.getEstado())) {
            throw new BadRequestException("El paciente está inactivo");
        }

        if (!isPacienteRole(obtenerNombreRol(paciente))) {
            throw new BadRequestException(
                    "El usuario seleccionado no tiene rol de paciente"
            );
        }

        // 3. Un paciente solamente puede registrar citas para sí mismo.
        if (esPaciente
                && !registrador.getIdUsuario().equals(paciente.getIdUsuario())) {

            throw new BadRequestException(
                    "Un paciente solamente puede registrar sus propias citas"
            );
        }

        // 4. Buscar y validar el odontólogo.
        if (request.getIdOdontologo() == null) {
            throw new BadRequestException("Debe seleccionar un odontólogo");
        }

        Usuario odontologo = usuarioRepository.findById(request.getIdOdontologo())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Odontólogo no encontrado"));

        if (!Boolean.TRUE.equals(odontologo.getEstado())) {
            throw new BadRequestException("El odontólogo está inactivo");
        }

        if (!isOdontologoRole(obtenerNombreRol(odontologo))) {
            throw new BadRequestException(
                    "El usuario seleccionado no tiene rol de odontólogo"
            );
        }

        // 5. Validar los tratamientos seleccionados.
        if (request.getTratamientosIds() == null
                || request.getTratamientosIds().isEmpty()) {

            throw new BadRequestException(
                    "Debe seleccionar al menos un tratamiento"
            );
        }

        Set<Tratamiento> tratamientos = new HashSet<>(
                tratamientoRepository.findAllById(request.getTratamientosIds())
        );

        if (tratamientos.size() != request.getTratamientosIds().size()) {
            throw new BadRequestException(
                    "Uno o más tratamientos no existen o están repetidos"
            );
        }

        if (tratamientos.isEmpty()) {
            throw new ResourceNotFoundException("Tratamientos no encontrados");
        }

        // 6. Validar disponibilidad del odontólogo.
        List<Cita> citasOdontologo = citaRepository
                .findByOdontologoIdUsuarioAndFechaAndEstadoIn(
                        request.getIdOdontologo(),
                        request.getFecha(),
                        estadosActivos
                );

        int duracionTotal = tratamientos.stream()
                .mapToInt(Tratamiento::getDuracionMinutos)
                .sum();

        LocalTime nuevaInicio = request.getHora();
        LocalTime nuevaFin = nuevaInicio.plusMinutes(duracionTotal);

        if (nuevaFin.isAfter(END_WORK)) {
            throw new BadRequestException(
                    "La cita excede el horario laboral"
            );
        }

        for (Cita citaExistente : citasOdontologo) {

            int duracionExistente =
                    calcularDuracionTotal(citaExistente.getTratamientos());

            LocalTime existenteInicio = citaExistente.getHora();
            LocalTime existenteFin =
                    existenteInicio.plusMinutes(duracionExistente);

            if (hayTraslape(
                    nuevaInicio,
                    nuevaFin,
                    existenteInicio,
                    existenteFin
            )) {
                throw new BadRequestException(
                        "El odontólogo ya tiene una cita en ese rango de horario"
                );
            }
        }

        // 7. Validar disponibilidad del paciente.
        List<Cita> citasPaciente = citaRepository
                .findByPacienteIdUsuarioAndFechaAndEstadoIn(
                        paciente.getIdUsuario(),
                        request.getFecha(),
                        estadosActivos
                );

        for (Cita citaExistente : citasPaciente) {

            int duracionExistente =
                    calcularDuracionTotal(citaExistente.getTratamientos());

            LocalTime existenteInicio = citaExistente.getHora();
            LocalTime existenteFin =
                    existenteInicio.plusMinutes(duracionExistente);

            if (hayTraslape(
                    nuevaInicio,
                    nuevaFin,
                    existenteInicio,
                    existenteFin
            )) {
                throw new BadRequestException(
                        "El paciente ya tiene una cita en ese rango de horario"
                );
            }
        }

        // 8. Crear la cita y registrar quién realizó la operación.
        Cita cita = Cita.builder()
                .paciente(paciente)
                .odontologo(odontologo)
                .usuarioRegistro(registrador)
                .fecha(request.getFecha())
                .hora(request.getHora())
                .motivo(request.getMotivo())
                .estado("pendiente")
                .tratamientos(tratamientos)
                .build();

        Cita saved = citaRepository.save(cita);

        return citaMapper.toDto(saved);
    }



    @Override
    @Transactional(readOnly = true)
    public CitaDTO obtenerPorId(Integer id) {

        Cita cita = citaRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Cita no encontrada"));

        Usuario actor = obtenerUsuarioAutenticado();
        String rol = obtenerNombreRol(actor);

        Integer idActor = actor.getIdUsuario();

        boolean esPaciente = isPacienteRole(rol);

        boolean esRecepcionista = rol != null
                && rol.equalsIgnoreCase("recepcionista");

        boolean esOdontologo = isOdontologoRole(rol);

        boolean esAdministrador = rol != null
                && rol.equalsIgnoreCase("administrador");

        boolean esTitular = cita.getPaciente().getIdUsuario()
                .equals(idActor);

        boolean esOdontologoAsignado = cita.getOdontologo().getIdUsuario()
                .equals(idActor);

        boolean autorizado =
                (esPaciente && esTitular)
                        || esRecepcionista
                        || (esOdontologo && esOdontologoAsignado)
                        || esAdministrador;

        if (!autorizado) {
            throw new BadRequestException(
                    "No tienes permisos para consultar esta cita"
            );
        }

        return citaMapper.toDto(cita);
    }



    @Override
    @Transactional(readOnly = true)
    public List<CitaDTO> listarTodas() {

        Usuario actor = obtenerUsuarioAutenticado();

        String rol = obtenerNombreRol(actor);

        if (rol == null || !rol.equalsIgnoreCase("administrador")) {
            throw new BadRequestException(
                    "Solo el administrador puede consultar todas las citas"
            );
        }

        return citaRepository.findAll()
                .stream()
                .map(citaMapper::toDto)
                .toList();
    }



    @Override
    @Transactional(readOnly = true)
    public List<CitaDTO> obtenerAgendaHoy() {

        Usuario actor = obtenerUsuarioAutenticado();
        String rol = obtenerNombreRol(actor);

        boolean esOdontologo = isOdontologoRole(rol);

        boolean esRecepcionista = rol != null
                && rol.equalsIgnoreCase("recepcionista");

        boolean esAdministrador = rol != null
                && rol.equalsIgnoreCase("administrador");

        if (!esOdontologo && !esRecepcionista && !esAdministrador) {
            throw new BadRequestException(
                    "No tienes permisos para consultar la agenda de hoy"
            );
        }

        LocalDate hoy = LocalDate.now();

        List<String> estados = List.of("pendiente", "confirmada");

        List<Cita> citas;

        if (esOdontologo) {

            // Agenda exclusiva del odontólogo autenticado.
            citas = citaRepository
                    .findByOdontologoIdUsuarioAndFechaAndEstadoIn(
                            actor.getIdUsuario(),
                            hoy,
                            estados
                    );

        } else {

            // Agenda general para recepción y administración.
            citas = citaRepository
                    .findByFechaAndEstadoInOrderByHoraAsc(
                            hoy,
                            estados
                    );
        }

        return citas.stream()
                .sorted(Comparator.comparing(Cita::getHora))
                .map(citaMapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Long> obtenerMetricasHoy() {

        // Obtener usuario autenticado.
        Usuario actor = obtenerUsuarioAutenticado();

        String rol = obtenerNombreRol(actor);

        boolean esAdministrador = rol != null
                && rol.equalsIgnoreCase("administrador");

        boolean esRecepcionista = rol != null
                && rol.equalsIgnoreCase("recepcionista");

        boolean esOdontologo = isOdontologoRole(rol);

        if (!esAdministrador && !esRecepcionista && !esOdontologo) {
            throw new BadRequestException(
                    "No tienes permisos para consultar las métricas de citas"
            );
        }

        LocalDate hoy = LocalDate.now();

        long total = citaRepository.countByFecha(hoy);

        long pendientes = citaRepository.countByFechaAndEstadoIn(
                hoy,
                List.of("pendiente", "confirmada")
        );

        long realizadas = citaRepository.countByFechaAndEstado(
                hoy,
                "realizada"
        );

        long canceladas = citaRepository.countByFechaAndEstado(
                hoy,
                "cancelada"
        );

        Map<String, Long> metrics = new HashMap<>();

        metrics.put("total", total);
        metrics.put("pendientes", pendientes);
        metrics.put("realizadas", realizadas);
        metrics.put("canceladas", canceladas);

        return metrics;
    }



    @Override
    @Transactional(readOnly = true)
    public List<CitaDTO> listarPorPaciente(Integer pacienteId) {

        if (pacienteId == null) {
            throw new BadRequestException(
                    "Debe proporcionar el identificador del paciente"
            );
        }

        Usuario actor = obtenerUsuarioAutenticado();

        String rol = obtenerNombreRol(actor);

        boolean esPaciente = isPacienteRole(rol);

        boolean esRecepcionista = rol != null
                && rol.equalsIgnoreCase("recepcionista");

        boolean esAdministrador = rol != null
                && rol.equalsIgnoreCase("administrador");

        if (!esPaciente && !esRecepcionista && !esAdministrador) {
            throw new BadRequestException(
                    "No tienes permisos para consultar el historial de este paciente"
            );
        }

        // El paciente solo puede consultar su propio historial.
        if (esPaciente
                && !actor.getIdUsuario().equals(pacienteId)) {

            throw new BadRequestException(
                    "Solo puedes consultar tu propio historial de citas"
            );
        }

        // Comprobar que el identificador corresponda a un paciente.
        Usuario paciente = usuarioRepository.findById(pacienteId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Paciente no encontrado"));

        if (!isPacienteRole(obtenerNombreRol(paciente))) {
            throw new BadRequestException(
                    "El usuario seleccionado no tiene rol de paciente"
            );
        }

        // Recuperar citas de todos los estados.
        return citaRepository.findByPacienteIdUsuario(pacienteId)
                .stream()
                .sorted(
                        Comparator.comparing(Cita::getFecha)
                                .thenComparing(Cita::getHora)
                )
                .map(citaMapper::toDto)
                .toList();
    }



    @Override
    @Transactional(readOnly = true)
    public List<CitaDTO> listarPorOdontologo(Integer medicoId) {

        if (medicoId == null) {
            throw new BadRequestException(
                    "Debe proporcionar el identificador del odontólogo"
            );
        }

        Usuario actor = obtenerUsuarioAutenticado();

        String rol = obtenerNombreRol(actor);

        boolean esOdontologo = isOdontologoRole(rol);

        boolean esRecepcionista = rol != null
                && rol.equalsIgnoreCase("recepcionista");

        boolean esAdministrador = rol != null
                && rol.equalsIgnoreCase("administrador");

        if (!esOdontologo && !esRecepcionista && !esAdministrador) {
            throw new BadRequestException(
                    "No tienes permisos para consultar esta agenda"
            );
        }

        // El odontólogo solamente puede consultar su propia agenda.
        if (esOdontologo
                && !actor.getIdUsuario().equals(medicoId)) {

            throw new BadRequestException(
                    "Solo puedes consultar tu propia agenda"
            );
        }

        // Comprobar que el usuario seleccionado sea un odontólogo.
        Usuario odontologo = usuarioRepository.findById(medicoId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Odontólogo no encontrado"));

        if (!isOdontologoRole(obtenerNombreRol(odontologo))) {
            throw new BadRequestException(
                    "El usuario seleccionado no tiene rol de odontólogo"
            );
        }

        if (!Boolean.TRUE.equals(odontologo.getEstado())) {
            throw new BadRequestException(
                    "El odontólogo está inactivo"
            );
        }

        return citaRepository.findByOdontologoIdUsuario(medicoId)
                .stream()
                .sorted(
                        Comparator.comparing(Cita::getFecha)
                                .thenComparing(Cita::getHora)
                )
                .map(citaMapper::toDto)
                .toList();
    }


    @Override
    @Transactional
    public CitaDTO reprogramarCita(Integer id, CreateCitaRequest request) {

        // 1. Validar que exista la solicitud.
        if (request == null) {
            throw new BadRequestException(
                    "Los datos para reprogramar la cita son obligatorios"
            );
        }

        // 2. Obtener el usuario autenticado.
        Usuario actor = obtenerUsuarioAutenticado();
        String rolActor = obtenerNombreRol(actor);

        boolean esPaciente = isPacienteRole(rolActor);
        boolean esRecepcionista = rolActor != null
                && rolActor.equalsIgnoreCase("recepcionista");
        boolean esAdministrador = rolActor != null
                && rolActor.equalsIgnoreCase("administrador");

        if (!esPaciente && !esRecepcionista && !esAdministrador) {
            throw new BadRequestException(
                    "No tienes permisos para reprogramar citas"
            );
        }

        // 3. Buscar la cita.
        Cita cita = citaRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Cita no encontrada"));

        // 4. Verificar que el paciente solo modifique sus propias citas.
        if (esPaciente
                && !actor.getIdUsuario().equals(
                cita.getPaciente().getIdUsuario())) {

            throw new BadRequestException(
                    "Solo puedes reprogramar tus propias citas"
            );
        }

        // 5. Impedir reprogramar citas realizadas o canceladas.
        if ("realizada".equalsIgnoreCase(cita.getEstado())
                || "cancelada".equalsIgnoreCase(cita.getEstado())) {

            throw new BadRequestException(
                    "No se puede reprogramar una cita realizada o cancelada"
            );
        }

        // 6. Validar fecha y hora solicitadas.
        validateRequestDates(request.getFecha(), request.getHora());

        if (request.getFecha().isBefore(LocalDate.now())) {
            throw new BadRequestException(
                    "No puedes reprogramar una cita para una fecha pasada"
            );
        }

        // 7. Mantener los participantes originales de la cita.
        Integer pacienteId = cita.getPaciente().getIdUsuario();
        Integer odontologoId = cita.getOdontologo().getIdUsuario();

        // No aceptar cambios de paciente u odontólogo mediante la solicitud.
        if (request.getIdPaciente() != null
                && !request.getIdPaciente().equals(pacienteId)) {

            throw new BadRequestException(
                    "No se permite cambiar el paciente al reprogramar una cita"
            );
        }

        if (request.getIdOdontologo() != null
                && !request.getIdOdontologo().equals(odontologoId)) {

            throw new BadRequestException(
                    "No se permite cambiar el odontólogo al reprogramar una cita"
            );
        }

        // 8. Verificar que los participantes sigan activos.
        if (!Boolean.TRUE.equals(cita.getPaciente().getEstado())) {
            throw new BadRequestException(
                    "El paciente de la cita está inactivo"
            );
        }

        if (!Boolean.TRUE.equals(cita.getOdontologo().getEstado())) {
            throw new BadRequestException(
                    "El odontólogo de la cita está inactivo"
            );
        }

        // 9. Mantener los tratamientos originales.
        Set<Tratamiento> tratamientos = cita.getTratamientos();

        if (tratamientos == null || tratamientos.isEmpty()) {
            throw new BadRequestException(
                    "La cita no tiene tratamientos asociados"
            );
        }

        int duracionTotal = calcularDuracionTotal(tratamientos);

        if (duracionTotal <= 0) {
            throw new BadRequestException(
                    "La duración de los tratamientos no es válida"
            );
        }

        LocalTime horaInicio = request.getHora();
        LocalTime horaFin = horaInicio.plusMinutes(duracionTotal);

        // 10. Validar horario laboral.
        if (horaInicio.isBefore(START_WORK)
                || horaFin.isAfter(END_WORK)) {

            throw new BadRequestException(
                    "La cita debe estar dentro del horario laboral"
            );
        }

        // 11. Bloquear domingos y festivos.
        if (request.getFecha().getDayOfWeek() == DayOfWeek.SUNDAY
                || esFestivo(request.getFecha())) {

            throw new BadRequestException(
                    "No se pueden programar citas en domingos o festivos"
            );
        }

        // 12. Bloquear el horario de almuerzo.
        if (hayTraslape(
                horaInicio,
                horaFin,
                LocalTime.of(12, 0),
                LocalTime.of(13, 0))) {

            throw new BadRequestException(
                    "La cita no puede ocupar el horario de almuerzo"
            );
        }

        // 13. Consultar las citas del odontólogo en la nueva fecha.
        List<Cita> citasOdontologo = citaRepository
                .findByOdontologoIdUsuarioAndFechaAndEstadoIn(
                        odontologoId,
                        request.getFecha(),
                        estadosActivos
                );

        for (Cita existente : citasOdontologo) {

            // Excluir la misma cita que estamos reprogramando.
            if (existente.getIdCita().equals(cita.getIdCita())) {
                continue;
            }

            int duracionExistente =
                    calcularDuracionTotal(existente.getTratamientos());

            LocalTime inicioExistente = existente.getHora();
            LocalTime finExistente =
                    inicioExistente.plusMinutes(duracionExistente);

            if (hayTraslape(
                    horaInicio,
                    horaFin,
                    inicioExistente,
                    finExistente)) {

                throw new BadRequestException(
                        "El odontólogo ya tiene una cita en ese horario"
                );
            }
        }

        // 14. Consultar las citas del paciente en la nueva fecha.
        List<Cita> citasPaciente = citaRepository
                .findByPacienteIdUsuarioAndFechaAndEstadoIn(
                        pacienteId,
                        request.getFecha(),
                        estadosActivos
                );

        for (Cita existente : citasPaciente) {

            if (existente.getIdCita().equals(cita.getIdCita())) {
                continue;
            }

            int duracionExistente =
                    calcularDuracionTotal(existente.getTratamientos());

            LocalTime inicioExistente = existente.getHora();
            LocalTime finExistente =
                    inicioExistente.plusMinutes(duracionExistente);

            if (hayTraslape(
                    horaInicio,
                    horaFin,
                    inicioExistente,
                    finExistente)) {

                throw new BadRequestException(
                        "El paciente ya tiene una cita en ese horario"
                );
            }
        }

        // 15. Actualizar únicamente fecha y hora.
        cita.setFecha(request.getFecha());
        cita.setHora(request.getHora());

        return citaMapper.toDto(citaRepository.save(cita));
    }




    @Override
    @Transactional
    public CitaDTO cancelarCita(Integer id) {

        // 1. Obtener el usuario autenticado.
        Usuario actor = obtenerUsuarioAutenticado();
        String rolActor = obtenerNombreRol(actor);

        boolean esPaciente = isPacienteRole(rolActor);
        boolean esRecepcionista = rolActor != null
                && rolActor.equalsIgnoreCase("recepcionista");
        boolean esAdministrador = rolActor != null
                && rolActor.equalsIgnoreCase("administrador");

        // 2. Validar permisos.
        if (!esPaciente && !esRecepcionista && !esAdministrador) {
            throw new BadRequestException(
                    "No tienes permisos para cancelar citas"
            );
        }

        // 3. Buscar la cita.
        Cita cita = citaRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Cita no encontrada"));

        // 4. Verificar que el paciente solo cancele sus propias citas.
        if (esPaciente
                && !actor.getIdUsuario().equals(
                cita.getPaciente().getIdUsuario())) {

            throw new BadRequestException(
                    "Solo puedes cancelar tus propias citas"
            );
        }

        // 5. Impedir cancelar citas realizadas.
        if ("realizada".equalsIgnoreCase(cita.getEstado())) {
            throw new BadRequestException(
                    "No se puede cancelar una cita que ya fue realizada"
            );
        }

        // 6. Impedir cancelar nuevamente una cita cancelada.
        if ("cancelada".equalsIgnoreCase(cita.getEstado())) {
            throw new BadRequestException(
                    "Esta cita ya se encuentra cancelada"
            );
        }

        // 7. Realizar cancelación lógica.
        cita.setEstado("cancelada");

        // 8. Guardar y devolver la cita actualizada.
        Cita citaCancelada = citaRepository.save(cita);

        return citaMapper.toDto(citaCancelada);
    }


    public List<OdontologoDTO> obtenerOdontologosDisponibles(Integer tratamientoId) {

        Tratamiento tratamiento = tratamientoRepository.findById(tratamientoId)
                .orElseThrow(() -> new ResourceNotFoundException("Tratamiento no encontrado"));

        String nombreTratamiento = tratamiento.getNombre().toLowerCase();

        List<Odontologo> odontologos = odontologoRepository.findAll();

        // 🔹 Tratamientos generales → TODOS
        if (nombreTratamiento.contains("limpieza") ||
                nombreTratamiento.contains("examen")) {

            return odontologos.stream()
                    .map(this::mapToDto)
                    .toList();
        }

        // 🔹 Tratamientos especializados → FILTRAR
        return odontologos.stream()
                .filter(o -> {
                    String especialidad = o.getEspecialidad() != null
                            ? o.getEspecialidad().toLowerCase()
                            : "";

                    return especialidad.contains(nombreTratamiento);
                })
                .map(this::mapToDto)
                .toList();
    }


    @Override
    @Transactional(readOnly = true)
    public List<LocalTime> obtenerHorariosDisponibles(
            Integer odontologoId,
            Integer pacienteId,
            LocalDate fecha,
            List<Integer> tratamientosIds) {

        // 1. Verificar que exista un usuario autenticado.
        Usuario actor = obtenerUsuarioAutenticado();
        String rolActor = obtenerNombreRol(actor);

        boolean esPaciente = isPacienteRole(rolActor);
        boolean esRecepcionista = rolActor != null
                && rolActor.equalsIgnoreCase("recepcionista");
        boolean esAdministrador = rolActor != null
                && rolActor.equalsIgnoreCase("administrador");

        if (!esPaciente && !esRecepcionista && !esAdministrador) {
            throw new BadRequestException(
                    "No tienes permisos para consultar horarios disponibles"
            );
        }

        // 2. Validar los parámetros obligatorios.
        if (odontologoId == null || pacienteId == null || fecha == null) {
            throw new BadRequestException(
                    "Debes seleccionar odontólogo, paciente y fecha"
            );
        }

        if (tratamientosIds == null || tratamientosIds.isEmpty()) {
            throw new BadRequestException(
                    "Debes seleccionar al menos un tratamiento"
            );
        }

        // 3. El paciente solamente puede consultar sus propios horarios.
        if (esPaciente
                && !actor.getIdUsuario().equals(pacienteId)) {
            throw new BadRequestException(
                    "Un paciente solamente puede consultar su propia disponibilidad"
            );
        }

        // 4. Verificar que el paciente exista, esté activo y tenga el rol correcto.
        Usuario paciente = usuarioRepository.findById(pacienteId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Paciente no encontrado"));

        if (!Boolean.TRUE.equals(paciente.getEstado())) {
            throw new BadRequestException("El paciente está inactivo");
        }

        if (!isPacienteRole(obtenerNombreRol(paciente))) {
            throw new BadRequestException(
                    "El usuario seleccionado no tiene rol de paciente"
            );
        }

        // 5. Verificar que el odontólogo exista, esté activo y tenga el rol correcto.
        Usuario odontologo = usuarioRepository.findById(odontologoId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Odontólogo no encontrado"));

        if (!Boolean.TRUE.equals(odontologo.getEstado())) {
            throw new BadRequestException("El odontólogo está inactivo");
        }

        if (!isOdontologoRole(obtenerNombreRol(odontologo))) {
            throw new BadRequestException(
                    "El usuario seleccionado no tiene rol de odontólogo"
            );
        }

        // 6. No ofrecer horarios de fechas anteriores.
        if (fecha.isBefore(LocalDate.now())) {
            return Collections.emptyList();
        }

        // 7. Bloquear domingos y festivos.
        if (fecha.getDayOfWeek() == DayOfWeek.SUNDAY || esFestivo(fecha)) {
            return Collections.emptyList();
        }

        // 8. Validar que no existan tratamientos repetidos.
        Set<Integer> idsUnicos = new HashSet<>(tratamientosIds);

        if (idsUnicos.size() != tratamientosIds.size()
                || idsUnicos.contains(null)) {
            throw new BadRequestException(
                    "La lista de tratamientos contiene valores repetidos o inválidos"
            );
        }

        // 9. Consultar los tratamientos seleccionados.
        List<Tratamiento> tratamientos =
                tratamientoRepository.findAllById(tratamientosIds);

        if (tratamientos.size() != tratamientosIds.size()) {
            throw new BadRequestException(
                    "Uno o más tratamientos no existen"
            );
        }

        // 10. Calcular duración total.
        int duracionTotal = tratamientos.stream()
                .mapToInt(Tratamiento::getDuracionMinutos)
                .sum();

        if (duracionTotal <= 0) {
            throw new BadRequestException(
                    "La duración de los tratamientos debe ser mayor que cero"
            );
        }

        // 11. Consultar las citas activas del odontólogo.
        List<Cita> citasOdontologo = citaRepository
                .findByOdontologoIdUsuarioAndFechaAndEstadoIn(
                        odontologoId,
                        fecha,
                        estadosActivos
                );

        // 12. Consultar las citas activas del paciente.
        List<Cita> citasPaciente = citaRepository
                .findByPacienteIdUsuarioAndFechaAndEstadoIn(
                        pacienteId,
                        fecha,
                        estadosActivos
                );

        // 13. Unificar las citas para comprobar conflictos.
        Set<Cita> citas = new HashSet<>();
        citas.addAll(citasOdontologo);
        citas.addAll(citasPaciente);

        List<LocalTime> disponibles = new ArrayList<>();

        LocalTime inicio = LocalTime.of(8, 0);
        LocalTime fin = LocalTime.of(18, 0);

        // 14. Calcular los horarios disponibles en intervalos de 30 minutos.
        while (!inicio.plusMinutes(duracionTotal).isAfter(fin)) {

            LocalTime horaInicio = inicio;
            LocalTime horaFin = inicio.plusMinutes(duracionTotal);

            // No mostrar horarios que ya pasaron si la fecha es hoy.
            if (fecha.equals(LocalDate.now())
                    && !horaInicio.isAfter(LocalTime.now())) {

                inicio = inicio.plusMinutes(30);
                continue;
            }

            // Bloquear el horario de almuerzo: 12:00 a 13:00.
            if (hayTraslape(
                    horaInicio,
                    horaFin,
                    LocalTime.of(12, 0),
                    LocalTime.of(13, 0))) {

                inicio = inicio.plusMinutes(30);
                continue;
            }

            boolean ocupado = false;

            for (Cita citaExistente : citas) {

                int duracionExistente =
                        calcularDuracionTotal(citaExistente.getTratamientos());

                LocalTime inicioExistente = citaExistente.getHora();

                LocalTime finExistente =
                        inicioExistente.plusMinutes(duracionExistente);

                if (hayTraslape(
                        horaInicio,
                        horaFin,
                        inicioExistente,
                        finExistente)) {

                    ocupado = true;
                    break;
                }
            }

            if (!ocupado) {
                disponibles.add(horaInicio);
            }

            inicio = inicio.plusMinutes(30);
        }

        return disponibles;
    }



    @Override
    @Transactional(readOnly = true)
    public List<CitaDTO> obtenerAgendaDia(
            Integer odontologoId,
            Integer pacienteId,
            LocalDate fecha) {

        if (fecha == null) {
            throw new BadRequestException(
                    "Debe proporcionar la fecha de la agenda"
            );
        }

        if (odontologoId == null) {
            throw new BadRequestException(
                    "Debe proporcionar el identificador del odontólogo"
            );
        }

        Usuario actor = obtenerUsuarioAutenticado();
        String rol = obtenerNombreRol(actor);

        boolean esOdontologo = isOdontologoRole(rol);

        boolean esRecepcionista = rol != null
                && rol.equalsIgnoreCase("recepcionista");

        boolean esAdministrador = rol != null
                && rol.equalsIgnoreCase("administrador");

        if (!esOdontologo && !esRecepcionista && !esAdministrador) {
            throw new BadRequestException(
                    "No tienes permisos para consultar esta agenda"
            );
        }

        // El odontólogo solamente puede consultar su propia agenda.
        if (esOdontologo
                && !actor.getIdUsuario().equals(odontologoId)) {

            throw new BadRequestException(
                    "Solo puedes consultar tu propia agenda"
            );
        }

        Usuario odontologo = usuarioRepository.findById(odontologoId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Odontólogo no encontrado"));

        if (!Boolean.TRUE.equals(odontologo.getEstado())
                || !isOdontologoRole(obtenerNombreRol(odontologo))) {

            throw new BadRequestException(
                    "El usuario seleccionado no es un odontólogo activo"
            );
        }

        return citaRepository
                .findByOdontologoIdUsuarioAndFecha(odontologoId, fecha)
                .stream()
                .sorted(
                        Comparator.comparing(Cita::getHora)
                )
                .map(citaMapper::toDto)
                .toList();
    }


    // ---------- Helpers ----------

    private Usuario obtenerUsuarioAutenticado() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {

            throw new BadRequestException(
                    "Debes iniciar sesión para registrar una cita"
            );
        }

        String documento = authentication.getName();

        Usuario usuario = usuarioRepository.findByDocumento(documento)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "No se encontró el usuario autenticado"
                        ));

        if (!Boolean.TRUE.equals(usuario.getEstado())) {
            throw new BadRequestException(
                    "El usuario autenticado está inactivo"
            );
        }

        if (obtenerNombreRol(usuario) == null) {
            throw new BadRequestException(
                    "El usuario autenticado no tiene un rol asignado"
            );
        }

        return usuario;
    }

    private void validateRequestDates(LocalDate fecha, LocalTime hora) {
        if (fecha == null || hora == null) {
            throw new BadRequestException("Fecha y hora son obligatorias");
        }

        LocalDate today = LocalDate.now();

        if (fecha.isBefore(today)) {
            throw new BadRequestException("No se pueden crear citas en el pasado");
        }

        if (fecha.isEqual(today)) {
            LocalTime now = LocalTime.now();
            if (!hora.isAfter(now)) {
                throw new BadRequestException("La hora debe ser futura si la fecha es hoy");
            }
        }

        if (hora.isBefore(START_WORK) || !hora.isBefore(END_WORK)) {
            throw new BadRequestException("La hora debe estar entre 08:00 (incl) y 18:00 (excl)");
        }
    }

    private String obtenerNombreRol(Usuario usuario) {

        if (usuario == null
                || usuario.getUsuarioRol() == null
                || usuario.getUsuarioRol().getRol() == null) {
            return null;
        }

        return usuario.getUsuarioRol()
                .getRol()
                .getNombre();
    }

    private boolean isPacienteRole(String rol) {
        return rol != null && rol.equalsIgnoreCase("paciente");
    }

    private boolean isOdontologoRole(String rol) {
        return rol != null &&
                (rol.equalsIgnoreCase("odontologo")
                        || rol.equalsIgnoreCase("odontólogo")
                        || rol.equalsIgnoreCase("medico")
                );
    }

    private OdontologoDTO mapToDto(Odontologo o) {
        return OdontologoDTO.builder()
                .idUsuario(o.getUsuario().getIdUsuario())
                .usuario(
                        UsuarioResponseDTO.builder()
                                .nombre(o.getUsuario().getNombres())
                                .apellido(o.getUsuario().getApellidos())
                                .build()
                )
                .especialidad(o.getEspecialidad())
                .numeroLicencia(o.getNumeroLicencia())
                .trayectoriaProfesional(o.getTrayectoriaProfesional())
                .build();
    }

    private boolean hayTraslape(LocalTime inicio1, LocalTime fin1,
                                LocalTime inicio2, LocalTime fin2) {
        return inicio1.isBefore(fin2) && fin1.isAfter(inicio2);
    }

    private int calcularDuracionTotal(Set<Tratamiento> tratamientos) {
        return tratamientos.stream()
                .mapToInt(Tratamiento::getDuracionMinutos)
                .sum();
    }

    private boolean esFestivo(LocalDate fecha) {

        List<LocalDate> festivos = List.of(
                LocalDate.of(2026, 1, 1),  // Año nuevo
                LocalDate.of(2026, 5, 1),  // Día del trabajo
                LocalDate.of(2026, 5, 18), // Ascensión de Jesús
                LocalDate.of(2026, 6, 8),  // Corpus Christi
                LocalDate.of(2026, 6, 15), // Sagrado Corazón de Jesús
                LocalDate.of(2026, 6, 29), // San Pedro y San Pablo
                LocalDate.of(2026, 7, 20), // Independencia
                LocalDate.of(2026, 8, 7),  // Batalla de Boyacá
                LocalDate.of(2026, 8, 17), // Asunción de la virgen
                LocalDate.of(2026, 10, 12), // Día de la raza
                LocalDate.of(2026, 11, 2),  // Todos los Santos
                LocalDate.of(2026, 11, 16), // Independencia de Cartagena
                LocalDate.of(2026, 12, 8),  //Inmaculada concepción
                LocalDate.of(2026, 12, 25), //Navidad
                LocalDate.of(2027, 1, 1), //Año nuevo 2027
                LocalDate.of(2027, 1, 2) //Día libre
        );

        return festivos.contains(fecha);
    }
}
