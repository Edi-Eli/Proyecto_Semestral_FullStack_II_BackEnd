package com.ferreteria.maestros.producto.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ferreteria.maestros.common.exception.RecursoDuplicadoException;
import com.ferreteria.maestros.common.exception.RecursoNoEncontradoException;
import com.ferreteria.maestros.common.exception.ReglaNegocioException;
import com.ferreteria.maestros.producto.dto.CategoriaRequest;
import com.ferreteria.maestros.producto.entity.Categoria;
import com.ferreteria.maestros.producto.mapper.CategoriaMapper;
import com.ferreteria.maestros.producto.repository.CategoriaRepository;
import com.ferreteria.maestros.producto.repository.SubcategoriaRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CategoriaServiceTest {

    @Mock
    private CategoriaRepository categoriaRepository;

    @Mock
    private SubcategoriaRepository subcategoriaRepository;

    @Mock
    private CategoriaMapper categoriaMapper;

    @InjectMocks
    private CategoriaService categoriaService;

    private Categoria categoria() {
        Categoria categoria = new Categoria();
        categoria.setId(1L);
        categoria.setNombre("Herramientas");
        return categoria;
    }

    @Test
    void crearConNombreDuplicadoLanzaRecursoDuplicado() {
        when(categoriaRepository.existsByNombreIgnoreCase("Herramientas")).thenReturn(true);

        assertThrows(RecursoDuplicadoException.class,
                () -> categoriaService.crear(new CategoriaRequest(" Herramientas ", null)));
        verify(categoriaRepository, never()).save(any());
    }

    @Test
    void eliminarConSubcategoriasLanzaReglaDeNegocio() {
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoria()));
        when(subcategoriaRepository.existsByCategoriaId(1L)).thenReturn(true);

        assertThrows(ReglaNegocioException.class, () -> categoriaService.eliminar(1L));
        verify(categoriaRepository, never()).delete(any());
    }

    @Test
    void eliminarSinSubcategoriasBorraLaCategoria() {
        Categoria categoria = categoria();
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoria));
        when(subcategoriaRepository.existsByCategoriaId(1L)).thenReturn(false);

        categoriaService.eliminar(1L);

        verify(categoriaRepository).delete(categoria);
    }

    @Test
    void categoriaInexistenteLanzaRecursoNoEncontrado() {
        when(categoriaRepository.findById(9L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> categoriaService.obtener(9L));
    }
}
