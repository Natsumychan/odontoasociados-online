
package com.odontoapp.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "historial_cambios_clinicos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HistorialCambiosClinicos {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_historial_cambio")
    private Integer idHistorialCambio;

    // Registro clínico que fue modificado.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_registro_clinico", nullable = false)
    private RegistroClinico registroClinico;

    // Odontólogo que realizó la modificación.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario_odontologo", nullable = false)
    private Usuario odontologo;

    // Fecha y hora en que se realizó el cambio.
    @Column(name = "fecha_cambio", nullable = false)
    private LocalDateTime fechaCambio;

    // Campo del registro clínico que fue modificado.
    @Column(name = "campo_modificado", nullable = false, length = 100)
    private String campoModificado;

    // Contenido anterior del campo.
    @Column(name = "valor_anterior", columnDefinition = "TEXT")
    private String valorAnterior;

    // Contenido nuevo del campo.
    @Column(name = "valor_nuevo", columnDefinition = "TEXT")
    private String valorNuevo;

    // Motivo de la modificación, cuando corresponda.
    @Column(name = "motivo_cambio", columnDefinition = "TEXT")
    private String motivoCambio;
}

