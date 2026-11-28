package pe.edu.upeu.bibliotech.unitarias;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pe.edu.upeu.bibliotech.dto.EstudianteRequest;
import pe.edu.upeu.bibliotech.exception.ReglaNegocioException;
import pe.edu.upeu.bibliotech.service.EstudianteValidador;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("RN-02 · Validaciones al registrar un estudiante")
class EstudianteValidadorTest {

    private final EstudianteValidador validador = new EstudianteValidador();

    @Test
    @DisplayName("Estudiante con DNI de 8 dígitos y nombre se acepta")
    void estudianteValidoSeAcepta() {
        // Arrange
        EstudianteRequest estudiante = new EstudianteRequest("70123456", "Ana Quispe");
        // Act + Assert
        assertDoesNotThrow(() -> validador.validar(estudiante));
    }

    @Test
    @DisplayName("DNI vacío se rechaza")
    void dniVacioSeRechaza() {
        // Arrange
        EstudianteRequest estudiante = new EstudianteRequest("", "Ana Quispe");
        // Act
        ReglaNegocioException error = assertThrows(ReglaNegocioException.class, () -> validador.validar(estudiante));
        // Assert
        assertEquals("El DNI es obligatorio", error.getMessage());
    }

    @Test
    @DisplayName("Borde · DNI de 7 dígitos se rechaza")
    void dniDeSieteDigitosSeRechaza() {
        // Arrange
        EstudianteRequest estudiante = new EstudianteRequest("7012345", "Ana Quispe");
        // Act
        ReglaNegocioException error = assertThrows(ReglaNegocioException.class, () -> validador.validar(estudiante));
        // Assert
        assertEquals("El DNI debe tener 8 dígitos", error.getMessage());
    }

    @Test
    @DisplayName("DNI con letras se rechaza")
    void dniConLetrasSeRechaza() {
        assertThrows(ReglaNegocioException.class,
                () -> validador.validar(new EstudianteRequest("7012345A", "Ana Quispe")));
    }

    @Test
    @DisplayName("Nombre vacío se rechaza")
    void nombreVacioSeRechaza() {
        // Arrange
        EstudianteRequest estudiante = new EstudianteRequest("70123456", "  ");
        // Act
        ReglaNegocioException error = assertThrows(ReglaNegocioException.class, () -> validador.validar(estudiante));
        // Assert
        assertEquals("El nombre es obligatorio", error.getMessage());
    }

    @Test
    @DisplayName("Solicitud sin cuerpo se rechaza")
    void estudianteNuloSeRechaza() {
        assertThrows(ReglaNegocioException.class, () -> validador.validar(null));
    }

    @Test
    @DisplayName("Mejora de cobertura · DNI nulo se rechaza")
    void dniNuloSeRechaza() {
        // Arrange
        EstudianteRequest estudiante = new EstudianteRequest(null, "Ana Quispe");
        // Act
        ReglaNegocioException error = assertThrows(ReglaNegocioException.class, () -> validador.validar(estudiante));
        // Assert
        assertEquals("El DNI es obligatorio", error.getMessage());
    }

    @Test
    @DisplayName("Mejora de cobertura · nombre nulo se rechaza")
    void nombreNuloSeRechaza() {
        assertThrows(ReglaNegocioException.class,
                () -> validador.validar(new EstudianteRequest("70123456", null)));
    }
}
