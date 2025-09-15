package com.tutorial.demo.entity;

public class Cliente extends Persona {
    
    private Long clienteId; // Clave primaria única del cliente
    private String contrasena;
    private String estado;
    
    // Constructores
    public Cliente() {
        super();
    }
    
    public Cliente(String nombre, String genero, Integer edad, String identificacion, 
                   String direccion, String telefono, String contrasena, String estado) {
        super(nombre, genero, edad, identificacion, direccion, telefono);
        this.contrasena = contrasena;
        this.estado = estado;
    }
    
    // Getters y Setters específicos de Cliente
    public Long getClienteId() {
        return clienteId;
    }
    
    public void setClienteId(Long clienteId) {
        this.clienteId = clienteId;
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
    
    @Override
    public String toString() {
        return "Cliente{" +
                "clienteId=" + clienteId +
                ", contrasena='" + contrasena + '\'' +
                ", estado='" + estado + '\'' +
                ", " + super.toString() +
                '}';
    }
}
