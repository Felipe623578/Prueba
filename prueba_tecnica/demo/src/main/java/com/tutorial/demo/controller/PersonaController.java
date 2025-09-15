package com.tutorial.demo.controller;

import com.tutorial.demo.entity.Persona;
import com.tutorial.demo.consultas.Persona_sql;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.PostConstruct;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/personas")
@CrossOrigin(origins = "*")
public class PersonaController {
    
    @Autowired
    private Persona_sql persona_sql;
    
    // Inicializar la tabla al arrancar
    @PostConstruct
    public void init() {
        persona_sql.crearTablaSiNoExiste();
    }
    
    // Endpoint de prueba
    @GetMapping("/test")
    public ResponseEntity<String> test() {
        return ResponseEntity.ok("PersonaController funcionando correctamente");
    }
    
    // Crear nueva persona
    @PostMapping
    public ResponseEntity<String> createPersona(@RequestBody Persona persona) {
        try {
            System.out.println("=== RECIBIENDO PERSONA ===");
            System.out.println("Nombre: " + persona.getNombre());
            System.out.println("Género: " + persona.getGenero());
            System.out.println("Edad: " + persona.getEdad());
            System.out.println("Identificación: " + persona.getIdentificacion());
            System.out.println("Dirección: " + persona.getDireccion());
            System.out.println("Teléfono: " + persona.getTelefono());
            
            persona.setFechaCreacion(LocalDateTime.now());
            Long nuevoId = persona_sql.insertarActualizarPersona(persona);
            
            System.out.println("PERSONA GUARDADA CON ID: " + nuevoId);
            return ResponseEntity.ok("Persona guardada con ID: " + nuevoId);
        } catch (Exception e) {
            System.out.println("ERROR AL GUARDAR PERSONA: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error: " + e.getMessage());
        }
    }
    
    // Obtener todas las personas
    @GetMapping
    public ResponseEntity<List<Persona>> getAllPersonas() {
        try {
            List<Persona> personas = persona_sql.obtenerTodas();
            return ResponseEntity.ok(personas);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
