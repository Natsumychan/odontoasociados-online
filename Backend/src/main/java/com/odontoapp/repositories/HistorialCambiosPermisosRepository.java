
package com.odontoapp.repositories;

import com.odontoapp.entity.HistorialCambiosPermisos;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HistorialCambiosPermisosRepository
        extends JpaRepository<HistorialCambiosPermisos, Integer> {

    List<HistorialCambiosPermisos>
    findByRol_IdRolOrderByFechaHoraDesc(Integer idRol);
}

