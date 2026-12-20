package com.odontoapp.services;

import com.odontoapp.dto.user.OdontologoDTO;
import com.odontoapp.dto.user.UsuarioRequestDTO;
import com.odontoapp.dto.user.UsuarioResponseDTO;
import com.odontoapp.dto.user.CreateOdontologoLinkUserRequest;

import com.odontoapp.entity.Odontologo;
import com.odontoapp.entity.Rol;
import com.odontoapp.entity.Usuario;
import com.odontoapp.entity.UsuarioRol;

import com.odontoapp.exception.BadRequestException;
import com.odontoapp.exception.ResourceNotFoundException;

import com.odontoapp.mappers.OdontologoMapper;

import com.odontoapp.repositories.OdontologoRepository;
import com.odontoapp.repositories.RolRepository;
import com.odontoapp.repositories.UsuarioRepository;
import com.odontoapp.repositories.UsuarioRolRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OdontologoServiceImpl implements OdontologoService {

    private final OdontologoRepository odontologoRepository;
    private final UsuarioRepository usuarioRepository;
    private final OdontologoMapper odontologoMapper;
    private final PasswordEncoder passwordEncoder;
    private final RolRepository rolRepository;
    private final UsuarioRolRepository usuarioRolRepository;

    // ---------------------------------------------------------
    // CREAR ODONTÓLOGO CON UNA CUENTA NUEVA
    // ---------------------------------------------------------

    @Override
    @Transactional
    public OdontologoDTO crearOdontologoConUsuario(
            UsuarioRequestDTO createUserDto,
            OdontologoDTO odontologoDto) {

        // 1. Validar que la operación la realice un administrador.
        Usuario administrador = obtenerAdministradorAutenticado();

        // 2. Validar los datos recibidos.
        validarDatosUsuario(createUserDto);
        validarDatosOdontologo(odontologoDto);

        // 3. Verificar que el documento no esté registrado.
        if (usuarioRepository.existsByDocumento(
                createUserDto.getDocumento().trim())) {

            throw new BadRequestException(
                    "Ya existe un usuario registrado con ese documento"
            );
        }

        // 4. Consultar el rol de odontólogo.
        Rol rolOdontologo = rolRepository.findByNombre("odontologo")
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "No existe el rol odontologo en la base de datos"
                        )
                );

        // 5. Crear la cuenta de usuario.
        Usuario usuario = Usuario.builder()
                .nombreUsuario(createUserDto.getNombre().trim())
                .clave(passwordEncoder.encode(createUserDto.getPassword()))
                .nombres(createUserDto.getNombre().trim())
                .apellidos(createUserDto.getApellido().trim())
                .documento(createUserDto.getDocumento().trim())
                .correo(createUserDto.getEmail().trim())
                .telefono(createUserDto.getTelefono().trim())
                .fechaRegistro(LocalDateTime.now())
                .estado(true)
                .build();

        Usuario usuarioGuardado = usuarioRepository.save(usuario);

        // 6. Asignar el rol y registrar al administrador responsable.
        UsuarioRol asignacion = UsuarioRol.builder()
                .usuario(usuarioGuardado)
                .rol(rolOdontologo)
                .fechaAsignacion(LocalDateTime.now())
                .asignadoPor(administrador)
                .build();

        usuarioRolRepository.save(asignacion);

        // Sincronizar la relación en memoria.
        usuarioGuardado.setUsuarioRol(asignacion);

        // 7. Crear el perfil profesional del odontólogo.
        Odontologo odontologo = Odontologo.builder()
                .usuario(usuarioGuardado)
                .especialidad(odontologoDto.getEspecialidad().trim())
                .numeroLicencia(odontologoDto.getNumeroLicencia().trim())
                .trayectoriaProfesional(
                        odontologoDto.getTrayectoriaProfesional()
                )
                .build();

        Odontologo odontologoGuardado =
                odontologoRepository.save(odontologo);

        return odontologoMapper.toDto(odontologoGuardado);
    }

    // ---------------------------------------------------------
    // VINCULAR UNA CUENTA EXISTENTE
    // ---------------------------------------------------------

    @Override
    @Transactional
    public OdontologoDTO crearOdontologoVinculado(
            CreateOdontologoLinkUserRequest request) {

        // 1. Validar administrador autenticado.
        obtenerAdministradorAutenticado();

        // 2. Validar datos de la solicitud.
        if (request == null || request.getUserId() == null) {
            throw new BadRequestException(
                    "Debe seleccionar un usuario para vincular"
            );
        }

        validarDatosPerfil(
                request.getEspecialidad(),
                request.getNumeroLicencia()
        );

        // 3. Buscar la cuenta existente.
        Usuario usuario = usuarioRepository.findById(request.getUserId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Usuario no encontrado"
                        )
                );

        // 4. Verificar que la cuenta esté activa.
        if (!Boolean.TRUE.equals(usuario.getEstado())) {
            throw new BadRequestException(
                    "No se puede vincular un usuario inactivo"
            );
        }

        // 5. Verificar que tenga asignado el rol odontólogo.
        String nombreRol = obtenerNombreRol(usuario);

        if (!"odontologo".equals(nombreRol)) {
            throw new BadRequestException(
                    "El usuario seleccionado no tiene asignado el rol odontologo"
            );
        }

        // 6. Evitar perfiles duplicados.
        if (odontologoRepository.existsByUsuario_IdUsuario(
                request.getUserId())) {

            throw new BadRequestException(
                    "Ya existe un odontólogo vinculado a este usuario"
            );
        }

        // 7. Crear únicamente el perfil profesional.
        Odontologo odontologo = Odontologo.builder()
                .usuario(usuario)
                .especialidad(request.getEspecialidad().trim())
                .numeroLicencia(request.getNumeroLicencia().trim())
                .trayectoriaProfesional(
                        request.getTrayectoriaProfesional()
                )
                .build();

        return odontologoMapper.toDto(
                odontologoRepository.save(odontologo)
        );
    }

    // ---------------------------------------------------------
    // CONSULTAR UN ODONTÓLOGO
    // ---------------------------------------------------------

    @Override
    @Transactional(readOnly = true)
    public OdontologoDTO obtenerPorId(Integer id) {

        Odontologo odontologo = odontologoRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Odontólogo no encontrado"
                        )
                );

        return odontologoMapper.toDto(odontologo);
    }

    // ---------------------------------------------------------
    // LISTAR ODONTÓLOGOS
    // ---------------------------------------------------------

    @Override
    @Transactional(readOnly = true)
    public List<OdontologoDTO> listarTodos() {

        return odontologoRepository.findAll()
                .stream()
                .map(odontologoMapper::toDto)
                .toList();
    }

    // ---------------------------------------------------------
    // ACTUALIZAR ODONTÓLOGO
    // ---------------------------------------------------------

    @Override
    @Transactional
    public OdontologoDTO actualizar(Integer id, OdontologoDTO dto) {

        // Solo un administrador puede modificar el perfil.
        obtenerAdministradorAutenticado();

        if (dto == null) {
            throw new BadRequestException(
                    "Debe proporcionar los datos para actualizar"
            );
        }

        Odontologo odontologo = odontologoRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Odontólogo no encontrado"
                        )
                );

        Usuario usuario = odontologo.getUsuario();

        if (usuario == null
                || !Boolean.TRUE.equals(usuario.getEstado())) {

            throw new BadRequestException(
                    "No se puede actualizar un odontólogo inactivo"
            );
        }

        // Actualizar datos del perfil profesional.
        if (dto.getEspecialidad() != null) {
            if (dto.getEspecialidad().isBlank()) {
                throw new BadRequestException(
                        "La especialidad no puede estar vacía"
                );
            }

            odontologo.setEspecialidad(dto.getEspecialidad().trim());
        }

        if (dto.getNumeroLicencia() != null) {
            if (dto.getNumeroLicencia().isBlank()) {
                throw new BadRequestException(
                        "El número de licencia no puede estar vacío"
                );
            }

            odontologo.setNumeroLicencia(
                    dto.getNumeroLicencia().trim()
            );
        }

        if (dto.getTrayectoriaProfesional() != null) {
            if (dto.getTrayectoriaProfesional() < 0) {
                throw new BadRequestException(
                        "La trayectoria profesional no puede ser negativa"
                );
            }

            odontologo.setTrayectoriaProfesional(
                    dto.getTrayectoriaProfesional()
            );
        }

        // Actualizar solamente los datos personales permitidos.
        // No se modifican documento, contraseña, estado ni rol.
        if (dto.getUsuario() != null) {

            UsuarioResponseDTO datosUsuario = dto.getUsuario();

            if (datosUsuario.getNombre() != null) {
                if (datosUsuario.getNombre().isBlank()) {
                    throw new BadRequestException(
                            "El nombre no puede estar vacío"
                    );
                }

                usuario.setNombres(datosUsuario.getNombre().trim());
            }

            if (datosUsuario.getApellido() != null) {
                if (datosUsuario.getApellido().isBlank()) {
                    throw new BadRequestException(
                            "El apellido no puede estar vacío"
                    );
                }

                usuario.setApellidos(datosUsuario.getApellido().trim());
            }

            if (datosUsuario.getTelefono() != null) {
                if (datosUsuario.getTelefono().isBlank()) {
                    throw new BadRequestException(
                            "El teléfono no puede estar vacío"
                    );
                }

                usuario.setTelefono(datosUsuario.getTelefono().trim());
            }

            if (datosUsuario.getEmail() != null) {
                if (datosUsuario.getEmail().isBlank()) {
                    throw new BadRequestException(
                            "El correo no puede estar vacío"
                    );
                }

                usuario.setCorreo(datosUsuario.getEmail().trim());
            }

            usuarioRepository.save(usuario);
        }

        return odontologoMapper.toDto(
                odontologoRepository.save(odontologo)
        );
    }

    // ---------------------------------------------------------
    // BAJA LÓGICA DEL ODONTÓLOGO
    // ---------------------------------------------------------

    @Override
    @Transactional
    public void eliminar(Integer id) {

        // Solo un administrador puede dar de baja al odontólogo.
        obtenerAdministradorAutenticado();

        Odontologo odontologo = odontologoRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Odontólogo no encontrado"
                        )
                );

        Usuario usuario = odontologo.getUsuario();

        if (usuario == null) {
            throw new BadRequestException(
                    "El perfil del odontólogo no tiene un usuario asociado"
            );
        }

        if (!Boolean.TRUE.equals(usuario.getEstado())) {
            throw new BadRequestException(
                    "El odontólogo ya se encuentra inactivo"
            );
        }

        // No eliminar físicamente el perfil ni sus relaciones.
        usuario.setEstado(false);

        usuarioRepository.save(usuario);
    }

    // ---------------------------------------------------------
    // VALIDACIONES Y MÉTODOS AUXILIARES
    // ---------------------------------------------------------

    private void validarDatosUsuario(UsuarioRequestDTO dto) {

        if (dto == null) {
            throw new BadRequestException(
                    "Debe proporcionar los datos del usuario"
            );
        }

        if (dto.getNombre() == null || dto.getNombre().isBlank()
                || dto.getApellido() == null || dto.getApellido().isBlank()
                || dto.getDocumento() == null || dto.getDocumento().isBlank()
                || dto.getEmail() == null || dto.getEmail().isBlank()
                || dto.getTelefono() == null || dto.getTelefono().isBlank()
                || dto.getPassword() == null || dto.getPassword().isBlank()) {

            throw new BadRequestException(
                    "Todos los datos obligatorios del usuario deben estar completos"
            );
        }
    }

    private void validarDatosOdontologo(OdontologoDTO dto) {

        if (dto == null) {
            throw new BadRequestException(
                    "Debe proporcionar los datos del perfil odontológico"
            );
        }

        validarDatosPerfil(
                dto.getEspecialidad(),
                dto.getNumeroLicencia()
        );

        if (dto.getTrayectoriaProfesional() != null
                && dto.getTrayectoriaProfesional() < 0) {

            throw new BadRequestException(
                    "La trayectoria profesional no puede ser negativa"
            );
        }
    }

    private void validarDatosPerfil(
            String especialidad,
            String numeroLicencia) {

        if (especialidad == null || especialidad.isBlank()
                || numeroLicencia == null || numeroLicencia.isBlank()) {

            throw new BadRequestException(
                    "La especialidad y el número de licencia son obligatorios"
            );
        }
    }

    private String obtenerNombreRol(Usuario usuario) {

        if (usuario.getUsuarioRol() == null
                || usuario.getUsuarioRol().getRol() == null) {

            return null;
        }

        return usuario.getUsuarioRol().getRol().getNombre();
    }

    private Usuario obtenerAdministradorAutenticado() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication.getName() == null
                || authentication.getName().isBlank()
                || "anonymousUser".equals(authentication.getName())) {

            throw new AccessDeniedException(
                    "Se requiere una sesión autenticada de administrador"
            );
        }

        Usuario administrador = usuarioRepository
                .findByDocumento(authentication.getName())
                .orElseThrow(() ->
                        new AccessDeniedException(
                                "No se encontró el usuario autenticado"
                        )
                );

        if (!Boolean.TRUE.equals(administrador.getEstado())
                || !"administrador".equals(
                obtenerNombreRol(administrador))) {

            throw new AccessDeniedException(
                    "No tiene permisos para realizar esta operación"
            );
        }

        return administrador;
    }
}