package com.linktic.productos.service;

import com.linktic.productos.dto.ProductoRequest;
import com.linktic.productos.dto.ProductoResponse;
import com.linktic.productos.model.Producto;
import com.linktic.productos.repository.ProductoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductoServiceTest {

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private ProductoService productoService;

    private ProductoRequest productoRequest;
    private Producto producto;

    @BeforeEach
    void setUp() {
        productoRequest = new ProductoRequest();
        productoRequest.setNombre("Laptop");
        productoRequest.setPrecio(new BigDecimal("1500.00"));
        productoRequest.setDescripcion("Laptop gaming");

        producto = new Producto();
        producto.setId(1L);
        producto.setNombre("Laptop");
        producto.setPrecio(new BigDecimal("1500.00"));
        producto.setDescripcion("Laptop gaming");
    }

    @Test
    void crearProducto_ShouldReturnProductoResponse() {
        // Given
        when(productoRepository.save(any(Producto.class))).thenReturn(producto);

        // When
        ProductoResponse result = productoService.crearProducto(productoRequest);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Laptop", result.getNombre());
        assertEquals(new BigDecimal("1500.00"), result.getPrecio());
        assertEquals("Laptop gaming", result.getDescripcion());
        verify(productoRepository).save(any(Producto.class));
    }

    @Test
    void obtenerProductoPorId_WhenProductExists_ShouldReturnProductoResponse() {
        // Given
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));

        // When
        Optional<ProductoResponse> result = productoService.obtenerProductoPorId(1L);

        // Then
        assertTrue(result.isPresent());
        assertEquals(1L, result.get().getId());
        assertEquals("Laptop", result.get().getNombre());
    }

    @Test
    void obtenerProductoPorId_WhenProductNotExists_ShouldReturnEmpty() {
        // Given
        when(productoRepository.findById(1L)).thenReturn(Optional.empty());

        // When
        Optional<ProductoResponse> result = productoService.obtenerProductoPorId(1L);

        // Then
        assertFalse(result.isPresent());
    }

    @Test
    void listarTodosLosProductos_ShouldReturnListOfProductoResponse() {
        // Given
        List<Producto> productos = Arrays.asList(producto);
        when(productoRepository.findAll()).thenReturn(productos);

        // When
        List<ProductoResponse> result = productoService.listarTodosLosProductos();

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).getId());
        assertEquals("Laptop", result.get(0).getNombre());
    }

    @Test
    void existeProducto_WhenProductExists_ShouldReturnTrue() {
        // Given
        when(productoRepository.existsById(1L)).thenReturn(true);

        // When
        boolean result = productoService.existeProducto(1L);

        // Then
        assertTrue(result);
    }

    @Test
    void existeProducto_WhenProductNotExists_ShouldReturnFalse() {
        // Given
        when(productoRepository.existsById(1L)).thenReturn(false);

        // When
        boolean result = productoService.existeProducto(1L);

        // Then
        assertFalse(result);
    }
}
