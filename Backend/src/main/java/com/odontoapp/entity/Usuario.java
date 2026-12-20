
package com.odontoapp.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "usuarios",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_usuarios_documento",
                        columnNames = "documento"
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_usuario")
    private Integer idUsuario;

    // Se permiten nombres de usuario repetidos.
    @Column(name = "nombre_usuario", nullable = false, length = 100)
    private String nombreUsuario;

    // Debe almacenarse siempre el hash BCrypt, nunca la contraseña original.
    @Column(name = "clave", nullable = false, length = 255)
    private String clave;

    @Column(name = "nombres", nullable = false, length = 100)
    private String nombres;

    @Column(name = "apellidos", nullable = false, length = 100)
    private String apellidos;

    @Column(name = "documento", nullable = false, length = 30)
    private String documento;

    // No es único: varios usuarios pueden compartir correo.
    @Column(name = "correo", nullable = false, length = 150)
    private String correo;

    @Column(name = "telefono", nullable = false, length = 20)
    private String telefono;

    @Column(name = "fecha_registro", nullable = false)
    private LocalDateTime fechaRegistro;

    @Column(name = "estado", nullable = false)
    @Builder.Default
    private Boolean estado = true;

    @OneToOne(
            mappedBy = "usuario",
            fetch = FetchType.LAZY
    )
    private UsuarioRol usuarioRol;
}
