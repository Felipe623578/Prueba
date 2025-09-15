package com.tutorial.demo.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Cuenta {
    
    private Long id;
    private String numeroCuenta;
    private String tipoCuenta; // AHORROS, CORRIENTE, etc.
    private BigDecimal saldoInicial;
    private String estado; // Activa, Inactiva, Bloqueada, Cerrada
    private Long clienteId;
    private LocalDateTime fechaCreacion;
    
    // Constructores
    public Cuenta() {
        this.fechaCreacion = LocalDateTime.now();
        this.saldoInicial = BigDecimal.ZERO;
        this.estado = "Activa";
    }
    
    public Cuenta(String numeroCuenta, String tipoCuenta, BigDecimal saldoInicial, String estado, Long clienteId) {
        this();
        this.numeroCuenta = numeroCuenta;
        this.tipoCuenta = tipoCuenta;
        this.saldoInicial = saldoInicial;
        this.estado = estado;
        this.clienteId = clienteId;
    }
    
    // Getters y Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getNumeroCuenta() {
        return numeroCuenta;
    }
    
    public void setNumeroCuenta(String numeroCuenta) {
        this.numeroCuenta = numeroCuenta;
    }
    
    public String getTipoCuenta() {
        return tipoCuenta;
    }
    
    public void setTipoCuenta(String tipoCuenta) {
        this.tipoCuenta = tipoCuenta;
    }
    
    public BigDecimal getSaldoInicial() {
        return saldoInicial;
    }
    
    public void setSaldoInicial(BigDecimal saldoInicial) {
        this.saldoInicial = saldoInicial;
    }
    
    public String getEstado() {
        return estado;
    }
    
    public void setEstado(String estado) {
        this.estado = estado;
    }
    
    public Long getClienteId() {
        return clienteId;
    }
    
    public void setClienteId(Long clienteId) {
        this.clienteId = clienteId;
    }
    
    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }
    
    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }
    
    @Override
    public String toString() {
        return "Cuenta{" +
                "id=" + id +
                ", numeroCuenta='" + numeroCuenta + '\'' +
                ", tipoCuenta='" + tipoCuenta + '\'' +
                ", saldoInicial=" + saldoInicial +
                ", estado='" + estado + '\'' +
                ", clienteId=" + clienteId +
                ", fechaCreacion=" + fechaCreacion +
                '}';
    }
}
