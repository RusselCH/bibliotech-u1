package pe.edu.upeu.bibliotech.mockito;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.edu.upeu.bibliotech.exception.RecursoNoEncontradoException;
import pe.edu.upeu.bibliotech.exception.ReglaNegocioException;
import pe.edu.upeu.bibliotech.model.*;
import pe.edu.upeu.bibliotech.repository.EstudianteRepository;
import pe.edu.upeu.bibliotech.repository.LibroRepository;
import pe.edu.upeu.bibliotech.repository.PrestamoRepository;
import pe.edu.upeu.bibliotech.service.PrestamoService;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

/** PrestamoService con sus tres repositorios simulados (@Mock + @InjectMocks), como MatriculaServiceTest de la Sesión 3. */
@ExtendWith(MockitoExtension.class)
@DisplayName("Mockito · PrestamoService")
class PrestamoServiceMockitoTest {

    @Mock private PrestamoRepository prestamoRepository;
    @Mock private LibroRepository libroRepository;
    @Mock private EstudianteRepository estudianteRepository;

    @InjectMocks private PrestamoService prestamoService;

    private final Libro libro = new Libro(10L, "978-0132350884", "Clean Code", "Robert C. Martin", 2);
    private final Estudiante activo = new Estudiante(1L, "70123456", "Ana Quispe", EstadoEstudiante.ACTIVO);

    @Test
    @DisplayName("Préstamo exitoso: guarda el préstamo y el libro con un ejemplar menos")
    void prestamoExitosoGuardaPrestamoYLibro() {
        // Arrange
        when(libroRepository.findById(10L)).thenReturn(Optional.of(libro));
        when(estudianteRepository.findById(1L)).thenReturn(Optional.of(activo));
        when(prestamoRepository.countByEstudianteIdAndEstado(1L, EstadoPrestamo.ACTIVO)).thenReturn(0L);
        when(prestamoRepository.save(any(Prestamo.class))).thenAnswer(i -> i.getArgument(0));
        // Act
        Prestamo prestamo = prestamoService.registrarPrestamo(1L, 10L);
        // Assert
        ArgumentCaptor<Libro> libroGuardado = ArgumentCaptor.forClass(Libro.class);
        verify(libroRepository).save(libroGuardado.capture());
        assertEquals(1, libroGuardado.getValue().getEjemplaresDisponibles());
        verify(prestamoRepository).save(any(Prestamo.class));
        assertEquals(activo, prestamo.getEstudiante());
        assertEquals(EstadoPrestamo.ACTIVO, prestamo.getEstado());
    }

    @Test
    @DisplayName("Rechazo: libro sin ejemplares → nunca consulta al estudiante ni guarda")
    void sinEjemplaresNoGuarda() {
        // Arrange
        libro.setEjemplaresDisponibles(0);
        when(libroRepository.findById(10L)).thenReturn(Optional.of(libro));
        // Act
        assertThrows(ReglaNegocioException.class, () -> prestamoService.registrarPrestamo(1L, 10L));
        // Assert
        verify(estudianteRepository, never()).findById(anyLong());
        verify(prestamoRepository, never()).save(any());
        verify(libroRepository, never()).save(any());
    }

    @Test
    @DisplayName("Rechazo: estudiante INACTIVO → no cuenta préstamos ni guarda")
    void estudianteInactivoNoGuarda() {
        // Arrange
        Estudiante inactivo = new Estudiante(1L, "70123456", "Ana Quispe", EstadoEstudiante.INACTIVO);
        when(libroRepository.findById(10L)).thenReturn(Optional.of(libro));
        when(estudianteRepository.findById(1L)).thenReturn(Optional.of(inactivo));
        // Act
        assertThrows(ReglaNegocioException.class, () -> prestamoService.registrarPrestamo(1L, 10L));
        // Assert
        verify(prestamoRepository, never()).countByEstudianteIdAndEstado(anyLong(), any());
        verify(prestamoRepository, never()).save(any());
        assertEquals(2, libro.getEjemplaresDisponibles());
    }

    @Test
    @DisplayName("Rechazo: 3 préstamos activos → no guarda")
    void maximoPrestamosNoGuarda() {
        // Arrange
        when(libroRepository.findById(10L)).thenReturn(Optional.of(libro));
        when(estudianteRepository.findById(1L)).thenReturn(Optional.of(activo));
        when(prestamoRepository.countByEstudianteIdAndEstado(1L, EstadoPrestamo.ACTIVO)).thenReturn(3L);
        // Act
        assertThrows(ReglaNegocioException.class, () -> prestamoService.registrarPrestamo(1L, 10L));
        // Assert
        verify(prestamoRepository, never()).save(any());
        verify(libroRepository, never()).save(any());
    }

    @Test
    @DisplayName("Rechazo: estudiante inexistente → 404 y no guarda")
    void estudianteInexistenteNoGuarda() {
        // Arrange
        when(libroRepository.findById(10L)).thenReturn(Optional.of(libro));
        when(estudianteRepository.findById(99L)).thenReturn(Optional.empty());
        // Act
        assertThrows(RecursoNoEncontradoException.class, () -> prestamoService.registrarPrestamo(99L, 10L));
        // Assert
        verify(prestamoRepository, never()).save(any());
    }

    @Test
    @DisplayName("Devolución exitosa: guarda el préstamo DEVUELTO y el libro con un ejemplar más")
    void devolucionGuarda() {
        // Arrange
        Prestamo prestamo = new Prestamo(5L, LocalDate.now(), EstadoPrestamo.ACTIVO, activo, libro);
        when(prestamoRepository.findById(5L)).thenReturn(Optional.of(prestamo));
        when(prestamoRepository.save(prestamo)).thenReturn(prestamo);
        // Act
        Prestamo resultado = prestamoService.devolverLibro(5L);
        // Assert
        verify(libroRepository).save(libro);
        verify(prestamoRepository).save(prestamo);
        assertEquals(EstadoPrestamo.DEVUELTO, resultado.getEstado());
        assertEquals(3, libro.getEjemplaresDisponibles());
    }

    @Test
    @DisplayName("Rechazo: devolver un préstamo inexistente → nunca guarda")
    void devolverInexistenteNoGuarda() {
        // Arrange
        when(prestamoRepository.findById(77L)).thenReturn(Optional.empty());
        // Act
        assertThrows(RecursoNoEncontradoException.class, () -> prestamoService.devolverLibro(77L));
        // Assert
        verify(libroRepository, never()).save(any());
        verify(prestamoRepository, never()).save(any());
    }

    @Test
    @DisplayName("Listar delega en el repositorio")
    void listarDelegaEnRepositorio() {
        // Arrange
        when(prestamoRepository.findAll()).thenReturn(List.of());
        // Act
        List<Prestamo> lista = prestamoService.listar();
        // Assert
        assertTrue(lista.isEmpty());
        verify(prestamoRepository).findAll();
    }
}
