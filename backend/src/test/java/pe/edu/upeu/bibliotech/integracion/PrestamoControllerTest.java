package pe.edu.upeu.bibliotech.integracion;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import pe.edu.upeu.bibliotech.controller.EstudianteController;
import pe.edu.upeu.bibliotech.controller.PrestamoController;
import pe.edu.upeu.bibliotech.exception.RecursoNoEncontradoException;
import pe.edu.upeu.bibliotech.service.EstudianteService;
import pe.edu.upeu.bibliotech.service.PrestamoService;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest({PrestamoController.class, EstudianteController.class})
@DisplayName("@WebMvcTest · PrestamoController")
class PrestamoControllerTest {

    @Autowired private MockMvc mockMvc;
    @MockitoBean private PrestamoService prestamoService;
    @MockitoBean private EstudianteService estudianteService;

    @Test
    @DisplayName("PUT /api/prestamos/{id}/devolucion inexistente → 404")
    void devolverInexistente404() throws Exception {
        when(prestamoService.devolverLibro(50L)).thenThrow(new RecursoNoEncontradoException("El préstamo no existe"));

        mockMvc.perform(put("/api/prestamos/50/devolucion"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensaje").value("El préstamo no existe"));
    }

    @Test
    @DisplayName("POST /api/prestamos sin libroId → 400 y no llama al servicio")
    void prestamoSinLibro400() throws Exception {
        mockMvc.perform(post("/api/prestamos").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estudianteId\":1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("El estudiante y el libro son obligatorios"));
        verify(prestamoService, never()).registrarPrestamo(anyLong(), anyLong());
    }

    @Test
    @DisplayName("Mejora de cobertura · POST /api/prestamos sin estudianteId → 400")
    void prestamoSinEstudiante400() throws Exception {
        mockMvc.perform(post("/api/prestamos").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"libroId\":10}"))
                .andExpect(status().isBadRequest());
        verify(prestamoService, never()).registrarPrestamo(anyLong(), anyLong());
    }
}
