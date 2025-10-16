package com.linktic.inventario.dto;

import java.math.BigDecimal;

public class InventarioResponse {
    
    private Long productoId;
    private String nombreProducto;
    private BigDecimal precioProducto;
    private Integer cantidadDisponible;
    
    // Constructors
    public InventarioResponse() {}
    
    public InventarioResponse(Long productoId, String nombreProducto, 
                             BigDecimal precioProducto, Integer cantidadDisponible) {
        this.productoId = productoId;
        this.nombreProducto = nombreProducto;
        this.precioProducto = precioProducto;
        this.cantidadDisponible = cantidadDisponible;
    }
    
    // Getters and Setters
    public Long getProductoId() {
        return productoId;
    }
    
    public void setProductoId(Long productoId) {
        this.productoId = productoId;
    }
    
    public String getNombreProducto() {
        return nombreProducto;
    }
    
    public void setNombreProducto(String nombreProducto) {
        this.nombreProducto = nombreProducto;
    }
    
    public BigDecimal getPrecioProducto() {
        return precioProducto;
    }
    
    public void setPrecioProducto(BigDecimal precioProducto) {
        this.precioProducto = precioProducto;
    }
    
    public Integer getCantidadDisponible() {
        return cantidadDisponible;
    }
    
    public void setCantidadDisponible(Integer cantidadDisponible) {
        this.cantidadDisponible = cantidadDisponible;
    }
}
