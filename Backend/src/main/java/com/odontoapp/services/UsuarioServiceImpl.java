package com.odontoapp.services;

import com.odontoapp.dto.user.UsuarioRequestDTO;
import com.odontoapp.dto.user.UsuarioResponseDTO;
import com.odontoapp.entity.Rol;
import com.odontoapp.entity.Usuario;
import com.odontoapp.entity.UsuarioRol;
import com.odontoapp.exception.BadRequestException;
import com.odontoapp.exception.ResourceNotFoundException;
import com.odontoapp.mappers.UsuarioMapper;
import com.odontoapp.repositories.RolRepository;
import com.odontoapp.repositories.UsuarioRepository;
import com.odontoapp.repositories.UsuarioRolRepository;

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
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioRepository repository;
    private final UsuarioMapper mapper;
    private final PasswordEncoder passwordEncoder;
    private final RolRepository rolRepository;
    private final UsuarioRolRepository usuarioRolRepository;

    // CREAR ADMINISTRADOR
    @Override
    @Transactional
    public UsuarioResponseDTO crearUsuario(UsuarioRequestDTO dto) {

        if (dto == null) {
            throw new BadRequestException(
                    "Debe proporcionar los datos del usuario."
            );
        }

        validarDatosObligatorios(dto);

        // Este servicio solamente crea administradores.
        if (!"administrador".equalsIgnoreCase(
                dto.getRol() == null ? "" : dto.getRol().trim())) {

            throw new BadRequestException(
                    "Este servicio solamente permite crear administradores."
            );
        }

        // Verificar quién realiza la operación.
        Usuario administrador = obtenerAdministradorAutenticado();

        String documento = dto.getDocumento().trim();

        if (repository.existsByDocumento(documento)) {
            throw new BadRequestException(
                    "El documento ya está registrado."
            );
        }

        Rol rolAdministrador = rolRepository
                .findByNombre("administrador")
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "No existe el rol administrador."
                        )
                );

        LocalDateTime ahora = LocalDateTime.now();

        Usuario usuario = mapper.toEntity(dto);

        usuario.setNombreUsuario(dto.getNombre().trim());
        usuario.setClave(
                passwordEncoder.encode(dto.getPassword())
        );
        usuario.setDocumento(documento);
        usuario.setFechaRegistro(ahora);
        usuario.setEstado(true);

        Usuario guardado = repository.save(usuario);

        UsuarioRol asignacion = UsuarioRol.builder()
                .usuario(guardado)
                .rol(rolAdministrador)
                .fechaAsignacion(ahora)
                .asignadoPor(administrador)
                .build();

        usuarioRolRepository.save(asignacion);
        guardado.setUsuarioRol(asignacion);

        return convertirRespuesta(guardado);
    }

    // CONSULTAR POR ID
    @Override
    @Transactional(readOnly = true)
    public UsuarioResponseDTO obtenerPorId(Integer id) {

        Usuario usuario = repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Usuario no encontrado."
                        )
                );

        return convertirRespuesta(usuario);
    }

    // LISTAR USUARIOS
    @Override
    @Transactional(readOnly = true)
    public List<UsuarioResponseDTO> listarTodos() {

        return repository.findAll()
                .stream()
                .map(this::convertirRespuesta)
                .toList();
    }

    // ACTUALIZAR DATOS GENERALES
    @Override
    @Transactional
    public UsuarioResponseDTO actualizarUsuario(
            Integer id,
            UsuarioRequestDTO dto) {

        if (dto == null) {
            throw new BadRequestException(
                    "Debe proporcionar los datos para actualizar."
            );
        }

        Usuario usuario = repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Usuario no encontrado."
                        )
                );

        // El mapper no modifica documento, rol, estado,
        // nombreUsuario ni contraseña.
        mapper.updateEntityFromDto(dto, usuario);

        // La contraseña solo cambia si se envía una nueva.
        if (dto.getPassword() != null
                && !dto.getPassword().isBlank()) {

            usuario.setClave(
                    passwordEncoder.encode(dto.getPassword())
            );
        }

        Usuario actualizado = repository.save(usuario);

        return convertirRespuesta(actualizado);
    }

    // DESACTIVAR USUARIO
    @Override
    @Transactional
    public void eliminarUsuario(Integer id) {

        Usuario administrador = obtenerAdministradorAutenticado();

        Usuario usuario = repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Usuario no encontrado."
                        )
                );

        if (administrador.getIdUsuario().equals(id)) {
            throw new BadRequestException(
                    "No puedes desactivar tu propia cuenta."
            );
        }

        if (!Boolean.TRUE.equals(usuario.getEstado())) {
            throw new BadRequestException(
                    "El usuario ya se encuentra inactivo."
            );
        }

        // Baja lógica: conservar el registro y sus relaciones.
        usuario.setEstado(false);

        repository.save(usuario);
    }

    // VALIDAR DATOS OBLIGATORIOS
    private void validarDatosObligatorios(UsuarioRequestDTO dto) {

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

    // OBTENER ADMINISTRADOR AUTENTICADO
    private Usuario obtenerAdministradorAutenticado() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication.getName() == null
                || "anonymousUser".equals(authentication.getName())) {

            throw new BadRequestException(
                    "Se requiere un administrador autenticado."
            );
        }

        Usuario administrador = repository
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
                    "La operación requiere un administrador activo."
            );
        }

        return administrador;
    }

    // CONSTRUIR RESPUESTA CON EL ROL
    private UsuarioResponseDTO convertirRespuesta(Usuario usuario) {

        UsuarioResponseDTO respuesta = mapper.toResponse(usuario);

        String nombreRol = usuario.getUsuarioRol() != null
                && usuario.getUsuarioRol().getRol() != null
                ? usuario.getUsuarioRol().getRol().getNombre()
                : null;

        respuesta.setRol(nombreRol);

        return respuesta;
    }
}
