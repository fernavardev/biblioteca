package com.example.biblioteca.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class LibroTest {

    @Test
    void debeAlmacenarYRecuperarLosDatosDelLibro() {
        Libro libro = new Libro();

        libro.setId(1L);
        libro.setTitulo("El Hobbit");
        libro.setAutor("J. R. R. Tolkien");
        libro.setAnioPublicacion(1937);
        libro.setGenero("Fantasia");

        assertEquals(1L, libro.getId());
        assertEquals("El Hobbit", libro.getTitulo());
        assertEquals("J. R. R. Tolkien", libro.getAutor());
        assertEquals(1937, libro.getAnioPublicacion());
        assertEquals("Fantasia", libro.getGenero());
    }
}
