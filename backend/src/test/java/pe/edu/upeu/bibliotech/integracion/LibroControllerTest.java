package pe.edu.upeu.bibliotech.integracion;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import pe.edu.upeu.bibliotech.controller.LibroController;
import pe.edu.upeu.bibliotech.dto.LibroRequest;
import pe.edu.upeu.bibliotech.exception.RecursoNoEncontradoException;
import pe.edu.upeu.bibliotech.exception.ReglaNegocioException;
import pe.edu.upeu.bibliotech.model.Libro;
import pe.edu.upeu.bibliotech.service.LibroService;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Capa web aislada: solo LibroController + MockMvc; el servicio es un doble. */
@WebMvcTest(LibroController.class)
@DisplayName("@WebMvcTest · LibroController")
class LibroControllerTest {

    @Autowired private MockMvc mockMvc;
    @MockitoBean private LibroService libroService;

    @Test
    @DisplayName("GET /api/libros → 200 con el estado calculado")
    void listar200() throws Exception {
        when(libroService.listar()).thenReturn(List.of(
                new Libro(1L, "978-1", "Clean Code", "Robert C. Martin", 2),
                new Libro(2L, "978-2", "Effective Java", "Joshua Bloch", 0)));

        mockMvc.perform(get("/api/libros"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].estado").value("DISPONIBLE"))
                .andExpect(jsonPath("$[1].estado").value("NO DISPONIBLE"));
    }

    @Test
    @DisplayName("POST /api/libros válido → 201")
    void registrar201() throws Exception {
        when(libroService.registrar(any(LibroRequest.class)))
                .thenReturn(new Libro(3L, "978-3", "Refactoring", "Martin Fowler", 4));

        mockMvc.perform(post("/api/libros").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"isbn":"978-3","titulo":"Refactoring","autor":"Martin Fowler","ejemplaresDisponibles":4}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(3))
                .andExpect(jsonPath("$.isbn").value("978-3"));
    }

    @Test
    @DisplayName("POST /api/libros inválido → 400 con mensaje")
    void registrarInvalido400() throws Exception {
        when(libroService.registrar(any(LibroRequest.class)))
                .thenThrow(new ReglaNegocioException("El ISBN es obligatorio"));

        mockMvc.perform(post("/api/libros").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\":\"Sin ISBN\",\"autor\":\"X\",\"ejemplaresDisponibles\":1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("El ISBN es obligatorio"));
    }

    @Test
    @DisplayName("POST /api/libros con JSON mal formado → 400")
    void jsonMalFormado400() throws Exception {
        mockMvc.perform(post("/api/libros").contentType(MediaType.APPLICATION_JSON).content("{isbn:"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET /api/libros/{id} inexistente → 404")
    void buscarNoEncontrado404() throws Exception {
        when(libroService.buscar(99L)).thenThrow(new RecursoNoEncontradoException("El libro no existe"));

        mockMvc.perform(get("/api/libros/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensaje").value("El libro no existe"));
    }

    @Test
    @DisplayName("GET /api/libros/{id} existente → 200")
    void buscarExistente200() throws Exception {
        when(libroService.buscar(1L)).thenReturn(new Libro(1L, "978-1", "Clean Code", "Robert C. Martin", 2));

        mockMvc.perform(get("/api/libros/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Clean Code"));
    }
}
