package pe.edu.upeu.bibliotech.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.upeu.bibliotech.exception.RecursoNoEncontradoException;
import pe.edu.upeu.bibliotech.exception.ReglaNegocioException;
import pe.edu.upeu.bibliotech.model.*;
import pe.edu.upeu.bibliotech.repository.EstudianteRepository;
import pe.edu.upeu.bibliotech.repository.LibroRepository;
import pe.edu.upeu.bibliotech.repository.PrestamoRepository;

import java.time.LocalDate;
import java.util.List;

@Service
public class PrestamoService {

    static final int MAXIMO_PRESTAMOS_ACTIVOS = 3;

    private final PrestamoRepository prestamoRepository;
    private final LibroRepository libroRepository;
    private final EstudianteRepository estudianteRepository;

    public PrestamoService(PrestamoRepository prestamoRepository,
                           LibroRepository libroRepository,
                           EstudianteRepository estudianteRepository) {
        this.prestamoRepository = prestamoRepository;
        this.libroRepository = libroRepository;
        this.estudianteRepository = estudianteRepository;
    }

    public List<Prestamo> listar() {
        return prestamoRepository.findAll();
    }

    /** RN-03: registrar préstamo. */
    @Transactional
    public Prestamo registrarPrestamo(Long estudianteId, Long libroId) {
        Libro libro = libroRepository.findById(libroId).orElse(null);
        if (libro == null) {                                                     // D1
            throw new RecursoNoEncontradoException("El libro no existe");
        }
        if (libro.getEjemplaresDisponibles() <= 0) {                             // D2
            throw new ReglaNegocioException("El libro no tiene ejemplares disponibles");
        }
        Estudiante estudiante = buscarEstudiante(estudianteId);
        if (estudiante.getEstado() != EstadoEstudiante.ACTIVO) {                 // D3
            throw new ReglaNegocioException("El estudiante no está ACTIVO");
        }
        long activos = prestamoRepository.countByEstudianteIdAndEstado(estudianteId, EstadoPrestamo.ACTIVO);
        if (activos >= MAXIMO_PRESTAMOS_ACTIVOS) {                               // D4
            throw new ReglaNegocioException("El estudiante ya tiene 3 préstamos activos");
        }
        libro.setEjemplaresDisponibles(libro.getEjemplaresDisponibles() - 1);
        libroRepository.save(libro);
        return prestamoRepository.save(
                new Prestamo(null, LocalDate.now(), EstadoPrestamo.ACTIVO, estudiante, libro));
    }

    /** RN-04: devolver libro. */
    @Transactional
    public Prestamo devolverLibro(Long prestamoId) {
        Prestamo prestamo = prestamoRepository.findById(prestamoId).orElse(null);
        if (prestamo == null) {                                                  // D1
            throw new RecursoNoEncontradoException("El préstamo no existe");
        }
        if (prestamo.getEstado() != EstadoPrestamo.ACTIVO) {                     // D2
            throw new ReglaNegocioException("El préstamo ya fue devuelto");
        }
        Libro libro = prestamo.getLibro();
        libro.setEjemplaresDisponibles(libro.getEjemplaresDisponibles() + 1);
        libroRepository.save(libro);
        prestamo.setEstado(EstadoPrestamo.DEVUELTO);
        return prestamoRepository.save(prestamo);
    }

    private Estudiante buscarEstudiante(Long estudianteId) {
        return estudianteRepository.findById(estudianteId)
                .orElseThrow(() -> new RecursoNoEncontradoException("El estudiante no existe"));
    }
}
