package com.linktic.productos.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.linktic.productos.dto.ProductoRequest;
import com.linktic.productos.model.Producto;
import com.linktic.productos.repository.ProductoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ProductoIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        productoRepository.deleteAll();
    }

    @Test
    void crearYConsultarProducto_IntegrationTest() throws Exception {
        // Given
        ProductoRequest productoRequest = new ProductoRequest();
        productoRequest.setNombre("Laptop Gaming");
        productoRequest.setPrecio(new BigDecimal("2000.00"));
        productoRequest.setDescripcion("Laptop para gaming de alta gama");

        // When - Create product
        mockMvc.perform(post("/api/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(productoRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombre").value("Laptop Gaming"))
                .andExpect(jsonPath("$.precio").value(2000.00))
                .andExpect(jsonPath("$.descripcion").value("Laptop para gaming de alta gama"));

        // Then - Verify product was created in database
        assert productoRepository.count() == 1;
        Producto producto = productoRepository.findAll().get(0);
        assert producto.getNombre().equals("Laptop Gaming");
        assert producto.getPrecio().equals(new BigDecimal("2000.00"));
    }

    @Test
    void listarProductos_IntegrationTest() throws Exception {
        // Given
        Producto producto1 = new Producto("Laptop", new BigDecimal("1500.00"), "Laptop básica");
        Producto producto2 = new Producto("Mouse", new BigDecimal("25.00"), "Mouse inalámbrico");
        productoRepository.save(producto1);
        productoRepository.save(producto2);

        // When & Then
        mockMvc.perform(get("/api/productos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].nombre").value("Laptop"))
                .andExpect(jsonPath("$[1].nombre").value("Mouse"));
    }

    @Test
    void obtenerProductoPorId_IntegrationTest() throws Exception {
        // Given
        Producto producto = new Producto("Tablet", new BigDecimal("800.00"), "Tablet Android");
        Producto productoGuardado = productoRepository.save(producto);

        // When & Then
        mockMvc.perform(get("/api/productos/" + productoGuardado.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(productoGuardado.getId()))
                .andExpect(jsonPath("$.nombre").value("Tablet"))
                .andExpect(jsonPath("$.precio").value(800.00));
    }

    @Test
    void obtenerProductoPorId_WhenNotExists_IntegrationTest() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/productos/999"))
                .andExpect(status().isNotFound());
    }
}
