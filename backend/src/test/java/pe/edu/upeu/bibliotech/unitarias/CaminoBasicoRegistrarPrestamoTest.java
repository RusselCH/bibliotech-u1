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

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Camino básico de registrarPrestamo() (RN-03).
 * 4 decisiones (D1..D4) → V(G) = 4 + 1 = 5 caminos independientes; un caso por camino.
 */
@DisplayName("Camino básico · registrarPrestamo() · V(G) = 5")
class CaminoBasicoRegistrarPrestamoTest {

    private PrestamoRepository prestamoRepository;
    private LibroRepository libroRepository;
    private EstudianteRepository estudianteRepository;
    private PrestamoService service;

    @BeforeEach
    void preparar() {
        prestamoRepository = mock(PrestamoRepository.class);
        libroRepository = mock(LibroRepository.class);
        estudianteRepository = mock(EstudianteRepository.class);
        service = new PrestamoService(prestamoRepository, libroRepository, estudianteRepository);
        when(prestamoRepository.save(any(Prestamo.class))).thenAnswer(i -> i.getArgument(0));
    }

    private Libro libroCon(int ejemplares) {
        return new Libro(10L, "978-0132350884", "Clean Code", "Robert C. Martin", ejemplares);
    }

    private Estudiante estudiante(EstadoEstudiante estado) {
        return new Estudiante(1L, "70123456", "Ana Quispe", estado);
    }

    @Test
    @DisplayName("Camino 1 · D1 verdadero: el libro no existe → 404")
    void camino1_libroNoExiste() {
        // Arrange
        when(libroRepository.findById(10L)).thenReturn(Optional.empty());
        // Act
        RecursoNoEncontradoException error = assertThrows(RecursoNoEncontradoException.class,
                () -> service.registrarPrestamo(1L, 10L));
        // Assert
        assertEquals("El libro no existe", error.getMessage());
    }

    @Test
    @DisplayName("Camino 2 · D2 verdadero: 0 ejemplares → rechazo")
    void camino2_sinEjemplares() {
        // Arrange
        when(libroRepository.findById(10L)).thenReturn(Optional.of(libroCon(0)));
        // Act
        ReglaNegocioException error = assertThrows(ReglaNegocioException.class,
                () -> service.registrarPrestamo(1L, 10L));
        // Assert
        assertEquals("El libro no tiene ejemplares disponibles", error.getMessage());
    }

    @Test
    @DisplayName("Camino 3 · D3 verdadero: estudiante INACTIVO → rechazo")
    void camino3_estudianteInactivo() {
        // Arrange
        when(libroRepository.findById(10L)).thenReturn(Optional.of(libroCon(2)));
        when(estudianteRepository.findById(1L)).thenReturn(Optional.of(estudiante(EstadoEstudiante.INACTIVO)));
        // Act
        ReglaNegocioException error = assertThrows(ReglaNegocioException.class,
                () -> service.registrarPrestamo(1L, 10L));
        // Assert
        assertEquals("El estudiante no está ACTIVO", error.getMessage());
    }

    @Test
    @DisplayName("Camino 4 · D4 verdadero: ya tiene 3 préstamos activos (borde) → rechazo")
    void camino4_tresPrestamosActivos() {
        // Arrange
        when(libroRepository.findById(10L)).thenReturn(Optional.of(libroCon(2)));
        when(estudianteRepository.findById(1L)).thenReturn(Optional.of(estudiante(EstadoEstudiante.ACTIVO)));
        when(prestamoRepository.countByEstudianteIdAndEstado(1L, EstadoPrestamo.ACTIVO)).thenReturn(3L);
        // Act
        ReglaNegocioException error = assertThrows(ReglaNegocioException.class,
                () -> service.registrarPrestamo(1L, 10L));
        // Assert
        assertEquals("El estudiante ya tiene 3 préstamos activos", error.getMessage());
    }

    @Test
    @DisplayName("Camino 5 · todas las decisiones falsas: préstamo ACTIVO y baja un ejemplar")
    void camino5_prestamoAutorizado() {
        // Arrange
        Libro libro = libroCon(2);
        when(libroRepository.findById(10L)).thenReturn(Optional.of(libro));
        when(estudianteRepository.findById(1L)).thenReturn(Optional.of(estudiante(EstadoEstudiante.ACTIVO)));
        when(prestamoRepository.countByEstudianteIdAndEstado(1L, EstadoPrestamo.ACTIVO)).thenReturn(2L);
        // Act
        Prestamo prestamo = service.registrarPrestamo(1L, 10L);
        // Assert
        assertEquals(EstadoPrestamo.ACTIVO, prestamo.getEstado());
        assertEquals(1, libro.getEjemplaresDisponibles());
        assertNotNull(prestamo.getFechaPrestamo());
    }
}
