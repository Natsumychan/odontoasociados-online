package com.odontoapp.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "registro_clinico")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegistroClinico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_registro_clinico")
    private Integer idRegistroClinico;

    // Historia clínica a la que pertenece este registro.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_historia_clinica", nullable = false)
    private HistoriaClinica historiaClinica;

    // Odontólogo responsable de la atención y del registro.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario_odontologo", nullable = false)
    private Usuario odontologo;

    // Cita relacionada con la atención, si corresponde.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_cita")
    private Cita cita;

    // Fecha y hora en que se realizó el registro clínico.
    @Column(name = "fecha_registro", nullable = false)
    private LocalDateTime fechaRegistro;

    // Motivo de consulta del paciente.
    @Column(name = "motivo_consulta", columnDefinition = "TEXT")
    private String motivoConsulta;

    // Hallazgos y evaluación odontológica.
    @Column(name = "evaluacion", columnDefinition = "TEXT")
    private String evaluacion;

    // Diagnóstico establecido por el odontólogo.
    @Column(name = "diagnostico", columnDefinition = "TEXT")
    private String diagnostico;

    // Procedimientos y actividades realizadas.
    @Column(name = "procedimiento", columnDefinition = "TEXT")
    private String procedimiento;

    // Indicaciones y recomendaciones al paciente.
    @Column(name = "recomendaciones", columnDefinition = "TEXT")
    private String recomendaciones;
}

