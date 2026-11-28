package pe.edu.upeu.bibliotech.unitarias;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pe.edu.upeu.bibliotech.exception.RecursoNoEncontradoException;
import pe.edu.upeu.bibliotech.exception.ReglaNegocioException;
import pe.edu.upeu.bibliotech.model.*;
import pe.edu.upeu.bibliotech.repository.EstudianteRepository;
import pe.edu.upeu.bibliotech.repository.LibroRepository;
import pe.edu.upeu.bibliotech.repository.PrestamoRepository;
import pe.edu.upeu.bibliotech.service.PrestamoService;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Camino básico de devolverLibro() (RN-04).
 * 2 decisiones (D1 ¿existe?, D2 ¿está ACTIVO?) → V(G) = 2 + 1 = 3 caminos independientes.
 */
@DisplayName("Camino básico · devolverLibro() · V(G) = 3")
class CaminoBasicoDevolverLibroTest {

    private PrestamoRepository prestamoRepository;
    private LibroRepository libroRepository;
    private PrestamoService service;

    @BeforeEach
    void preparar() {
        prestamoRepository = mock(PrestamoRepository.class);
        libroRepository = mock(LibroRepository.class);
        service = new PrestamoService(prestamoRepository, libroRepository, mock(EstudianteRepository.class));
        when(prestamoRepository.save(any(Prestamo.class))).thenAnswer(i -> i.getArgument(0));
    }

    private Prestamo prestamo(EstadoPrestamo estado, Libro libro) {
        Estudiante estudiante = new Estudiante(1L, "70123456", "Ana Quispe", EstadoEstudiante.ACTIVO);
        return new Prestamo(5L, LocalDate.now(), estado, estudiante, libro);
    }

    @Test
    @DisplayName("Camino 1 · D1 verdadero: el préstamo no existe → 404")
    void camino1_prestamoNoExiste() {
        // Arrange
        when(prestamoRepository.findById(5L)).thenReturn(Optional.empty());
        // Act
        RecursoNoEncontradoException error = assertThrows(RecursoNoEncontradoException.class,
                () -> service.devolverLibro(5L));
        // Assert
        assertEquals("El préstamo no existe", error.getMessage());
    }

    @Test
    @DisplayName("Camino 2 · D2 verdadero: el préstamo ya está DEVUELTO → rechazo")
    void camino2_prestamoYaDevuelto() {
        // Arrange
        Libro libro = new Libro(10L, "978-0132350884", "Clean Code", "Robert C. Martin", 2);
        when(prestamoRepository.findById(5L)).thenReturn(Optional.of(prestamo(EstadoPrestamo.DEVUELTO, libro)));
        // Act
        ReglaNegocioException error = assertThrows(ReglaNegocioException.class, () -> service.devolverLibro(5L));
        // Assert
        assertEquals("El préstamo ya fue devuelto", error.getMessage());
        assertEquals(2, libro.getEjemplaresDisponibles(), "no debe sumar ejemplares dos veces");
    }

    @Test
    @DisplayName("Camino 3 · decisiones falsas: pasa a DEVUELTO y sube un ejemplar")
    void camino3_devolucionCorrecta() {
        // Arrange
        Libro libro = new Libro(10L, "978-0132350884", "Clean Code", "Robert C. Martin", 0);
        when(prestamoRepository.findById(5L)).thenReturn(Optional.of(prestamo(EstadoPrestamo.ACTIVO, libro)));
        // Act
        Prestamo resultado = service.devolverLibro(5L);
        // Assert
        assertEquals(EstadoPrestamo.DEVUELTO, resultado.getEstado());
        assertEquals(1, libro.getEjemplaresDisponibles());
        assertEquals("DISPONIBLE", libro.getEstado());
    }
}
