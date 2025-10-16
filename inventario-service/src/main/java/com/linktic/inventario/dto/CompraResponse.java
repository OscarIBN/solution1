package com.linktic.inventario.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class CompraResponse {
    
    private Long id;
    private Long productoId;
    private String nombreProducto;
    private BigDecimal precioProducto;
    private Integer cantidad;
    private BigDecimal total;
    private LocalDateTime fechaCompra;
    
    // Constructors
    public CompraResponse() {}
    
    public CompraResponse(Long id, Long productoId, String nombreProducto, 
                         BigDecimal precioProducto, Integer cantidad, 
                         BigDecimal total, LocalDateTime fechaCompra) {
        this.id = id;
        this.productoId = productoId;
        this.nombreProducto = nombreProducto;
        this.precioProducto = precioProducto;
        this.cantidad = cantidad;
        this.total = total;
        this.fechaCompra = fechaCompra;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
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
    
    public Integer getCantidad() {
        return cantidad;
    }
    
    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }
    
    public BigDecimal getTotal() {
        return total;
    }
    
    public void setTotal(BigDecimal total) {
        this.total = total;
    }
    
    public LocalDateTime getFechaCompra() {
        return fechaCompra;
    }
    
    public void setFechaCompra(LocalDateTime fechaCompra) {
        this.fechaCompra = fechaCompra;
    }
}
