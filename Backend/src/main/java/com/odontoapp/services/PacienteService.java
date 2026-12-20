package com.odontoapp.services;

import com.odontoapp.dto.user.PacienteDTO;
import com.odontoapp.dto.user.UsuarioRequestDTO;
import com.odontoapp.entity.*;
import com.odontoapp.exception.BadRequestException;
import com.odontoapp.exception.ResourceNotFoundException;
import com.odontoapp.mappers.PacienteMapper;
import com.odontoapp.repositories.PacienteRepository;
import com.odontoapp.repositories.UsuarioRepository;
import com.odontoapp.repositories.RolRepository;
import com.odontoapp.repositories.UsuarioRolRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PacienteService {

    private final UsuarioRepository usuarioRepo;
    private final PacienteRepository pacienteRepo;
    private final PasswordEncoder passwordEncoder;
    private final PacienteMapper pacienteMapper;
    private final RolRepository rolRepository;
    private final UsuarioRolRepository usuarioRolRepository;

    // =========================================================
    // CREAR PACIENTE CON USUARIO
    // Permite autorregistro y registro por personal autorizado.
    // =========================================================

    @Transactional
    public PacienteDTO crearPacienteConUsuario(
            UsuarioRequestDTO createUserDto,
            PacienteDTO pacienteDto) {

        if (createUserDto == null || pacienteDto == null) {
            throw new BadRequestException(
                    "Los datos del usuario y del paciente son obligatorios"
            );
        }

        validarDatosUsuario(createUserDto);

        if (usuarioRepo.existsByDocumento(
                createUserDto.getDocumento().trim())) {

            throw new BadRequestException(
                    "El documento ya se encuentra registrado"
            );
        }

        // Determinar quién realiza el registro.
        Usuario actor = obtenerActorSiEstaAutenticado();

        if (actor != null) {
            String rolActor = obtenerNombreRol(actor);

            if (!rolActor.equals("recepcionista")
                    && !rolActor.equals("administrador")) {

                throw new BadRequestException(
                        "No tienes permisos para registrar pacientes"
                );
            }
        }

        // El rol siempre se asigna desde el backend.
        Rol rolPaciente = rolRepository.findByNombre("paciente")
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "No existe el rol paciente en la base de datos"
                        )
                );

        LocalDateTime ahora = LocalDateTime.now();

        Usuario user = Usuario.builder()
                .nombreUsuario(createUserDto.getNombre().trim())
                .clave(passwordEncoder.encode(
                        createUserDto.getPassword()
                ))
                .nombres(createUserDto.getNombre().trim())
                .apellidos(createUserDto.getApellido().trim())
                .documento(createUserDto.getDocumento().trim())
                .correo(createUserDto.getEmail().trim())
                .telefono(createUserDto.getTelefono().trim())
                .fechaRegistro(ahora)
                .estado(true)
                .build();

        Usuario savedUser = usuarioRepo.save(user);

        UsuarioRol asignacion = UsuarioRol.builder()
                .usuario(savedUser)
                .rol(rolPaciente)
                .fechaAsignacion(ahora)
                .asignadoPor(actor)
                .build();

        savedUser.setUsuarioRol(asignacion);
        usuarioRolRepository.save(asignacion);

        Paciente paciente = Paciente.builder()
                .usuario(savedUser)
                .grupoSanguineo(pacienteDto.getGrupoSanguineo())
                .alergias(pacienteDto.getAlergias())
                .medicamentoAlergias(
                        pacienteDto.getMedicamentoAlergias()
                )
                .eps(pacienteDto.getEps())
                .build();

        Paciente savedPaciente = pacienteRepo.save(paciente);

        return pacienteMapper.toDto(savedPaciente);
    }

    // =========================================================
    // ACTUALIZAR PACIENTE
    // Cada rol puede modificar únicamente los campos permitidos.
    // =========================================================

    @Transactional
    public PacienteDTO actualizarPaciente(
            Integer id,
            PacienteDTO dto) {

        if (id == null || dto == null) {
            throw new BadRequestException(
                    "Los datos para actualizar el paciente son obligatorios"
            );
        }

        Paciente paciente = pacienteRepo.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Paciente no encontrado"
                        )
                );

        Usuario actor = obtenerActorObligatorio();
        String rolActor = obtenerNombreRol(actor);

        // Verificar que el usuario pueda realizar esta operación.
        boolean esPacientePropio =
                rolActor.equals("paciente")
                        && paciente.getIdUsuario()
                        .equals(actor.getIdUsuario());

        boolean esRecepcionista =
                rolActor.equals("recepcionista");

        boolean esAdministrador =
                rolActor.equals("administrador");

        boolean esOdontologo =
                rolActor.equals("odontologo");

        if (!esPacientePropio
                && !esRecepcionista
                && !esAdministrador
                && !esOdontologo) {

            throw new BadRequestException(
                    "No tienes permisos para actualizar este paciente"
            );
        }

        // -----------------------------------------------------
        // DATOS PERSONALES Y DE CONTACTO
        // Paciente propio, recepcionista o administrador.
        // -----------------------------------------------------

        if (esPacientePropio || esRecepcionista || esAdministrador) {

            if (dto.getUsuario() != null) {

                Usuario usuario = paciente.getUsuario();

                if (dto.getUsuario().getNombres() != null
                        && !dto.getUsuario().getNombres().isBlank()) {

                    usuario.setNombres(
                            dto.getUsuario().getNombres().trim()
                    );

                    // Mantener sincronizado el nombre de usuario.
                    usuario.setNombreUsuario(
                            dto.getUsuario().getNombres().trim()
                    );
                }

                if (dto.getUsuario().getApellidos() != null
                        && !dto.getUsuario().getApellidos().isBlank()) {

                    usuario.setApellidos(
                            dto.getUsuario().getApellidos().trim()
                    );
                }

                if (dto.getUsuario().getEmail() != null
                        && !dto.getUsuario().getEmail().isBlank()) {

                    usuario.setCorreo(
                            dto.getUsuario().getEmail().trim()
                    );
                }

                if (dto.getUsuario().getTelefono() != null
                        && !dto.getUsuario().getTelefono().isBlank()) {

                    usuario.setTelefono(
                            dto.getUsuario().getTelefono().trim()
                    );
                }

                usuarioRepo.save(usuario);
            }
        }

        // -----------------------------------------------------
        // DATOS CLÍNICOS
        // Exclusivamente para el odontólogo.
        // -----------------------------------------------------

        if (esOdontologo) {

            paciente.setGrupoSanguineo(
                    dto.getGrupoSanguineo()
            );

            paciente.setAlergias(
                    dto.getAlergias()
            );

            paciente.setMedicamentoAlergias(
                    dto.getMedicamentoAlergias()
            );
        }

        // -----------------------------------------------------
        // EPS
        // Odontólogo, recepcionista o administrador.
        // -----------------------------------------------------

        if (esOdontologo || esRecepcionista || esAdministrador) {

            paciente.setEps(dto.getEps());
        }

        Paciente pacienteActualizado = pacienteRepo.save(paciente);

        return pacienteMapper.toDto(pacienteActualizado);
    }

    // =========================================================
    // LISTAR PACIENTES
    // =========================================================

    @Transactional(readOnly = true)
    public List<PacienteDTO> listarPacientes() {

        return pacienteRepo.findAll()
                .stream()
                .map(pacienteMapper::toDto)
                .toList();
    }

    // =========================================================
    // VALIDACIONES
    // =========================================================

    private void validarDatosUsuario(UsuarioRequestDTO dto) {

        if (dto.getNombre() == null || dto.getNombre().isBlank()
                || dto.getApellido() == null || dto.getApellido().isBlank()
                || dto.getDocumento() == null || dto.getDocumento().isBlank()
                || dto.getEmail() == null || dto.getEmail().isBlank()
                || dto.getTelefono() == null || dto.getTelefono().isBlank()
                || dto.getPassword() == null || dto.getPassword().isBlank()) {

            throw new BadRequestException(
                    "Todos los datos personales, el documento, "
                            + "el correo, el teléfono y la contraseña "
                            + "son obligatorios"
            );
        }
    }

    // =========================================================
    // SEGURIDAD Y AUTENTICACIÓN
    // =========================================================

    /**
     * Devuelve el usuario autenticado.
     * Si la solicitud es anónima, devuelve null.
     */
    private Usuario obtenerActorSiEstaAutenticado() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {

            return null;
        }

        return buscarUsuarioAutenticado(authentication);
    }

    /**
     * Obtiene obligatoriamente un usuario autenticado.
     */
    private Usuario obtenerActorObligatorio() {

        Usuario actor = obtenerActorSiEstaAutenticado();

        if (actor == null) {
            throw new BadRequestException(
                    "Debes iniciar sesión para realizar esta operación"
            );
        }

        return actor;
    }

    /**
     * Busca el usuario a partir del documento contenido
     * en la autenticación de Spring Security.
     */
    private Usuario buscarUsuarioAutenticado(
            Authentication authentication) {

        Usuario usuario = usuarioRepo.findByDocumento(
                        authentication.getName()
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "No se encontró el usuario autenticado"
                        )
                );

        if (!Boolean.TRUE.equals(usuario.getEstado())) {
            throw new BadRequestException(
                    "El usuario se encuentra inactivo"
            );
        }

        obtenerNombreRol(usuario);

        return usuario;
    }

    /**
     * Obtiene el nombre del rol asociado al usuario.
     */
    private String obtenerNombreRol(Usuario usuario) {

        if (usuario.getUsuarioRol() == null
                || usuario.getUsuarioRol().getRol() == null
                || usuario.getUsuarioRol().getRol().getNombre() == null) {

            throw new BadRequestException(
                    "El usuario no tiene un rol asignado"
            );
        }

        return usuario.getUsuarioRol()
                .getRol()
                .getNombre()
                .toLowerCase();
    }
}
