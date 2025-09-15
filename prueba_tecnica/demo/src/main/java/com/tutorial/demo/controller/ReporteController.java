package com.tutorial.demo.controller;

import com.tutorial.demo.entity.Reporte;
import com.tutorial.demo.consultas.Reporte_sql;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/reportes")
@CrossOrigin(origins = "*")
public class ReporteController {
    
    @Autowired
    private Reporte_sql reporte_sql;
    
    // Endpoint para buscar reporte por cédula
    @GetMapping("/cedula/{cedula}")
    public ResponseEntity<?> buscarReportePorCedula(@PathVariable String cedula) {
        try {
            // Validar que la cédula no esté vacía
            if (cedula == null || cedula.trim().isEmpty()) {
                return ResponseEntity.badRequest()
                    .body("La cédula no puede estar vacía");
            }
            
            // Validar que la cédula contenga solo números
            if (!cedula.matches("\\d+")) {
                return ResponseEntity.badRequest()
                    .body("La cédula debe contener solo números");
            }
            
            // Verificar si existe la persona
            if (!reporte_sql.existePersonaPorCedula(cedula)) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("No se encontró ninguna persona con la cédula: " + cedula);
            }
            
            // Buscar el reporte
            List<Reporte> reportes = reporte_sql.buscarReportePorCedula(cedula);
            
            if (reportes.isEmpty()) {
                String nombrePersona = reporte_sql.obtenerNombrePersona(cedula);
                String mensaje = nombrePersona != null ? 
                    "No se encontraron movimientos para " + nombrePersona + " (cédula: " + cedula + ")" :
                    "No se encontraron movimientos para la cédula: " + cedula;
                
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(mensaje);
            }
            
            return ResponseEntity.ok(reportes);
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Error interno del servidor: " + e.getMessage());
        }
    }
    
    // Endpoint adicional para verificar si existe una persona
    @GetMapping("/verificar/{cedula}")
    public ResponseEntity<?> verificarPersona(@PathVariable String cedula) {
        try {
            boolean existe = reporte_sql.existePersonaPorCedula(cedula);
            if (existe) {
                String nombre = reporte_sql.obtenerNombrePersona(cedula);
                return ResponseEntity.ok("Persona encontrada: " + nombre);
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("No se encontró ninguna persona con la cédula: " + cedula);
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Error interno del servidor: " + e.getMessage());
        }
    }
}
