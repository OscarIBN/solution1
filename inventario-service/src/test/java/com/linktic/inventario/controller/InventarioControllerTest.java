package com.linktic.inventario.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.linktic.inventario.dto.CompraRequest;
import com.linktic.inventario.dto.CompraResponse;
import com.linktic.inventario.dto.InventarioResponse;
import com.linktic.inventario.service.InventarioService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(InventarioController.class)
class InventarioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private InventarioService inventarioService;

    @Autowired
    private ObjectMapper objectMapper;

    private InventarioResponse inventarioResponse;
    private CompraRequest compraRequest;
    private CompraResponse compraResponse;

    @BeforeEach
    void setUp() {
        inventarioResponse = new InventarioResponse();
        inventarioResponse.setProductoId(1L);
        inventarioResponse.setNombreProducto("Laptop");
        inventarioResponse.setPrecioProducto(new BigDecimal("1500.00"));
        inventarioResponse.setCantidadDisponible(10);

        compraRequest = new CompraRequest();
        compraRequest.setProductoId(1L);
        compraRequest.setCantidad(2);

        compraResponse = new CompraResponse();
        compraResponse.setId(1L);
        compraResponse.setProductoId(1L);
        compraResponse.setNombreProducto("Laptop");
        compraResponse.setPrecioProducto(new BigDecimal("1500.00"));
        compraResponse.setCantidad(2);
        compraResponse.setTotal(new BigDecimal("3000.00"));
        compraResponse.setFechaCompra(LocalDateTime.now());
    }

    @Test
    void consultarInventario_WhenProductExists_ShouldReturnInventario() throws Exception {
        // Given
        when(inventarioService.consultarInventario(1L)).thenReturn(Mono.just(inventarioResponse));

        // When & Then
        mockMvc.perform(get("/api/inventario/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productoId").value(1L))
                .andExpect(jsonPath("$.nombreProducto").value("Laptop"))
                .andExpect(jsonPath("$.cantidadDisponible").value(10));
    }

    @Test
    void consultarInventario_WhenProductNotExists_ShouldReturnNotFound() throws Exception {
        // Given
        when(inventarioService.consultarInventario(1L)).thenReturn(Mono.empty());

        // When & Then
        mockMvc.perform(get("/api/inventario/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void actualizarCantidad_ShouldReturnOk() throws Exception {
        // Given
        // No return value for void method

        // When & Then
        mockMvc.perform(put("/api/inventario/1")
                        .param("cantidad", "15"))
                .andExpect(status().isOk())
                .andExpect(content().string("Inventario actualizado exitosamente"));
    }

    @Test
    void procesarCompra_WhenValidRequest_ShouldReturnCompraResponse() throws Exception {
        // Given
        when(inventarioService.procesarCompra(any(CompraRequest.class))).thenReturn(Mono.just(compraResponse));

        // When & Then
        mockMvc.perform(post("/api/inventario/comprar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(compraRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.productoId").value(1L))
                .andExpect(jsonPath("$.nombreProducto").value("Laptop"))
                .andExpect(jsonPath("$.cantidad").value(2))
                .andExpect(jsonPath("$.total").value(3000.00));
    }

    @Test
    void procesarCompra_WhenInsufficientInventory_ShouldReturnBadRequest() throws Exception {
        // Given
        when(inventarioService.procesarCompra(any(CompraRequest.class)))
                .thenReturn(Mono.error(new RuntimeException("Inventario insuficiente")));

        // When & Then
        mockMvc.perform(post("/api/inventario/comprar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(compraRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void procesarCompra_WithInvalidData_ShouldReturnBadRequest() throws Exception {
        // Given
        CompraRequest invalidRequest = new CompraRequest();
        // Missing required fields

        // When & Then
        mockMvc.perform(post("/api/inventario/comprar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }
}
