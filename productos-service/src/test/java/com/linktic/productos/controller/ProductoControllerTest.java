package com.linktic.productos.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.linktic.productos.dto.ProductoRequest;
import com.linktic.productos.dto.ProductoResponse;
import com.linktic.productos.service.ProductoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductoController.class)
class ProductoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductoService productoService;

    @Autowired
    private ObjectMapper objectMapper;

    private ProductoRequest productoRequest;
    private ProductoResponse productoResponse;

    @BeforeEach
    void setUp() {
        productoRequest = new ProductoRequest();
        productoRequest.setNombre("Laptop");
        productoRequest.setPrecio(new BigDecimal("1500.00"));
        productoRequest.setDescripcion("Laptop gaming");

        productoResponse = new ProductoResponse();
        productoResponse.setId(1L);
        productoResponse.setNombre("Laptop");
        productoResponse.setPrecio(new BigDecimal("1500.00"));
        productoResponse.setDescripcion("Laptop gaming");
    }

    @Test
    void crearProducto_ShouldReturnCreatedStatus() throws Exception {
        // Given
        when(productoService.crearProducto(any(ProductoRequest.class))).thenReturn(productoResponse);

        // When & Then
        mockMvc.perform(post("/api/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(productoRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.nombre").value("Laptop"))
                .andExpect(jsonPath("$.precio").value(1500.00))
                .andExpect(jsonPath("$.descripcion").value("Laptop gaming"));
    }

    @Test
    void obtenerProductoPorId_WhenProductExists_ShouldReturnProduct() throws Exception {
        // Given
        when(productoService.obtenerProductoPorId(1L)).thenReturn(Optional.of(productoResponse));

        // When & Then
        mockMvc.perform(get("/api/productos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.nombre").value("Laptop"));
    }

    @Test
    void obtenerProductoPorId_WhenProductNotExists_ShouldReturnNotFound() throws Exception {
        // Given
        when(productoService.obtenerProductoPorId(1L)).thenReturn(Optional.empty());

        // When & Then
        mockMvc.perform(get("/api/productos/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void listarTodosLosProductos_ShouldReturnListOfProducts() throws Exception {
        // Given
        List<ProductoResponse> productos = Arrays.asList(productoResponse);
        when(productoService.listarTodosLosProductos()).thenReturn(productos);

        // When & Then
        mockMvc.perform(get("/api/productos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].nombre").value("Laptop"));
    }

    @Test
    void crearProducto_WithInvalidData_ShouldReturnBadRequest() throws Exception {
        // Given
        ProductoRequest invalidRequest = new ProductoRequest();
        // Missing required fields

        // When & Then
        mockMvc.perform(post("/api/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }
}
