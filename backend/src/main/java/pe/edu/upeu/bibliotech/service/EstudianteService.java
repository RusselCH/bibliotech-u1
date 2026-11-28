package pe.edu.upeu.bibliotech.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.upeu.bibliotech.dto.EstudianteRequest;
import pe.edu.upeu.bibliotech.exception.ReglaNegocioException;
import pe.edu.upeu.bibliotech.model.EstadoEstudiante;
import pe.edu.upeu.bibliotech.model.Estudiante;
import pe.edu.upeu.bibliotech.repository.EstudianteRepository;

import java.util.List;

@Service
public class EstudianteService {

    private final EstudianteRepository estudianteRepository;
    private final EstudianteValidador validador = new EstudianteValidador();

    public EstudianteService(EstudianteRepository estudianteRepository) {
        this.estudianteRepository = estudianteRepository;
    }

    public List<Estudiante> listar() {
        return estudianteRepository.findAll();
    }

    /** RN-02: registrar estudiante con estado inicial ACTIVO. */
    @Transactional
    public Estudiante registrar(EstudianteRequest datos) {
        validador.validar(datos);
        String dni = datos.dni().trim();
        if (estudianteRepository.existsByDni(dni)) {
            throw new ReglaNegocioException("Ya existe un estudiante con el DNI " + dni);
        }
        return estudianteRepository.save(
                new Estudiante(null, dni, datos.nombre().trim(), EstadoEstudiante.ACTIVO));
    }
}
