package com.odontoapp.mappers;

import com.odontoapp.dto.data.CitaDTO;
import com.odontoapp.entity.Cita;
import com.odontoapp.entity.Tratamiento;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface CitaMapper {

    @Mapping(target = "id", source = "idCita")

    // Datos del paciente
    @Mapping(target = "pacienteId", source = "paciente.idUsuario")
    @Mapping(
            target = "pacienteNombre",
            expression = "java(c.getPaciente().getNombres() + \" \" + c.getPaciente().getApellidos())"
    )

    // Datos del odontólogo
    @Mapping(target = "odontologoId", source = "odontologo.idUsuario")
    @Mapping(
            target = "odontologoNombre",
            expression = "java(c.getOdontologo().getNombres() + \" \" + c.getOdontologo().getApellidos())"
    )

    // Fecha y hora
    @Mapping(target = "fecha", expression = "java(c.getFecha().toString())")
    @Mapping(target = "hora", expression = "java(c.getHora().toString())")

    // Motivo de la cita
    @Mapping(target = "comentario", source = "motivo")

    // Colección de tratamientos
    @Mapping(
            target = "tratamientosIds",
            expression = "java(obtenerTratamientosIds(c))"
    )
    @Mapping(
            target = "tratamientosNombres",
            expression = "java(obtenerTratamientosNombres(c))"
    )

    // No se utiliza un único tratamiento en el DTO.
    @Mapping(target = "tratamientoId", ignore = true)
    @Mapping(target = "tratamientoNombre", ignore = true)

    CitaDTO toDto(Cita c);

    // Obtiene los identificadores de los tratamientos.
    default List<Integer> obtenerTratamientosIds(Cita c) {

        if (c.getTratamientos() == null
                || c.getTratamientos().isEmpty()) {
            return List.of();
        }

        return c.getTratamientos()
                .stream()
                .map(Tratamiento::getIdTratamiento)
                .toList();
    }

    // Obtiene los nombres de los tratamientos.
    default List<String> obtenerTratamientosNombres(Cita c) {

        if (c.getTratamientos() == null
                || c.getTratamientos().isEmpty()) {
            return List.of();
        }

        return c.getTratamientos()
                .stream()
                .map(Tratamiento::getNombre)
                .toList();
    }
}
