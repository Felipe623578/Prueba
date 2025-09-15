package com.tutorial.demo.controller;

import com.tutorial.demo.entity.Movimiento;
import com.tutorial.demo.consultas.Movimiento_sql;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.PostConstruct;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/movimientos")
@CrossOrigin(origins = "*")
public class MovimientoController {
    
    @Autowired
    private Movimiento_sql movimiento_sql;
    
    // Inicializar la tabla al arrancar
    @PostConstruct
    public void init() {
        movimiento_sql.crearTablaSiNoExiste();
    }
    
    // Obtener todos los movimientos
    @GetMapping
    public ResponseEntity<List<Movimiento>> getAllMovimientos() {
        try {
            List<Movimiento> movimientos = movimiento_sql.obtenerTodos();
            return ResponseEntity.ok(movimientos);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    // Obtener movimiento por ID
    @GetMapping("/{id}")
    public ResponseEntity<Movimiento> getMovimientoById(@PathVariable Long id) {
        try {
            Optional<Movimiento> movimiento = movimiento_sql.obtenerPorId(id);
            return movimiento.map(ResponseEntity::ok)
                           .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    // Crear nuevo movimiento
    @PostMapping
    public ResponseEntity<Movimiento> createMovimiento(@RequestBody Movimiento movimiento) {
        try {
            movimiento.setFechaMovimiento(LocalDateTime.now());
            Long nuevoId = movimiento_sql.insertarMovimiento(movimiento);
            movimiento.setId(nuevoId);
            return ResponseEntity.status(HttpStatus.CREATED).body(movimiento);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    // Actualizar movimiento
    @PutMapping("/{id}")
    public ResponseEntity<Movimiento> updateMovimiento(@PathVariable Long id, @RequestBody Movimiento movimientoActualizado) {
        try {
            Optional<Movimiento> movimientoExistente = movimiento_sql.obtenerPorId(id);
            if (movimientoExistente.isPresent()) {
                Movimiento movimiento = movimientoExistente.get();
                movimiento.setCuentaId(movimientoActualizado.getCuentaId());
                movimiento.setTipoMovimiento(movimientoActualizado.getTipoMovimiento());
                movimiento.setMonto(movimientoActualizado.getMonto());
                movimiento.setDescripcion(movimientoActualizado.getDescripcion());
                movimiento.setSaldoAnterior(movimientoActualizado.getSaldoAnterior());
                movimiento.setSaldoNuevo(movimientoActualizado.getSaldoNuevo());
                
                boolean actualizado = movimiento_sql.actualizarMovimiento(movimiento);
                if (actualizado) {
                    return ResponseEntity.ok(movimiento);
                } else {
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
                }
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    // Eliminar movimiento
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMovimiento(@PathVariable Long id) {
        try {
            boolean eliminado = movimiento_sql.eliminarMovimiento(id);
            if (eliminado) {
                return ResponseEntity.noContent().build();
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    // Obtener movimientos por cuenta
    @GetMapping("/cuenta/{cuentaId}")
    public ResponseEntity<List<Movimiento>> getMovimientosByCuenta(@PathVariable Long cuentaId) {
        try {
            List<Movimiento> movimientos = movimiento_sql.obtenerPorCuenta(cuentaId);
            return ResponseEntity.ok(movimientos);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    // Obtener movimientos por tipo
    @GetMapping("/tipo/{tipoMovimiento}")
    public ResponseEntity<List<Movimiento>> getMovimientosByTipo(@PathVariable String tipoMovimiento) {
        try {
            List<Movimiento> movimientos = movimiento_sql.obtenerPorTipo(tipoMovimiento);
            return ResponseEntity.ok(movimientos);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    // Obtener movimientos por rango de fechas
    @GetMapping("/fechas")
    public ResponseEntity<List<Movimiento>> getMovimientosByRangoFechas(
            @RequestParam String fechaInicio, 
            @RequestParam String fechaFin) {
        try {
            Timestamp inicio = Timestamp.valueOf(fechaInicio + " 00:00:00");
            Timestamp fin = Timestamp.valueOf(fechaFin + " 23:59:59");
            List<Movimiento> movimientos = movimiento_sql.obtenerPorRangoFechas(inicio, fin);
            return ResponseEntity.ok(movimientos);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    // Obtener movimientos por cuenta y rango de fechas
    @GetMapping("/cuenta/{cuentaId}/fechas")
    public ResponseEntity<List<Movimiento>> getMovimientosByCuentaYRangoFechas(
            @PathVariable Long cuentaId,
            @RequestParam String fechaInicio, 
            @RequestParam String fechaFin) {
        try {
            Timestamp inicio = Timestamp.valueOf(fechaInicio + " 00:00:00");
            Timestamp fin = Timestamp.valueOf(fechaFin + " 23:59:59");
            List<Movimiento> movimientos = movimiento_sql.obtenerPorCuentaYRangoFechas(cuentaId, inicio, fin);
            return ResponseEntity.ok(movimientos);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    // Obtener último movimiento de una cuenta
    @GetMapping("/cuenta/{cuentaId}/ultimo")
    public ResponseEntity<Movimiento> getUltimoMovimientoByCuenta(@PathVariable Long cuentaId) {
        try {
            Optional<Movimiento> movimiento = movimiento_sql.obtenerUltimoMovimientoPorCuenta(cuentaId);
            return movimiento.map(ResponseEntity::ok)
                           .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    // Endpoint adicional para contar movimientos
    @GetMapping("/contar")
    public ResponseEntity<Integer> contarMovimientos() {
        try {
            int total = movimiento_sql.contarMovimientos();
            return ResponseEntity.ok(total);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    // Contar movimientos por cuenta
    @GetMapping("/cuenta/{cuentaId}/contar")
    public ResponseEntity<Integer> contarMovimientosPorCuenta(@PathVariable Long cuentaId) {
        try {
            int total = movimiento_sql.contarMovimientosPorCuenta(cuentaId);
            return ResponseEntity.ok(total);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
