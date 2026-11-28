package pe.edu.upeu.bibliotech.service;

import pe.edu.upeu.bibliotech.dto.EstudianteRequest;
import pe.edu.upeu.bibliotech.exception.ReglaNegocioException;

/** RN-02 (parte que no depende de la base de datos): DNI de 8 dígitos y nombre obligatorios. */
public class EstudianteValidador {

    public void validar(EstudianteRequest estudiante) {
        if (estudiante == null) {
            throw new ReglaNegocioException("Los datos del estudiante son obligatorios");
        }
        if (estudiante.dni() == null || estudiante.dni().isBlank()) {
            throw new ReglaNegocioException("El DNI es obligatorio");
        }
        if (!estudiante.dni().trim().matches("\\d{8}")) {
            throw new ReglaNegocioException("El DNI debe tener 8 dígitos");
        }
        if (estudiante.nombre() == null || estudiante.nombre().isBlank()) {
            throw new ReglaNegocioException("El nombre es obligatorio");
        }
    }
}
