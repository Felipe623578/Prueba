package com.tutorial.demo.controller;

import com.tutorial.demo.entity.Cuenta;
import com.tutorial.demo.consultas.Cuenta_sql;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.PostConstruct;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/cuentas")
@CrossOrigin(origins = "*")
public class CuentaController {
    
    @Autowired
    private Cuenta_sql cuenta_sql;
    
    // Inicializar la tabla al arrancar
    @PostConstruct
    public void init() {
        cuenta_sql.crearTablaSiNoExiste();
    }
    
    // Obtener todas las cuentas
    @GetMapping
    public ResponseEntity<List<Cuenta>> getAllCuentas() {
        try {
            List<Cuenta> cuentas = cuenta_sql.obtenerTodas();
            return ResponseEntity.ok(cuentas);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    // Obtener cuenta por ID
    @GetMapping("/{id}")
    public ResponseEntity<Cuenta> getCuentaById(@PathVariable Long id) {
        try {
            Optional<Cuenta> cuenta = cuenta_sql.obtenerPorId(id);
            return cuenta.map(ResponseEntity::ok)
                         .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    // Crear nueva cuenta usando procedimiento almacenado SP_guardar_cuenta
    @PostMapping
    public ResponseEntity<String> createCuenta(@RequestBody Cuenta cuenta) {
        try {
            cuenta_sql.guardarCuenta(cuenta);
            return ResponseEntity.ok("Cuenta guardada exitosamente");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error: " + e.getMessage());
        }
    }
    
    // Actualizar cuenta
    @PutMapping("/{id}")
    public ResponseEntity<Cuenta> updateCuenta(@PathVariable Long id, @RequestBody Cuenta cuentaActualizada) {
        try {
            Optional<Cuenta> cuentaExistente = cuenta_sql.obtenerPorId(id);
            if (cuentaExistente.isPresent()) {
                Cuenta cuenta = cuentaExistente.get();
                cuenta.setNumeroCuenta(cuentaActualizada.getNumeroCuenta());
                cuenta.setTipoCuenta(cuentaActualizada.getTipoCuenta());
                cuenta.setSaldoInicial(cuentaActualizada.getSaldoInicial());
                cuenta.setEstado(cuentaActualizada.getEstado());
                
                cuenta_sql.actualizarCuenta(cuenta);
                return ResponseEntity.ok(cuenta);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    // Eliminar cuenta usando procedimiento almacenado SP_eliminar_cuenta
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteCuenta(@PathVariable Long id) {
        try {
            cuenta_sql.eliminarCuenta(id);
            return ResponseEntity.ok("Cuenta eliminada exitosamente");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error: " + e.getMessage());
        }
    }
    
}
