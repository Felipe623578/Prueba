package com.tutorial.demo.controller;

import com.tutorial.demo.entity.Cliente;
import com.tutorial.demo.consultas.Cliente_sql;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.PostConstruct;
import java.util.List;

@RestController
@RequestMapping("/clientes")
@CrossOrigin(origins = "*")
public class ClienteController {
    
    @Autowired
    private Cliente_sql cliente_sql;
    
    // Inicializar la tabla al arrancar
    @PostConstruct
    public void init() {
        cliente_sql.crearTablaSiNoExiste();
    }
    
    // Endpoint de prueba
    @GetMapping("/test")
    public ResponseEntity<String> test() {
        return ResponseEntity.ok("ClienteController funcionando correctamente");
    }
    
    // Crear nuevo cliente
    @PostMapping
    public ResponseEntity<String> createCliente(@RequestBody Cliente cliente) {
        try {
            cliente_sql.guardarCliente(cliente);
            return ResponseEntity.ok("Cliente guardado exitosamente");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error: " + e.getMessage());
        }
    }
    
    // Obtener todos los clientes
    @GetMapping
    public ResponseEntity<List<Cliente>> getAllClientes() {
        try {
            List<Cliente> clientes = cliente_sql.obtenerTodos();
            return ResponseEntity.ok(clientes);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    // Actualizar cliente existente
    @PutMapping("/{id}")
    public ResponseEntity<String> updateCliente(@PathVariable Long id, @RequestBody Cliente cliente) {
        try {
            cliente.setClienteId(id);
            cliente_sql.actualizarCliente(cliente);
            return ResponseEntity.ok("Cliente actualizado exitosamente");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error: " + e.getMessage());
        }
    }
    
    // Eliminar cliente
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteCliente(@PathVariable Long id) {
        try {
            cliente_sql.eliminarCliente(id);
            return ResponseEntity.ok("Cliente eliminado exitosamente");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error: " + e.getMessage());
        }
    }
}
