package com.tutorial.demo.entity;

public class Reporte {
    
    private String nombre;
    private Integer edad;
    private String telefono;
    private String contrasena;
    private String estado;
    private String numero_cuenta;
    private String tipo_cuenta;
    private Double saldo_inicial;
    private Double monto;
    private String tipo_movimiento;
    private Double saldo_nuevo;
    
    // Constructores
    public Reporte() {}
    
    public Reporte(String nombre, Integer edad, String telefono, String contrasena, 
                   String estado, String numero_cuenta, String tipo_cuenta, 
                   Double saldo_inicial, Double monto, String tipo_movimiento, 
                   Double saldo_nuevo) {
        this.nombre = nombre;
        this.edad = edad;
        this.telefono = telefono;
        this.contrasena = contrasena;
        this.estado = estado;
        this.numero_cuenta = numero_cuenta;
        this.tipo_cuenta = tipo_cuenta;
        this.saldo_inicial = saldo_inicial;
        this.monto = monto;
        this.tipo_movimiento = tipo_movimiento;
        this.saldo_nuevo = saldo_nuevo;
    }
    
    // Getters y Setters
    public String getNombre() {
        return nombre;
    }
    
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
    
    public Integer getEdad() {
        return edad;
    }
    
    public void setEdad(Integer edad) {
        this.edad = edad;
    }
    
    public String getTelefono() {
        return telefono;
    }
    
    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }
    
    public String getContrasena() {
        return contrasena;
    }
    
    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }
    
    public String getEstado() {
        return estado;
    }
    
    public void setEstado(String estado) {
        this.estado = estado;
    }
    
    public String getNumero_cuenta() {
        return numero_cuenta;
    }
    
    public void setNumero_cuenta(String numero_cuenta) {
        this.numero_cuenta = numero_cuenta;
    }
    
    public String getTipo_cuenta() {
        return tipo_cuenta;
    }
    
    public void setTipo_cuenta(String tipo_cuenta) {
        this.tipo_cuenta = tipo_cuenta;
    }
    
    public Double getSaldo_inicial() {
        return saldo_inicial;
    }
    
    public void setSaldo_inicial(Double saldo_inicial) {
        this.saldo_inicial = saldo_inicial;
    }
    
    public Double getMonto() {
        return monto;
    }
    
    public void setMonto(Double monto) {
        this.monto = monto;
    }
    
    public String getTipo_movimiento() {
        return tipo_movimiento;
    }
    
    public void setTipo_movimiento(String tipo_movimiento) {
        this.tipo_movimiento = tipo_movimiento;
    }
    
    public Double getSaldo_nuevo() {
        return saldo_nuevo;
    }
    
    public void setSaldo_nuevo(Double saldo_nuevo) {
        this.saldo_nuevo = saldo_nuevo;
    }
    
    @Override
    public String toString() {
        return "Reporte{" +
                "nombre='" + nombre + '\'' +
                ", edad=" + edad +
                ", telefono='" + telefono + '\'' +
                ", contrasena='" + contrasena + '\'' +
                ", estado='" + estado + '\'' +
                ", numero_cuenta='" + numero_cuenta + '\'' +
                ", tipo_cuenta='" + tipo_cuenta + '\'' +
                ", saldo_inicial=" + saldo_inicial +
                ", monto=" + monto +
                ", tipo_movimiento='" + tipo_movimiento + '\'' +
                ", saldo_nuevo=" + saldo_nuevo +
                '}';
    }
}
