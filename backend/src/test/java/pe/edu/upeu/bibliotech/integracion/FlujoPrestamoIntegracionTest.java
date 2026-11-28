package pe.edu.upeu.bibliotech.integracion;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import pe.edu.upeu.bibliotech.model.*;
import pe.edu.upeu.bibliotech.repository.EstudianteRepository;
import pe.edu.upeu.bibliotech.repository.LibroRepository;
import pe.edu.upeu.bibliotech.repository.PrestamoRepository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Flujo completo (controlador → servicio → JPA → H2) con datos controlados:
 * cada prueba parte de una base limpia preparada en @BeforeEach.
 */
@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("@SpringBootTest · Flujo completo de préstamo y devolución")
class FlujoPrestamoIntegracionTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private LibroRepository libroRepository;
    @Autowired private EstudianteRepository estudianteRepository;
    @Autowired private PrestamoRepository prestamoRepository;

    private Libro libro;
    private Libro libroAgotado;
    private Estudiante estudiante;

    @BeforeEach
    void prepararDatos() {
        prestamoRepository.deleteAll();
        libroRepository.deleteAll();
        estudianteRepository.deleteAll();
        libro = libroRepository.save(new Libro(null, "978-0132350884", "Clean Code", "Robert C. Martin", 2));
        libroAgotado = libroRepository.save(new Libro(null, "978-0134685991", "Effective Java", "Joshua Bloch", 0));
        estudiante = estudianteRepository.save(new Estudiante(null, "70123456", "Ana Quispe", EstadoEstudiante.ACTIVO));
    }

    private String cuerpoPrestamo(Long libroId) {
        return "{\"estudianteId\":" + estudiante.getId() + ",\"libroId\":" + libroId + "}";
    }

    @Test
    @DisplayName("Registrar préstamo → 201 y baja un ejemplar en la base")
    void registrarPrestamoBajaUnEjemplar() throws Exception {
        mockMvc.perform(post("/api/prestamos").contentType(MediaType.APPLICATION_JSON).content(cuerpoPrestamo(libro.getId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("ACTIVO"))
                .andExpect(jsonPath("$.libro.ejemplaresDisponibles").value(1));

        assertEquals(1, libroRepository.findById(libro.getId()).orElseThrow().getEjemplaresDisponibles());
        assertEquals(1, prestamoRepository.count());
    }

    @Test
    @DisplayName("Libro sin ejemplares → 400 y no se crea el préstamo")
    void sinEjemplaresSeRechaza() throws Exception {
        mockMvc.perform(post("/api/prestamos").contentType(MediaType.APPLICATION_JSON).content(cuerpoPrestamo(libroAgotado.getId())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("El libro no tiene ejemplares disponibles"));

        assertEquals(0, prestamoRepository.count());
    }

    @Test
    @DisplayName("Devolver → 200, préstamo DEVUELTO y el ejemplar se restituye; devolver otra vez → 400")
    void devolverRestituyeElEjemplar() throws Exception {
        Prestamo prestamo = prestamoRepository.save(new Prestamo(null, java.time.LocalDate.now(),
                EstadoPrestamo.ACTIVO, estudiante, libro));

        mockMvc.perform(put("/api/prestamos/" + prestamo.getId() + "/devolucion"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("DEVUELTO"));
        assertEquals(3, libroRepository.findById(libro.getId()).orElseThrow().getEjemplaresDisponibles());

        mockMvc.perform(put("/api/prestamos/" + prestamo.getId() + "/devolucion"))
                .andExpect(status().isBadRequest());
        assertEquals(3, libroRepository.findById(libro.getId()).orElseThrow().getEjemplaresDisponibles());
    }

    @Test
    @DisplayName("Cuarto préstamo activo del mismo estudiante → 400")
    void cuartoPrestamoSeRechaza() throws Exception {
        Libro grande = libroRepository.save(new Libro(null, "978-9999999999", "Libro con stock", "Autor", 10));
        for (int i = 0; i < 3; i++) {
            mockMvc.perform(post("/api/prestamos").contentType(MediaType.APPLICATION_JSON).content(cuerpoPrestamo(grande.getId())))
                    .andExpect(status().isCreated());
        }
        mockMvc.perform(post("/api/prestamos").contentType(MediaType.APPLICATION_JSON).content(cuerpoPrestamo(grande.getId())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("El estudiante ya tiene 3 préstamos activos"));
        assertEquals(7, libroRepository.findById(grande.getId()).orElseThrow().getEjemplaresDisponibles());
    }

    @Test
    @DisplayName("POST /api/libros con ISBN repetido → 400 (unicidad contra la base real)")
    void isbnRepetidoSeRechaza() throws Exception {
        mockMvc.perform(post("/api/libros").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"isbn\":\"978-0132350884\",\"titulo\":\"Copia\",\"autor\":\"X\",\"ejemplaresDisponibles\":1}"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/libros"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    @DisplayName("POST /api/estudiantes → 201 ACTIVO; DNI repetido → 400")
    void registrarEstudiante() throws Exception {
        mockMvc.perform(post("/api/estudiantes").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"dni\":\"71234567\",\"nombre\":\"Luis Mamani\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("ACTIVO"));
        mockMvc.perform(post("/api/estudiantes").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"dni\":\"71234567\",\"nombre\":\"Otro\"}"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/estudiantes")).andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    @DisplayName("Préstamos registrados se listan")
    void listarPrestamos() throws Exception {
        prestamoRepository.save(new Prestamo(null, java.time.LocalDate.now(), EstadoPrestamo.ACTIVO, estudiante, libro));
        mockMvc.perform(get("/api/prestamos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].estudiante.nombre").value("Ana Quispe"));
    }
}
