package com.luis.escuela.repositories;

import com.luis.escuela.entities.Maestro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MaestroRepository extends JpaRepository<Maestro, Long> {
    boolean existsByNombreIgnoreCaseAndApellidoPaternoIgnoreCaseAndApellidoMaternoIgnoreCase(String nombre, String paterno, String materno);
    boolean existsByNombreIgnoreCaseAndApellidoPaternoIgnoreCaseAndApellidoMaternoIgnoreCaseAndIdNot(String nombre, String paterno, String materno, Long id);
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByTelefono(String telefono);
    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);
    boolean existsByTelefonoAndIdNot(String telefono, Long id);
}
