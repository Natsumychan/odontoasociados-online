
package com.odontoapp.repositories;

import com.odontoapp.entity.RolPermiso;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RolPermisoRepository extends JpaRepository<RolPermiso, Integer> {

    List<RolPermiso> findByRol_IdRol(Integer idRol);

    List<RolPermiso> findByRol_IdRolAndActivoTrueAndPermiso_EstadoTrue(
            Integer idRol
    );

    Optional<RolPermiso> findByRol_IdRolAndPermiso_IdPermiso(
            Integer idRol,
            Integer idPermiso
    );
}
