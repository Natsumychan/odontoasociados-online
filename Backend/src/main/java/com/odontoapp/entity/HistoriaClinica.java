
package com.odontoapp.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "historia_clinica")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HistoriaClinica {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_historia_clinica")
    private Integer idHistoriaClinica;

    // Paciente propietario de la historia clínica.
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario_paciente", nullable = false, unique = true)
    private Paciente paciente;

    // Fecha de creación de la historia clínica.
    @Column(name = "fecha_creacion", nullable = false)
    private LocalDateTime fechaCreacion;

    // Última actualización de la historia clínica.
    @Column(name = "fecha_actualizacion")
    private LocalDateTime fechaActualizacion;

    // Observaciones generales de la historia clínica.
    @Column(name = "observaciones_generales", columnDefinition = "TEXT")
    private String observacionesGenerales;
}
