package com.example.biblioteca.service;

import com.example.biblioteca.model.Libro;
import com.example.biblioteca.repository.LibroRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class LibroServiceImplTest {

    private LibroRepository repository;
    private LibroServiceImpl service;
    private Libro libro;

    @BeforeEach
    void configurar() {
        repository = mock(LibroRepository.class);
        service = new LibroServiceImpl(repository);

        libro = new Libro();
        libro.setId(1L);
        libro.setTitulo("El Hobbit");
        libro.setAutor("J. R. R. Tolkien");
        libro.setAnioPublicacion(1937);
        libro.setGenero("Fantasia");
    }

    @Test
    void debeListarLibros() {
        when(repository.findAll()).thenReturn(List.of(libro));

        assertEquals(List.of(libro), service.listarLibros());
        verify(repository).findAll();
    }

    @Test
    void debeObtenerLibroPorId() {
        when(repository.findById(1L))
                .thenReturn(Optional.of(libro));

        assertSame(libro, service.obtenerLibroPorId(1L).orElseThrow());
        verify(repository).findById(1L);
    }

    @Test
    void debeRetornarOptionalVacioSiNoExiste() {
        when(repository.findById(99L))
                .thenReturn(Optional.empty());

        assertTrue(service.obtenerLibroPorId(99L).isEmpty());
    }

    @Test
    void debeGuardarLibro() {
        when(repository.save(libro)).thenReturn(libro);

        assertSame(libro, service.guardarLibro(libro));
        verify(repository).save(libro);
    }

    @Test
    void debeActualizarLibroExistente() {
        Libro cambios = new Libro();
        cambios.setTitulo("El Senor de los Anillos");
        cambios.setAutor("Tolkien");
        cambios.setAnioPublicacion(1954);
        cambios.setGenero("Aventura");

        when(repository.findById(1L))
                .thenReturn(Optional.of(libro));

        when(repository.save(libro)).thenReturn(libro);

        Libro resultado = service.actualizarLibro(1L, cambios);

        assertSame(libro, resultado);
        assertEquals(1L, resultado.getId());
        assertEquals(cambios.getTitulo(), resultado.getTitulo());
        assertEquals(cambios.getAutor(), resultado.getAutor());
        assertEquals(cambios.getAnioPublicacion(),
                resultado.getAnioPublicacion());
        assertEquals(cambios.getGenero(), resultado.getGenero());

        verify(repository).save(libro);
    }

    @Test
    void noDebeActualizarLibroInexistente() {
        when(repository.findById(99L))
                .thenReturn(Optional.empty());

        assertNull(service.actualizarLibro(99L, libro));
        verify(repository, never()).save(any(Libro.class));
    }

    @Test
    void debeEliminarLibroExistente() {
        when(repository.existsById(1L)).thenReturn(true);

        service.eliminarLibro(1L);

        verify(repository).deleteById(1L);
    }

    @Test
    void noDebeEliminarLibroInexistente() {
        when(repository.existsById(99L)).thenReturn(false);

        service.eliminarLibro(99L);

        verify(repository, never()).deleteById(anyLong());
    }
}
