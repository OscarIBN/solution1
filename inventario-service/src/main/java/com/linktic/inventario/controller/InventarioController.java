package com.linktic.inventario.controller;

import com.linktic.inventario.dto.CompraRequest;
import com.linktic.inventario.dto.CompraResponse;
import com.linktic.inventario.dto.InventarioResponse;
import com.linktic.inventario.service.InventarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/inventario")
@Tag(name = "Inventario", description = "API para gestión de inventario y compras")
public class InventarioController {
    
    @Autowired
    private InventarioService inventarioService;
    
    @GetMapping("/{productoId}")
    @Operation(summary = "Consultar inventario de producto", 
               description = "Obtiene la cantidad disponible de un producto específico")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Inventario consultado exitosamente"),
        @ApiResponse(responseCode = "404", description = "Producto no encontrado")
    })
    public Mono<ResponseEntity<InventarioResponse>> consultarInventario(
            @Parameter(description = "ID del producto") @PathVariable("productoId") Long productoId) {
        return inventarioService.consultarInventario(productoId)
                .map(ResponseEntity::ok)
                .onErrorReturn(ResponseEntity.notFound().build());
    }
    
    @PutMapping("/{productoId}")
    @Operation(summary = "Actualizar cantidad en inventario", 
               description = "Actualiza la cantidad disponible de un producto")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Inventario actualizado exitosamente"),
        @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos")
    })
    public ResponseEntity<String> actualizarCantidad(
            @Parameter(description = "ID del producto") @PathVariable("productoId") Long productoId,
            @RequestParam("cantidad") Integer cantidad) {
        inventarioService.actualizarCantidad(productoId, cantidad);
        return ResponseEntity.ok("Inventario actualizado exitosamente");
    }
    
    @PostMapping("/comprar")
    @Operation(summary = "Procesar compra", 
               description = "Procesa una compra y actualiza el inventario")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Compra procesada exitosamente"),
        @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos o inventario insuficiente"),
        @ApiResponse(responseCode = "404", description = "Producto no encontrado")
    })
    public Mono<ResponseEntity<CompraResponse>> procesarCompra(@Valid @RequestBody CompraRequest request) {
        return inventarioService.procesarCompra(request)
                .map(ResponseEntity::ok)
                .onErrorResume(RuntimeException.class, ex -> 
                    Mono.just(ResponseEntity.badRequest().build()));
    }
}
