package com.tutorial.demo.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Movimiento {
    
    private Long id;
    private Long cuentaId;
    private String tipoMovimiento; // DEPOSITO, RETIRO, TRANSFERENCIA
    private BigDecimal monto;
    private String descripcion;
    private LocalDateTime fechaMovimiento;
    private BigDecimal saldoAnterior;
    private BigDecimal saldoNuevo;
    
    // Constructores
    public Movimiento() {
        this.fechaMovimiento = LocalDateTime.now();
    }
    
    public Movimiento(Long cuentaId, String tipoMovimiento, BigDecimal monto, String descripcion) {
        this();
        this.cuentaId = cuentaId;
        this.tipoMovimiento = tipoMovimiento;
        this.monto = monto;
        this.descripcion = descripcion;
    }
    
    // Getters y Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Long getCuentaId() {
        return cuentaId;
    }
    
    public void setCuentaId(Long cuentaId) {
        this.cuentaId = cuentaId;
    }
    
    public String getTipoMovimiento() {
        return tipoMovimiento;
    }
    
    public void setTipoMovimiento(String tipoMovimiento) {
        this.tipoMovimiento = tipoMovimiento;
    }
    
    public BigDecimal getMonto() {
        return monto;
    }
    
    public void setMonto(BigDecimal monto) {
        this.monto = monto;
    }
    
    public String getDescripcion() {
        return descripcion;
    }
    
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
    
    public LocalDateTime getFechaMovimiento() {
        return fechaMovimiento;
    }
    
    public void setFechaMovimiento(LocalDateTime fechaMovimiento) {
        this.fechaMovimiento = fechaMovimiento;
    }
    
    public BigDecimal getSaldoAnterior() {
        return saldoAnterior;
    }
    
    public void setSaldoAnterior(BigDecimal saldoAnterior) {
        this.saldoAnterior = saldoAnterior;
    }
    
    public BigDecimal getSaldoNuevo() {
        return saldoNuevo;
    }
    
    public void setSaldoNuevo(BigDecimal saldoNuevo) {
        this.saldoNuevo = saldoNuevo;
    }
    
    @Override
    public String toString() {
        return "Movimiento{" +
                "id=" + id +
                ", cuentaId=" + cuentaId +
                ", tipoMovimiento='" + tipoMovimiento + '\'' +
                ", monto=" + monto +
                ", descripcion='" + descripcion + '\'' +
                ", fechaMovimiento=" + fechaMovimiento +
                ", saldoAnterior=" + saldoAnterior +
                ", saldoNuevo=" + saldoNuevo +
                '}';
    }
}
