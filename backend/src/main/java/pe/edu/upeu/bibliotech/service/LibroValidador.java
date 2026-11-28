package pe.edu.upeu.bibliotech.service;

import pe.edu.upeu.bibliotech.dto.LibroRequest;
import pe.edu.upeu.bibliotech.exception.ReglaNegocioException;

/**
 * RN-01 (parte que no depende de la base de datos): ISBN, título y autor
 * obligatorios; ejemplares mayor o igual a 0.
 */
public class LibroValidador {

    public void validar(LibroRequest libro) {
        if (libro == null) {
            throw new ReglaNegocioException("Los datos del libro son obligatorios");
        }
        if (vacio(libro.isbn())) {
            throw new ReglaNegocioException("El ISBN es obligatorio");
        }
        if (vacio(libro.titulo())) {
            throw new ReglaNegocioException("El título es obligatorio");
        }
        if (vacio(libro.autor())) {
            throw new ReglaNegocioException("El autor es obligatorio");
        }
        if (libro.ejemplaresDisponibles() == null || libro.ejemplaresDisponibles() < 0) {
            throw new ReglaNegocioException("Los ejemplares deben ser mayores o iguales a 0");
        }
    }

    private boolean vacio(String texto) {
        return texto == null || texto.isBlank();
    }
}
