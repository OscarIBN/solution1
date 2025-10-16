package com.linktic.inventario.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.linktic.inventario.dto.CompraRequest;
import com.linktic.inventario.model.Compra;
import com.linktic.inventario.model.Inventario;
import com.linktic.inventario.repository.CompraRepository;
import com.linktic.inventario.repository.InventarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class InventarioIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private InventarioRepository inventarioRepository;

    @Autowired
    private CompraRepository compraRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        inventarioRepository.deleteAll();
        compraRepository.deleteAll();
    }

    @Test
    void actualizarCantidadYConsultarInventario_IntegrationTest() throws Exception {
        // Given
        Long productoId = 1L;
        Integer cantidadInicial = 10;

        // When - Update inventory
        mockMvc.perform(put("/api/inventario/" + productoId)
                        .param("cantidad", cantidadInicial.toString()))
                .andExpect(status().isOk());

        // Then - Verify inventory was updated in database
        assertTrue(inventarioRepository.existsById(productoId));
        Inventario inventario = inventarioRepository.findById(productoId).orElse(null);
        assertNotNull(inventario);
        assertEquals(cantidadInicial, inventario.getCantidad());
    }

    @Test
    void consultarInventario_WhenProductNotInInventory_IntegrationTest() throws Exception {
        // Given
        Long productoId = 999L;

        // When & Then - This should return 404 because product doesn't exist in productos service
        // In a real integration test, we would mock the productos service
        mockMvc.perform(get("/api/inventario/" + productoId))
                .andExpect(status().isNotFound());
    }

    @Test
    void procesarCompra_IntegrationTest() throws Exception {
        // Given
        Long productoId = 1L;
        Integer cantidadInicial = 10;
        Integer cantidadCompra = 3;

        // Setup inventory
        Inventario inventario = new Inventario(productoId, cantidadInicial);
        inventarioRepository.save(inventario);

        CompraRequest compraRequest = new CompraRequest();
        compraRequest.setProductoId(productoId);
        compraRequest.setCantidad(cantidadCompra);

        // When - Process purchase (this will fail because productos service is not available)
        // In a real integration test, we would mock the productos service
        mockMvc.perform(post("/api/inventario/comprar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(compraRequest)))
                .andExpect(status().isNotFound()); // Because productos service is not available

        // Verify inventory was not changed
        Inventario inventarioActualizado = inventarioRepository.findById(productoId).orElse(null);
        assertNotNull(inventarioActualizado);
        assertEquals(cantidadInicial, inventarioActualizado.getCantidad());
    }

    @Test
    void actualizarCantidad_WhenInventoryNotExists_ShouldCreateNew_IntegrationTest() throws Exception {
        // Given
        Long productoId = 2L;
        Integer cantidad = 5;

        // When
        mockMvc.perform(put("/api/inventario/" + productoId)
                        .param("cantidad", cantidad.toString()))
                .andExpect(status().isOk());

        // Then
        assertTrue(inventarioRepository.existsById(productoId));
        Inventario inventario = inventarioRepository.findById(productoId).orElse(null);
        assertNotNull(inventario);
        assertEquals(cantidad, inventario.getCantidad());
    }
}
