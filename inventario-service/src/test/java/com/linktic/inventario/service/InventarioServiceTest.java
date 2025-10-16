package com.linktic.inventario.service;

import com.linktic.inventario.dto.CompraRequest;
import com.linktic.inventario.dto.CompraResponse;
import com.linktic.inventario.dto.InventarioResponse;
import com.linktic.inventario.dto.ProductoInfo;
import com.linktic.inventario.model.Compra;
import com.linktic.inventario.model.Inventario;
import com.linktic.inventario.repository.CompraRepository;
import com.linktic.inventario.repository.InventarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventarioServiceTest {

    @Mock
    private InventarioRepository inventarioRepository;

    @Mock
    private CompraRepository compraRepository;

    @Mock
    private ProductoServiceClient productoServiceClient;

    @InjectMocks
    private InventarioService inventarioService;

    private ProductoInfo productoInfo;
    private Inventario inventario;
    private CompraRequest compraRequest;

    @BeforeEach
    void setUp() {
        productoInfo = new ProductoInfo();
        productoInfo.setId(1L);
        productoInfo.setNombre("Laptop");
        productoInfo.setPrecio(new BigDecimal("1500.00"));
        productoInfo.setDescripcion("Laptop gaming");

        inventario = new Inventario();
        inventario.setProductoId(1L);
        inventario.setCantidad(10);

        compraRequest = new CompraRequest();
        compraRequest.setProductoId(1L);
        compraRequest.setCantidad(2);
    }

    @Test
    void consultarInventario_WhenProductExists_ShouldReturnInventarioResponse() {
        // Given
        when(productoServiceClient.obtenerProducto(1L)).thenReturn(Mono.just(productoInfo));
        when(inventarioRepository.findById(1L)).thenReturn(Optional.of(inventario));

        // When
        Mono<InventarioResponse> result = inventarioService.consultarInventario(1L);

        // Then
        StepVerifier.create(result)
                .assertNext(response -> {
                    assertEquals(1L, response.getProductoId());
                    assertEquals("Laptop", response.getNombreProducto());
                    assertEquals(new BigDecimal("1500.00"), response.getPrecioProducto());
                    assertEquals(10, response.getCantidadDisponible());
                })
                .verifyComplete();
    }

    @Test
    void consultarInventario_WhenProductNotInInventory_ShouldReturnZeroQuantity() {
        // Given
        when(productoServiceClient.obtenerProducto(1L)).thenReturn(Mono.just(productoInfo));
        when(inventarioRepository.findById(1L)).thenReturn(Optional.empty());

        // When
        Mono<InventarioResponse> result = inventarioService.consultarInventario(1L);

        // Then
        StepVerifier.create(result)
                .assertNext(response -> {
                    assertEquals(1L, response.getProductoId());
                    assertEquals("Laptop", response.getNombreProducto());
                    assertEquals(0, response.getCantidadDisponible());
                })
                .verifyComplete();
    }

    @Test
    void actualizarCantidad_WhenInventoryExists_ShouldUpdateQuantity() {
        // Given
        when(inventarioRepository.findById(1L)).thenReturn(Optional.of(inventario));
        when(inventarioRepository.save(any(Inventario.class))).thenReturn(inventario);

        // When
        inventarioService.actualizarCantidad(1L, 15);

        // Then
        verify(inventarioRepository).save(inventario);
        assertEquals(15, inventario.getCantidad());
    }

    @Test
    void actualizarCantidad_WhenInventoryNotExists_ShouldCreateNewInventory() {
        // Given
        when(inventarioRepository.findById(1L)).thenReturn(Optional.empty());
        when(inventarioRepository.save(any(Inventario.class))).thenReturn(inventario);

        // When
        inventarioService.actualizarCantidad(1L, 15);

        // Then
        verify(inventarioRepository).save(any(Inventario.class));
    }

    @Test
    void procesarCompra_WhenSufficientInventory_ShouldProcessPurchase() {
        // Given
        when(productoServiceClient.obtenerProducto(1L)).thenReturn(Mono.just(productoInfo));
        when(inventarioRepository.findById(1L)).thenReturn(Optional.of(inventario));
        when(inventarioRepository.save(any(Inventario.class))).thenReturn(inventario);
        when(compraRepository.save(any(Compra.class))).thenReturn(new Compra(1L, 2));

        // When
        Mono<CompraResponse> result = inventarioService.procesarCompra(compraRequest);

        // Then
        StepVerifier.create(result)
                .assertNext(response -> {
                    assertEquals(1L, response.getProductoId());
                    assertEquals("Laptop", response.getNombreProducto());
                    assertEquals(2, response.getCantidad());
                    assertEquals(new BigDecimal("3000.00"), response.getTotal());
                })
                .verifyComplete();

        verify(inventarioRepository).save(any(Inventario.class));
        verify(compraRepository).save(any(Compra.class));
    }

    @Test
    void procesarCompra_WhenInsufficientInventory_ShouldThrowException() {
        // Given
        when(productoServiceClient.obtenerProducto(1L)).thenReturn(Mono.just(productoInfo));
        inventario.setCantidad(1); // Less than requested
        when(inventarioRepository.findById(1L)).thenReturn(Optional.of(inventario));

        // When
        Mono<CompraResponse> result = inventarioService.procesarCompra(compraRequest);

        // Then
        StepVerifier.create(result)
                .expectError(RuntimeException.class)
                .verify();
    }

    @Test
    void existeProductoEnInventario_WhenExists_ShouldReturnTrue() {
        // Given
        when(inventarioRepository.existsById(1L)).thenReturn(true);

        // When
        boolean result = inventarioService.existeProductoEnInventario(1L);

        // Then
        assertTrue(result);
    }

    @Test
    void existeProductoEnInventario_WhenNotExists_ShouldReturnFalse() {
        // Given
        when(inventarioRepository.existsById(1L)).thenReturn(false);

        // When
        boolean result = inventarioService.existeProductoEnInventario(1L);

        // Then
        assertFalse(result);
    }
}
