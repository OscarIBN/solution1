package com.linktic.inventario.service;

import com.linktic.inventario.dto.CompraRequest;
import com.linktic.inventario.dto.CompraResponse;
import com.linktic.inventario.dto.InventarioResponse;
import com.linktic.inventario.dto.ProductoInfo;
import com.linktic.inventario.model.Compra;
import com.linktic.inventario.model.Inventario;
import com.linktic.inventario.repository.CompraRepository;
import com.linktic.inventario.repository.InventarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
@Transactional
public class InventarioService {
    
    @Autowired
    private InventarioRepository inventarioRepository;
    
    @Autowired
    private CompraRepository compraRepository;
    
    @Autowired
    private ProductoServiceClient productoServiceClient;
    
    public Mono<InventarioResponse> consultarInventario(Long productoId) {
        return productoServiceClient.obtenerProducto(productoId)
                .flatMap(productoInfo -> {
                    Optional<Inventario> inventarioOpt = inventarioRepository.findById(productoId);
                    Integer cantidad = inventarioOpt.map(Inventario::getCantidad).orElse(0);
                    
                    InventarioResponse response = new InventarioResponse(
                            productoId,
                            productoInfo.getNombre(),
                            productoInfo.getPrecio(),
                            cantidad
                    );
                    return Mono.just(response);
                });
    }
    
    public void actualizarCantidad(Long productoId, Integer cantidad) {
        Optional<Inventario> inventarioOpt = inventarioRepository.findById(productoId);
        
        if (inventarioOpt.isPresent()) {
            Inventario inventario = inventarioOpt.get();
            inventario.setCantidad(cantidad);
            inventarioRepository.save(inventario);
        } else {
            Inventario nuevoInventario = new Inventario(productoId, cantidad);
            inventarioRepository.save(nuevoInventario);
        }
    }
    
    public Mono<CompraResponse> procesarCompra(CompraRequest request) {
        return productoServiceClient.obtenerProducto(request.getProductoId())
                .flatMap(productoInfo -> {
                    // Verificar disponibilidad
                    Optional<Inventario> inventarioOpt = inventarioRepository.findById(request.getProductoId());
                    Integer cantidadDisponible = inventarioOpt.map(Inventario::getCantidad).orElse(0);
                    
                    if (cantidadDisponible < request.getCantidad()) {
                        return Mono.error(new RuntimeException("Inventario insuficiente. Disponible: " + cantidadDisponible + ", Solicitado: " + request.getCantidad()));
                    }
                    
                    // Actualizar inventario
                    Integer nuevaCantidad = cantidadDisponible - request.getCantidad();
                    actualizarCantidad(request.getProductoId(), nuevaCantidad);
                    
                    // Registrar compra
                    Compra compra = new Compra(request.getProductoId(), request.getCantidad());
                    Compra compraGuardada = compraRepository.save(compra);
                    
                    // Calcular total
                    BigDecimal total = productoInfo.getPrecio().multiply(BigDecimal.valueOf(request.getCantidad()));
                    
                    CompraResponse response = new CompraResponse(
                            compraGuardada.getId(),
                            request.getProductoId(),
                            productoInfo.getNombre(),
                            productoInfo.getPrecio(),
                            request.getCantidad(),
                            total,
                            compraGuardada.getFechaCompra()
                    );
                    
                    return Mono.just(response);
                });
    }
    
    @Transactional(readOnly = true)
    public boolean existeProductoEnInventario(Long productoId) {
        return inventarioRepository.existsById(productoId);
    }
}
