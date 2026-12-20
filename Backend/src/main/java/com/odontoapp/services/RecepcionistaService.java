package com.odontoapp.services;

import com.odontoapp.dto.user.CreateRecepcionistaRequest;
import com.odontoapp.dto.user.RecepcionistaDTO;
import com.odontoapp.dto.user.UsuarioDTO;
import com.odontoapp.dto.user.UsuarioRequestDTO;
import com.odontoapp.entity.*;
import com.odontoapp.exception.BadRequestException;
import com.odontoapp.exception.ResourceNotFoundException;
import com.odontoapp.repositories.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RecepcionistaService {

    private final RecepcionistaRepository recepcionistaRepo;
    private final UsuarioRepository usuarioRepo;
    private final RolRepository rolRepo;
    private final UsuarioRolRepository usuarioRolRepo;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public RecepcionistaDTO crear(CreateRecepcionistaRequest request) {

        if (request == null
                || request.getUsuario() == null
                || request.getRecepcionista() == null) {
            throw new BadRequestException(
                    "Debe proporcionar los datos del usuario y del perfil."
            );
        }

        UsuarioRequestDTO usuarioDTO = request.getUsuario();
        RecepcionistaDTO perfilDTO = request.getRecepcionista();

        validarDatosUsuario(usuarioDTO);

        if (usuarioRepo.existsByDocumento(usuarioDTO.getDocumento().trim())) {
            throw new BadRequestException(
                    "El documento ya está registrado."
            );
        }

        Turno turno = convertirTurno(perfilDTO.getTurno());

        if (perfilDTO.getOficina() == null
                || perfilDTO.getOficina().isBlank()) {
            throw new BadRequestException(
                    "La oficina es obligatoria."
            );
        }

        // Obtener el administrador autenticado.
        Usuario administrador = obtenerAdministradorAutenticado();

        // Obtener el rol fijo de recepcionista.
        Rol rolRecepcionista = rolRepo.findByNombre("recepcionista")
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "No existe el rol recepcionista."
                        )
                );

        // Crear la cuenta de usuario.
        LocalDateTime ahora = LocalDateTime.now();

        Usuario usuario = Usuario.builder()
                .nombreUsuario(usuarioDTO.getNombre().trim())
                .clave(passwordEncoder.encode(usuarioDTO.getPassword()))
                .nombres(usuarioDTO.getNombre().trim())
                .apellidos(usuarioDTO.getApellido().trim())
                .documento(usuarioDTO.getDocumento().trim())
                .correo(usuarioDTO.getEmail().trim())
                .telefono(usuarioDTO.getTelefono().trim())
                .fechaRegistro(ahora)
                .estado(true)
                .build();

        Usuario usuarioGuardado = usuarioRepo.save(usuario);

        // Asignar el rol y registrar quién lo asignó.
        UsuarioRol asignacion = UsuarioRol.builder()
                .usuario(usuarioGuardado)
                .rol(rolRecepcionista)
                .fechaAsignacion(ahora)
                .asignadoPor(administrador)
                .build();

        usuarioRolRepo.save(asignacion);
        usuarioGuardado.setUsuarioRol(asignacion);

        // Crear el perfil de recepcionista.
        Recepcionista recepcionista = Recepcionista.builder()
                .usuario(usuarioGuardado)
                .turno(turno)
                .oficina(perfilDTO.getOficina().trim())
                .build();

        Recepcionista guardada =
                recepcionistaRepo.save(recepcionista);

        return convertirDTO(guardada);
    }

    @Transactional(readOnly = true)
    public RecepcionistaDTO obtenerPorId(Integer id) {

        Recepcionista recepcionista = recepcionistaRepo.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Recepcionista no encontrado."
                        )
                );

        return convertirDTO(recepcionista);
    }

    @Transactional(readOnly = true)
    public List<RecepcionistaDTO> listarTodos() {

        return recepcionistaRepo.findAll()
                .stream()
                .map(this::convertirDTO)
                .toList();
    }

    @Transactional
    public RecepcionistaDTO actualizar(
            Integer id,
            RecepcionistaDTO dto) {

        Recepcionista recepcionista = recepcionistaRepo.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Recepcionista no encontrado."
                        )
                );

        if (dto.getTurno() != null) {
            recepcionista.setTurno(convertirTurno(dto.getTurno()));
        }

        if (dto.getOficina() != null) {
            if (dto.getOficina().isBlank()) {
                throw new BadRequestException(
                        "La oficina no puede quedar vacía."
                );
            }

            recepcionista.setOficina(dto.getOficina().trim());
        }

        return convertirDTO(recepcionistaRepo.save(recepcionista));
    }

    // Validación de datos de la cuenta.
    private void validarDatosUsuario(UsuarioRequestDTO dto) {

        if (dto.getNombre() == null || dto.getNombre().isBlank()
                || dto.getApellido() == null || dto.getApellido().isBlank()
                || dto.getDocumento() == null || dto.getDocumento().isBlank()
                || dto.getEmail() == null || dto.getEmail().isBlank()
                || dto.getTelefono() == null || dto.getTelefono().isBlank()
                || dto.getPassword() == null || dto.getPassword().isBlank()) {

            throw new BadRequestException(
                    "Todos los datos del usuario son obligatorios."
            );
        }
    }

    // Obtener al administrador desde la sesión autenticada.
    private Usuario obtenerAdministradorAutenticado() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication.getName() == null
                || authentication.getName().equals("anonymousUser")) {

            throw new BadRequestException(
                    "Se requiere un administrador autenticado."
            );
        }

        Usuario administrador = usuarioRepo
                .findByDocumento(authentication.getName())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Administrador autenticado no encontrado."
                        )
                );

        String rol = administrador.getUsuarioRol() != null
                && administrador.getUsuarioRol().getRol() != null
                ? administrador.getUsuarioRol().getRol().getNombre()
                : null;

        if (!"administrador".equals(rol)
                || !Boolean.TRUE.equals(administrador.getEstado())) {

            throw new BadRequestException(
                    "Solo un administrador activo puede crear recepcionistas."
            );
        }

        return administrador;
    }

    // Convertir el valor recibido al enum.
    private Turno convertirTurno(String turno) {

        if (turno == null || turno.isBlank()) {
            throw new BadRequestException(
                    "El turno es obligatorio."
            );
        }

        try {
            return Turno.valueOf(
                    turno.trim()
                            .toLowerCase()
                            .replace("ñ", "n")
            );
        } catch (IllegalArgumentException e) {
            throw new BadRequestException(
                    "Turno inválido. Los valores permitidos son manana y tarde."
            );
        }
    }

    // Construir la respuesta sin exponer la contraseña.
    private RecepcionistaDTO convertirDTO(Recepcionista entidad) {

        Usuario usuario = entidad.getUsuario();

        String nombreRol = usuario.getUsuarioRol() != null
                && usuario.getUsuarioRol().getRol() != null
                ? usuario.getUsuarioRol().getRol().getNombre()
                : null;

        UsuarioDTO usuarioDTO = new UsuarioDTO();
        usuarioDTO.setIdUsuario(usuario.getIdUsuario());
        usuarioDTO.setNombreUsuario(usuario.getNombreUsuario());
        usuarioDTO.setNombres(usuario.getNombres());
        usuarioDTO.setApellidos(usuario.getApellidos());
        usuarioDTO.setDocumento(usuario.getDocumento());
        usuarioDTO.setEmail(usuario.getCorreo());
        usuarioDTO.setTelefono(usuario.getTelefono());
        usuarioDTO.setRol(nombreRol);
        usuarioDTO.setFechaRegistro(
                usuario.getFechaRegistro() != null
                        ? usuario.getFechaRegistro().toString()
                        : null
        );

        RecepcionistaDTO dto = new RecepcionistaDTO();
        dto.setIdUsuario(entidad.getIdUsuario());
        dto.setUsuario(usuarioDTO);
        dto.setTurno(entidad.getTurno() != null
                ? entidad.getTurno().name()
                : null);
        dto.setOficina(entidad.getOficina());

        return dto;
    }
}
