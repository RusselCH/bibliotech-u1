package pe.edu.upeu.bibliotech.unitarias;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pe.edu.upeu.bibliotech.model.*;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/** Mejora de cobertura: el reporte JaCoCo inicial mostró setters del modelo sin ejecutar. */
@DisplayName("Modelo · getters y setters de las entidades")
class ModeloTest {

    @Test
    @DisplayName("Estudiante guarda sus datos")
    void estudiante() {
        Estudiante e = new Estudiante();
        e.setId(1L); e.setDni("70123456"); e.setNombre("Ana"); e.setEstado(EstadoEstudiante.INACTIVO);
        assertAll(
                () -> assertEquals(1L, e.getId()),
                () -> assertEquals("70123456", e.getDni()),
                () -> assertEquals("Ana", e.getNombre()),
                () -> assertEquals(EstadoEstudiante.INACTIVO, e.getEstado()));
    }

    @Test
    @DisplayName("Libro guarda sus datos y calcula su estado")
    void libro() {
        Libro l = new Libro();
        l.setId(2L); l.setIsbn("978-1"); l.setTitulo("Clean Code"); l.setAutor("Martin"); l.setEjemplaresDisponibles(1);
        assertAll(
                () -> assertEquals(2L, l.getId()),
                () -> assertEquals("978-1", l.getIsbn()),
                () -> assertEquals("Clean Code", l.getTitulo()),
                () -> assertEquals("Martin", l.getAutor()),
                () -> assertEquals("DISPONIBLE", l.getEstado()));
    }

    @Test
    @DisplayName("Préstamo guarda sus datos")
    void prestamo() {
        Prestamo p = new Prestamo();
        Estudiante e = new Estudiante();
        Libro l = new Libro();
        LocalDate hoy = LocalDate.now();
        p.setId(3L); p.setFechaPrestamo(hoy); p.setEstado(EstadoPrestamo.ACTIVO); p.setEstudiante(e); p.setLibro(l);
        assertAll(
                () -> assertEquals(3L, p.getId()),
                () -> assertEquals(hoy, p.getFechaPrestamo()),
                () -> assertEquals(EstadoPrestamo.ACTIVO, p.getEstado()),
                () -> assertSame(e, p.getEstudiante()),
                () -> assertSame(l, p.getLibro()));
    }
}
