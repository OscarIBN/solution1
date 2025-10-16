package com.linktic.productos.service;

import com.linktic.productos.dto.ProductoRequest;
import com.linktic.productos.dto.ProductoResponse;
import com.linktic.productos.model.Producto;
import com.linktic.productos.repository.ProductoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class ProductoService {
    
    @Autowired
    private ProductoRepository productoRepository;
    
    public ProductoResponse crearProducto(ProductoRequest request) {
        Producto producto = new Producto();
        producto.setNombre(request.getNombre());
        producto.setPrecio(request.getPrecio());
        producto.setDescripcion(request.getDescripcion());
        
        Producto productoGuardado = productoRepository.save(producto);
        return convertirAProductoResponse(productoGuardado);
    }
    
    @Transactional(readOnly = true)
    public Optional<ProductoResponse> obtenerProductoPorId(Long id) {
        return productoRepository.findById(id)
                .map(this::convertirAProductoResponse);
    }
    
    @Transactional(readOnly = true)
    public List<ProductoResponse> listarTodosLosProductos() {
        return productoRepository.findAll()
                .stream()
                .map(this::convertirAProductoResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public boolean existeProducto(Long id) {
        return productoRepository.existsById(id);
    }
    
    private ProductoResponse convertirAProductoResponse(Producto producto) {
        return new ProductoResponse(
                producto.getId(),
                producto.getNombre(),
                producto.getPrecio(),
                producto.getDescripcion()
        );
    }
}
