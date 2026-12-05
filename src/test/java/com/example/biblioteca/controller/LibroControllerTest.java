package com.example.biblioteca.controller;

import com.example.biblioteca.model.Libro;
import com.example.biblioteca.service.LibroService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class LibroControllerTest {

    private LibroService service;
    private MockMvc mvc;
    private Libro libro;

    private static final String JSON = """
        {
            "titulo": "El Hobbit",
            "autor": "J. R. R. Tolkien",
            "anioPublicacion": 1937,
            "genero": "Fantasia"
        }
        """;

    @BeforeEach
    void configurar() {
        service = mock(LibroService.class);

        mvc = MockMvcBuilders
                .standaloneSetup(new LibroController(service))
                .build();

        libro = new Libro();
        libro.setId(1L);
        libro.setTitulo("El Hobbit");
        libro.setAutor("J. R. R. Tolkien");
        libro.setAnioPublicacion(1937);
        libro.setGenero("Fantasia");
    }

    @Test
    void debeListarLibros() throws Exception {
        when(service.listarLibros()).thenReturn(List.of(libro));

        mvc.perform(get("/libros"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].titulo").value("El Hobbit"));
    }

    @Test
    void debeListarSinResultados() throws Exception {
        when(service.listarLibros()).thenReturn(List.of());

        mvc.perform(get("/libros"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    void debeObtenerLibroPorId() throws Exception {
        when(service.obtenerLibroPorId(1L))
                .thenReturn(Optional.of(libro));

        mvc.perform(get("/libros/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void debeRetornar404AlBuscarLibroInexistente() throws Exception {
        when(service.obtenerLibroPorId(99L))
                .thenReturn(Optional.empty());

        mvc.perform(get("/libros/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void debeGuardarLibro() throws Exception {
        when(service.guardarLibro(any(Libro.class)))
                .thenReturn(libro);

        mvc.perform(post("/libros")
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("El Hobbit"));

        verify(service).guardarLibro(argThat(l ->
                "El Hobbit".equals(l.getTitulo())
                && Integer.valueOf(1937).equals(l.getAnioPublicacion())));
    }

    @Test
    void debeActualizarLibro() throws Exception {
        when(service.actualizarLibro(eq(1L), any(Libro.class)))
                .thenReturn(libro);

        mvc.perform(put("/libros/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));

        verify(service).actualizarLibro(eq(1L), any(Libro.class));
    }

    @Test
    void debeRetornar404AlActualizarLibroInexistente() throws Exception {
        when(service.actualizarLibro(eq(99L), any(Libro.class)))
                .thenReturn(null);

        mvc.perform(put("/libros/99")
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    void debeEliminarLibro() throws Exception {
        mvc.perform(delete("/libros/1"))
                .andExpect(status().isNoContent());

        verify(service).eliminarLibro(1L);
    }
}
