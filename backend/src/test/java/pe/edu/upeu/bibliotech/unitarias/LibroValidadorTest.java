package pe.edu.upeu.bibliotech.unitarias;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pe.edu.upeu.bibliotech.dto.LibroRequest;
import pe.edu.upeu.bibliotech.exception.ReglaNegocioException;
import pe.edu.upeu.bibliotech.model.Libro;
import pe.edu.upeu.bibliotech.service.LibroValidador;

import static org.junit.jupiter.api.Assertions.*;

/** RN-01: los casos CP01 a CP06 de la Sesión 1 convertidos en pruebas JUnit 5 (patrón AAA). */
@DisplayName("RN-01 · Validaciones al registrar un libro")
class LibroValidadorTest {

    private final LibroValidador validador = new LibroValidador();

    @Test
    @DisplayName("CP01 · Libro con todos los datos válidos se acepta")
    void cp01_libroValidoSeAcepta() {
        // Arrange
        LibroRequest libro = new LibroRequest("978-0132350884", "Clean Code", "Robert C. Martin", 5);
        // Act + Assert
        assertDoesNotThrow(() -> validador.validar(libro));
    }

    @Test
    @DisplayName("CP02 · ISBN vacío se rechaza")
    void cp02_isbnVacioSeRechaza() {
        // Arrange
        LibroRequest libro = new LibroRequest("   ", "Clean Code", "Robert C. Martin", 5);
        // Act
        ReglaNegocioException error = assertThrows(ReglaNegocioException.class, () -> validador.validar(libro));
        // Assert
        assertEquals("El ISBN es obligatorio", error.getMessage());
    }

    @Test
    @DisplayName("CP03 · Título nulo se rechaza")
    void cp03_tituloNuloSeRechaza() {
        // Arrange
        LibroRequest libro = new LibroRequest("978-0132350884", null, "Robert C. Martin", 5);
        // Act
        ReglaNegocioException error = assertThrows(ReglaNegocioException.class, () -> validador.validar(libro));
        // Assert
        assertEquals("El título es obligatorio", error.getMessage());
    }

    @Test
    @DisplayName("CP04 · Autor vacío se rechaza")
    void cp04_autorVacioSeRechaza() {
        // Arrange
        LibroRequest libro = new LibroRequest("978-0132350884", "Clean Code", "", 5);
        // Act
        ReglaNegocioException error = assertThrows(ReglaNegocioException.class, () -> validador.validar(libro));
        // Assert
        assertEquals("El autor es obligatorio", error.getMessage());
    }

    @Test
    @DisplayName("CP05 · Ejemplares negativos (-1, borde inferior inválido) se rechazan")
    void cp05_ejemplaresNegativosSeRechazan() {
        // Arrange
        LibroRequest libro = new LibroRequest("978-0132350884", "Clean Code", "Robert C. Martin", -1);
        // Act
        ReglaNegocioException error = assertThrows(ReglaNegocioException.class, () -> validador.validar(libro));
        // Assert
        assertEquals("Los ejemplares deben ser mayores o iguales a 0", error.getMessage());
    }

    @Test
    @DisplayName("CP06 · Ejemplares = 0 (borde válido) se acepta y el libro queda NO DISPONIBLE")
    void cp06_ceroEjemplaresEsValidoYNoDisponible() {
        // Arrange
        LibroRequest datos = new LibroRequest("978-0132350884", "Clean Code", "Robert C. Martin", 0);
        Libro libro = new Libro(1L, datos.isbn(), datos.titulo(), datos.autor(), datos.ejemplaresDisponibles());
        // Act
        validador.validar(datos);
        String estado = libro.getEstado();
        // Assert
        assertEquals("NO DISPONIBLE", estado);
    }

    @Test
    @DisplayName("Borde · 1 ejemplar deja el libro DISPONIBLE (CA-06)")
    void unEjemplarDejaElLibroDisponible() {
        // Arrange
        Libro libro = new Libro(1L, "978-0132350884", "Clean Code", "Robert C. Martin", 1);
        // Act
        String estado = libro.getEstado();
        // Assert
        assertEquals("DISPONIBLE", estado);
    }

    @Test
    @DisplayName("Ejemplares nulos se rechazan")
    void ejemplaresNulosSeRechazan() {
        // Arrange
        LibroRequest libro = new LibroRequest("978-0132350884", "Clean Code", "Robert C. Martin", null);
        // Act + Assert
        assertThrows(ReglaNegocioException.class, () -> validador.validar(libro));
    }

    @Test
    @DisplayName("Solicitud sin cuerpo se rechaza")
    void libroNuloSeRechaza() {
        assertThrows(ReglaNegocioException.class, () -> validador.validar(null));
    }

    @Test
    @DisplayName("Mejora de cobertura · libro sin dato de ejemplares queda NO DISPONIBLE")
    void libroSinEjemplaresDefinidosNoDisponible() {
        assertEquals("NO DISPONIBLE", new Libro().getEstado());
    }
}
