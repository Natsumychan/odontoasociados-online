
package com.odontoapp.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "tratamiento_paciente")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TratamientoPaciente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_tratamiento_paciente")
    private Integer idTratamientoPaciente;

    // Paciente al que se le asigna el tratamiento.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario_paciente", nullable = false)
    private Usuario paciente;

    // Tratamiento del catálogo general.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_tratamiento", nullable = false)
    private Tratamiento tratamiento;

    // Odontólogo responsable de la asignación.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario_odontologo", nullable = false)
    private Usuario odontologo;

    // Cita relacionada, si el tratamiento se origina en una cita.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_cita")
    private Cita cita;

    @Column(name = "fecha_inicio", nullable = false)
    private LocalDate fechaInicio;

    @Column(name = "fecha_fin")
    private LocalDate fechaFin;

    // pendiente, en_proceso, completado, cancelado.
    @Column(name = "estado", nullable = false, length = 20)
    @Builder.Default
    private String estado = "pendiente";

    @Column(name = "observaciones", columnDefinition = "TEXT")
    private String observaciones;
}

