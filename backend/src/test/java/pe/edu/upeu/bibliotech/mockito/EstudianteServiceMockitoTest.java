package pe.edu.upeu.bibliotech.mockito;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.edu.upeu.bibliotech.dto.EstudianteRequest;
import pe.edu.upeu.bibliotech.exception.ReglaNegocioException;
import pe.edu.upeu.bibliotech.model.EstadoEstudiante;
import pe.edu.upeu.bibliotech.model.Estudiante;
import pe.edu.upeu.bibliotech.repository.EstudianteRepository;
import pe.edu.upeu.bibliotech.service.EstudianteService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Mockito · EstudianteService (RN-02)")
class EstudianteServiceMockitoTest {

    @Mock private EstudianteRepository estudianteRepository;
    @InjectMocks private EstudianteService estudianteService;

    @Test
    @DisplayName("Registro exitoso: estado inicial ACTIVO")
    void registroQuedaActivo() {
        // Arrange
        when(estudianteRepository.existsByDni("70123456")).thenReturn(false);
        when(estudianteRepository.save(any(Estudiante.class))).thenAnswer(i -> i.getArgument(0));
        // Act
        Estudiante estudiante = estudianteService.registrar(new EstudianteRequest("70123456", "Ana Quispe"));
        // Assert
        assertEquals(EstadoEstudiante.ACTIVO, estudiante.getEstado());
        verify(estudianteRepository).save(any(Estudiante.class));
    }

    @Test
    @DisplayName("DNI duplicado → rechazo y nunca guarda")
    void dniDuplicadoNoGuarda() {
        // Arrange
        when(estudianteRepository.existsByDni("70123456")).thenReturn(true);
        // Act
        assertThrows(ReglaNegocioException.class,
                () -> estudianteService.registrar(new EstudianteRequest("70123456", "Otro")));
        // Assert
        verify(estudianteRepository, never()).save(any());
    }

    @Test
    @DisplayName("Listar devuelve los estudiantes")
    void listar() {
        when(estudianteRepository.findAll()).thenReturn(List.of());
        assertTrue(estudianteService.listar().isEmpty());
    }
}
